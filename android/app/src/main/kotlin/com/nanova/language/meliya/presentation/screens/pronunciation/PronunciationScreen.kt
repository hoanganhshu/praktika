package com.nanova.language.meliya.presentation.screens.pronunciation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R

// Color Tokens matching Stitch Screen Spec (Node: b58d1265a5fe400f87c99d85e8e190b7)
private val ColorAppDark = Color(0xFF0E0E11)
private val ColorCardDark = Color(0xFF1C1C20)
private val ColorCardSecondary = Color(0xFF202025)
private val ColorButtonDark = Color(0xFF2A2A30)
private val ColorAccentMic = Color(0xFF6C5CE7)
private val ColorRecordingRed = Color(0xFFEF4444)
private val ColorTextMuted = Color(0xFF9AA0A6)
private val ColorGreenScore = Color(0xFF10B981)
private val ColorHomeIndicator = Color(0xFF3F3F46)

@Composable
fun PronunciationScreen(
    onBack: () -> Unit,
    onNavigateHistory: () -> Unit = {},
    viewModel: PronunciationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    val recognitionIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
    }
    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = viewModel.stopRecording()
            override fun onError(error: Int) {
                val message = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Không nghe rõ, hãy thử lại"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Không phát hiện giọng nói"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Chưa có quyền sử dụng micro"
                    else -> "Không thể nhận diện phát âm, hãy thử lại"
                }
                viewModel.onRecognitionError(message)
            }
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (text.isNullOrBlank()) viewModel.onRecognitionError("Không nghe rõ, hãy thử lại")
                else viewModel.onRecognitionResult(text)
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        onDispose {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
    }
    val microphonePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.startRecording()
            speechRecognizer?.startListening(recognitionIntent)
        } else viewModel.onRecognitionError("Chưa có quyền sử dụng micro")
    }

    PronunciationContent(
        uiState = uiState,
        onBack = onBack,
        onNavigateHistory = onNavigateHistory,
        onPreviousWord = { viewModel.previousWord() },
        onNextWord = { viewModel.nextWord() },
        onPlayNormalAudio = { viewModel.playNormalAudio() },
        onPlaySlowAudio = { viewModel.playSlowAudio() },
        onToggleRecording = {
            if (uiState.isRecording) {
                speechRecognizer?.stopListening()
            } else if (speechRecognizer == null) {
                viewModel.onRecognitionError("Thiết bị không hỗ trợ nhận diện giọng nói")
            } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                viewModel.startRecording()
                speechRecognizer.startListening(recognitionIntent)
            } else {
                microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    )
}

@Composable
fun PronunciationContent(
    uiState: PronunciationUiState,
    onBack: () -> Unit,
    onNavigateHistory: () -> Unit,
    onPreviousWord: () -> Unit,
    onNextWord: () -> Unit,
    onPlayNormalAudio: () -> Unit,
    onPlaySlowAudio: () -> Unit,
    onToggleRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAppDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Navigation Bar
            PronunciationTopBar(
                onBack = onBack,
                onHistoryClick = onNavigateHistory
            )

            // 2. Main Scrollable Content Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mascot Motivational Quote Card
                MascotQuoteCard(motto = uiState.motto)

                // Flashcard Word Display & Audio Speed Controls
                PronunciationWordCard(
                    word = uiState.currentWord,
                    hasPrevious = uiState.hasPrevious,
                    hasNext = uiState.hasNext,
                    isPlayingNormal = uiState.isPlayingNormalAudio,
                    isPlayingSlow = uiState.isPlayingSlowAudio,
                    onPrevious = onPreviousWord,
                    onNext = onNextWord,
                    onPlayNormal = onPlayNormalAudio,
                    onPlaySlow = onPlaySlowAudio
                )

                // Community Feed & Top Scorers
                CommunityScorersSection(
                    scorers = uiState.topScorers
                )
            }

            // 3. Bottom Voice Recording Panel
            BottomVoiceRecordingBar(
                isRecording = uiState.isRecording,
                feedbackMessage = uiState.feedbackMessage,
                lastScore = uiState.lastRecordedScore,
                recognizedText = uiState.recognizedText,
                recognizedPinyin = uiState.recognizedPinyin,
                expectedPinyin = uiState.currentWord?.pinyin,
                onRecordClick = onToggleRecording
            )
        }
    }
}

