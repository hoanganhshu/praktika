package com.nanova.language.meliya.avatar

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.gpu.GpuDelegateFactory
import java.io.Closeable
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * LiteRT boundary for Leo. Audio acquisition/TTS stays outside this class.
 * Inputs and outputs use the exact NCHW contract validated during export.
 */
class LeoLipSyncRuntime(
    context: Context,
    private val accelerator: Accelerator = Accelerator.CPU_REFERENCE,
    val profile: LeoAvatarContract.ModelProfile = LeoAvatarContract.MODEL_128,
    private val downloadedModelPath: String? = null,
) : Closeable {
    enum class Accelerator { CPU_REFERENCE, GPU_STREAMING }

    private val audioLock = Any()
    private val lipLock = Any()
    private val audioEncoder = Interpreter(
        mapAsset(context, LeoAvatarContract.AUDIO_ENCODER_ASSET),
        Interpreter.Options().setNumThreads(2).setUseXNNPACK(true)
    )
    private val lipModel: Interpreter
    private val gpuDelegate: GpuDelegate?
    private val inputIsImage: BooleanArray
    private val reusableInputs: Array<Any?>
    private val reusableOutputs: Map<Int, Any>
    private val audioInputBuffer = floatBuffer(LeoAvatarContract.AUDIO_WINDOW_SAMPLES)
    private val audioOutputBuffer = floatBuffer(LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
    private val imageInputBuffer = floatBuffer(
        3 * profile.imageSize * profile.imageSize
    )
    private val contextInputBuffer = floatBuffer(16 * 512)
    private val cropOutputBuffer = floatBuffer(
        3 * profile.imageSize * profile.imageSize
    )

    init {
        val modelBuffer = mapLipModel(context)
        var createdDelegate: GpuDelegate? = null
        var createdModel: Interpreter? = null
        if (accelerator == Accelerator.GPU_STREAMING) {
            try {
                val options = GpuDelegate.Options()
                    .setPrecisionLossAllowed(true)
                    .setInferencePreference(
                        GpuDelegateFactory.Options.INFERENCE_PREFERENCE_SUSTAINED_SPEED
                    )
                createdDelegate = GpuDelegate(options)
                createdModel = Interpreter(
                    modelBuffer,
                    Interpreter.Options().addDelegate(createdDelegate),
                ).also { Log.i(TAG, "Lip model is using GPU streaming path (FP16 enabled)") }
            } catch (error: Throwable) {
                Log.w(TAG, "GPU delegate failed; falling back to CPU XNNPACK", error)
                runCatching { createdDelegate?.close() }
                createdDelegate = null
                createdModel = null
            }
        }
        if (createdModel == null) {
            createdModel = Interpreter(
                modelBuffer,
                Interpreter.Options().setNumThreads(4).setUseXNNPACK(true),
            ).also { Log.i(TAG, "Lip model is using CPU XNNPACK reference path") }
        }
        gpuDelegate = createdDelegate
        lipModel = createdModel
    }

    init {
        require(audioEncoder.getInputTensor(0).shape().contentEquals(intArrayOf(1, 4_800)))
        require(audioEncoder.getOutputTensor(0).shape().contentEquals(intArrayOf(1, 512)))
        val lipInputs = (0 until lipModel.inputTensorCount).map { lipModel.getInputTensor(it).shape().toList() }.toSet()
        val imageShape = listOf(
            1, 3, profile.imageSize, profile.imageSize
        )
        require(lipInputs == setOf(imageShape, listOf(1, 16, 512)))
        require(
            lipModel.getOutputTensor(0).shape().contentEquals(imageShape.toIntArray())
        )
        inputIsImage = BooleanArray(lipModel.inputTensorCount) { index ->
            lipModel.getInputTensor(index).shape().contentEquals(
                intArrayOf(1, 3, profile.imageSize, profile.imageSize)
            )
        }
        reusableInputs = Array(lipModel.inputTensorCount) { index ->
            if (inputIsImage[index]) imageInputBuffer else contextInputBuffer
        }
        reusableOutputs = mapOf(0 to cropOutputBuffer)
    }

    fun encodeAudioWindow(pcm24kMono: FloatArray): FloatArray {
        require(pcm24kMono.size == LeoAvatarContract.AUDIO_WINDOW_SAMPLES)
        return encodeAudioWindow(pcm24kMono, 0)
    }

    /** Encode one window without allocating/copying a temporary slice. */
    fun encodeAudioWindow(pcm24kMono: FloatArray, offset: Int): FloatArray = synchronized(audioLock) {
        require(offset >= 0)
        require(offset + LeoAvatarContract.AUDIO_WINDOW_SAMPLES <= pcm24kMono.size)
        audioInputBuffer.clear()
        audioInputBuffer.asFloatBuffer().put(
            pcm24kMono,
            offset,
            LeoAvatarContract.AUDIO_WINDOW_SAMPLES,
        )
        audioOutputBuffer.clear()
        audioEncoder.run(audioInputBuffer, audioOutputBuffer)
        FloatArray(LeoAvatarContract.AUDIO_EMBEDDING_SIZE).also {
            audioOutputBuffer.rewind()
            audioOutputBuffer.asFloatBuffer().get(it)
        }
    }

    /** Convert 24 kHz mono PCM into the same 25 embeddings/second used in training. */
    fun encodePcm(pcm24kMono: FloatArray): List<FloatArray> {
        val padded = FloatArray(LeoAvatarContract.AUDIO_INITIAL_PADDING_SAMPLES + pcm24kMono.size)
        pcm24kMono.copyInto(padded, destinationOffset = LeoAvatarContract.AUDIO_INITIAL_PADDING_SAMPLES)
        if (padded.size < LeoAvatarContract.AUDIO_WINDOW_SAMPLES) return emptyList()
        return buildList {
            var start = 0
            while (start + LeoAvatarContract.AUDIO_WINDOW_SAMPLES <= padded.size) {
                add(encodeAudioWindow(padded, start))
                start += LeoAvatarContract.AUDIO_HOP_SAMPLES
            }
        }
    }

    /**
     * Forward 16-frame context. The training/export renderer maps frame f to
     * floor(f * 25 / 24), never round-to-nearest. Rounding advances many
     * frames one 40ms audio hop early, so a TFLite model can be numerically
     * correct yet visibly form the next phoneme before the sound reaches it.
     */
    fun audioContextForVideoFrame(embeddings: List<FloatArray>, frameIndex: Int): FloatArray {
        return FloatArray(LeoAvatarContract.AUDIO_CONTEXT_FRAMES * LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
            .also { fillAudioContextForVideoFrame(embeddings, frameIndex, it) }
    }

    /**
     * Fills a caller-owned context buffer.  The live engine invokes this for
     * every video frame, so allocating a new 8,192-float array here created
     * steady GC pressure during longer conversations.
     */
    fun fillAudioContextForVideoFrame(
        embeddings: List<FloatArray>,
        frameIndex: Int,
        destination: FloatArray,
    ) {
        require(embeddings.isNotEmpty())
        require(destination.size == LeoAvatarContract.AUDIO_CONTEXT_FRAMES * LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
        val embeddingRate = LeoAvatarContract.SAMPLE_RATE.toDouble() / LeoAvatarContract.AUDIO_HOP_SAMPLES
        val first = kotlin.math.floor(
            frameIndex / LeoAvatarContract.FPS.toDouble() * embeddingRate
        ).toInt()
        repeat(LeoAvatarContract.AUDIO_CONTEXT_FRAMES) { offset ->
            val source = embeddings[(first + offset).coerceIn(0, embeddings.lastIndex)]
            require(source.size == LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
            source.copyInto(destination, destinationOffset = offset * LeoAvatarContract.AUDIO_EMBEDDING_SIZE)
        }
    }

    @Synchronized
    fun renderCrop(imageNchw: FloatArray, audioContext: FloatArray): FloatArray {
        return FloatArray(imageNchw.size).also { renderCropInto(imageNchw, audioContext, it) }
    }

    /** Runs inference into a caller-owned output buffer for the live engine. */
    fun renderCropInto(imageNchw: FloatArray, audioContext: FloatArray, output: FloatArray) = synchronized(lipLock) {
        val imageElements = 3 * profile.imageSize * profile.imageSize
        require(imageNchw.size == imageElements)
        require(audioContext.size == 16 * 512)
        require(output.size == imageElements)
        imageInputBuffer.clear()
        imageInputBuffer.asFloatBuffer().put(imageNchw)
        contextInputBuffer.clear()
        contextInputBuffer.asFloatBuffer().put(audioContext)
        cropOutputBuffer.clear()
        lipModel.runForMultipleInputsOutputs(
            reusableInputs,
            reusableOutputs,
        )
        cropOutputBuffer.rewind()
        cropOutputBuffer.asFloatBuffer().get(output)
    }

    override fun close() {
        synchronized(lipLock) {
            lipModel.close()
            gpuDelegate?.close()
        }
        synchronized(audioLock) {
            audioEncoder.close()
        }
    }

    private fun floatBuffer(size: Int): ByteBuffer =
        ByteBuffer.allocateDirect(size * Float.SIZE_BYTES).order(ByteOrder.nativeOrder())

    private fun mapAsset(context: Context, path: String) =
        context.assets.openFd(path).use { descriptor ->
            descriptor.createInputStream().channel.map(
                FileChannel.MapMode.READ_ONLY,
                descriptor.startOffset,
                descriptor.declaredLength
            )
        }

    private fun mapLipModel(context: Context) = downloadedModelPath?.let { path ->
        val file = java.io.File(path)
        require(file.isFile && file.length() > 0L) { "Downloaded lip model is missing: $path" }
        file.inputStream().channel.use { channel ->
            channel.map(FileChannel.MapMode.READ_ONLY, 0, file.length())
        }
    } ?: mapAsset(context, profile.modelAsset)

    private companion object {
        const val TAG = "LeoLipSync"
    }
}
