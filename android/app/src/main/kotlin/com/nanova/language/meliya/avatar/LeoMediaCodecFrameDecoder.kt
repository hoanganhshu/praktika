package com.nanova.language.meliya.avatar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.Handler
import android.os.HandlerThread
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * Persistent video decoder used by the live avatar path.
 *
 * Unlike MediaMetadataRetriever.getFramesAtIndex(), this opens one codec for
 * the whole clip. ImageReader is deliberately limited to two in-flight images
 * and acquireLatestImage() discards superseded decoded frames, which mirrors
 * the behaviour observed in the reference application.
 */
internal class LeoMediaCodecFrameDecoder(
    private val context: Context,
    private val assetPath: String,
) {
    data class Frame(
        /** A detached ARGB copy. It remains valid after ImageReader is closed. */
        val bitmap: Bitmap,
        val width: Int,
        val height: Int,
        val presentationTimeUs: Long,
    )

    suspend fun decode(onFrame: suspend (Frame) -> Boolean) {
        val extractor = MediaExtractor()
        context.assets.openFd(assetPath).use { descriptor ->
            extractor.setDataSource(
                descriptor.fileDescriptor,
                descriptor.startOffset,
                descriptor.declaredLength,
            )
        }
        val trackIndex = (0 until extractor.trackCount).firstOrNull { index ->
            extractor.getTrackFormat(index)
                .getString(MediaFormat.KEY_MIME)
                ?.startsWith("video/") == true
        } ?: error("No video track in $assetPath")
        extractor.selectTrack(trackIndex)
        val format = extractor.getTrackFormat(trackIndex)
        val mime = checkNotNull(format.getString(MediaFormat.KEY_MIME))
        val width = format.getInteger(MediaFormat.KEY_WIDTH)
        val height = format.getInteger(MediaFormat.KEY_HEIGHT)
        // LiteAvatar's MediaCodecVideoPlayer keeps at most two inference jobs,
        // but gives ImageReader two additional slots so the codec is not
        // blocked while a superseded frame is being discarded.
        val imageQueue = ArrayBlockingQueue<Frame>(MAX_IN_FLIGHT)
        val imageThread = HandlerThread("LeoImageReader").apply { start() }
        val reader = ImageReader.newInstance(
            width,
            height,
            ImageFormat.YUV_420_888,
            MAX_IN_FLIGHT + 2,
        )
        reader.setOnImageAvailableListener({ source ->
            val latest = source.acquireLatestImage() ?: return@setOnImageAvailableListener
            val frame = try {
                // Do the one unavoidable source copy while this Image is still
                // owned by ImageReader. On this Xiaomi, plane ByteBuffers can
                // become inaccessible before their parent Image is closed, so
                // manually walking them into NV21 is not safe.
                val bitmap = Bitmap.createBitmap(
                    latest.width,
                    latest.height,
                    Bitmap.Config.ARGB_8888,
                )
                val planes = latest.planes
                LeoNativeFrameProcessor.yuv420ToArgb(
                    planes[0].buffer,
                    planes[1].buffer,
                    planes[2].buffer,
                    latest.width,
                    latest.height,
                    planes[0].rowStride,
                    planes[0].pixelStride,
                    planes[1].rowStride,
                    planes[1].pixelStride,
                    planes[2].rowStride,
                    planes[2].pixelStride,
                    bitmap,
                )
                Frame(
                    bitmap = bitmap,
                    width = latest.width,
                    height = latest.height,
                    presentationTimeUs = latest.timestamp / 1_000L,
                )
            } finally {
                // Match LiteAvatar: copy out of ImageReader immediately, then
                // close it before inference. Never keep a decoder-owned Image
                // alive while the model is running.
                latest.close()
            }
            if (!imageQueue.offer(frame)) {
                imageQueue.poll()?.bitmap?.recycle()
                if (!imageQueue.offer(frame)) frame.bitmap.recycle()
            }
        }, Handler(imageThread.looper))
        val codec = MediaCodec.createDecoderByType(mime)
        try {
            codec.configure(format, reader.surface, null, 0)
            codec.start()
            val info = MediaCodec.BufferInfo()
            var inputEnded = false
            var outputEnded = false
            var keepDecoding = true
            while (!outputEnded && keepDecoding) {
                if (!inputEnded) {
                    val inputIndex = codec.dequeueInputBuffer(CODEC_TIMEOUT_US)
                    if (inputIndex >= 0) {
                        val input = checkNotNull(codec.getInputBuffer(inputIndex))
                        val sampleSize = extractor.readSampleData(input, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(
                                inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                            )
                            inputEnded = true
                        } else {
                            codec.queueInputBuffer(
                                inputIndex,
                                0,
                                sampleSize,
                                extractor.sampleTime,
                                extractor.sampleFlags,
                            )
                            extractor.advance()
                        }
                    }
                }

                val outputIndex = codec.dequeueOutputBuffer(info, CODEC_TIMEOUT_US)
                when {
                    outputIndex >= 0 -> {
                        val render = info.size > 0
                        codec.releaseOutputBuffer(outputIndex, render)
                        if (render) {
                            val frame = imageQueue.poll(IMAGE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                            if (frame != null) {
                                keepDecoding = onFrame(frame)
                            }
                        }
                        outputEnded = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                    }
                    outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> Unit
                    outputIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                }
            }
        } finally {
            runCatching { codec.stop() }
            codec.release()
            while (true) imageQueue.poll()?.bitmap?.recycle() ?: break
            reader.close()
            imageThread.quitSafely()
            extractor.release()
        }
    }

    private companion object {
        const val CODEC_TIMEOUT_US = 10_000L
        const val IMAGE_TIMEOUT_MS = 100L
        const val MAX_IN_FLIGHT = 2
    }

}