@Composable
private fun PronunciationTopBar(
    onBack: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Quay lại",
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(24.dp)
            )
        }

        // Title
        Text(
            text = "Phát âm",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 0.5.sp
        )

        // History Clock Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onHistoryClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_history_clock),
                contentDescription = "Lịch sử phát âm",
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun MascotQuoteCard(
    motto: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ColorCardDark)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Decorative Watermark Quotes
        Text(
            text = "“",
            fontFamily = FontFamily.Serif,
            fontSize = 72.sp,
            color = Color.White.copy(alpha = 0.05f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 4.dp, y = 16.dp)
        )

        Text(
            text = "”",
            fontFamily = FontFamily.Serif,
            fontSize = 72.sp,
            color = Color.White.copy(alpha = 0.05f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-4).dp, y = (-4).dp)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Pill Quote Header
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = motto,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFE5E7EB)
                )
            }

            // Singing Mascot Illustration
            SingingPandaMascot(
                modifier = Modifier.size(105.dp)
            )
        }
    }
}

@Composable
private fun SingingPandaMascot(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "notesBounce")
    val noteOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "notesY"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Musical note floating 1
        Text(
            text = "♪",
            fontSize = 15.sp,
            color = Color(0xFFD1D5DB),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 10.dp, y = (10 + noteOffset).dp)
        )

        // Musical note floating 2
        Text(
            text = "♫",
            fontSize = 16.sp,
            color = Color(0xFFD1D5DB),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-12).dp, y = (12 - noteOffset).dp)
        )

        // Cute Panda Mascot Face & Mic Canvas
        Canvas(modifier = Modifier.size(80.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            // Ears
            drawCircle(color = Color(0xFF202227), radius = 12.dp.toPx(), center = Offset(cx - 22.dp.toPx(), cy - 20.dp.toPx()))
            drawCircle(color = Color(0xFF202227), radius = 12.dp.toPx(), center = Offset(cx + 22.dp.toPx(), cy - 20.dp.toPx()))
            drawCircle(color = Color(0xFFF87171).copy(alpha = 0.35f), radius = 6.dp.toPx(), center = Offset(cx - 22.dp.toPx(), cy - 20.dp.toPx()))
            drawCircle(color = Color(0xFFF87171).copy(alpha = 0.35f), radius = 6.dp.toPx(), center = Offset(cx + 22.dp.toPx(), cy - 20.dp.toPx()))

            // Head
            drawCircle(color = Color.White, radius = 28.dp.toPx(), center = Offset(cx, cy))

            // Eye Patches
            drawCircle(color = Color(0xFF202227), radius = 8.dp.toPx(), center = Offset(cx - 11.dp.toPx(), cy - 2.dp.toPx()))
            drawCircle(color = Color(0xFF202227), radius = 8.dp.toPx(), center = Offset(cx + 11.dp.toPx(), cy - 2.dp.toPx()))

            // Eyes Happy closed arcs (drawn as small white dots)
            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(cx - 11.dp.toPx(), cy - 2.dp.toPx()))
            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(cx + 11.dp.toPx(), cy - 2.dp.toPx()))

            // Cheeks blush
            drawCircle(color = Color(0xFFFCA5A5).copy(alpha = 0.6f), radius = 4.dp.toPx(), center = Offset(cx - 18.dp.toPx(), cy + 6.dp.toPx()))
            drawCircle(color = Color(0xFFFCA5A5).copy(alpha = 0.6f), radius = 4.dp.toPx(), center = Offset(cx + 18.dp.toPx(), cy + 6.dp.toPx()))

            // Nose
            drawCircle(color = Color(0xFF202227), radius = 3.dp.toPx(), center = Offset(cx, cy + 4.dp.toPx()))

            // Open Singing Mouth
            drawCircle(color = Color(0xFFE11D48), radius = 4.5.dp.toPx(), center = Offset(cx, cy + 12.dp.toPx()))
        }
    }
}

