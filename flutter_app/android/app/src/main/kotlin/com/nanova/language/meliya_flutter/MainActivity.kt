package com.nanova.language.meliya_flutter

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.StandardMessageCodec
import io.flutter.plugin.platform.PlatformView
import io.flutter.plugin.platform.PlatformViewFactory
import com.nanova.language.meliya.avatar.LeoGpuRuntimePool
import com.nanova.language.meliya.avatar.LeoLipSyncClipRenderer
import com.nanova.language.meliya.avatar.AvatarCatalog
import com.nanova.language.meliya.avatar.LeoLipSyncRuntime
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.FileOutputStream
import android.os.Build
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : FlutterActivity() {
    private companion object {
        // Two frames are enough to start AudioTrack reliably with the live
        // full-frame source.  Larger prerolls retain captured TextureView
        // frames and can stall before the Flutter event receives bufferReady.
        // Second-turn quality is protected by the fixed render cadence below.
        const val PRIME_FRAME_COUNT = 3
        const val LIP_FPS = 24
    }
    @Volatile private var frameSink: EventChannel.EventSink? = null
    private val renderStops = ConcurrentHashMap<Int, AtomicBoolean>()
    private val renderPlaybackStarts = ConcurrentHashMap<Int, AtomicLong>()
    private val nativeFrameBuffers = ConcurrentHashMap<Int, ConcurrentHashMap<Int, android.graphics.Bitmap>>()
    // Renderer instances are retained for the lifetime of this Activity. They
    // hold avatar metadata and session tuning, while LeoGpuRuntimePool keeps
    // the actual LiteRT model and delegate alive on the accelerator thread.
    private val avatarRenderers = ConcurrentHashMap<String, LeoLipSyncClipRenderer>()
    // One long-lived render lane mirrors LiteAvatar's engine scope.  Starting
    // a Thread per reply let an old worker overlap a newer reply during its
    // final capture/inference pass, competing for the TFLite GPU delegate.
    private val renderExecutor: ExecutorService = Executors.newSingleThreadExecutor { task ->
        Thread(task, "SumiLipSyncEngine").apply { isDaemon = true }
    }
    @Volatile private var nativeAvatarSurface: NativeAvatarSurface? = null

    private data class IdleRenderConfig(
        val avatarKey: String,
        val modelPath: String,
        val resolution: Int,
        val accelerator: LeoLipSyncRuntime.Accelerator,
        val frameSkip: Int,
    )
    @Volatile private var lastIdleConfig: IdleRenderConfig? = null
    @Volatile private var idleStopFlag: AtomicBoolean? = null

    private fun ensureSilenceWavFile(): File {
        val file = File(cacheDir, "leo_idle_silence.wav")
        if (file.isFile && file.length() > 44L) return file
        val sampleRate = 24_000
        val seconds = 10
        val dataBytes = sampleRate * seconds * 2
        val totalSize = 36 + dataBytes
        FileOutputStream(file).use { out ->
            val header = byteArrayOf(
                'R'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), 'F'.code.toByte(),
                (totalSize and 0xff).toByte(), ((totalSize ushr 8) and 0xff).toByte(),
                ((totalSize ushr 16) and 0xff).toByte(), ((totalSize ushr 24) and 0xff).toByte(),
                'W'.code.toByte(), 'A'.code.toByte(), 'V'.code.toByte(), 'E'.code.toByte(),
                'f'.code.toByte(), 'm'.code.toByte(), 't'.code.toByte(), ' '.code.toByte(),
                16, 0, 0, 0,
                1, 0,
                1, 0,
                (sampleRate and 0xff).toByte(), ((sampleRate ushr 8) and 0xff).toByte(),
                ((sampleRate ushr 16) and 0xff).toByte(), ((sampleRate ushr 24) and 0xff).toByte(),
                ((sampleRate * 2) and 0xff).toByte(), (((sampleRate * 2) ushr 8) and 0xff).toByte(),
                (((sampleRate * 2) ushr 16) and 0xff).toByte(), (((sampleRate * 2) ushr 24) and 0xff).toByte(),
                2, 0,
                16, 0,
                'd'.code.toByte(), 'a'.code.toByte(), 't'.code.toByte(), 'a'.code.toByte(),
                (dataBytes and 0xff).toByte(), ((dataBytes ushr 8) and 0xff).toByte(),
                ((dataBytes ushr 16) and 0xff).toByte(), ((dataBytes ushr 24) and 0xff).toByte(),
            )
            out.write(header)
            val zeros = ByteArray(8192)
            var remaining = dataBytes
            while (remaining > 0) {
                val chunk = minOf(remaining, zeros.size)
                out.write(zeros, 0, chunk)
                remaining -= chunk
            }
        }
        return file
    }

    private fun startIdleMouthRender() {
        val cfg = lastIdleConfig ?: return
        idleStopFlag?.set(true)
        val stop = AtomicBoolean(false)
        idleStopFlag = stop
        renderExecutor.execute {
            runCatching {
                val silenceWav = ensureSilenceWavFile()
                val baseProfile = AvatarCatalog.require(cfg.avatarKey).modelProfiles
                    .firstOrNull { it.imageSize == cfg.resolution }
                    ?: AvatarCatalog.require(cfg.avatarKey).modelProfiles.first().copy(
                        key = "${cfg.avatarKey}_${cfg.resolution}",
                        imageSize = cfg.resolution,
                        idleCropAsset = null,
                    )
                val renderer = avatarRenderers.getOrPut(cfg.avatarKey) {
                    LeoLipSyncClipRenderer(applicationContext, cfg.avatarKey)
                }
                var globalOffset = 1_000_000
                runBlocking {
                    while (!stop.get()) {
                        val loopStartNs = SystemClock.elapsedRealtimeNanos()
                        val loopOffset = globalOffset
                        var maxSeen = 0
                        renderer.prepareFullFrames(
                            audioUrl = silenceWav.toURI().toString(),
                            inputMode = LeoLipSyncClipRenderer.FullFrameInputMode.PRAKTIKA_FRAME,
                            accelerator = cfg.accelerator,
                            modelProfile = baseProfile,
                            downloadedModelPath = cfg.modelPath,
                            modelFrameSkip = cfg.frameSkip,
                            persistFrames = false,
                            targetFrameIndex = {
                                (((SystemClock.elapsedRealtimeNanos() - loopStartNs) * LIP_FPS) /
                                    1_000_000_000L).toInt() + 1
                            },
                            captureDisplayedFrameWithPts = {
                                nativeAvatarSurface?.captureDisplayedFrameWithPts()
                            },
                            onBitmapReady = { index, _, _, bitmap ->
                                if (stop.get()) {
                                    releaseOrRecycleBitmap(bitmap)
                                } else {
                                    if (index > maxSeen) maxSeen = index
                                    nativeAvatarSurface?.showLatestProcessedFrame(
                                        loopOffset + index, bitmap,
                                    )
                                }
                            },
                            stopRequested = { stop.get() },
                        )
                        globalOffset += maxOf(maxSeen + 1, 240)
                    }
                }
            }
        }
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        flutterEngine.platformViewsController.registry.registerViewFactory(
            "sumi/native_avatar",
            object : PlatformViewFactory(StandardMessageCodec.INSTANCE) {
                override fun create(context: android.content.Context, viewId: Int, args: Any?): PlatformView =
                    NativeAvatarSurface(context).also { nativeAvatarSurface = it }
            },
        )
        EventChannel(flutterEngine.dartExecutor.binaryMessenger, "sumi/avatar_frames")
            .setStreamHandler(object : EventChannel.StreamHandler {
                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) { frameSink = events }
                override fun onCancel(arguments: Any?) { frameSink = null }
            })
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "sumi/avatar_runtime")
            .setMethodCallHandler { call, result ->
                if (call.method == "isEmulator") {
                    result.success(isRunningOnEmulator())
                    return@setMethodCallHandler
                }
                if (call.method == "prepareBundledModels") {
                    val avatarKey = call.argument<String>("avatarKey") ?: "leo"
                    Thread {
                        runCatching { prepareBundledModels(avatarKey) }
                            .onSuccess { payload -> runOnUiThread { result.success(payload) } }
                            .onFailure { error -> runOnUiThread { result.error("bundled_models_failed", error.message, null) } }
                    }.start()
                    return@setMethodCallHandler
                }
                if (call.method == "stopLipSync") {
                    val requestId = call.argument<Number>("requestId")?.toInt() ?: 0
                    val preserveVisual = call.argument<Boolean>("preserveVisual") ?: false
                    val dispose = call.argument<Boolean>("dispose") ?: false
                    renderStops[requestId]?.set(true)
                    idleStopFlag?.set(true)
                    renderPlaybackStarts.remove(requestId)
                    nativeFrameBuffers.remove(requestId)?.values?.forEach { bitmap ->
                        releaseOrRecycleBitmap(bitmap)
                    }
                    when {
                        dispose -> nativeAvatarSurface?.clearProcessedFrames()
                        preserveVisual -> nativeAvatarSurface?.stopSpeechKeepingPresentedFrame()
                        else -> {
                            nativeAvatarSurface?.stopSpeechKeepingPresentedFrame()
                            startIdleMouthRender()
                        }
                    }
                    result.success(null)
                    return@setMethodCallHandler
                }
                if (call.method == "setNativeAvatarIdle") {
                    val path = call.argument<String>("path")
                    if (path.isNullOrBlank() || !File(path).isFile) {
                        result.error("bad_idle_video", "A local idle MP4 is required", null)
                    } else {
                        nativeAvatarSurface?.setIdleVideo(path)
                        result.success(null)
                    }
                    return@setMethodCallHandler
                }
                if (call.method == "startNativeLipSync") {
                    val requestId = call.argument<Number>("requestId")?.toInt() ?: 0
                    val audioPath = call.argument<String>("audioPath")
                    if (audioPath.isNullOrBlank() || !File(audioPath).isFile) {
                        result.error("bad_audio", "A local synthesized audio file is required", null)
                        return@setMethodCallHandler
                    }
                    // The native TextureView is the sole source-video clock. Keep it
                    // running across turns: seeking it back to zero here would make a
                    // primed bitmap belong to a different source frame.
                    renderPlaybackStarts[requestId]?.set(SystemClock.elapsedRealtimeNanos())
                    val primedFrames = nativeFrameBuffers.remove(requestId)
                    val buffered = primedFrames
                        ?.toSortedMap()
                        ?: sortedMapOf()
                    nativeAvatarSurface?.beginLipSync(audioPath) {
                        runOnUiThread {
                            frameSink?.success(mapOf(
                                "requestId" to requestId,
                                "audioCompleted" to true,
                            ))
                        }
                    }
                    // Release the primed run by its video PTS.  The old code
                    // recycled every frame except #0, losing the lead buffer
                    // immediately after paying to render it.
                    buffered.forEach { (index, bitmap) ->
                        nativeAvatarSurface?.showProcessedFrameAt(index, bitmap, LIP_FPS)
                    }
                    // The scheduled tasks now own these bitmaps.  Do not keep
                    // the pre-roll map (and ~84 MB of full frames) reachable
                    // for the rest of the utterance.
                    primedFrames?.clear()
                    result.success(null)
                    return@setMethodCallHandler
                }
                if (call.method == "renderLipSync") {
                    val audioPath = call.argument<String>("audioPath")
                    val avatarKey = call.argument<String>("avatarKey") ?: "leo"
                    val modelPath = call.argument<String>("modelPath")
                    val resolution = call.argument<Number>("resolution")?.toInt()
                    val acceleratorName = call.argument<String>("accelerator") ?: "cpu"
                    val frameSkip = call.argument<Number>("frameSkip")?.toInt() ?: 1
                    val requestId = call.argument<Number>("requestId")?.toInt() ?: 0
                    if (audioPath.isNullOrBlank() || !File(audioPath).isFile) {
                        result.error("bad_audio", "A synthesized WAV file is required", null)
                        return@setMethodCallHandler
                    }
                    if (modelPath.isNullOrBlank() || !File(modelPath).isFile || resolution == null) {
                        result.error("bad_model", "The selected downloaded model is required", null)
                        return@setMethodCallHandler
                    }
                    // Cooperatively cancel any prior queued/running turn and idle render
                    // so the single-thread renderExecutor is never blocked behind older work.
                    idleStopFlag?.set(true)
                    renderStops.forEach { (id, flag) ->
                        if (id != requestId) flag.set(true)
                    }
                    val accelerator = if (acceleratorName == "gpu") {
                        LeoLipSyncRuntime.Accelerator.GPU_STREAMING
                    } else LeoLipSyncRuntime.Accelerator.CPU_REFERENCE
                    lastIdleConfig = IdleRenderConfig(
                        avatarKey = avatarKey,
                        modelPath = modelPath,
                        resolution = resolution,
                        accelerator = accelerator,
                        frameSkip = frameSkip,
                    )
                    renderExecutor.execute {
                        runCatching {
                            runBlocking {
                                val baseProfile = AvatarCatalog.require(avatarKey).modelProfiles
                                    .firstOrNull { it.imageSize == resolution }
                                    ?: AvatarCatalog.require(avatarKey).modelProfiles.first().copy(
                                        key = "${avatarKey}_$resolution",
                                        imageSize = resolution,
                                        idleCropAsset = null,
                                    )
                                val accelerator = if (acceleratorName == "gpu") {
                                    LeoLipSyncRuntime.Accelerator.GPU_STREAMING
                                } else LeoLipSyncRuntime.Accelerator.CPU_REFERENCE
                                val playbackStartedAt = AtomicLong(0L)
                                val bufferReady = AtomicBoolean(false)
                                val stopRequested = AtomicBoolean(false)
                                val frameBuffer = ConcurrentHashMap<Int, android.graphics.Bitmap>()
                                nativeFrameBuffers[requestId] = frameBuffer
                                renderPlaybackStarts[requestId] = playbackStartedAt
                                renderStops[requestId] = stopRequested
                                val renderer = avatarRenderers.getOrPut(avatarKey) {
                                    LeoLipSyncClipRenderer(applicationContext, avatarKey)
                                }
                                val clip = renderer.prepareFullFrames(
                                    audioUrl = File(audioPath).toURI().toString(),
                                    inputMode = LeoLipSyncClipRenderer.FullFrameInputMode.PRAKTIKA_FRAME,
                                    accelerator = accelerator,
                                    modelProfile = baseProfile,
                                    downloadedModelPath = modelPath,
                                    modelFrameSkip = frameSkip,
                                    persistFrames = false,
                                    // Allow three frames (~125ms) before audio starts. Once audio is
                                    // running, stay two frames ahead (~83ms) so slow devices finish
                                    // rendering in time for the spoken audio clock.
                                    targetFrameIndex = {
                                        val startedAt = playbackStartedAt.get()
                                        if (startedAt == 0L) {
                                            PRIME_FRAME_COUNT - 1
                                        } else {
                                            nativeAvatarSurface?.speechFrameIndex(LIP_FPS)?.plus(2)
                                                ?: (((SystemClock.elapsedRealtimeNanos() - startedAt) * LIP_FPS) /
                                                    1_000_000_000L).toInt() + 2
                                        }
                                    },
                                    // Match the reference TextureView route rather than
                                    // decoding a second copy of the idle MP4 with retriever.
                                    captureDisplayedFrameWithPts = {
                                        nativeAvatarSurface?.captureDisplayedFrameWithPts()
                                    },
                                    onBitmapReady = { index, total, durationMs, bitmap ->
                                        // Cancellation is cooperative: the previous
                                        // inference call may finish after Flutter has
                                        // already started a replacement turn. Return
                                        // bitmaps to the pool rather than triggering GC.
                                        if (stopRequested.get()) {
                                            releaseOrRecycleBitmap(bitmap)
                                        } else {
                                            if (playbackStartedAt.get() == 0L) {
                                                frameBuffer.put(index, bitmap)?.let { old ->
                                                    releaseOrRecycleBitmap(old)
                                                }
                                            } else {
                                                nativeAvatarSurface?.showLatestProcessedFrame(
                                                    index, bitmap,
                                                )
                                            }
                                            val requiredBuffer = minOf(PRIME_FRAME_COUNT, total)
                                            // MediaCodec is allowed to drop stale source frames when
                                            // inference is busy. Count completed presentation frames,
                                            // not their possibly sparse source indices.
                                            if (frameBuffer.size >= requiredBuffer &&
                                                bufferReady.compareAndSet(false, true)
                                            ) {
                                                runOnUiThread {
                                                    frameSink?.success(mapOf(
                                                        "requestId" to requestId,
                                                        "bufferReady" to true,
                                                        "total" to total,
                                                        "durationMs" to durationMs,
                                                    ))
                                                }
                                            }
                                        }
                                    },
                                    stopRequested = { stopRequested.get() },
                                )
                                mapOf(
                                    "frames" to emptyList<String>(),
                                    "durationMs" to clip.durationMs,
                                    "frameCount" to clip.frameCount,
                                    "resolution" to resolution,
                                    "accelerator" to acceleratorName,
                                    "frameSkip" to frameSkip,
                                    "modelPath" to modelPath,
                                )
                            }
                        }.onSuccess { payload ->
                            // Rendering can finish before audio. Keep the clock and
                            // remaining buffered frames alive until stopLipSync.
                            runOnUiThread { result.success(payload) }
                        }.onFailure { error ->
                            renderStops.remove(requestId)
                            renderPlaybackStarts.remove(requestId)
                            nativeFrameBuffers.remove(requestId)?.values?.forEach { bitmap ->
                                if (!bitmap.isRecycled) bitmap.recycle()
                            }
                            runOnUiThread {
                                result.error("render_failed", error.message, null)
                            }
                        }
                    }
                    return@setMethodCallHandler
                }
                if (call.method != "selectDownloadedModel") {
                    result.notImplemented()
                    return@setMethodCallHandler
                }
                @Suppress("UNCHECKED_CAST")
                val models = call.argument<List<Map<String, Any>>>("models")
                if (models == null) {
                    result.error("bad_arguments", "models is required", null)
                    return@setMethodCallHandler
                }
                Thread {
                    runCatching { DownloadedModelSelector.select(models) }
                        .onSuccess { result.success(it) }
                        .onFailure { result.error("model_profile_failed", it.message, null) }
                }.start()
            }
    }

    override fun onDestroy() {
        renderStops.values.forEach { it.set(true) }
        renderExecutor.shutdownNow()
        super.onDestroy()
    }


    /**
     * The two renderers are packaged with the APK so chat stays usable while
     * the backend/DNS is down.  LiteRT needs ordinary files, not APK assets,
     * therefore copy an asset once into app-private storage and reuse it.
     */
    private fun prepareBundledModels(avatarKey: String): List<Map<String, Any>> {
        val modelAssets = when (avatarKey) {
            "stella" -> listOf(
                128 to "models/stella_lipsync_compact_128_best_fp32.tflite",
                224 to "models/stella_lipsync_compact_224_best_fp32.tflite",
            )
            else -> listOf(
                128 to "models/leo_lipsync_compact_128_best_e017_fp32.tflite",
                224 to "models/leo_lipsync_compact_224_best_fp32.tflite",
            )
        }
        val directory = File(filesDir, "bundled_avatar_models/$avatarKey").apply { mkdirs() }
        val models = modelAssets.map { (resolution, assetPath) ->
            val target = File(directory, assetPath.substringAfterLast('/'))
            if (!target.isFile || target.length() != assets.open(assetPath).use { it.available().toLong() }) {
                assets.open(assetPath).use { input ->
                    FileOutputStream(target).use { output -> input.copyTo(output) }
                }
            }
            mapOf(
                "id" to "${avatarKey}_${resolution}_bundled",
                "resolution" to resolution,
                "path" to target.absolutePath,
                // Keep the same key used by renderLipSync and the downloaded
                // model selector.  The previous local payload only exposed
                // `path`, so Dart passed a null modelPath to the renderer.
                "modelPath" to target.absolutePath,
                // Live chat prioritizes the streaming delegate.  If a device
                // cannot create it, renderLipSync returns an explicit error
                // instead of silently degrading to a 9-FPS CPU path.
                "accelerator" to "gpu",
                "frameSkip" to 1,
            )
        }
        // Finish prewarming before Flutter starts the automatic greeting.
        // Background prewarm and the opening render share the same GPU lane,
        // therefore allowing them to overlap makes the first spoken sentence
        // noticeably slower than later replies.
        val preferred = models.first { it["resolution"] == 128 }
        val profile = AvatarCatalog.require(avatarKey).modelProfiles
            .firstOrNull { it.imageSize == 128 }
            ?: AvatarCatalog.require(avatarKey).modelProfiles.first()
        runBlocking {
            LeoGpuRuntimePool.prewarmDownloadedAwait(
                applicationContext,
                LeoLipSyncRuntime.Accelerator.GPU_STREAMING,
                profile,
                preferred.getValue("modelPath") as String,
            )
        }
        return models
    }

    private fun releaseOrRecycleBitmap(bitmap: android.graphics.Bitmap) {
        val surface = nativeAvatarSurface
        if (surface != null) {
            surface.releaseProcessedBitmap(bitmap)
        } else if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
    }

    private fun isRunningOnEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.lowercase()
        val model = Build.MODEL.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        val device = Build.DEVICE.lowercase()
        val product = Build.PRODUCT.lowercase()
        val hardware = Build.HARDWARE.lowercase()
        val abis = Build.SUPPORTED_ABIS ?: emptyArray()

        if (fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("vbox") ||
            fingerprint.contains("test-keys") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            model.contains("ldplayer") ||
            manufacturer.contains("genymotion") ||
            manufacturer.contains("ldplayer") ||
            manufacturer.contains("nox") ||
            manufacturer.contains("bluestacks") ||
            (brand.startsWith("generic") && device.startsWith("generic")) ||
            product.contains("sdk") ||
            product.contains("emulator") ||
            product.contains("simulator") ||
            product.contains("vbox86p") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            hardware.contains("vbox86") ||
            hardware.contains("nox")
        ) {
            return true
        }

        if (abis.any { it.equals("x86", ignoreCase = true) || it.equals("x86_64", ignoreCase = true) }) {
            return true
        }

        val qemuFiles = listOf(
            "/dev/qemu_pipe",
            "/dev/goldfish_pipe",
            "/system/lib/libc_malloc_debug_qemu.so",
            "/sys/qemu_trace",
        )
        return qemuFiles.any { File(it).exists() }
    }
}
