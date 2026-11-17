package com.nanova.language.meliya.presentation.screens.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R

// Design tokens matching Stitch node db8c387d08be4f72a60010fd68dbd65e
private val AppDark = Color(0xFF0F0F12)
private val CardBg = Color(0xFF1E1E22)
private val CardBorderDefault = Color(0xFF2A2A30)
private val AccentPurple = Color(0xFF6C47FF)
private val ProgressTrack = Color(0xFF252529)
private val ProgressFill = Color(0xFF635BFF)
private val BadgeNewBg = Color(0x33635BFF)
private val BadgeNewText = Color(0xFF9B8CFF)
private val TargetPillBg = Color(0xFF2A2A30)
private val TargetPillText = Color(0xFFE0E0E6)
private val TextMuted = Color(0xFF9CA3AF)
private val TextLight = Color(0xFFD1D5DB)
private val CorrectGreen = Color(0xFF10B981)
private val IncorrectRed = Color(0xFFEF4444)

@Composable
fun FlashcardQuizRoute(
    onClose: () -> Unit = {},
    viewModel: FlashcardQuizViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    FlashcardQuizScreen(
        uiState = uiState,
        onClose = onClose,
        onSelectOption = viewModel::selectOption,
        onCheckAnswer = viewModel::checkAnswer,
        onNextQuestion = viewModel::nextQuestion
    )
}

@Composable
fun FlashcardQuizScreen(
    uiState: FlashcardQuizUiState,
    onClose: () -> Unit = {},
    onSelectOption: (String) -> Unit = {},
    onCheckAnswer: () -> Unit = {},
    onNextQuestion: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Top Navigation & Linear Progress Bar
        FlashcardQuizTopBar(
            progressPercent = uiState.progressPercent,
            onClose = onClose
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Question Title Card
        QuizQuestionBanner(
            targetWord = uiState.question.targetWord,
            isNew = uiState.question.isNew
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2x2 Picture Choice Grid
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val options = uiState.question.options
            val row1 = options.take(2)
            val row2 = options.drop(2).take(2)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row1.forEach { option ->
                    QuizOptionCard(
                        option = option,
                        isSelected = uiState.selectedOptionId == option.id,
                        isChecked = uiState.isChecked,
                        isCorrectTarget = option.id == uiState.question.correctOptionId,
                        onSelect = { onSelectOption(option.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row2.forEach { option ->
                    QuizOptionCard(
                        option = option,
                        isSelected = uiState.selectedOptionId == option.id,
                        isChecked = uiState.isChecked,
                        isCorrectTarget = option.id == uiState.question.correctOptionId,
                        onSelect = { onSelectOption(option.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Feedback banner when answer is checked
            AnimatedVisibility(
                visible = uiState.isChecked && uiState.feedbackMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val isSuccess = uiState.isAnswerCorrect == true
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSuccess) CorrectGreen.copy(alpha = 0.15f) else IncorrectRed.copy(alpha = 0.15f))
                        .border(
                            width = 1.dp,
                            color = if (isSuccess) CorrectGreen.copy(alpha = 0.4f) else IncorrectRed.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = uiState.feedbackMessage.orEmpty(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSuccess) CorrectGreen else IncorrectRed,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Bottom Primary Action Button ("Kiểm tra" / "Tiếp tục")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            val isChecked = uiState.isChecked
            val isEnabled = uiState.isCheckButtonEnabled

            Button(
                onClick = {
                    if (!isChecked) {
                        onCheckAnswer()
                    } else {
                        onNextQuestion()
                    }
                },
                enabled = isEnabled,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentPurple,
                    disabledContainerColor = Color(0xFF252529),
                    contentColor = Color.White,
                    disabledContentColor = Color(0xFF6B7280)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (!isChecked) "Kiểm tra" else "Tiếp tục",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                )
            }
        }

        // Bottom Home Indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(128.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            )
        }
    }
}

@Composable
private fun FlashcardQuizTopBar(
    progressPercent: Float,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Exit / Close button
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_close_x),
                contentDescription = "Đóng",
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }

        // Animated Linear Progress Bar
        val animatedProgress by animateFloatAsState(
            targetValue = progressPercent.coerceIn(0f, 1f),
            animationSpec = tween(350),
            label = "progress"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(ProgressTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    .background(ProgressFill)
            )
        }

        // More options button
        IconButton(
            onClick = { /* More options */ },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_more_vert),
                contentDescription = "Tùy chọn khác",
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun QuizQuestionBanner(
    targetWord: String,
    isNew: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isNew) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BadgeNewBg)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Mới",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BadgeNewText
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Từ nào có nghĩa là: \"",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TargetPillBg)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = targetWord,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TargetPillText
                    )
                }

                Text(
                    text = "\"",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun QuizOptionCard(
    option: QuizOption,
    isSelected: Boolean,
    isChecked: Boolean,
    isCorrectTarget: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isChecked && isCorrectTarget -> CorrectGreen
            isChecked && isSelected && !isCorrectTarget -> IncorrectRed
            isSelected -> AccentPurple
            else -> CardBorderDefault
        },
        animationSpec = tween(200),
        label = "borderColor"
    )

    val borderWidth = if (isSelected || (isChecked && isCorrectTarget)) 2.dp else 1.dp

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .background(CardBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSelect
            )
    ) {
        // Top 4:3 Aspect Ratio Image/Illustration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = option.iconRes),
                contentDescription = option.meaning,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom Meaning Label
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option.meaning,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) Color.White else TextLight,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp,
                maxLines = 2
            )
        }
    }
}