@Composable
private fun PronunciationWordCard(
    word: PronunciationWordItem?,
    hasPrevious: Boolean,
    hasNext: Boolean,
    isPlayingNormal: Boolean,
    isPlayingSlow: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ColorCardDark)
            .padding(horizontal = 16.dp, vertical = 22.dp)
    ) {
        // Left Previous Arrow
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(34.dp)
                .clip(CircleShape)
                .background(ColorButtonDark)
                .clickable(
                    enabled = hasPrevious,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onPrevious
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Từ trước đó",
                tint = if (hasPrevious) Color.White else Color.White.copy(alpha = 0.25f),
                modifier = Modifier.size(16.dp)
            )
        }

        // Right Next Arrow
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(34.dp)
                .clip(CircleShape)
                .background(ColorButtonDark)
                .clickable(
                    enabled = hasNext,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNext
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Từ kế tiếp",
                tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.25f),
                modifier = Modifier.size(16.dp)
            )
        }

        // Center Character & Phonetics
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chinese Character
            Text(
                text = word?.hanzi ?: "进",
                fontSize = 52.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Pinyin
            Text(
                text = word?.pinyin ?: "jìn",
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFD1D5DB)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Meaning
            Text(
                text = word?.vietnameseMeaning ?: "tiến; tiến lên; tiến vào",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = ColorTextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Audio Speed Buttons Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Normal Speed Audio Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ColorButtonDark)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onPlayNormal
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_flashcard_speaker),
                        contentDescription = "Nghe phát âm chuẩn",
                        tint = if (isPlayingNormal) Color(0xFF38BDF8) else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Slower (Turtle) Audio Speed Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ColorButtonDark)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onPlaySlow
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_turtle),
                        contentDescription = "Nghe phát âm chậm",
                        tint = if (isPlayingSlow) Color(0xFF38BDF8) else Color(0xFFD1D5DB),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityScorersSection(
    scorers: List<CommunityScorerItem>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Community Button: "Xem người khác phát âm"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ColorCardSecondary)
                .clickable { /* View other learners pronunciation */ },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_community_chat),
                    contentDescription = "Community",
                    tint = Color(0xFFD1D5DB),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Xem người khác phát âm",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFE5E7EB)
                )
            }
        }

        // Horizontal Row of High Scorers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            scorers.forEach { scorer ->
                ScorerBadgeItem(scorer = scorer)
            }
        }
    }
}

@Composable
private fun ScorerBadgeItem(
    scorer: CommunityScorerItem
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ColorCardSecondary)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Avatar with Crown
            Box(
                modifier = Modifier.size(36.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (scorer.isPandaAvatar) Color(0xFF1E293B) else Color(0xFFFDE68A))
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (scorer.isPandaAvatar) {
                        Text(text = "🐼", fontSize = 18.sp)
                    } else {
                        Text(
                            text = scorer.name.take(1),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD97706)
                        )
                    }
                }

                // Crown Badge
                if (scorer.hasCrown) {
                    Text(
                        text = "👑",
                        fontSize = 12.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-3).dp, y = (-3).dp)
                    )
                }
            }

            // Name and 100.0 Score
            Column {
                Text(
                    text = scorer.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (scorer.isPandaAvatar) Color(0xFFE5E7EB) else Color(0xFFFDA4AF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = String.format("%.1f", scorer.score),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorGreenScore
                )
            }
        }
    }
}

@Composable
private fun BottomVoiceRecordingBar(
    isRecording: Boolean,
    feedbackMessage: String?,
    lastScore: Double?,
    recognizedText: String?,
    recognizedPinyin: String?,
    expectedPinyin: String?,
    onRecordClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (recognizedText != null) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(14.dp)).background(ColorCardSecondary)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("Bạn đã đọc: $recognizedText", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Pinyin nhận diện: ${recognizedPinyin.orEmpty()}", color = Color(0xFFFBBF24), fontSize = 13.sp)
                Text("Pinyin đúng: ${expectedPinyin.orEmpty()}", color = Color(0xFF86EFAC), fontSize = 13.sp)
            }
        }
        // Feedback message / Score Banner if present
        AnimatedVisibility(
            visible = feedbackMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = feedbackMessage.orEmpty(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isRecording) Color(0xFFFCA5A5) else ColorGreenScore,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Circular Record Button
        Box(
            modifier = Modifier
                .size(66.dp)
                .scale(if (isRecording) pulseScale else 1f)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    spotColor = if (isRecording) ColorRecordingRed.copy(alpha = 0.5f) else ColorAccentMic.copy(alpha = 0.5f)
                )
                .clip(CircleShape)
                .background(if (isRecording) ColorRecordingRed else ColorAccentMic)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onRecordClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Nhấn để phát âm và ghi âm",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Android / iOS Home Indicator
        Box(
            modifier = Modifier
                .size(width = 112.dp, height = 4.dp)
                .clip(CircleShape)
                .background(ColorHomeIndicator)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Pronunciation screen", widthDp = 393, heightDp = 852)
@Composable
private fun PronunciationScreenPreview() {
    PronunciationContent(
        uiState = PronunciationUiState(),
        onBack = {},
        onNavigateHistory = {},
        onPreviousWord = {},
        onNextWord = {},
        onPlayNormalAudio = {},
        onPlaySlowAudio = {},
        onToggleRecording = {}
    )
}
