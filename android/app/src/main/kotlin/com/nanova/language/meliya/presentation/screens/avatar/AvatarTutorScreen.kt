package com.nanova.language.meliya.presentation.screens.avatar

import android.view.TextureView
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.BuildConfig
import com.nanova.language.meliya.core.theme.PraktikaTheme
import com.nanova.language.meliya.domain.model.LessonPracticeActivity
import com.nanova.language.meliya.domain.model.LessonVocabularyEntry
import com.nanova.language.meliya.domain.model.LessonSentenceEntry
import com.nanova.language.meliya.domain.model.LessonGrammarEntry
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import android.os.SystemClock
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.async
import java.util.concurrent.ArrayBlockingQueue
import com.nanova.language.meliya.avatar.LeoLipSyncClipRenderer
import com.nanova.language.meliya.avatar.LeoAvatarContract
import com.nanova.language.meliya.avatar.LeoLipSyncRuntime
import com.nanova.language.meliya.avatar.LeoGpuRuntimePool

private val BgWhite = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF0F172A)
private val TextBody = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val BtnBgLight = Color(0xFFF1F5F9)
private val PurpleUserBubble = Color(0xFF7033F5)
private val TutorBubbleBg = Color(0xFFF5F5F7)
private val MicPurple = Color(0xFF6929F8)
private val MicActiveRed = Color(0xFFEF4444)
private val HintPillBg = Color(0xFFF1ECFD)
private val HintPillText = Color(0xFF864DF8)

/**
 * Port of LiteAvatar's AvatarVideoPlayer frame scheduler. It samples the
 * currently displayed TextureView on a fixed video cadence, retains no more
 * than two frames and replaces stale work rather than allowing latency to
 * accumulate behind inference.
 */
private class TextureViewFrameScheduler(
    private val textureView: () -> TextureView?,
    private val frameIntervalMs: Long,
) {
    private val handler = Handler(Looper.getMainLooper())
    private val frames = ArrayBlockingQueue<android.graphics.Bitmap>(2)
    private var running = false
    private var nextFrameTimeMs = 0L
    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            textureView()?.takeIf { it.isAvailable }?.getBitmap()?.let { bitmap ->
                if (!frames.offer(bitmap)) {
                    frames.poll()?.recycle()
                    if (!frames.offer(bitmap)) bitmap.recycle()
                }
            }
            if (nextFrameTimeMs == 0L) nextFrameTimeMs = SystemClock.uptimeMillis()
            nextFrameTimeMs += frameIntervalMs
            handler.postDelayed(this, (nextFrameTimeMs - SystemClock.uptimeMillis()).coerceAtLeast(0L))
        }
    }

    fun start() {
        if (running) return
        running = true
        nextFrameTimeMs = SystemClock.uptimeMillis()
        handler.post(tick)
    }

    /** Equivalent to acquireLatestImage(): keep the newest captured image. */
    fun takeLatest(): android.graphics.Bitmap? {
        var latest = frames.poll() ?: return null
        while (true) {
            val newer = frames.poll() ?: break
            latest.recycle()
            latest = newer
        }
        return latest
    }

    fun stop() {
        running = false
        handler.removeCallbacks(tick)
        while (true) frames.poll()?.recycle() ?: break
    }
}

private enum class AvatarRenderMode {
    CHECKPOINT,
    PRAKTIKA,
}

private enum class AvatarRenderPhase(val label: String) {
    IDLE("Đang chờ"),
    LOADING_AUDIO("Đang tải audio"),
    RENDERING("Đang render TFLite"),
    READY("Render hoàn tất"),
    PLAYING("Đang hiển thị"),
    COMPLETE("Đã hoàn thành"),
    ERROR("Có lỗi"),
}

private data class AvatarRenderDiagnostics(
    val mode: AvatarRenderMode = AvatarRenderMode.PRAKTIKA,
    val phase: AvatarRenderPhase = AvatarRenderPhase.IDLE,
    val renderedFrames: Int = 0,
    val totalFrames: Int = 0,
    val elapsedMs: Long = 0L,
    val renderCompletedMs: Long? = null,
    val firstFrameMs: Long? = null,
    val completedMs: Long? = null,
    val cacheHit: Boolean = false,
    val detail: String = "Chưa bắt đầu",
)

