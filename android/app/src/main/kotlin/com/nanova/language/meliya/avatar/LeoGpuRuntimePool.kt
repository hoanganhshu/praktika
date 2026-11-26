package com.nanova.language.meliya.avatar

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

/** Process-wide, thread-confined runtimes with LiteAvatar-compatible model selection. */
object LeoGpuRuntimePool {
    data class Selection(
        val profile: LeoAvatarContract.ModelProfile,
        val accelerator: LeoLipSyncRuntime.Accelerator,
        val p80Ms: Long,
        val frameSkip: Int,
        val reason: String,
    )

    private data class Candidate(
        val profile: LeoAvatarContract.ModelProfile,
        val accelerator: LeoLipSyncRuntime.Accelerator,
        val p80Ms: Long,
    )

    private val gpuExecutor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "LeoGpuRuntime").apply { priority = Thread.NORM_PRIORITY + 1 }
    }
    private val cpuExecutor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "LeoCpuRuntime").apply { priority = Thread.NORM_PRIORITY + 1 }
    }
    private val gpuDispatcher = gpuExecutor.asCoroutineDispatcher()
    private val cpuDispatcher = cpuExecutor.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val profileMutex = Mutex()
    private val runtimes = mutableMapOf<String, LeoLipSyncRuntime>()

    private val selections = mutableMapOf<String, Selection>()

    fun prewarm(context: Context, avatarKey: String = LeoAvatarContract.AVATAR_KEY) {
        val appContext = context.applicationContext
        scope.launch {
            runCatching { selectedConfiguration(appContext, avatarKey) }
                .onFailure { Log.e(TAG, "Runtime profiling failed", it) }
        }
    }

    fun dispatcherFor(accelerator: LeoLipSyncRuntime.Accelerator) =
        if (accelerator == LeoLipSyncRuntime.Accelerator.GPU_STREAMING) gpuDispatcher else cpuDispatcher

    fun runtimeOnSelectedThread(
        context: Context,
        accelerator: LeoLipSyncRuntime.Accelerator,
        avatarKey: String = LeoAvatarContract.AVATAR_KEY,
    ): LeoLipSyncRuntime {
        val profile = checkNotNull(selections[avatarKey]) { "Call selectedConfiguration first" }.profile
        return runtime(context, profile, accelerator)
    }

    /**
     * The live Flutter shell supplies model files from app-private storage.
     * Keep those interpreters on the same single accelerator thread as the
     * reference player instead of creating/tearing one down for every turn.
     */
    fun downloadedRuntimeOnSelectedThread(
        context: Context,
        accelerator: LeoLipSyncRuntime.Accelerator,
        profile: LeoAvatarContract.ModelProfile,
        modelPath: String,
    ): LeoLipSyncRuntime = runtime(context, profile, accelerator, modelPath)

    /** Warm the selected interpreter before the first sentence is spoken. */
    fun prewarmDownloaded(
        context: Context,
        accelerator: LeoLipSyncRuntime.Accelerator,
        profile: LeoAvatarContract.ModelProfile,
        modelPath: String,
    ) {
        val appContext = context.applicationContext
        scope.launch {
            runCatching { prewarmDownloadedAwait(appContext, accelerator, profile, modelPath) }
                .onFailure { Log.w(TAG, "Downloaded model prewarm failed", it) }
        }
    }

    /**
     * Finishes delegate compilation before the first utterance is submitted.
     * The previous fire-and-forget prewarm shared the GPU executor with the
     * opening render, so the first greeting could sit behind those warm-up
     * inferences even though later messages were immediate.
     */
    suspend fun prewarmDownloadedAwait(
        context: Context,
        accelerator: LeoLipSyncRuntime.Accelerator,
        profile: LeoAvatarContract.ModelProfile,
        modelPath: String,
    ) {
        withContext(dispatcherFor(accelerator)) {
            val runtime = runtime(context.applicationContext, profile, accelerator, modelPath)
            val image = FloatArray(3 * profile.imageSize * profile.imageSize)
            val audio = FloatArray(LeoAvatarContract.AUDIO_CONTEXT_FRAMES * LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
            // First invocation compiles/allocates delegate resources.
            runtime.renderCrop(image, audio)
            runtime.renderCrop(image, audio)
        }
        Log.i(TAG, "Prewarmed downloaded ${profile.imageSize}px/$accelerator model")
    }

    suspend fun selectedConfiguration(
        context: Context,
        avatarKey: String = LeoAvatarContract.AVATAR_KEY,
    ): Selection {
        selections[avatarKey]?.let { return it }
        return profileMutex.withLock {
            selections[avatarKey]?.let { return@withLock it }
            val profiles = AvatarCatalog.require(avatarKey).modelProfiles
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val prefix = "${avatarKey}_"
            val signature = profiles.joinToString("|") { it.version }
            if (prefs.getString(prefix + "signature", null) == signature) {
                val profileKey = prefs.getString(prefix + "profile", null)
                val acceleratorName = prefs.getString(prefix + "accelerator", null)
                val p80 = prefs.getLong(prefix + "p80_ms", -1L)
                val cached = profiles.firstOrNull { it.key == profileKey }
                if (cached != null && acceleratorName != null && p80 >= 0L) {
                    val accelerator = LeoLipSyncRuntime.Accelerator.valueOf(acceleratorName)
                    withContext(dispatcherFor(accelerator)) { runtime(context, cached, accelerator) }
                    return@withLock Selection(
                        cached, accelerator, p80, frameSkipFor(p80),
                        prefs.getString(prefix + "reason", "Cached selection") ?: "Cached selection",
                    ).also {
                        selections[avatarKey] = it
                        Log.i(TAG, "Using cached LiteAvatar profile: $it")
                    }
                }
            }

            val candidates = profiles.map { profile ->
                val cpu = benchmark(context, profile, LeoLipSyncRuntime.Accelerator.CPU_REFERENCE)
                val gpu = runCatching {
                    benchmark(context, profile, LeoLipSyncRuntime.Accelerator.GPU_STREAMING)
                }.getOrElse {
                    Log.w(TAG, "GPU benchmark unavailable for ${profile.imageSize}px", it)
                    Long.MAX_VALUE
                }
                if (gpu < cpu) Candidate(profile, LeoLipSyncRuntime.Accelerator.GPU_STREAMING, gpu)
                else Candidate(profile, LeoLipSyncRuntime.Accelerator.CPU_REFERENCE, cpu)
            }
            val p224 = candidates.firstOrNull { it.profile.imageSize == 224 }
                ?: candidates.first()
            val p128 = candidates.firstOrNull { it.profile.imageSize == 128 }
            val chosen: Candidate
            val reason: String
            if (p128 == null || p224.p80Ms <= TARGET_FRAME_MS) {
                chosen = p224
                reason = "224px achieves Tier A"
            } else if (p128.p80Ms <= TARGET_FRAME_MS) {
                chosen = p128
                reason = "128px improves tier from B to A"
            } else if (p128.p80Ms <= (p224.p80Ms * SIGNIFICANT_SPEED_RATIO).toLong()) {
                chosen = p128
                reason = "128px significantly faster in Tier B"
            } else {
                chosen = p224
                reason = "224px preferred quality in Tier B"
            }
            Selection(
                chosen.profile, chosen.accelerator, chosen.p80Ms,
                frameSkipFor(chosen.p80Ms), reason,
            ).also { result ->
                prefs.edit()
                    .putString(prefix + "signature", signature)
                    .putString(prefix + "profile", result.profile.key)
                    .putString(prefix + "accelerator", result.accelerator.name)
                    .putLong(prefix + "p80_ms", result.p80Ms)
                    .putString(prefix + "reason", result.reason)
                    .apply()
                selections[avatarKey] = result
                Log.i(
                    TAG,
                    "LiteAvatar profile 224=${p224.p80Ms}ms/${p224.accelerator} " +
                        "128=${p128?.p80Ms}ms/${p128?.accelerator} selected=$result",
                )
            }
        }
    }

    suspend fun selectedAccelerator(context: Context, avatarKey: String = "leo") = selectedConfiguration(context, avatarKey).accelerator
    suspend fun selectedFrameSkip(context: Context, avatarKey: String = "leo") = selectedConfiguration(context, avatarKey).frameSkip
    suspend fun selectedProfile(context: Context, avatarKey: String = "leo") = selectedConfiguration(context, avatarKey).profile

    private fun runtime(
        context: Context,
        profile: LeoAvatarContract.ModelProfile,
        accelerator: LeoLipSyncRuntime.Accelerator,
        downloadedModelPath: String? = null,
    ): LeoLipSyncRuntime {
        val key = "${profile.key}:${accelerator.name}:${downloadedModelPath ?: "asset"}"
        return runtimes[key] ?: synchronized(this) {
            runtimes[key] ?: LeoLipSyncRuntime(
                context.applicationContext,
                accelerator,
                profile,
                downloadedModelPath,
            )
                .also { runtimes[key] = it }
        }
    }

    private suspend fun benchmark(
        context: Context,
        profile: LeoAvatarContract.ModelProfile,
        accelerator: LeoLipSyncRuntime.Accelerator,
    ): Long = withContext(dispatcherFor(accelerator)) {
        val runtime = runtime(context, profile, accelerator)
        val image = FloatArray(3 * profile.imageSize * profile.imageSize)
        val audio = FloatArray(LeoAvatarContract.AUDIO_CONTEXT_FRAMES * LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
        runtime.renderCrop(image, audio)
        val samples = LongArray(BENCHMARK_RUNS) {
            val started = System.nanoTime()
            runtime.renderCrop(image, audio)
            (System.nanoTime() - started) / 1_000_000L
        }.sorted()
        samples[((samples.size - 1) * 0.8).toInt()]
    }

    private fun frameSkipFor(p80Ms: Long) = if (p80Ms <= TARGET_FRAME_MS) 1 else 2

    private const val TAG = "LeoLipSync"
    private const val PREFS = "leo_liteavatar_profile_v2"
    private const val BENCHMARK_RUNS = 5
    private const val TARGET_FRAME_MS = 40L
    private const val SIGNIFICANT_SPEED_RATIO = 0.75
}
