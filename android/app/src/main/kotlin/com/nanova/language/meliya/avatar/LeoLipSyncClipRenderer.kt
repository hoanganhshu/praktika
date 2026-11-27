package com.nanova.language.meliya.avatar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaMetadataRetriever
import android.os.Build
import android.os.SystemClock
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
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.ArrayDeque

/**
 * Produces mouth crops incrementally, matching Praktika's streaming renderer
 * architecture. It never waits for an entire utterance before publishing the
 * first generated frame.
 */
class LeoLipSyncClipRenderer(
    private val context: Context,
    avatarKey: String = LeoAvatarContract.AVATAR_KEY,
) {
    /** Per-stage device measurement for the full-frame live path. */
    private class LiveTiming {
        val frames = AtomicLong(0)
        val yuv = AtomicLong(0)
        val crop = AtomicLong(0)
        val infer = AtomicLong(0)
        val composite = AtomicLong(0)

        fun add(yuvNs: Long, cropNs: Long, inferNs: Long, compositeNs: Long) {
            frames.incrementAndGet()
            yuv.addAndGet(yuvNs)
            crop.addAndGet(cropNs)
            infer.addAndGet(inferNs)
            composite.addAndGet(compositeNs)
        }

        fun summary(): String {
            val count = frames.get().coerceAtLeast(1)
            fun averageMs(total: AtomicLong) = "%.1f".format(total.get() / count / 1_000_000.0)
            return "avgMs[yuv=${averageMs(yuv)},crop=${averageMs(crop)}," +
                "infer=${averageMs(infer)},composite=${averageMs(composite)}]"
        }
    }

    /**
     * Full-frame compositing is deliberately quality-first.  A prior adaptive
     * governor carried a slow p80 from one PCM turn into the next and promoted
     * frameSkip to two; that made an otherwise identical second utterance hold
     * every other generated mouth frame.  Keep the requested cadence fixed.
     */
    private class LiveFrameGovernor(initialFrameSkip: Int) {
        private val samplesMs = ArrayDeque<Long>()
        private val minimumSkip = initialFrameSkip.coerceAtLeast(1)
        var frameSkip: Int = minimumSkip
            private set

        fun recordInference(nanos: Long) {
            samplesMs.addLast((nanos / 1_000_000L).coerceAtLeast(1L))
            while (samplesMs.size > SAMPLE_WINDOW) samplesMs.removeFirst()
            if (minimumSkip > 1) {
                frameSkip = minimumSkip
                return
            }
            if (samplesMs.size >= 6) {
                val sorted = samplesMs.sorted()
                val p80 = sorted[((sorted.size - 1) * 4) / 5]
                if (frameSkip == 1 && p80 > 42L) {
                    frameSkip = 2
                } else if (frameSkip == 2 && samplesMs.size >= 12 && p80 < 30L) {
                    frameSkip = 1
                }
            }
        }

        companion object {
            private const val SAMPLE_WINDOW = 24
        }
    }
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

    /** A generated face crop positioned in source-video coordinates. */
    data class ProcessedCrop(
        val bitmap: Bitmap,
        val left: Int,
        val top: Int,
        val size: Int,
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
        downloadedModelPath: String? = null,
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
        onCropReady: suspend (
            index: Int,
            total: Int,
            durationMs: Long,
            crop: ProcessedCrop,
        ) -> Unit = { _, _, _, _ -> },
        // Live playback publishes its current audio frame here.  Frames older
        // than that clock are discarded before decode/inference, matching the
        // reference player's acquireLatestImage/maxInFlight=2 behaviour.
        targetFrameIndex: () -> Int? = { null },
        // The audio player owns the lifetime of a live render. Once playback
        // ends, stop decoding/inference immediately instead of consuming the
        // remainder of the idle clip in the background.
        stopRequested: () -> Boolean = { false },
        /**
         * Reference LiteAvatar route: capture the currently displayed
         * ExoPlayer TextureView bitmap. Passing this keeps decode, capture and
         * the visual clock in one player instead of opening a second decoder.
         */
        captureDisplayedFrame: (() -> Bitmap?)? = null,
        captureDisplayedFrameWithPts: (() -> Pair<Bitmap, Long>?)? = null,
    ): PreparedFullClip {
        require(modelFrameSkip >= 1)
        val audioBytes = withContext(Dispatchers.IO) { loadAudio(audioUrl) }
        val pcm = decodePcm24kMono(audioBytes)
        val durationMs = (pcm.size * 1000L) / LeoAvatarContract.SAMPLE_RATE
        val frameCount = ((durationMs / 1000.0) * LeoAvatarContract.FPS)
            .roundToInt().coerceAtLeast(1)
        val cacheKey = MessageDigest.getInstance("SHA-256")
            .digest(
                audioBytes + inputMode.name.toByteArray() + modelProfile.version.toByteArray() +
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
                    val runtime = downloadedModelPath?.let {
                        LeoGpuRuntimePool.downloadedRuntimeOnSelectedThread(
                            context,
                            accelerator,
                            modelProfile,
                            it,
                        )
                    } ?: LeoGpuRuntimePool.runtimeOnSelectedThread(context, accelerator, avatar.key)
                    var audioPreEncodeJob: kotlinx.coroutines.Job? = null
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
                        val audioListLock = Any()
                        audioPreEncodeJob = if (!persistFrames) {
                            kotlinx.coroutines.CoroutineScope(
                                Dispatchers.Default + kotlinx.coroutines.Job()
                            ).launch {
                                for (i in 0 until embeddingCount) {
                                    if (stopRequested()) break
                                    val already = synchronized(audioListLock) { i < embeddings.size }
                                    if (already) continue
                                    val encoded = runtime.encodeAudioWindow(
                                        paddedPcm,
                                        i * LeoAvatarContract.AUDIO_HOP_SAMPLES,
                                    )
                                    synchronized(audioListLock) {
                                        if (i == embeddings.size) {
                                            embeddings += encoded
                                        }
                                    }
                                }
                            }
                        } else null
                        fun ensureAudioContext(frameIndex: Int) {
                            val embeddingRate = LeoAvatarContract.SAMPLE_RATE.toDouble() /
                                LeoAvatarContract.AUDIO_HOP_SAMPLES
                            val first = kotlin.math.floor(
                                frameIndex / LeoAvatarContract.FPS.toDouble() * embeddingRate
                            ).toInt()
                            val requiredLast = (first + LeoAvatarContract.AUDIO_CONTEXT_FRAMES - 1)
                                .coerceAtMost(embeddingCount - 1)
                            while (true) {
                                val nextIndex = synchronized(audioListLock) {
                                    if (embeddings.lastIndex >= requiredLast) -1 else embeddings.size
                                }
                                if (nextIndex < 0) break
                                val encoded = runtime.encodeAudioWindow(
                                    paddedPcm,
                                    nextIndex * LeoAvatarContract.AUDIO_HOP_SAMPLES,
                                )
                                synchronized(audioListLock) {
                                    if (nextIndex == embeddings.size) {
                                        embeddings += encoded
                                    }
                                }
                            }
                        }
                        val modelSide = runtime.profile.imageSize
                        val sourceFrames = if (inputMode == FullFrameInputMode.CHECKPOINT_CROP) {
                            runtime.profile.idleCropAsset?.let(::mapAsset)
                        } else null
                        val sourceNchw = FloatArray(
                            3 * modelSide * modelSide
                        )
                        // These buffers are hot-path state for one persistent
                        // native turn.  Reusing them removes ~32 KB of audio
                        // context and up to ~600 KB of generated NCHW output
                        // allocation on every rendered video frame.
                        val audioContext = FloatArray(
                            LeoAvatarContract.AUDIO_CONTEXT_FRAMES *
                                LeoAvatarContract.AUDIO_EMBEDDING_SIZE,
                        )
                        val generatedNchw = FloatArray(3 * modelSide * modelSide)
                        var index = 0
                        var skippedFrameCount = 0
                        var renderedFrameCount = 0
                        var hasGeneratedFrame = false
                        var lastGeneratedFrameIndex = -1
                        val liveTiming = LiveTiming()
                        val governorKey = "${avatar.key}:${modelSide}:${accelerator.name}"
                        val frameGovernor = liveFrameGovernors.getOrPut(governorKey) {
                            LiveFrameGovernor(modelFrameSkip)
                        }
                        // A full 1248x704 ARGB copy for every decoded frame
                        // pushes this Xiaomi above its memory pressure limit
                        // (LMK killed the app at ~528 MiB). Keep this disabled
                        // until the decoder feeds an EGL texture directly;
                        // copying ImageReader frames into Bitmap is not a
                        // viable live-engine design.
                        val usePersistentDecoder = false
                        suspend fun renderDecodedFrame(
                            frameIndex: Int,
                            decoded: Bitmap?,
                            presentationTimeUs: Long,
                            sourceFrame: LeoMediaCodecFrameDecoder.Frame? = null,
                        ) {
                            ensureAudioContext(frameIndex)
                            val yuvStartedNs = SystemClock.elapsedRealtimeNanos()
                            val full = if (sourceFrame != null) {
                                sourceFrame.bitmap
                            } else {
                                checkNotNull(decoded)
                                if (decoded.config == Bitmap.Config.ARGB_8888 && decoded.isMutable) {
                                    decoded
                                } else {
                                    decoded.copy(Bitmap.Config.ARGB_8888, true).also { decoded.recycle() }
                                }
                            }
                            val yuvNs = SystemClock.elapsedRealtimeNanos() - yuvStartedNs
                            // LiteAvatar keeps a fixed median box size but interpolates its
                            // centre from the current presentation timestamp.  The same box
                            // must be used for both model input and output compositing.
                            val cropBox = cropBoxAt(frameIndex, presentationTimeUs)
                            val cropStartedNs = SystemClock.elapsedRealtimeNanos()
                            if (sourceFrames != null) {
                                fillSourceNchw(sourceFrames, frameIndex, sourceNchw)
                            } else {
                                LeoNativeFrameProcessor.cropToNchw(
                                    full,
                                    cropBox.left, cropBox.top, cropBox.size,
                                    modelSide, sourceNchw,
                                )
                            }
                            val cropNs = SystemClock.elapsedRealtimeNanos() - cropStartedNs
                            val inferenceStartedNs = SystemClock.elapsedRealtimeNanos()
                            val cropStale = lastGeneratedFrameIndex < 0 ||
                                (frameIndex - lastGeneratedFrameIndex) > 5
                            val ranInferenceThisFrame =
                                !hasGeneratedFrame || cropStale || frameIndex % frameGovernor.frameSkip == 0
                            if (ranInferenceThisFrame) {
                                synchronized(audioListLock) {
                                    runtime.fillAudioContextForVideoFrame(
                                        embeddings, frameIndex, audioContext,
                                    )
                                }
                                runtime.renderCropInto(
                                    sourceNchw,
                                    audioContext,
                                    generatedNchw,
                                )
                                hasGeneratedFrame = true
                                lastGeneratedFrameIndex = frameIndex
                            }
                            val inferenceNs = SystemClock.elapsedRealtimeNanos() - inferenceStartedNs
                            frameGovernor.recordInference(inferenceNs)
                            val compositeStartedNs = SystemClock.elapsedRealtimeNanos()
                            LeoNativeFrameProcessor.compositeNchwBlended(
                                full, cropBox.left, cropBox.top, cropBox.size,
                                modelSide, generatedNchw,
                                mouthOnly = !ranInferenceThisFrame,
                            )
                            val compositeNs = SystemClock.elapsedRealtimeNanos() - compositeStartedNs
                            // Measure the active route as well.  The prior code only
                            // recorded the experimental ImageReader route, which made
                            // production logs misleadingly report 0 ms for every stage.
                            liveTiming.add(yuvNs, cropNs, inferenceNs, compositeNs)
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

                        if (usePersistentDecoder) {
                            var lastFrameIndex = -1
                            kotlinx.coroutines.coroutineScope {
                                // Mirrors LiteAvatar: ImageReader ownership ends immediately,
                                // then up to two detached frames may wait for the renderer. New
                                // frames replace old ones rather than building latency.
                                val pending = kotlinx.coroutines.channels.Channel<LeoMediaCodecFrameDecoder.Frame>(2)
                                val decodeJob = launch(Dispatchers.Default) {
                                    try {
                                        LeoMediaCodecFrameDecoder(context, avatar.idleVideoAsset).decode { frame ->
                                            if (stopRequested()) return@decode false
                                            if (!pending.trySend(frame).isSuccess) {
                                                pending.tryReceive().getOrNull()?.bitmap?.recycle()
                                                if (!pending.trySend(frame).isSuccess) {
                                                    frame.bitmap.recycle()
                                                    skippedFrameCount += 1
                                                }
                                            }
                                            true
                                        }
                                    } finally {
                                        pending.close()
                                    }
                                }
                                for (frame in pending) {
                                    val frameIndex = (
                                        frame.presentationTimeUs * LeoAvatarContract.FPS / 1_000_000L
                                    ).toInt()
                                    if (stopRequested() || frameIndex !in 0 until frameCount || frameIndex <= lastFrameIndex) {
                                        skippedFrameCount += 1
                                        frame.bitmap.recycle()
                                        continue
                                    }
                                    // Do not spend crop/inference/composite time
                                    // on a source frame that has already missed
                                    // the AudioTrack clock.  Conversely, hold the
                                    // decoder at one-frame look-ahead; this keeps
                                    // source PTS and speech PTS together without
                                    // filling a UI Handler queue.
                                    val initialTarget = targetFrameIndex()
                                    if (renderedFrameCount >= 2 && initialTarget != null && frameIndex < initialTarget) {
                                        skippedFrameCount += 1
                                        frame.bitmap.recycle()
                                        continue
                                    }
                                    while (renderedFrameCount >= 2 && !stopRequested()) {
                                        val currentTarget = targetFrameIndex() ?: break
                                        if (frameIndex <= currentTarget + 1) break
                                        delay(2)
                                    }
                                    if (stopRequested()) {
                                        frame.bitmap.recycle()
                                        continue
                                    }
                                    lastFrameIndex = frameIndex
                                    renderDecodedFrame(frameIndex, null, frame.presentationTimeUs, frame)
                                    onProgress(frameIndex + 1, frameCount)
                                }
                                decodeJob.join()
                            }
                        } else while (index < frameCount && !stopRequested()) {
                            if (captureDisplayedFrame != null || captureDisplayedFrameWithPts != null) {
                                // AvatarVideoPlayer in the reference schedules
                                // from the displayed video position and permits
                                // only two frames of work ahead. It never runs a
                                // retriever batch in parallel with playback.
                                val target = targetFrameIndex()
                                if (target != null) {
                                    // `target` is the latest audio frame this
                                    // turn may render. Before playback it is 1
                                    // (two-frame prime); while playing it is
                                    // current audio time + one look-ahead.
                                    if (index > target) {
                                        delay(2)
                                        continue
                                    }
                                    // Only skip forward after initial priming frames have been
                                    // rendered so priming never jumps past frame 0..1 and deadlocks
                                    // waiting for bufferReady.
                                    if (renderedFrameCount >= 2 && target > index + 1) {
                                        index = target.coerceAtMost(frameCount - 1)
                                    }
                                }
                                val captured = withContext(Dispatchers.Main.immediate) {
                                    captureDisplayedFrameWithPts?.invoke()
                                        ?: captureDisplayedFrame?.invoke()?.let {
                                            it to (index * 1_000_000L / LeoAvatarContract.FPS)
                                        }
                                }
                                if (captured == null) {
                                    delay(2)
                                    continue
                                }
                                renderDecodedFrame(
                                    index,
                                    captured.first,
                                    captured.second,
                                )
                                index += 1
                                onProgress(index, frameCount)
                                continue
                            }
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
                            if (stopRequested()) {
                                decoded.recycle()
                                return@forEachIndexed
                            }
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
                                "on device; skipped=$skippedFrameCount; " +
                                "liveFrameSkip=${frameGovernor.frameSkip}; ${liveTiming.summary()}",
                        )
                        PreparedFullClip(
                            if (persistFrames) cachedFiles else emptyList(),
                            durationMs,
                            fromCache = false,
                            frameCount = frameCount,
                        )
                    } finally {
                        audioPreEncodeJob?.cancel()
                        // The runtime is pooled and thread-confined. Keeping it alive is
                        // deliberate: the next reply must not recompile the GPU delegate.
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
        val audioBytes = withContext(Dispatchers.IO) { loadAudio(audioUrl) }
        val pcm = decodePcm24kMono(audioBytes)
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
        val audioBytes = withContext(Dispatchers.IO) { loadAudio(audioUrl) }
        val pcm = decodePcm24kMono(audioBytes)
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

    /**
     * Test utterances arrive as raw signed PCM16LE at 24 kHz.  Keep WAV
     * support for legacy/cache files, but do not force the streaming path
     * through a container or MediaExtractor.
     */
    private fun loadAudio(url: String): ByteArray {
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

    private fun decodePcm24kMono(audio: ByteArray): FloatArray {
        val pcmOffset = if (
            audio.size >= 44 && String(audio, 0, 4) == "RIFF" && String(audio, 8, 4) == "WAVE"
        ) 44 else 0
        require((audio.size - pcmOffset) >= 2 && (audio.size - pcmOffset) % 2 == 0) {
            "Expected signed PCM16LE mono audio"
        }
        val samples = (audio.size - pcmOffset) / 2
        return FloatArray(samples) { index ->
            val offset = pcmOffset + index * 2
            val value = (audio[offset].toInt() and 0xff) or (audio[offset + 1].toInt() shl 8)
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
        // Blend only the crop boundary; the original full-frame video remains
        // visible below the transparent output overlay.
        const val FEATHER_PX = 22
        /**
         * The reference engine retains its device profile across messages.
         * Keep the rolling p80 governor per avatar/model/accelerator as well,
         * rather than re-learning the device speed during every reply.
         */
        private val liveFrameGovernors = ConcurrentHashMap<String, LiveFrameGovernor>()

    }
}