@Composable
fun AvatarTutorScreen(
    viewModel: AvatarTutorViewModel,
    onBack: () -> Unit,
    onTutorRequired: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isTutorSelectionResolved, state.tutor?.id) {
        if (state.isTutorSelectionResolved && state.tutor == null) onTutorRequired()
    }

    if (!state.isTutorSelectionResolved || state.tutor == null) return

    val speechState = rememberAvatarSpeechController(
        isMicActive = state.isMicActive,
        onMicStateChange = viewModel::setMicActive,
        onInputTextChange = viewModel::onInputTextChange
    )

    AvatarTutorContent(
        state = state,
        onBack = onBack,
        speechStatus = speechState.speechStatus,
        partialTranscript = speechState.partialTranscript,
        onToggleMic = speechState.toggleMic,
        onToggleMute = viewModel::toggleMute,
        onToggleCamera = viewModel::toggleCamera,
        onToggleFullscreen = viewModel::toggleFullscreen,
        onToggleTranslation = viewModel::toggleTranslation,
        onPlayAudio = viewModel::playMessageAudio,
        onInputTextChange = viewModel::onInputTextChange,
        onSendText = viewModel::sendUserMessage,
        onHintClick = {
            viewModel.sendUserMessage("Tell me something interesting!")
        },
        onSubmitActivity = viewModel::submitActivity,
        onCompleteLesson = viewModel::completeCurrentLesson,
        onSettingsClick = { /* Open settings */ },
        onMoreOptionsClick = { /* Open more attachment options */ }
    )
}

@Composable
fun AvatarTutorContent(
    state: AvatarTutorUiState,
    onBack: () -> Unit,
    speechStatus: String? = null,
    partialTranscript: String = "",
    onToggleMic: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onToggleCamera: () -> Unit = {},
    onToggleFullscreen: () -> Unit = {},
    onToggleTranslation: (String) -> Unit = {},
    onPlayAudio: (String) -> Unit = {},
    onInputTextChange: (String) -> Unit = {},
    onSendText: (String) -> Unit = {},
    onHintClick: () -> Unit = {},
    onSubmitActivity: (LessonPracticeActivity, Int?) -> Unit = { _, _ -> },
    onCompleteLesson: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onMoreOptionsClick: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    val orderedMessages = remember(state.messages) { state.messages.sortedBy { it.timestamp } }
    val avatarRenderMode = AvatarRenderMode.PRAKTIKA

    LaunchedEffect(orderedMessages.size, state.isGenerating, state.errorMessage) {
        if (orderedMessages.isEmpty() && !state.isGenerating) return@LaunchedEffect
        delay(80)
        val beforeMessages = (if (state.isGenerating) 1 else 0) + (if (state.errorMessage != null) 1 else 0)
        val target = (beforeMessages + orderedMessages.size - 1).coerceAtLeast(0)
        listState.animateScrollToItem(target)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgWhite)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Top Navigation Bar
            TopNavigationBar(
                tutorName = state.tutorName,
                onBack = onBack,
                onSettingsClick = onSettingsClick
            )

            // The avatar remains fixed; only the conversation below scrolls.
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TutorVideoFeedCard(
                    tutorName = state.tutorName,
                    tutorId = state.tutor?.id.orEmpty(),
                    idleVideoAsset = state.tutor?.previewVideoPrompt
                        ?: LeoAvatarContract.IDLE_VIDEO_ASSET,
                    audioUrl = state.activeTutorAudioUrl,
                    renderMode = avatarRenderMode,
                    isMuted = state.isMuted,
                    isCameraOn = state.isCameraOn,
                    onToggleMute = onToggleMute,
                    onToggleCamera = onToggleCamera,
                    onToggleFullscreen = onToggleFullscreen,
                    onDiagnosticsChange = {},
                )
            }

            // Scrollable conversation content only.
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.isGenerating) {
                    item { TutorTypingIndicator(tutorName = state.tutorName) }
                }

                state.errorMessage?.let { error ->
                    item {
                        Text(
                            text = error,
                            color = Color(0xFFB42318),
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFEDEC)).padding(12.dp)
                        )
                    }
                }

                // 3. Conversation Messages
                items(orderedMessages, key = { it.id }) { message ->
                    when (message.sender) {
                        MessageSender.USER -> {
                            UserMessageBubble(text = message.text)
                        }
                        MessageSender.TUTOR -> {
                            TutorMessageBubble(
                                message = message,
                                onToggleTranslation = { onToggleTranslation(message.id) },
                                onPlayAudio = { onPlayAudio(message.id) }
                            )
                        }
                    }
                }

                if (state.vocabulary.isNotEmpty()) {
                    item { LessonKnowledgeSection(stringResource(R.string.lesson_vocabulary_title)) {
                        state.vocabulary.forEach { LessonVocabularyRow(it) }
                    } }
                }
                if (state.sentences.isNotEmpty()) {
                    item { LessonKnowledgeSection(stringResource(R.string.lesson_sentences_title)) {
                        state.sentences.forEach { LessonSentenceRow(it) }
                    } }
                }
                if (state.grammar.isNotEmpty()) {
                    item { LessonKnowledgeSection(stringResource(R.string.lesson_grammar_title)) {
                        state.grammar.forEach { LessonGrammarRow(it) }
                    } }
                }

                if (state.activities.isNotEmpty()) {
                    item { Text(stringResource(R.string.lesson_practice_title), color = TextDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
                    items(state.activities, key = { it.id }) { activity ->
                        LessonActivityCard(
                            activity = activity,
                            isSubmitted = activity.id in state.submittedActivityIds,
                            onSubmit = { selected -> onSubmitActivity(activity, selected) }
                        )
                    }
                }
                // Bottom padding spacer
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // 4. Bottom Interactive Area
            BottomInteractiveBar(
                isMicActive = state.isMicActive,
                inputText = state.inputText,
                isGenerating = state.isGenerating,
                speechStatus = speechStatus,
                partialTranscript = partialTranscript,
                hintPrompt = state.hintPrompt,
                onHintClick = onHintClick,
                onToggleMic = onToggleMic,
                onInputTextChange = onInputTextChange,
                onSendText = onSendText,
                onMoreOptionsClick = onMoreOptionsClick
            )
        }
    }
}

