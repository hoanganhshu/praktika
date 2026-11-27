package com.nanova.language.meliya_flutter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.Gravity
import android.widget.FrameLayout
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import io.flutter.plugin.platform.PlatformView
import java.io.File
import java.io.FileInputStream

/**
 * Native avatar target modelled after the reference app's LiteAvatar player:
 * a hardware-decoded looping TextureView stays alive for the entire chat and
 * processed lip-sync frames are painted in-process, never serialized to JPEG
 * or sent back through a Flutter EventChannel.
 */
class NativeAvatarSurface(context: Context) : PlatformView {
    private val root = FrameLayout(context).apply { setBackgroundColor(Color.BLACK) }
    private val video = TextureView(context)
    // Keep full-frame compositing (crop-only output shows a mouth rectangle),
    // but reuse its 1248x704 ARGB buffers instead of allocating one per frame.
    private val fullFramePool = FullFrameBitmapPool(SOURCE_WIDTH, SOURCE_HEIGHT)
    // LiteAvatar uses ImageView.setImageBitmap for the finished full frame.
    // Using a custom Canvas View here caused an extra software draw and the
    // repeated FrameEvents/QueueBuffer stalls visible on MIUI.
    private val processedFrames = GlFullFrameOverlay(context, fullFramePool::release)
    private var player: ExoPlayer? = null
    private var speechPlayer: ExoPlayer? = null
    private var speechTrack: AudioTrack? = null
    private var surface: Surface? = null
    /**
     * Every spoken turn gets a presentation epoch.  Render work can run ahead
     * of the audio, but a completed bitmap is not painted merely because it
     * happened to finish early: it is released on its source-video PTS.
     */
    private var presentationEpochNs = 0L
    private var presentationGeneration = 0L
    private var latestPresentedFrame = -1
    @Volatile private var speechPositionMs = 0L
    @Volatile private var hasSpeechClock = false
    @Volatile private var pcmFramesWritten = 0L
    @Volatile private var pcmWriteFinished = false

