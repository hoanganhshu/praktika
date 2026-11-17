package com.nanova.language.meliya.avatar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaMetadataRetriever
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.floor
import kotlin.math.roundToInt
import java.util.concurrent.Executors

/**
 * Produces mouth crops incrementally, matching Praktika's streaming renderer
 * architecture. It never waits for an entire utterance before publishing the
 * first generated frame.
 */
class LeoLipSyncClipRenderer(
    private val context: Context,
    avatarKey: String = LeoAvatarContract.AVATAR_KEY,
) {
    private val avatar = AvatarCatalog.require(avatarKey)
    private data class CropCenter(val x: Float, val y: Float)
    private data class CropBox(val left: Int, val top: Int, val size: Int)

    private val idleCropCenters: List<CropCenter> by lazy {
        context.assets.open(avatar.idleBoxesAsset).bufferedReader().useLines { lines ->
            lines.drop(1).map { line ->
                val values = line.split(',')
                require(values.size == 2) { "Invalid Leo crop box row: $line" }
                CropCenter(values[0].toFloat(), values[1].toFloat())
            }.toList()
        }.also { centers ->
            require(centers.size == avatar.idleVideoFrames) {
                "Expected ${avatar.idleVideoFrames} ${avatar.key} boxes, got ${centers.size}"
            }
        }
    }

    /**
     * Port of LiteAvatar BoundingBoxInterpolator.b(): timestamp -> fractional
     * 25-fps source index, linear centre interpolation, fixed median box size.
     * Leo's source is 24 fps, so its own source rate is used here; using 25
     * would walk into the next source frame over the ten-second loop.
     */
    private fun cropBoxAt(frameIndex: Int, presentationTimeUs: Long): CropBox {
        val centers = idleCropCenters
        val fractionalIndex = if (presentationTimeUs > 0L) {
            presentationTimeUs / 1_000_000.0 * LeoAvatarContract.FPS
        } else {
            frameIndex.toDouble()
        }
        val base = floor(fractionalIndex).toInt()
        val first = base.mod(centers.size)
        val second = (first + 1).mod(centers.size)
        val amount = (fractionalIndex - base).coerceIn(0.0, 1.0).toFloat()
        val centerX = centers[first].x + (centers[second].x - centers[first].x) * amount
        val centerY = centers[first].y + (centers[second].y - centers[first].y) * amount
        val left = (centerX - avatar.cropSize / 2f).roundToInt()
            .coerceIn(0, SOURCE_WIDTH - avatar.cropSize)
        val top = (centerY - avatar.cropSize / 2f).roundToInt()
            .coerceIn(0, SOURCE_HEIGHT - avatar.cropSize)
        return CropBox(left, top, avatar.cropSize)
    }

    data class PreparedClip(
        val frames: List<Bitmap>,
        val durationMs: Long,
    )

    data class PreparedFullClip(
        val frameFiles: List<File>,
        val durationMs: Long,
        val fromCache: Boolean,
        val frameCount: Int = frameFiles.size,
    )

    enum class FullFrameInputMode {
        /** Reproduce the exported checkpoint input sequence exactly. */
        CHECKPOINT_CROP,

        /** Match the SDK: crop from the exact decoded frame being composited. */
        PRAKTIKA_FRAME,
    }

    /**
     * Reference/checkpoint renderer executed entirely on the Android device.
     * Each source frame is decoded first, that exact frame supplies the model
     * crop, and the generated crop is pasted back into the same bitmap.  Full
     * frames are JPEG encoded to keep a ten-second comparison below the app's
     * memory limit while it is played back.
     */
    suspend fun prepareFullFrames(
        audioUrl: String,
        inputMode: FullFrameInputMode,
        accelerator: LeoLipSyncRuntime.Accelerator = LeoLipSyncRuntime.Accelerator.CPU_REFERENCE,
        modelProfile: LeoAvatarContract.ModelProfile = LeoAvatarContract.MODEL_128,
        modelFrameSkip: Int = 1,
        onProgress: suspend (rendered: Int, total: Int) -> Unit = { _, _ -> },
        onFrameReady: suspend (
            index: Int,
            total: Int,
            durationMs: Long,
            file: File,
        ) -> Unit = { _, _, _, _ -> },
        persistFrames: Boolean = true,
        onBitmapReady: suspend (
            index: Int,
            total: Int,
            durationMs: Long,
            bitmap: Bitmap,
        ) -> Unit = { _, _, _, _ -> },
        // Live playback publishes its current audio frame here.  Frames older
        // than that clock are discarded before decode/inference, matching the
        // reference player's acquireLatestImage/maxInFlight=2 behaviour.
        targetFrameIndex: () -> Int? = { null },
    ): PreparedFullClip {
        require(modelFrameSkip >= 1)
        val wav = withContext(Dispatchers.IO) { loadWav(audioUrl) }
        val pcm = decodePcm24kMono(wav)
        val durationMs = (pcm.size * 1000L) / LeoAvatarContract.SAMPLE_RATE
        val frameCount = ((durationMs / 1000.0) * LeoAvatarContract.FPS)
            .roundToInt().coerceAtLeast(1)
        val cacheKey = MessageDigest.getInstance("SHA-256")
            .digest(
                wav + inputMode.name.toByteArray() + modelProfile.version.toByteArray() +
                    accelerator.name.toByteArray() + modelFrameSkip.toString().toByteArray()
            )
            .joinToString("") { "%02x".format(it) }
            .take(24)
        val cacheDir = File(context.cacheDir, "${avatar.key}_full_frames/$cacheKey")
        val marker = File(cacheDir, "complete_${frameCount}_${durationMs}.txt")
        val cachedFiles = (0 until frameCount).map { index ->
            File(cacheDir, "frame_%04d.jpg".format(index))
        }
        if (persistFrames && marker.isFile && cachedFiles.all { it.isFile && it.length() > 0L }) {
            Log.i(TAG, "Reusing cached ${inputMode.name} render: $frameCount frames")
            cachedFiles.forEachIndexed { index, file ->
                onFrameReady(index, frameCount, durationMs, file)
            }
            onProgress(frameCount, frameCount)
            return PreparedFullClip(cachedFiles, durationMs, fromCache = true)
        }
        cacheDir.mkdirs()
        val dispatcher = LeoGpuRuntimePool.dispatcherFor(accelerator)
        return try {
            withContext(dispatcher) {
                val retriever = MediaMetadataRetriever()
                context.assets.openFd(avatar.idleVideoAsset).use { descriptor ->
                    retriever.setDataSource(
                        descriptor.fileDescriptor,
                        descriptor.startOffset,
                        descriptor.declaredLength,
                    )
                }
                try {
                    val runtime = LeoGpuRuntimePool.runtimeOnSelectedThread(context, accelerator, avatar.key)
                    try {
                        // Praktika does not encode the complete utterance before
                        // showing frame zero. Grow the embedding ring on demand:
                        // the first frame needs only its 16-hop context, and each
                        // following video frame normally adds one new hop.
                        val paddedPcm = FloatArray(
                            LeoAvatarContract.AUDIO_INITIAL_PADDING_SAMPLES + pcm.size
                        )
                        pcm.copyInto(
                            paddedPcm,
                            destinationOffset = LeoAvatarContract.AUDIO_INITIAL_PADDING_SAMPLES,
                        )
                        val embeddingCount =
                            ((paddedPcm.size - LeoAvatarContract.AUDIO_WINDOW_SAMPLES) /
                                LeoAvatarContract.AUDIO_HOP_SAMPLES + 1).coerceAtLeast(0)
                        require(embeddingCount > 0) { "Audio is too short for lip-sync" }
                        val embeddings = ArrayList<FloatArray>(embeddingCount)
                        fun ensureAudioContext(frameIndex: Int) {
                            val embeddingRate = LeoAvatarContract.SAMPLE_RATE.toDouble() /
                                LeoAvatarContract.AUDIO_HOP_SAMPLES
                            val first = kotlin.math.floor(
                                frameIndex / LeoAvatarContract.FPS.toDouble() * embeddingRate
                            ).toInt()
                            val requiredLast = (first + LeoAvatarContract.AUDIO_CONTEXT_FRAMES - 1)
                                .coerceAtMost(embeddingCount - 1)
                            while (embeddings.lastIndex < requiredLast) {
                                val embeddingIndex = embeddings.size
                                embeddings += runtime.encodeAudioWindow(
                                    paddedPcm,
                                    embeddingIndex * LeoAvatarContract.AUDIO_HOP_SAMPLES,
                                )
                            }
                        }
                        val modelSide = runtime.profile.imageSize
                        val sourceFrames = if (inputMode == FullFrameInputMode.CHECKPOINT_CROP) {
                            runtime.profile.idleCropAsset?.let(::mapAsset)
                        } else null
                        val sourceNchw = FloatArray(
                            3 * modelSide * modelSide
                        )
                        var index = 0
                        var skippedFrameCount = 0
                        var renderedFrameCount = 0
                        var retainedGenerated: FloatArray? = null
                        suspend fun renderDecodedFrame(
                            frameIndex: Int,
                            decoded: Bitmap,
                            presentationTimeUs: Long,
                        ) {
                            ensureAudioContext(frameIndex)
                            val full = if (
                                decoded.config == Bitmap.Config.ARGB_8888 && decoded.isMutable
                            ) decoded else decoded.copy(Bitmap.Config.ARGB_8888, true).also {
                                decoded.recycle()
                            }
                            // LiteAvatar keeps a fixed median box size but interpolates its
                            // centre from the current presentation timestamp.  The same box
                            // must be used for both model input and output compositing.
                            val cropBox = cropBoxAt(frameIndex, presentationTimeUs)
                            if (sourceFrames != null) {
                                fillSourceNchw(sourceFrames, frameIndex, sourceNchw)
                            } else {
                                LeoNativeFrameProcessor.cropToNchw(
                                    full,
                                    cropBox.left,
                                    cropBox.top,
                                    cropBox.size,
                                    modelSide,
                                    sourceNchw,
                                )
                            }
                            if (retainedGenerated == null || frameIndex % modelFrameSkip == 0) {
                                retainedGenerated = runtime.renderCrop(
                                    sourceNchw,
                                    runtime.audioContextForVideoFrame(embeddings, frameIndex),
                                )
                            }
                            LeoNativeFrameProcessor.compositeNchw(
                                full,
                                cropBox.left,
                                cropBox.top,
                                cropBox.size,
                                modelSide,
                                checkNotNull(retainedGenerated),
                            )
                            if (persistFrames) {
                                FileOutputStream(cachedFiles[frameIndex]).use { output ->
                                    check(full.compress(Bitmap.CompressFormat.JPEG, 98, output))
                                }
                                full.recycle()
                                onFrameReady(
                                    frameIndex, frameCount, durationMs, cachedFiles[frameIndex],
                                )
                            } else {
                                onBitmapReady(frameIndex, frameCount, durationMs, full)
                            }
                            renderedFrameCount += 1
                        }

                        val usePersistentDecoder =
                            !persistFrames && inputMode == FullFrameInputMode.PRAKTIKA_FRAME
                        if (usePersistentDecoder) {
                            var lastFrameIndex = -1
                            kotlinx.coroutines.coroutineScope {
                                // The SDK never makes MediaCodec wait for the lip model.  It
                                // permits at most two images to be in flight and discards an
                                // image when that limit is full.  A suspending `send` here was
                                // the opposite: it stalled the decoder and made old mouth crops
                                // arrive after their source frame.  Keep only the newest pending
                                // crop, which is the equivalent for our single-threaded TFLite
                                // delegate (the SDK can run two processor jobs).
                                val decodedFrames = kotlinx.coroutines.channels.Channel<LeoMediaCodecFrameDecoder.Frame>(1)
                                val decodeJob = this.launch(kotlinx.coroutines.Dispatchers.Default) {
                                    try {
                                        LeoMediaCodecFrameDecoder(context, avatar.idleVideoAsset).decode { frame ->
                                            val accepted = decodedFrames.trySend(frame).isSuccess
                                            if (!accepted) {
                                                frame.bitmap.recycle()
                                                skippedFrameCount += 1
                                            }
                                            // End only when MediaCodec reaches EOS.  Queue pressure
                                            // drops this frame, not the entire decoder.
                                            true
                                        }
                                    } finally {
                                        decodedFrames.close()
                                    }
                                }
                                for (frame in decodedFrames) {
                                    val frameIndex = (
                                        frame.presentationTimeUs * LeoAvatarContract.FPS / 1_000_000L
                                    ).toInt().coerceIn(0, frameCount - 1)
                                    if (frameIndex <= lastFrameIndex) {
                                        frame.bitmap.recycle()
                                        skippedFrameCount += 1
                                    } else {
                                        lastFrameIndex = frameIndex
                                        renderDecodedFrame(
                                            frameIndex,
                                            frame.bitmap,
                                            frame.presentationTimeUs,
                                        )
                                        onProgress(frameIndex + 1, frameCount)
                                    }
                                }
                                decodeJob.join()
                            }
                        } else while (index < frameCount) {
                            if (!persistFrames) {
                                targetFrameIndex()?.let { requested ->
                                    if (requested > index) {
                                        index = requested.coerceAtMost(frameCount - 1)
                                    }
                                }
                            }
                            val sourceStart = index.mod(avatar.idleVideoFrames)
                            val remainingBeforeLoop =
                                avatar.idleVideoFrames - sourceStart
                            val batchCount = minOf(
                                DECODE_BATCH_SIZE,
                                frameCount - index,
                                remainingBeforeLoop,
                            )
                            val decodedBatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                retriever.getFramesAtIndex(sourceStart, batchCount)
                            } else {
                                (0 until batchCount).map { offset ->
                                    retriever.getFrameAtTime(
                                        (sourceStart + offset) * 1_000_000L / LeoAvatarContract.FPS,
                                        MediaMetadataRetriever.OPTION_CLOSEST,
                                    ) ?: error("Cannot decode Leo frame ${sourceStart + offset}")
                                }
                            }
                            decodedBatch.forEachIndexed { offset, decoded ->
                            val frameIndex = index + offset
                            // A batch decode is intentionally larger than the
                            // two-frame inference queue so MediaMetadataRetriever
                            // does not recreate MediaCodec for every two frames.
                            // Discard stale decoded frames here, before audio
                            // encoding, bitmap conversion and lip inference.
                            val liveTarget = if (!persistFrames) targetFrameIndex() else null
                            if (liveTarget != null && frameIndex < liveTarget) {
                                decoded.recycle()
                                skippedFrameCount += 1
                                return@forEachIndexed
                            }
                            renderDecodedFrame(
                                frameIndex,
                                decoded,
                                frameIndex * 1_000_000L / LeoAvatarContract.FPS,
                            )
                            }
                            index += batchCount
                            onProgress(index, frameCount)
                        }
                        if (persistFrames) marker.writeText("complete")
                        Log.i(
                            TAG,
                            "Rendered $renderedFrameCount/$frameCount ${inputMode.name} frames " +
                                "on device; skipped=$skippedFrameCount",
                        )
                        PreparedFullClip(
                            if (persistFrames) cachedFiles else emptyList(),
                            durationMs,
                            fromCache = false,
                            frameCount = frameCount,
                        )
                    } finally {
                        // Runtime and delegate are retained for the next utterance.
                    }
                } finally {
                    retriever.release()
                }
            }
        } finally {
            // Process-wide thread-confined runtime is intentionally retained.
        }
    }

    /**
     * Render the complete crop sequence before playback. Inference is slower
     * than 24 FPS on a number of phones, so streaming inference would put a
     * crop from frame N over source-video frame N+1 and expose the square box.
     */
    suspend fun prepare(audioUrl: String): PreparedClip {
        val wav = withContext(Dispatchers.IO) { loadWav(audioUrl) }
        val pcm = decodePcm24kMono(wav)
        val durationMs = (pcm.size * 1000L) / LeoAvatarContract.SAMPLE_RATE
        val inferenceDispatcher = Executors.newSingleThreadExecutor { task ->
            Thread(task, "LeoLipSyncInference")
        }.asCoroutineDispatcher()
        return try {
            withContext(inferenceDispatcher) {
                LeoLipSyncRuntime(context).use { runtime ->
                    val sourceFrames = mapAsset(checkNotNull(LeoAvatarContract.MODEL_128.idleCropAsset))
                    val sourceNchw = FloatArray(3 * LeoAvatarContract.MODEL_128.imageSize * LeoAvatarContract.MODEL_128.imageSize)
                    val embeddings = runtime.encodePcm(pcm)
                    require(embeddings.isNotEmpty()) { "Audio is too short for lip-sync" }
                    val frameCount = ((durationMs / 1000.0) * LeoAvatarContract.FPS)
                        .roundToInt().coerceAtLeast(1)
                    val frames = ArrayList<Bitmap>(frameCount)
                    repeat(frameCount) { index ->
                        fillSourceNchw(sourceFrames, index, sourceNchw)
                        frames += nchwToBitmap(
                            runtime.renderCrop(
                                sourceNchw,
                                runtime.audioContextForVideoFrame(embeddings, index),
                            )
                        )
                    }
                    Log.i(TAG, "Prepared $frameCount synchronized frames, duration=${durationMs}ms")
                    PreparedClip(frames, durationMs)
                }
            }
        } finally {
            inferenceDispatcher.close()
        }
    }

    suspend fun stream(
        audioUrl: String,
        playbackPositionMs: () -> Long?,
        videoPositionMs: () -> Long?,
        onFrame: suspend (frame: Bitmap, index: Int, totalFrames: Int) -> Unit,
    ) {
        val wav = withContext(Dispatchers.IO) { loadWav(audioUrl) }
        val pcm = decodePcm24kMono(wav)
        val durationMs = (pcm.size * 1000L) / LeoAvatarContract.SAMPLE_RATE
        // GPU delegates must be created and invoked on the same thread. A
        // dedicated dispatcher preserves that contract across UI callbacks.
        val inferenceDispatcher = Executors.newSingleThreadExecutor { task ->
            Thread(task, "LeoLipSyncInference")
        }.asCoroutineDispatcher()
        try {
        withContext(inferenceDispatcher) {
            LeoLipSyncRuntime(context).use { runtime ->
            val sourceFrames = mapAsset(checkNotNull(LeoAvatarContract.MODEL_128.idleCropAsset))
            val sourceNchw = FloatArray(3 * LeoAvatarContract.MODEL_128.imageSize * LeoAvatarContract.MODEL_128.imageSize)
            val embeddings = runtime.encodePcm(pcm)
            require(embeddings.isNotEmpty()) { "Audio is too short for lip-sync" }
            val frameCount = ((durationMs / 1000.0) * LeoAvatarContract.FPS)
                .roundToInt().coerceAtLeast(1)
            var index = 0
            while (index < frameCount) {
                if (index > 0) {
                    // Do not let a fast phone render frames ahead of speech.
                    // If inference is late, jump to the audio's current frame.
                    while (true) {
                        val audioFrame = withContext(Dispatchers.Main.immediate) {
                            playbackPositionMs()?.let {
                                (it * LeoAvatarContract.FPS / 1_000L).toInt()
                            }
                        } ?: break
                        val renderFrame = audioFrame + LeoAvatarContract.INFERENCE_LOOKAHEAD_FRAMES
                        if (renderFrame >= index) {
                            index = max(index, renderFrame)
                            break
                        }
                        delay(5)
                    }
                    if (index >= frameCount) break
                }
                val sourceFrame = withContext(Dispatchers.Main.immediate) {
                    videoPositionMs()?.let {
                        (it * LeoAvatarContract.FPS / 1_000L).toInt() +
                            LeoAvatarContract.INFERENCE_LOOKAHEAD_FRAMES
                    }
                } ?: index
                fillSourceNchw(sourceFrames, sourceFrame, sourceNchw)
                val generated = runtime.renderCrop(sourceNchw, runtime.audioContextForVideoFrame(embeddings, index))
                val frame = nchwToBitmap(generated)
                withContext(Dispatchers.Main.immediate) { onFrame(frame, index, frameCount) }
                index += 1
            }
            Log.i(TAG, "Finished streaming $frameCount frames, duration=${durationMs}ms")
            }
        }
        } finally {
            inferenceDispatcher.close()
        }
    }

    /** Exact crop for the corresponding 24 FPS source-video frame. */
    private fun fillSourceNchw(frames: MappedByteBuffer, frameIndex: Int, output: FloatArray) {
        val side = LeoAvatarContract.MODEL_128.imageSize
        val pixels = side * side
        val frameBytes = pixels * 3
        val sourceFrame = frameIndex.mod(LeoAvatarContract.IDLE_VIDEO_FRAMES)
        val start = sourceFrame * frameBytes
        repeat(pixels) { pixel ->
            val offset = start + pixel * 3
            output[pixel] = (frames.get(offset).toInt() and 0xff).toFloat()
            output[pixels + pixel] = (frames.get(offset + 1).toInt() and 0xff).toFloat()
            output[pixels * 2 + pixel] = (frames.get(offset + 2).toInt() and 0xff).toFloat()
        }
    }

    private fun mapAsset(path: String): MappedByteBuffer =
        context.assets.openFd(path).use { descriptor ->
            descriptor.createInputStream().channel.map(
                FileChannel.MapMode.READ_ONLY,
                descriptor.startOffset,
                descriptor.declaredLength,
            )
        }

    private fun loadWav(url: String): ByteArray {
        if (url.startsWith(ASSET_SCHEME)) {
            return context.assets.open(url.removePrefix(ASSET_SCHEME)).use { it.readBytes() }
        }
        if (url.startsWith("file:")) {
            return URL(url).openStream().use { it.readBytes() }
        }
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 12_000
        connection.readTimeout = 30_000
        connection.inputStream.use { input ->
            ByteArrayOutputStream().use { output ->
                input.copyTo(output)
                return output.toByteArray()
            }
        }
    }

    private fun decodePcm24kMono(wav: ByteArray): FloatArray {
        require(wav.size >= 44 && String(wav, 0, 4) == "RIFF" && String(wav, 8, 4) == "WAVE") {
            "Expected a WAV response"
        }
        val samples = (wav.size - 44) / 2
        return FloatArray(samples) { index ->
            val offset = 44 + index * 2
            val value = (wav[offset].toInt() and 0xff) or (wav[offset + 1].toInt() shl 8)
            value.toShort() / 32768f
        }
    }

    private fun nchwToBitmap(nchw: FloatArray): Bitmap {
        val side = LeoAvatarContract.MODEL_128.imageSize
        val plane = side * side
        val pixels = IntArray(plane) { index ->
            val r = nchw[index].roundToInt().coerceIn(0, 255)
            val g = nchw[plane + index].roundToInt().coerceIn(0, 255)
            val b = nchw[plane * 2 + index].roundToInt().coerceIn(0, 255)
            // The original SDK scales and draws the complete model output.
            // Boundary preservation is already learned by the checkpoint;
            // applying another alpha ramp here double-blends and softens it.
            (0xff shl 24) or (r shl 16) or (g shl 8) or b
        }
        return Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888)
    }

    private fun bitmapToNchw(bitmap: Bitmap, output: FloatArray) {
        val side = LeoAvatarContract.MODEL_128.imageSize
        require(bitmap.width == side && bitmap.height == side)
        require(output.size == side * side * 3)
        val argb = IntArray(side * side)
        bitmap.getPixels(argb, 0, side, 0, 0, side, side)
        val plane = side * side
        argb.forEachIndexed { index, pixel ->
            output[index] = ((pixel shr 16) and 0xff).toFloat()
            output[plane + index] = ((pixel shr 8) and 0xff).toFloat()
            output[plane * 2 + index] = (pixel and 0xff).toFloat()
        }
    }


    companion object {
        private const val TAG = "LeoLipSync"
        private const val ASSET_SCHEME = "asset:///"
        private const val DECODE_BATCH_SIZE = 12
        // The stable lower-face box measured from Leo's 1248×704 source clips during training.
        const val SOURCE_WIDTH = 1248
        const val SOURCE_HEIGHT = 704
        const val CROP_SIZE = 204

    }
}