@Composable
private fun AvatarRenderModeSelector(
    selected: AvatarRenderMode,
    onSelected: (AvatarRenderMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BtnBgLight)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            AvatarRenderMode.CHECKPOINT to "Checkpoint",
            AvatarRenderMode.PRAKTIKA to "Praktika",
        ).forEach { (mode, label) ->
            val active = selected == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (active) PurpleUserBubble else Color.Transparent)
                    .clickable { onSelected(mode) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (active) Color.White else TextBody,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun AvatarRenderDiagnosticsPanel(state: AvatarRenderDiagnostics) {
    val progress = if (state.totalFrames > 0) {
        state.renderedFrames.toFloat() / state.totalFrames
    } else 0f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF5F3FF))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.phase.label,
                color = if (state.phase == AvatarRenderPhase.ERROR) {
                    Color(0xFFB42318)
                } else MicPurple,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${state.renderedFrames}/${state.totalFrames} frame",
                color = TextMuted,
                fontSize = 11.sp,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E8F0)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(5.dp)
                    .background(MicPurple),
            )
        }
        Text(state.detail, color = TextBody, fontSize = 11.sp)
        Text(
            text = buildString {
                append("Đã chạy: ${formatRenderTime(state.elapsedMs)}")
                state.renderCompletedMs?.let { append("  •  Render: ${formatRenderTime(it)}") }
                state.firstFrameMs?.let { append("  •  Hiện frame: ${formatRenderTime(it)}") }
                state.completedMs?.let { append("  •  Xong: ${formatRenderTime(it)}") }
                if (state.cacheHit) append("  •  Cache")
            },
            color = TextMuted,
            fontSize = 10.sp,
        )
    }
}

private fun formatRenderTime(milliseconds: Long): String {
    val totalSeconds = milliseconds.coerceAtLeast(0L) / 1_000.0
    return "%.1fs".format(java.util.Locale.US, totalSeconds)
}

@Composable
private fun TutorTypingIndicator(tutorName: String) {
    var activeDot by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(260L)
            activeDot = (activeDot + 1) % 3
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TutorBubbleBg)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { index ->
                val lift by animateFloatAsState(
                    targetValue = if (activeDot == index) -5f else 0f,
                    label = "typingDot$index"
                )
                Box(
                    modifier = Modifier
                        .offset(y = lift.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MicPurple)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${tutorName.ifBlank { "Leo" }} đang trả lời…",
                color = TextBody,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text("Đang tạo câu trả lời và giọng nói", color = TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TutorLiveCaption(tutorName: String, text: String, audioUrl: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF1ECFD))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "${tutorName.ifBlank { "Leo" }} đang nói",
            color = HintPillText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Text(text = text, color = TextBody, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun LessonKnowledgeSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFFF8FAFC)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = TextDark, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        content()
    }
}

@Composable
private fun LessonVocabularyRow(entry: LessonVocabularyEntry) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("${entry.simplified}  ${entry.pinyin}", color = PurpleUserBubble, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(entry.vietnameseMeaning, color = TextBody, fontSize = 14.sp)
        entry.exampleZh?.let { Text(it, color = TextMuted, fontSize = 13.sp) }
        entry.exampleVi?.let { Text(it, color = TextMuted, fontSize = 13.sp) }
    }
}

@Composable
private fun LessonSentenceRow(entry: LessonSentenceEntry) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(entry.chineseText, color = TextDark, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(entry.pinyin, color = TextMuted, fontSize = 13.sp)
        Text(entry.vietnameseText, color = TextBody, fontSize = 14.sp)
    }
}