    init {
        root.addView(video, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))
        root.addView(processedFrames, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))
        // Keep the decoded TextureView and processed ImageView on precisely
        // the same 1248x704 (16:9) rectangle.  MATCH_PARENT stretched the
        // TextureView to the tall Flutter card, while ImageView/FIT_CENTER
        // letterboxed the processed frame: that produced the duplicated head
        // and horizontal seams visible in the screenshot.  This is the same
        // centre-crop sizing rule used by LiteAvatar's AvatarPlayerView.
        root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            syncSourceAspectLayout()
        }
        video.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
                surface?.release()
                surface = Surface(texture)
                player?.setVideoSurface(surface)
            }

            override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = Unit

            override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                player?.clearVideoSurface()
                surface?.release()
                surface = null
                return true
            }

            override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
        }
    }

    override fun getView(): View = root

    fun setIdleVideo(path: String) {
        root.post {
            player?.release()
            player = ExoPlayer.Builder(root.context).build().also { exo ->
                exo.repeatMode = Player.REPEAT_MODE_ALL
                exo.volume = 0f
                exo.setMediaItem(MediaItem.fromUri(Uri.fromFile(File(path))))
                surface?.let(exo::setVideoSurface)
                exo.prepare()
                exo.playWhenReady = true
            }
        }
    }

    /**
     * Starts speech beside the source video, with no Flutter audio clock.
     * Raw `.pcm` is the preferred route: PCM frames are written to an
     * `AudioTrack` in short chunks, exactly like the reference engine's
     * appendAudioData path. WAV remains solely for legacy online TTS cache.
     */
    fun beginLipSync(audioPath: String, onAudioCompleted: () -> Unit) {
        root.post {
            presentationGeneration += 1L
            presentationEpochNs = android.os.SystemClock.elapsedRealtimeNanos()
            latestPresentedFrame = -1
            // Keep the looping source continuous. Rendered priming frames were
            // captured from this exact TextureView before audio began.
            player?.playWhenReady = true
            releaseSpeech()
            hasSpeechClock = true
            if (audioPath.endsWith(".pcm", ignoreCase = true)) {
                beginPcmStream(audioPath, presentationGeneration, onAudioCompleted)
            } else {
                speechPlayer = ExoPlayer.Builder(root.context).build().also { speech ->
                    var completed = false
                    speech.addListener(object : Player.Listener {
                        override fun onPlaybackStateChanged(state: Int) {
                            if (state == Player.STATE_ENDED && !completed) {
                                completed = true
                                hasSpeechClock = false
                                onAudioCompleted()
                            }
                        }
                    })
                    speech.setMediaItem(MediaItem.fromUri(Uri.fromFile(File(audioPath))))
                    speech.prepare()
                    speech.playWhenReady = true
                }
            }
            scheduleSpeechClock(presentationGeneration)
        }
    }

    fun speechFrameIndex(fps: Int): Int? {
        if (!hasSpeechClock) return null
        return (speechPositionMs * fps / 1_000L).toInt()
    }

    /**
     * Returns a detached, source-sized bitmap of the actual frame ExoPlayer is
     * displaying.  This is intentionally invoked by the renderer on the main
     * thread, as TextureView owns the underlying SurfaceTexture there.
     */
    fun captureDisplayedFrame(): Bitmap? {
        if (!video.isAvailable || video.width <= 0 || video.height <= 0) return null
        val reusable = fullFramePool.acquire()
        return runCatching {
            // Writes into a reusable bitmap; avoids a ~3.35 MiB allocation
            // and subsequent GC for every live frame.
            video.getBitmap(reusable)
        }.getOrElse {
            fullFramePool.release(reusable)
            null
        }
    }

    /**
     * Captures the current TextureView bitmap together with ExoPlayer's
     * playback position in microseconds so cropBoxAt tracks the exact idle
     * head pose rather than the audio frame index.
     */
    fun captureDisplayedFrameWithPts(): Pair<Bitmap, Long>? {
        val posUs = (player?.currentPosition ?: 0L).coerceAtLeast(0L) * 1_000L
        val bmp = captureDisplayedFrame() ?: return null
        return bmp to posUs
    }


    /** Ownership of a complete composited source frame moves to this view. */
    fun showProcessedFrame(bitmap: Bitmap) {
        root.post { processedFrames.submit(bitmap) }
    }

    /**
     * Equivalent to LiteAvatar's PTS based frame presentation.  This is
     * deliberately native-side so Flutter scheduling/GC cannot make the mouth
     * skip a VSync.  A late frame is shown immediately; an early one waits.
     */
    fun showProcessedFrameAt(frameIndex: Int, bitmap: Bitmap, fps: Int = 24) {
        root.post {
            val epoch = presentationEpochNs
            val generation = presentationGeneration
            if (epoch == 0L) {
                processedFrames.submit(bitmap)
                return@post
            }
            val dueNs = epoch + frameIndex.toLong() * 1_000_000_000L / fps
            val delayMs = ((dueNs - android.os.SystemClock.elapsedRealtimeNanos()) / 1_000_000L)
                .coerceAtLeast(0L)
            root.postDelayed({
                if (generation == presentationGeneration) {
                    processedFrames.submit(bitmap)
                } else {
                    fullFramePool.release(bitmap)
                }
            }, delayMs)
        }
    }

    fun releaseProcessedBitmap(bitmap: Bitmap) {
        fullFramePool.release(bitmap)
    }

    /**
     * Live counterpart of the reference player's `onFrameProcessed`: outputs
     * that finished after a newer source/audio index or fell behind speech
     * clock are dropped instead of being queued on the UI Handler.
     */
    fun showLatestProcessedFrame(frameIndex: Int, bitmap: Bitmap) {
        root.post {
            if (frameIndex <= latestPresentedFrame) {
                fullFramePool.release(bitmap)
                return@post
            }
            latestPresentedFrame = frameIndex
            processedFrames.submit(bitmap)
        }
    }

    fun clearProcessedFrames() {
        root.post {
            presentationGeneration += 1L
            presentationEpochNs = 0L
            latestPresentedFrame = -1
            releaseSpeech()
            processedFrames.clear()
        }
    }

    /**
     * Ends the current speech epoch without blanking the last composited
     * frame.  A replacement reply can therefore prime in the background while
     * the surface remains stable, instead of clearing the GL texture and
     * visibly flashing back to the idle video.  Delayed work from the old
     * epoch is invalidated by [presentationGeneration] and releases its pool
     * bitmap when it eventually reaches the main thread.
     */
    fun stopSpeechKeepingPresentedFrame() {
        root.post {
            presentationGeneration += 1L
            presentationEpochNs = 0L
            latestPresentedFrame = -1
            releaseSpeech()
        }
    }

    override fun dispose() {
        presentationGeneration += 1L
        player?.release()
        player = null
        releaseSpeech()
        surface?.release()
        surface = null
        processedFrames.clear()
    }

    private fun syncSourceAspectLayout() {
        val parentWidth = root.width
        val parentHeight = root.height
        if (parentWidth <= 0 || parentHeight <= 0) return
        val sourceAspect = 1248f / 704f
        val parentAspect = parentWidth.toFloat() / parentHeight.toFloat()
        val width: Int
        val height: Int
        if (sourceAspect > parentAspect) {
            height = parentHeight
            width = (height * sourceAspect).toInt()
        } else {
            width = parentWidth
            height = (width / sourceAspect).toInt()
        }
        fun FrameLayout.LayoutParams.matchSource() {
            this.width = width
            this.height = height
            this.gravity = Gravity.CENTER
        }
        (video.layoutParams as? FrameLayout.LayoutParams)?.let {
            if (it.width != width || it.height != height || it.gravity != Gravity.CENTER) {
                it.matchSource()
                video.layoutParams = it
            }
        }
        (processedFrames.layoutParams as? FrameLayout.LayoutParams)?.let {
            if (it.width != width || it.height != height || it.gravity != Gravity.CENTER) {
                it.matchSource()
                processedFrames.layoutParams = it
            }
        }
    }

    private fun beginPcmStream(path: String, generation: Long, onAudioCompleted: () -> Unit) {
        val minBuffer = AudioTrack.getMinBufferSize(
            PCM_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(PCM_CHUNK_BYTES * 4)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(PCM_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build(),
            )
            .setBufferSizeInBytes(minBuffer)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        speechTrack = track
        pcmFramesWritten = 0L
        pcmWriteFinished = false
        track.play()
        Thread({
            runCatching {
                FileInputStream(File(path)).use { input ->
                    val chunk = ByteArray(PCM_CHUNK_BYTES)
                    while (generation == presentationGeneration) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        var offset = 0
                        while (offset < read && generation == presentationGeneration) {
                            val written = track.write(
                                chunk,
                                offset,
                                read - offset,
                                AudioTrack.WRITE_BLOCKING,
                            )
                            if (written <= 0) return@use
                            offset += written
                            pcmFramesWritten += written / PCM_BYTES_PER_FRAME
                        }
                    }
                }
            }
            pcmWriteFinished = true
            root.post { awaitPcmDrain(generation, track, onAudioCompleted) }
        }, "SumiPcmSpeech").apply { isDaemon = true }.start()
    }

    private fun awaitPcmDrain(generation: Long, track: AudioTrack, onAudioCompleted: () -> Unit) {
        root.post(object : Runnable {
            override fun run() {
                if (generation != presentationGeneration || speechTrack !== track) return
                val framesPlayed = track.playbackHeadPosition.toLong() and 0xffff_ffffL
                speechPositionMs = framesPlayed * 1_000L / PCM_SAMPLE_RATE
                if (pcmWriteFinished && framesPlayed >= pcmFramesWritten) {
                    hasSpeechClock = false
                    onAudioCompleted()
                    return
                }
                root.postDelayed(this, PCM_CLOCK_INTERVAL_MS)
            }
        })
    }

    private fun releaseSpeech() {
        speechPlayer?.release()
        speechPlayer = null
        speechTrack?.runCatching { pause(); flush(); release() }
        speechTrack = null
        speechPositionMs = 0L
        pcmFramesWritten = 0L
        pcmWriteFinished = false
        hasSpeechClock = false
    }

    /** Publishes the AudioTrack/ExoPlayer playback clock for render workers. */
    private fun scheduleSpeechClock(generation: Long) {
        root.post(object : Runnable {
            override fun run() {
                if (generation != presentationGeneration || !hasSpeechClock) return
                speechTrack?.let { track ->
                    val framesPlayed = track.playbackHeadPosition.toLong() and 0xffff_ffffL
                    speechPositionMs = framesPlayed * 1_000L / PCM_SAMPLE_RATE
                } ?: run {
                    if (speechPlayer == null) return
                    speechPositionMs = speechPlayer?.currentPosition ?: 0L
                }
                // PCM drain already updates this exact AudioTrack clock at
                // 60 Hz; avoid two UI-thread polling loops during speech.
                root.postDelayed(this, PCM_CLOCK_INTERVAL_MS)
            }
        })
    }
}

