package com.nanova.language.meliya

import android.app.Application
import com.nanova.language.meliya.avatar.LeoGpuRuntimePool
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PraktikaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Benchmark CPU/GPU once per model version and retain the winning
        // interpreter before the tutor starts speaking.
        LeoGpuRuntimePool.prewarm(this)
    }
}
