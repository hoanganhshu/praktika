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
import java.nio.ByteBuffer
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
                // Direct decoder-plane buffers can lose their native address
                // on this MediaTek device while the callback is active. Copy
                // to JVM-owned NV21 first; JNI only receives a stable array.
                val bitmap = Bitmap.createBitmap(
                    latest.width,
                    latest.height,
                    Bitmap.Config.ARGB_8888,
                )
                LeoNativeFrameProcessor.nv21ToArgb(
                    yuv420ToNv21(latest), latest.width, latest.height, bitmap,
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

    private fun yuv420ToNv21(image: android.media.Image): ByteArray {
        val width = image.width
        val height = image.height
        val output = ByteArray(width * height + width * height / 2)
        val y = image.planes[0]
        copyPlane(y.buffer, y.rowStride, y.pixelStride, width, height, output, 0)
        val u = image.planes[1]
        val v = image.planes[2]
        val uBuffer = u.buffer.duplicate(); val vBuffer = v.buffer.duplicate()
        val uBase = uBuffer.position(); val vBase = vBuffer.position()
        var offset = width * height
        for (row in 0 until height / 2) for (column in 0 until width / 2) {
            output[offset++] = vBuffer.get(vBase + row * v.rowStride + column * v.pixelStride)
            output[offset++] = uBuffer.get(uBase + row * u.rowStride + column * u.pixelStride)
        }
        return output
    }

    private fun copyPlane(source: ByteBuffer, rowStride: Int, pixelStride: Int, width: Int, height: Int, destination: ByteArray, offset: Int) {
        val buffer = source.duplicate(); val base = buffer.position()
        if (pixelStride == 1) {
            for (row in 0 until height) {
                buffer.position(base + row * rowStride)
                buffer.get(destination, offset + row * width, width)
            }
        } else for (row in 0 until height) for (column in 0 until width) {
            destination[offset + row * width + column] = buffer.get(base + row * rowStride + column * pixelStride)
        }
    }

}