private const val SOURCE_WIDTH = 1248
private const val SOURCE_HEIGHT = 704
private const val PCM_SAMPLE_RATE = 24_000
private const val PCM_BYTES_PER_FRAME = 2
private const val PCM_CHUNK_MS = 20
private const val PCM_CHUNK_BYTES = PCM_SAMPLE_RATE * PCM_BYTES_PER_FRAME * PCM_CHUNK_MS / 1_000
private const val PCM_CLOCK_INTERVAL_MS = 16L

/**
 * Matches LiteAvatar's ImageView overlay: it receives a full source bitmap
 * with the generated crop already composited, so no crop boundary can show.
 */
/**
 * Full-frame GPU presenter. Bitmap data is uploaded once on the GL thread then
 * immediately returned to the pool; it is never held by an ImageView or drawn
 * by Android's software/UI renderer. The transparent surface reveals the idle
 * TextureView until the first composited full frame arrives.
 */
private class GlFullFrameOverlay(
    context: Context,
    private val releaseFrame: (Bitmap) -> Unit,
) : GLSurfaceView(context) {
    private val pending = java.util.concurrent.atomic.AtomicReference<Bitmap?>(null)
    private val renderer = FullFrameGlRenderer(pending, releaseFrame)

    init {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 8, 0, 0)
        holder.setFormat(PixelFormat.TRANSLUCENT)
        setZOrderOnTop(true)
        setRenderer(renderer)
        renderMode = RENDERMODE_WHEN_DIRTY
    }

    fun submit(bitmap: Bitmap) {
        pending.getAndSet(bitmap)?.let(releaseFrame)
        requestRender()
    }

    fun clear() {
        pending.getAndSet(null)?.let(releaseFrame)
        queueEvent { renderer.clearTexture() }
        requestRender()
    }
}

