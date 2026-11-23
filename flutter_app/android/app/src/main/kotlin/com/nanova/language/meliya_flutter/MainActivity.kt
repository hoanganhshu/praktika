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
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.ConcurrentHashMap

class MainActivity : FlutterActivity() {
    private companion object {
        // One second of full 1248x704 frames is already ~84 MB.  Praktika's
        // audio jitter buffer is two seconds, but retaining 48 ARGB frames in
        // The reference player never pre-renders an utterance. It admits at
        // most two frames to the live pipeline, then drops work that cannot
        // keep up with the video clock.
        const val PRIME_FRAME_COUNT = 2
        const val LIP_FPS = 24
    }
    @Volatile private var frameSink: EventChannel.EventSink? = null
    private val renderStops = ConcurrentHashMap<Int, AtomicBoolean>()
    private val renderPlaybackStarts = ConcurrentHashMap<Int, AtomicLong>()
    private val nativeFrameBuffers = ConcurrentHashMap<Int, ConcurrentHashMap<Int, android.graphics.Bitmap>>()
    @Volatile private var nativeAvatarSurface: NativeAvatarSurface? = null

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
                    renderStops[requestId]?.set(true)
                    renderPlaybackStarts.remove(requestId)
                    nativeFrameBuffers.remove(requestId)?.values?.forEach { bitmap ->
                        if (!bitmap.isRecycled) bitmap.recycle()
                    }
                    nativeAvatarSurface?.clearProcessedFrames()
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
                    Thread {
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
                                val clip = LeoLipSyncClipRenderer(
                                    applicationContext,
                                    avatarKey,
                                ).prepareFullFrames(
                                    audioUrl = File(audioPath).toURI().toString(),
                                    inputMode = LeoLipSyncClipRenderer.FullFrameInputMode.PRAKTIKA_FRAME,
                                    accelerator = accelerator,
                                    modelProfile = baseProfile,
                                    downloadedModelPath = modelPath,
                                    modelFrameSkip = frameSkip,
                                    persistFrames = false,
                                    // Allow two frames before audio starts. Once audio is
                                    // running, follow its native start epoch and stay only
                                    // one frame ahead. The renderer discards stale indexes.
                                    targetFrameIndex = {
                                        val startedAt = playbackStartedAt.get()
                                        if (startedAt == 0L) {
                                            PRIME_FRAME_COUNT - 1
                                        } else {
                                            nativeAvatarSurface?.speechFrameIndex(LIP_FPS)?.plus(1)
                                                ?: (((SystemClock.elapsedRealtimeNanos() - startedAt) * LIP_FPS) /
                                                    1_000_000_000L).toInt() + 1
                                        }
                                    },
                                    // Match the reference TextureView route rather than
                                    // decoding a second copy of the idle MP4 with retriever.
                                    captureDisplayedFrame = {
                                        nativeAvatarSurface?.captureDisplayedFrame()
                                    },
                                    onBitmapReady = { index, total, durationMs, bitmap ->
                                        // LiteAvatar returns the complete composited source frame,
                                        // then overlays it at the video aspect ratio.  Do not paint a
                                        // standalone face crop: it exposes a visible rectangle.
                                        // The reference MediaCodec player delivers the completed
                                        // full frame directly on its video PTS. The decoder has
                                        // already bounded in-flight work to two frames, so this
                                        // cannot flood the UI with stale bitmaps.
                                        if (playbackStartedAt.get() == 0L) {
                                            frameBuffer.put(index, bitmap)?.let { old ->
                                                if (!old.isRecycled) old.recycle()
                                            }
                                        } else {
                                            // A live renderer must present only its newest
                                            // completed frame. Scheduling every completion
                                            // creates a stale postDelayed queue and mouth lag.
                                            nativeAvatarSurface?.showLatestProcessedFrame(
                                                index,
                                                bitmap,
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
                    }.start()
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
        // Mirror LiteAvatar's prewarm lifecycle.  Chat stays responsive while
        // the model is made ready in the background; it does not delay UI.
        val preferred = models.first { it["resolution"] == 128 }
        val profile = AvatarCatalog.require(avatarKey).modelProfiles
            .firstOrNull { it.imageSize == 128 }
            ?: AvatarCatalog.require(avatarKey).modelProfiles.first()
        LeoGpuRuntimePool.prewarmDownloaded(
            applicationContext,
            LeoLipSyncRuntime.Accelerator.GPU_STREAMING,
            profile,
            preferred.getValue("modelPath") as String,
        )
        return models
    }

}