@Composable
private fun LessonGrammarRow(entry: LessonGrammarEntry) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(entry.title, color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        entry.pattern?.let { Text(it, color = PurpleUserBubble, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
        Text(entry.explanationVi, color = TextBody, fontSize = 14.sp)
    }
}

@Composable
private fun LessonActivityCard(
    activity: LessonPracticeActivity,
    isSubmitted: Boolean,
    onSubmit: (Int?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF8F6FF))
            .border(1.dp, Color(0xFFE4D9FF), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = when (activity.type) {
                "SPEAK_REPEAT" -> stringResource(R.string.lesson_activity_speak)
                "MULTIPLE_CHOICE" -> stringResource(R.string.lesson_activity_choose)
                else -> stringResource(R.string.lesson_activity_vocabulary)
            },
            color = HintPillText,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(activity.instructionVi, color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        activity.targetText?.let { Text(it, color = PurpleUserBubble, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        activity.targetPinyin?.let { Text(it, color = TextMuted, fontSize = 14.sp) }
        activity.prompt?.takeIf { activity.targetText == null }?.let {
            Text(it, color = TextBody, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        if (activity.options.isNotEmpty()) {
            activity.options.forEachIndexed { index, option ->
                val answerIsCorrect = activity.correctIndex == index
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSubmitted && answerIsCorrect) Color(0xFFDDF8E7) else Color.White)
                        .border(1.dp, if (isSubmitted && answerIsCorrect) Color(0xFF36A269) else Color(0xFFE4E1EB), RoundedCornerShape(14.dp))
                        .clickable(enabled = !isSubmitted) { onSubmit(index) }
                        .padding(14.dp)
                ) { Text(option, color = TextBody, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSubmitted) Color(0xFFDDF8E7) else PurpleUserBubble)
                    .clickable(enabled = !isSubmitted) { onSubmit(null) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    if (isSubmitted) stringResource(R.string.lesson_activity_saved) else stringResource(R.string.lesson_activity_confirmed),
                    color = if (isSubmitted) Color(0xFF176B42) else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LessonCompleteButton(completed: Boolean, xp: Int, onComplete: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (completed) Color(0xFFDDF8E7) else PurpleUserBubble)
            .clickable(enabled = !completed) { onComplete() }
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (completed) stringResource(R.string.lesson_completed_xp, xp) else stringResource(R.string.lesson_finish),
            color = if (completed) Color(0xFF176B42) else Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun TopNavigationBar(
    tutorName: String,
    onBack: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Close Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(BtnBgLight)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = TextBody,
                modifier = Modifier.size(20.dp)
            )
        }

        // Tutor Title with Dropdown
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { /* Select tutor */ }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = tutorName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                letterSpacing = (-0.3).sp
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = TextBody,
                modifier = Modifier.size(20.dp)
            )
        }

        // Settings Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(BtnBgLight)
                .clickable { onSettingsClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = TextBody,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
@androidx.annotation.OptIn(UnstableApi::class)
private fun TutorVideoFeedCard(
    tutorName: String,
    tutorId: String,
    idleVideoAsset: String,
    audioUrl: String?,
    renderMode: AvatarRenderMode,
    isMuted: Boolean,
    isCameraOn: Boolean,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onDiagnosticsChange: (AvatarRenderDiagnostics) -> Unit,
) {
    val isInspection = LocalInspectionMode.current
    if (isInspection) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF0F172A))
        ) {
            Image(
                painter = painterResource(id = R.drawable.tutor_leo),
                contentDescription = tutorName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Floating Action Controls: Expand (Bottom Left)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { onToggleFullscreen() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_fullscreen_expand),
                    contentDescription = "Full screen",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Floating Action Controls: Audio & Video Toggle (Bottom Right)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { onToggleMute() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_volume_up),
                        contentDescription = "Toggle sound",
                        tint = if (isMuted) Color(0xFFFF5252) else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { onToggleCamera() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_videocam),
                        contentDescription = "Toggle camera",
                        tint = if (!isCameraOn) Color(0xFFFF5252) else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val renderer = remember(tutorId) { LeoLipSyncClipRenderer(context, tutorId) }
    val idleVideoUri = remember(idleVideoAsset) { "asset:///$idleVideoAsset" }
    // The reference SDK configures its avatar engine before an utterance is
    // submitted. Leave the silent video available while GPU compilation runs.
    LaunchedEffect(tutorId) {
        LeoGpuRuntimePool.prewarm(context, tutorId)
    }
    val videoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(idleVideoUri))
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
            prepare()
            playWhenReady = true
        }
    }
    val audioPlayer = remember { ExoPlayer.Builder(context).build() }
    // The reference AvatarVideoPlayer captures this exact TextureView. It is
    // the single source of truth for playback position and source pixels.
    var avatarTextureView by remember { mutableStateOf<TextureView?>(null) }
    val textureFrameScheduler = remember(tutorId) {
        TextureViewFrameScheduler(
            textureView = { avatarTextureView },
            frameIntervalMs = (1_000.0 / LeoAvatarContract.FPS).toLong(),
        )
    }
    var processedFrame by remember(audioUrl) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var isPreparingLipSync by remember(audioUrl) { mutableStateOf(false) }
    var renderedFrameCount by remember(audioUrl) { mutableStateOf(0) }
    var totalFrameCount by remember(audioUrl) { mutableStateOf(0) }

    LaunchedEffect(isMuted, renderMode) {
        videoPlayer.volume = if (renderMode == AvatarRenderMode.CHECKPOINT && !isMuted) 1f else 0f
        audioPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(audioUrl, renderMode) {
        val startedAt = SystemClock.elapsedRealtime()
        var diagnostics = AvatarRenderDiagnostics(mode = renderMode)
        fun publish(
            phase: AvatarRenderPhase,
            detail: String,
            rendered: Int = diagnostics.renderedFrames,
            total: Int = diagnostics.totalFrames,
            renderCompletedMs: Long? = diagnostics.renderCompletedMs,
            firstFrameMs: Long? = diagnostics.firstFrameMs,
            completedMs: Long? = diagnostics.completedMs,
            cacheHit: Boolean = diagnostics.cacheHit,
        ) {
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            diagnostics = diagnostics.copy(
                phase = phase,
                renderedFrames = rendered,
                totalFrames = total,
                elapsedMs = elapsed,
                renderCompletedMs = renderCompletedMs,
                firstFrameMs = firstFrameMs,
                completedMs = completedMs,
                cacheHit = cacheHit,
                detail = detail,
            )
            onDiagnosticsChange(diagnostics)
            Log.i(
                RENDER_STATE_TAG,
                "mode=${renderMode.name} phase=${phase.name} " +
                    "frames=$rendered/$total elapsedMs=$elapsed " +
                    "renderMs=$renderCompletedMs firstFrameMs=$firstFrameMs " +
                    "completeMs=$completedMs cache=$cacheHit detail=$detail",
            )
        }
        audioPlayer.stop()
        // The silent Leo source keeps looping while Gemini and LiteRT prepare.
        // Do not leave the source video advancing while the TFLite clip is
        // being prepared.  Starting it early makes the TextureView background
        // one or more frames ahead of the generated lower-face crop.
        videoPlayer.pause()
        processedFrame = null
        // Both comparison modes start from the same silent source. Checkpoint
        // renders exact full frames on-device; Praktika uses the live decoder
        // surface and model crops.
        videoPlayer.setMediaItem(MediaItem.fromUri(idleVideoUri))
        videoPlayer.repeatMode = Player.REPEAT_MODE_ONE
        videoPlayer.prepare()
        if (audioUrl.isNullOrBlank()) {
            publish(AvatarRenderPhase.IDLE, "Chưa có audio để render")
            videoPlayer.playWhenReady = true
            return@LaunchedEffect
        }
        publish(AvatarRenderPhase.LOADING_AUDIO, "Đang đọc và chuẩn hóa WAV 24 kHz")
        isPreparingLipSync = true
        // Direct Gemini mode always supplies an absolute file:// URL. Never
        // rewrite a relative value to the removed localhost backend.
        val absoluteUrl = audioUrl
        runCatching {
            // Prepare both the WAV and every generated crop before playback.
            // This keeps the 24 FPS source and the generated mouth on the same
            // frame even when device inference itself is slower than real time.
            audioPlayer.setMediaItem(MediaItem.fromUri(absoluteUrl))
            audioPlayer.playWhenReady = false
            audioPlayer.prepare()
            publish(AvatarRenderPhase.RENDERING, "Đang khởi tạo audio encoder và lip model")
            if (renderMode == AvatarRenderMode.PRAKTIKA) {
                textureFrameScheduler.start()
                val readyFrames = mutableMapOf<Int, android.graphics.Bitmap>()
                var streamTotal = 0
                var streamDurationMs = 0L
                val playbackStarted = java.util.concurrent.atomic.AtomicBoolean(false)
                var streamRenderCompletedMs: Long? = null
                val videoTargetFrame = java.util.concurrent.atomic.AtomicInteger(0)
                val renderDeferred = async {
                val selectedConfiguration = LeoGpuRuntimePool.selectedConfiguration(context, tutorId)
                    val selectedAccelerator = selectedConfiguration.accelerator
                    val selectedFrameSkip = selectedConfiguration.frameSkip
                    val result = renderer.prepareFullFrames(
                        absoluteUrl,
                        LeoLipSyncClipRenderer.FullFrameInputMode.PRAKTIKA_FRAME,
                        accelerator = selectedAccelerator,
                        modelProfile = selectedConfiguration.profile,
                        modelFrameSkip = selectedFrameSkip,
                        persistFrames = false,
                        onBitmapReady = { index, total, durationMs, bitmap ->
                            kotlinx.coroutines.withContext(
                                kotlinx.coroutines.Dispatchers.Main.immediate
                            ) {
                                readyFrames[index] = bitmap
                                streamTotal = total
                                streamDurationMs = durationMs
                                publish(
                                    if (playbackStarted.get()) AvatarRenderPhase.PLAYING
                                    else AvatarRenderPhase.RENDERING,
                                    if (playbackStarted.get()) {
                                        "Model đang render song song với audio"
                                    } else {
                                        "Đang tạo buffer mở đầu"
                                    },
                                    rendered = index + 1,
                                    total = total,
                                )
                            }
                        },
                        targetFrameIndex = {
                            videoTargetFrame.get()
                        },
                        captureDisplayedFrame = {
                            textureFrameScheduler.takeLatest()
                        },
                    )
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                        streamRenderCompletedMs = SystemClock.elapsedRealtime() - startedAt
                        publish(
                            if (playbackStarted.get()) AvatarRenderPhase.PLAYING
                            else AvatarRenderPhase.READY,
                            if (result.fromCache) "Đã tải stream từ cache"
                            else "Model đã render xong toàn bộ stream",
                            rendered = result.frameCount,
                            total = result.frameCount,
                            renderCompletedMs = streamRenderCompletedMs,
                            cacheHit = result.fromCache,
                        )
                    }
                    result
                }

                while (readyFrames.size < PRAKTIKA_START_BUFFER_FRAMES &&
                    !renderDeferred.isCompleted
                ) {
                    kotlinx.coroutines.delay(8)
                }
                // Capture two opening frames from the paused first video image,
                // then start video and audio from the same zero point.
                videoPlayer.pause()
                audioPlayer.seekTo(0)
                // Do not block rendering on STATE_READY. Media3 can remain in
                // BUFFERING while a local asset is being re-prepared after a
                // mode switch. Praktika starts the clock immediately and lets
                // the player become ready in parallel with the frame producer.
                audioPlayer.play()
                videoPlayer.seekTo(0)
                videoPlayer.play()
                playbackStarted.set(true)
                isPreparingLipSync = false
                var displayedIndex = -1
                var firstFrameShown = false
                while (audioPlayer.isPlaying ||
                    audioPlayer.currentPosition < streamDurationMs
                ) {
                    val lastIndex = (streamTotal - 1).coerceAtLeast(0)
                    val index = (videoPlayer.currentPosition * LeoAvatarContract.FPS / 1_000L)
                        .toInt().coerceIn(0, lastIndex)
                    videoTargetFrame.set(index)
                    // The displayed ExoPlayer frame is the master clock, like
                    // LiteAvatar's 40ms AvatarVideoPlayer scheduler. Late work
                    // is discarded rather than delaying either player.
                    val selectedIndex = readyFrames.keys
                        .filter { it <= index }
                        .maxOrNull()
                    val frame = selectedIndex?.let { readyFrames.remove(it) }
                    if (selectedIndex != null) {
                        readyFrames.keys.filter { it < selectedIndex }.forEach { staleIndex ->
                            readyFrames.remove(staleIndex)?.recycle()
                        }
                    }
                    if (frame != null && selectedIndex != displayedIndex) {
                        displayedIndex = selectedIndex
                        processedFrame = frame
                        renderedFrameCount = selectedIndex + 1
                        if (!firstFrameShown) {
                            firstFrameShown = true
                            publish(
                                AvatarRenderPhase.PLAYING,
                                "Đã phát sau buffer ngắn; model tiếp tục render",
                                rendered = selectedIndex + 1,
                                total = streamTotal,
                                firstFrameMs = SystemClock.elapsedRealtime() - startedAt,
                            )
                        }
                    }
                    kotlinx.coroutines.delay((1_000.0 / LeoAvatarContract.FPS).toLong())
                }
                // Stop producing frames that can no longer be shown. Waiting
                // for a slow model after audio ends made a 10-second response
                // appear to take 27 seconds.
                renderDeferred.cancel()
                runCatching { renderDeferred.await() }
                textureFrameScheduler.stop()
                readyFrames.values.forEach { it.recycle() }
                readyFrames.clear()
                processedFrame = null
                videoPlayer.seekTo(0)
                videoPlayer.playWhenReady = true
                val completed = SystemClock.elapsedRealtime() - startedAt
                publish(
                    AvatarRenderPhase.COMPLETE,
                    "Streaming hoàn tất",
                    rendered = renderedFrameCount,
                    total = streamTotal,
                    renderCompletedMs = streamRenderCompletedMs,
                    completedMs = completed,
                    cacheHit = false,
                )
                return@runCatching
            }

            val clip = renderer.prepareFullFrames(
                absoluteUrl,
                // The crop fed to the model and the full frame receiving the
                // result must come from the same decode.  A separately exported
                // RGB crop has small colour/geometry differences that expose a
                // square seam even when the checkpoint itself is unchanged.
                LeoLipSyncClipRenderer.FullFrameInputMode.PRAKTIKA_FRAME,
                onProgress = { rendered, total ->
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                        publish(
                            AvatarRenderPhase.RENDERING,
                            "Đang giải mã, inference và ghép full frame",
                            rendered = rendered,
                            total = total,
                        )
                    }
                },
            )
            totalFrameCount = clip.frameFiles.size
            val renderMs = SystemClock.elapsedRealtime() - startedAt
            publish(
                AvatarRenderPhase.READY,
                if (clip.fromCache) "Đã tải kết quả từ cache" else "Render hoàn tất, chuẩn bị phát",
                rendered = clip.frameFiles.size,
                total = clip.frameFiles.size,
                renderCompletedMs = renderMs,
                cacheHit = clip.fromCache,
            )
            videoPlayer.pause()
            audioPlayer.pause()
            audioPlayer.seekTo(0)
            while (audioPlayer.playbackState != Player.STATE_READY) {
                kotlinx.coroutines.delay(8)
            }
            audioPlayer.play()
            isPreparingLipSync = false
            var displayedIndex = -1
            var firstFrameShown = false
            while (audioPlayer.isPlaying || audioPlayer.currentPosition < clip.durationMs) {
                val index = (audioPlayer.currentPosition * LeoAvatarContract.FPS / 1_000L)
                    .toInt().coerceIn(0, clip.frameFiles.lastIndex)
                if (index != displayedIndex) {
                    displayedIndex = index
                    val frameFile = clip.frameFiles[index]
                    processedFrame = kotlinx.coroutines.withContext(
                        kotlinx.coroutines.Dispatchers.Default
                    ) {
                        BitmapFactory.decodeFile(frameFile.absolutePath)
                    }
                    renderedFrameCount = index + 1
                    if (!firstFrameShown) {
                        firstFrameShown = true
                        publish(
                            AvatarRenderPhase.PLAYING,
                            "Đã hiện frame đầu tiên, đang phát theo audio",
                            rendered = clip.frameFiles.size,
                            total = clip.frameFiles.size,
                            firstFrameMs = SystemClock.elapsedRealtime() - startedAt,
                        )
                    }
                }
                kotlinx.coroutines.delay(5)
            }
            processedFrame = null
            videoPlayer.seekTo(0)
            videoPlayer.playWhenReady = true
            val completed = SystemClock.elapsedRealtime() - startedAt
            publish(
                AvatarRenderPhase.COMPLETE,
                "Đã phát xong toàn bộ clip",
                rendered = clip.frameFiles.size,
                total = clip.frameFiles.size,
                completedMs = completed,
            )
        }
            .onFailure { error ->
                textureFrameScheduler.stop()
                if (error is kotlinx.coroutines.CancellationException) {
                    Log.i("LeoLipSync", "Render cancelled because the mode/screen changed")
                    return@onFailure
                }
                Log.e("LeoLipSync", "Fixed checkpoint clip failed before playback", error)
                publish(
                    AvatarRenderPhase.ERROR,
                    error.message ?: error.javaClass.simpleName,
                )
                // Keep the readable response available even if a device cannot render the TFLite clip.
                videoPlayer.playWhenReady = true
                audioPlayer.play()
            }
        isPreparingLipSync = false
    }
    DisposableEffect(videoPlayer, audioPlayer) {
        onDispose {
            textureFrameScheduler.stop()
            videoPlayer.release()
            audioPlayer.release()
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF0F172A))
    ) {
        if (isCameraOn) {
            AndroidView(
                factory = { viewContext ->
                    TextureView(viewContext).apply {
                        // Praktika composites decoded video and generated crop
                        // through GPU textures. Avoid PlayerView's SurfaceView,
                        // which lives in a separate surface/color pipeline.
                        videoPlayer.setVideoTextureView(this)
                        avatarTextureView = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            processedFrame?.let { renderedFrame ->
                Image(
                    bitmap = renderedFrame.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Camera is off",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            }
        }

        // Floating Action Controls: Expand (Bottom Left)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { onToggleFullscreen() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_fullscreen_expand),
                contentDescription = "Full screen",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        // Floating Action Controls: Audio & Video Toggle (Bottom Right)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Audio toggle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { onToggleMute() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_volume_up),
                    contentDescription = "Toggle sound",
                    tint = if (isMuted) Color(0xFFFF5252) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Camera toggle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { onToggleCamera() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_videocam),
                    contentDescription = "Toggle camera",
                    tint = if (!isCameraOn) Color(0xFFFF5252) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private const val LEO_IDLE_VIDEO_ASSET = "asset:///avatars/leo_idle_24fps.mp4"
private const val RENDER_STATE_TAG = "LeoRenderState"
private const val PRAKTIKA_START_BUFFER_FRAMES = 12
// Reference SDK's tier-B policy: infer 12 mouth frames/sec and reuse one
// generated crop for the interleaved source frame. Skip=3 was only 8 fps and
// made consonants visibly step between poses.
// Keep the decoded source at 24 fps but run the compact lip model at 8 Hz.
// The last generated crop is retained for the two intervening source frames.
// This is the real-time profile for the target phone; attempting inference on
// every/alternate frame only grows latency and forces acquireLatestImage to
// discard most of the video.

@Composable
private fun UserMessageBubble(
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(24.dp, 6.dp, 24.dp, 24.dp))
                .background(PurpleUserBubble)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    lineHeight = 21.sp,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Grammar Help "?" button
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.20f))
                        .clickable { /* Grammar check hint */ },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorMessageBubble(
    message: ChatMessage,
    onToggleTranslation: () -> Unit,
    onPlayAudio: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(6.dp, 24.dp, 24.dp, 24.dp))
                .background(TutorBubbleBg)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column {
                Text(
                    text = if (message.isTranslated && message.translation != null) message.translation else message.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextBody,
                    lineHeight = 22.sp,
                    letterSpacing = (-0.2).sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Action Toolbar: Audio Pronunciation & Translation
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Audio Listen
                    Box(
                        modifier = Modifier
                            .clickable { onPlayAudio() }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_volume_up),
                            contentDescription = "Play audio",
                            tint = if (message.isPlayingAudio) PurpleUserBubble else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Translate Button (文A)
                    Row(
                        modifier = Modifier
                            .clickable { onToggleTranslation() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "文A",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (message.isTranslated) PurpleUserBubble else TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomInteractiveBar(
    isMicActive: Boolean,
    inputText: String,
    isGenerating: Boolean,
    speechStatus: String?,
    partialTranscript: String,
    hintPrompt: String,
    onHintClick: () -> Unit,
    onToggleMic: () -> Unit,
    onInputTextChange: (String) -> Unit,
    onSendText: (String) -> Unit,
    onMoreOptionsClick: () -> Unit
) {
    val micBgColor by animateColorAsState(
        targetValue = if (isMicActive) MicActiveRed else MicPurple,
        label = "micBg"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.98f))
            .padding(horizontal = 20.dp)
            .padding(top = 6.dp, bottom = 12.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = inputText,
            onValueChange = onInputTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(18.dp)),
            placeholder = { Text("Nhập câu trả lời của bạn…", color = TextMuted, fontSize = 14.sp) },
            singleLine = true,
            enabled = !isGenerating,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSendText(inputText) }),
            trailingIcon = {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isBlank() || isGenerating) BtnBgLight else MicPurple)
                        .clickable(enabled = inputText.isNotBlank() && !isGenerating) { onSendText(inputText) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Gửi tin nhắn",
                        tint = if (inputText.isBlank() || isGenerating) TextMuted else Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = BtnBgLight,
                unfocusedContainerColor = BtnBgLight,
                disabledContainerColor = BtnBgLight,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = MicPurple,
                focusedTextColor = TextBody,
                unfocusedTextColor = TextBody
            )
        )

        if (speechStatus != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 7.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isMicActive) Color(0xFFFFE8E8) else Color(0xFFF1ECFD))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(if (isMicActive) MicActiveRed else MicPurple)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = speechStatus,
                        color = TextBody,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isMicActive && partialTranscript.isNotBlank()) {
                        Text(
                            text = partialTranscript,
                            color = TextMuted,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 1. Suggestion / Hint Pill (Right Aligned)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(HintPillBg)
                    .clickable { onHintClick() }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lightbulb_hint),
                    contentDescription = null,
                    tint = HintPillText,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = hintPrompt,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HintPillText
                )
            }
        }

        // 2. Controls Row: Plus, Central Microphone, Spacer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Plus Button
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(BtnBgLight)
                    .clickable { onMoreOptionsClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "More options",
                    tint = TextBody,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Central Big Glowing Microphone Button
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(elevation = 12.dp, shape = CircleShape, spotColor = MicPurple, ambientColor = MicPurple)
                    .clip(CircleShape)
                    .background(micBgColor)
                    .clickable { onToggleMic() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = if (isMicActive) "Stop speaking" else "Start speaking",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Balanced Spacer
            Spacer(modifier = Modifier.size(54.dp))
        }

    }
}

@Preview(name = "Avatar Tutor Talking Screen", showBackground = true)
@Composable
private fun AvatarTutorPreview() {
    PraktikaTheme(darkTheme = false) {
        AvatarTutorContent(
            state = AvatarTutorUiState(
                tutorName = "Leo",
                messages = listOf(
                    ChatMessage(
                        id = "1",
                        sender = MessageSender.USER,
                        text = "I want to learn about my country."
                    ),
                    ChatMessage(
                        id = "2",
                        sender = MessageSender.TUTOR,
                        text = "That sounds great, Myname! We can talk about your country and practice English together"
                    ),
                    ChatMessage(
                        id = "3",
                        sender = MessageSender.TUTOR,
                        text = "Can you tell me the name of your country? Then, I can ask you some questions or share some facts about it"
                    )
                )
            ),
            onBack = {}
        )
    }
}
