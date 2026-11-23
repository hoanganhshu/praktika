package com.nanova.language.meliya_flutter

import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * The same selection policy used by the native LiteAvatar path: benchmark both
 * downloaded models and prefer 224px unless 128px materially improves a slow
 * device. Models are mapped from app-private files, never from APK assets.
 */
object DownloadedModelSelector {
    private const val TARGET_FRAME_MS = 40L
    private const val SIGNIFICANT_SPEED_RATIO = 0.75
    private const val RUNS = 5

    fun select(models: List<Map<String, Any>>): Map<String, Any> {
        require(models.size >= 2) { "Both 224px and 128px models are required" }
        val candidates = models.map { model ->
            val resolution = (model["resolution"] as Number).toInt()
            val path = model["path"] as String
            val cpu = benchmark(path, resolution, false)
            val gpu = runCatching { benchmark(path, resolution, true) }.getOrDefault(Long.MAX_VALUE)
            Candidate(model, if (gpu < cpu) "gpu" else "cpu", minOf(cpu, gpu))
        }
        val high = candidates.firstOrNull { (it.model["resolution"] as Number).toInt() == 224 } ?: candidates.first()
        val low = candidates.firstOrNull { (it.model["resolution"] as Number).toInt() == 128 }
        val chosen: Candidate
        val reason: String
        when {
            low == null || high.p80 <= TARGET_FRAME_MS -> { chosen = high; reason = "224px achieves Tier A" }
            low.p80 <= TARGET_FRAME_MS -> { chosen = low; reason = "128px improves tier from B to A" }
            low.p80 <= (high.p80 * SIGNIFICANT_SPEED_RATIO).toLong() -> { chosen = low; reason = "128px is significantly faster in Tier B" }
            else -> { chosen = high; reason = "224px quality preferred in Tier B" }
        }
        return mapOf(
            "modelId" to chosen.model["id"]!!,
            "resolution" to chosen.model["resolution"]!!,
            "modelPath" to chosen.model["path"]!!,
            "accelerator" to chosen.accelerator,
            "p80Ms" to chosen.p80,
            "frameSkip" to if (chosen.p80 <= TARGET_FRAME_MS) 1 else 2,
            "reason" to reason,
        )
    }

    private fun benchmark(path: String, resolution: Int, gpu: Boolean): Long {
        val delegate = if (gpu) GpuDelegate(GpuDelegate.Options().setPrecisionLossAllowed(false)) else null
        val options = Interpreter.Options().setNumThreads(4).setUseXNNPACK(!gpu)
        if (delegate != null) options.addDelegate(delegate)
        Interpreter(mapFile(path), options).use { interpreter ->
            val image = buffer(3 * resolution * resolution)
            val context = buffer(16 * 512)
            val output = buffer(3 * resolution * resolution)
            run(interpreter, image, context, output, resolution)
            val samples = LongArray(RUNS) {
                image.rewind(); context.rewind(); output.rewind()
                val started = System.nanoTime()
                run(interpreter, image, context, output, resolution)
                (System.nanoTime() - started) / 1_000_000L
            }.sorted()
            delegate?.close()
            return samples[((samples.size - 1) * 0.8).toInt()]
        }
    }

    private fun run(interpreter: Interpreter, image: ByteBuffer, context: ByteBuffer, output: ByteBuffer, resolution: Int) {
        val inputs = arrayOfNulls<Any>(interpreter.inputTensorCount)
        for (index in inputs.indices) {
            inputs[index] = if (interpreter.getInputTensor(index).shape().contentEquals(intArrayOf(1, 3, resolution, resolution))) image else context
        }
        interpreter.runForMultipleInputsOutputs(
            inputs,
            mutableMapOf<Int, Any>(0 to output),
        )
    }

    private fun buffer(floats: Int) = ByteBuffer.allocateDirect(floats * 4).order(ByteOrder.nativeOrder())
    private fun mapFile(path: String) = File(path).inputStream().channel.use { it.map(FileChannel.MapMode.READ_ONLY, 0, File(path).length()) }
    private data class Candidate(val model: Map<String, Any>, val accelerator: String, val p80: Long)
}