private class FullFrameGlRenderer(
    private val pending: java.util.concurrent.atomic.AtomicReference<Bitmap?>,
    private val releaseFrame: (Bitmap) -> Unit,
) : GLSurfaceView.Renderer {
    private var texture = 0
    private var program = 0
    private var position = 0
    private var texCoord = 0
    private var sampler = 0
    private var hasFrame = false
    // Four vertices × two Float components × four bytes.  These are immutable
    // and deliberately allocated once: allocating them per frame both caused
    // a fatal undersized buffer bug and put avoidable pressure on the GL thread.
    private val vertices = directFloatBuffer(floatArrayOf(
        -1f, -1f, 1f, -1f,
        -1f,  1f, 1f,  1f,
    ))
    private val uvs = directFloatBuffer(floatArrayOf(
        0f, 1f, 1f, 1f,
        0f, 0f, 1f, 0f,
    ))

    override fun onSurfaceCreated(
        gl: javax.microedition.khronos.opengles.GL10?,
        config: javax.microedition.khronos.egl.EGLConfig?,
    ) {
        GLES20.glClearColor(0f, 0f, 0f, 0f)
        val vertex = "attribute vec2 a; attribute vec2 t; varying vec2 v; void main(){gl_Position=vec4(a,0.,1.);v=t;}"
        val fragment = "precision mediump float; varying vec2 v; uniform sampler2D s; void main(){gl_FragColor=texture2D(s,v);}"
        program = GLES20.glCreateProgram().also { program ->
            fun shader(type: Int, source: String) = GLES20.glCreateShader(type).also { shader ->
                GLES20.glShaderSource(shader, source); GLES20.glCompileShader(shader)
            }
            GLES20.glAttachShader(program, shader(GLES20.GL_VERTEX_SHADER, vertex))
            GLES20.glAttachShader(program, shader(GLES20.GL_FRAGMENT_SHADER, fragment))
            GLES20.glLinkProgram(program)
        }
        position = GLES20.glGetAttribLocation(program, "a")
        texCoord = GLES20.glGetAttribLocation(program, "t")
        sampler = GLES20.glGetUniformLocation(program, "s")
        val ids = IntArray(1); GLES20.glGenTextures(1, ids, 0); texture = ids[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
    }

    override fun onSurfaceChanged(gl: javax.microedition.khronos.opengles.GL10?, width: Int, height: Int) = Unit

    override fun onDrawFrame(gl: javax.microedition.khronos.opengles.GL10?) {
        pending.getAndSet(null)?.let { bitmap ->
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
            hasFrame = true
            releaseFrame(bitmap)
        }
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        if (!hasFrame) return
        GLES20.glUseProgram(program)
        // `compositeNchwFeathered` writes premultiplied-alpha pixels into a
        // transparent source-sized texture. Blend it over the continuously
        // decoded TextureView instead of replacing the video with a CPU-made
        // frame; transparent pixels leave the original video untouched.
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glEnableVertexAttribArray(position); GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 0, vertices)
        GLES20.glEnableVertexAttribArray(texCoord); GLES20.glVertexAttribPointer(texCoord, 2, GLES20.GL_FLOAT, false, 0, uvs)
        GLES20.glUniform1i(sampler, 0)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisable(GLES20.GL_BLEND)
    }

    fun clearTexture() { hasFrame = false }

    private fun directFloatBuffer(values: FloatArray): java.nio.FloatBuffer =
        java.nio.ByteBuffer.allocateDirect(values.size * Float.SIZE_BYTES)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(values); position(0) }
}

/** Six full-frame buffers cover priming, capture, inference and presentation without GC churn. */
private class FullFrameBitmapPool(private val width: Int, private val height: Int) {
    private val free = java.util.ArrayDeque<Bitmap>(6)

    @Synchronized fun acquire(): Bitmap {
        while (free.isNotEmpty()) {
            val bitmap = free.removeFirst()
            if (!bitmap.isRecycled) return bitmap
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    }

    @Synchronized fun release(bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        if (free.size < 6) free.addLast(bitmap) else bitmap.recycle()
    }
}
