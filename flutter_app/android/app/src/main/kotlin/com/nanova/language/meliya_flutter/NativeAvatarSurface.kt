package com.nanova.language.meliya_flutter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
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
import android.widget.ImageView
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
    // LiteAvatar uses ImageView.setImageBitmap for the finished full frame.
    // Using a custom Canvas View here caused an extra software draw and the
    // repeated FrameEvents/QueueBuffer stalls visible on MIUI.
    private val processedFrames = FullFrameImageOverlay(context)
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
        return runCatching { video.getBitmap(SOURCE_WIDTH, SOURCE_HEIGHT) }.getOrNull()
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
                } else if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }, delayMs)
        }
    }

    /**
     * Live counterpart of the reference player's `onFrameProcessed`: outputs
     * that finished after a newer source/audio index are dropped instead of
     * being queued on the UI Handler.
     */
    fun showLatestProcessedFrame(frameIndex: Int, bitmap: Bitmap) {
        root.post {
            if (frameIndex <= latestPresentedFrame) {
                if (!bitmap.isRecycled) bitmap.recycle()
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
                root.postDelayed(this, 16L)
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
private class FullFrameImageOverlay(context: Context) : ImageView(context) {
    private var current: Bitmap? = null

    init {
        scaleType = ScaleType.FIT_CENTER
        adjustViewBounds = false
    }

    fun submit(bitmap: Bitmap) {
        val previous = current
        current = bitmap
        setImageBitmap(bitmap)
        // ImageView has already detached the old drawable at this point. Delay
        // recycling one VSync so a GPU compose operation that sampled it on
        // this UI turn can finish; this keeps memory bounded without Canvas.
        previous?.takeUnless { it.isRecycled }?.let { old ->
            postDelayed({ if (!old.isRecycled) old.recycle() }, 20L)
        }
    }

    fun clear() {
        setImageDrawable(null)
        current?.takeUnless { it.isRecycled }?.recycle()
        current = null
    }
}
