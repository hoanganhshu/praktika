package com.example.praktika.presentation.screens.avatar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.praktika.core.theme.PraktikaColors
import com.example.praktika.core.theme.PraktikaTheme
import com.example.praktika.core.theme.PraktikaThemeAccessor

@Composable
fun AvatarTutorScreen(
    viewModel: AvatarTutorViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    AvatarTutorContent(
        state = state,
        onBack = onBack,
        onToggleMic = viewModel::toggleMic,
        onInputTextChange = viewModel::onInputTextChange,
        onSendMessage = viewModel::sendMessage
    )
}

@Composable
fun AvatarTutorContent(
    state: AvatarTutorUiState,
    onBack: () -> Unit,
    onToggleMic: () -> Unit,
    onInputTextChange: (String) -> Unit,
    onSendMessage: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state.isListening) 1.22f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryBackground)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${state.tutor.name} • Gia sư AI",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = if (state.isListening) "Đang lắng nghe bạn..." else "Đang nói...",
                    fontSize = 12.sp,
                    color = if (state.isListening) PraktikaColors.EmeraldSuccess else PraktikaColors.LavenderMain,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Avatar Video / Talking Head Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.card)
                .border(1.dp, colors.border, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(PraktikaColors.LavenderVeryLight)
                        .border(
                            width = 3.dp,
                            color = PraktikaColors.LavenderMain,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "👩‍💼", fontSize = 56.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Waveform indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(14, 24, 32, 20, 36, 18, 28, 14).forEach { h ->
                        val animHeight = if (state.isSpeaking) h.dp else 6.dp
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(animHeight)
                                .clip(RoundedCornerShape(2.dp))
                                .background(PraktikaColors.LavenderMain)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Transcript Bubbles
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                val isTutor = msg.sender == "tutor"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isTutor) Arrangement.Start else Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isTutor) 4.dp else 18.dp,
                                    bottomEnd = if (isTutor) 18.dp else 4.dp
                                )
                            )
                            .background(
                                if (isTutor) colors.card else PraktikaColors.LavenderMain
                            )
                            .border(
                                width = if (isTutor) 1.dp else 0.dp,
                                color = colors.border,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(14.dp)
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = if (isTutor) colors.textPrimary else Color.White
                        )
                    }
                }
            }
        }

        // Bottom Controls (Pulsing Mic, Text Input, Call End)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.card)
                .border(width = 0.5.dp, color = colors.border)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = state.inputText,
                    onValueChange = onInputTextChange,
                    placeholder = { Text("Gõ tin nhắn tiếng Anh...", fontSize = 13.5.sp, color = colors.textMuted) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colors.secondaryBackground,
                        unfocusedContainerColor = colors.secondaryBackground,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(PraktikaColors.LavenderMain)
                        .clickable { onSendMessage() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Gửi",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action row: End call & Main big Mic
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // End call
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PraktikaColors.RoseDanger.copy(alpha = 0.15f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "Kết thúc",
                        tint = PraktikaColors.RoseDanger,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Big Mic Button (Center Pulsing)
                Box(
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(68.dp)
                        .shadow(
                            elevation = 14.dp,
                            shape = CircleShape,
                            spotColor = PraktikaColors.LavenderMain.copy(alpha = 0.5f)
                        )
                        .clip(CircleShape)
                        .background(colors.ctaGradient)
                        .clickable { onToggleMic() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Nói",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Keyboard / Mode spacer
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.secondaryBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⌨️", fontSize = 20.sp)
                }
            }
        }
    }
}

@Preview(name = "Avatar Tutor Light", showBackground = true)
@Composable
fun AvatarTutorPreviewLight() {
    PraktikaTheme(darkTheme = false) {
        AvatarTutorContent(
            state = AvatarTutorUiState(),
            onBack = {},
            onToggleMic = {},
            onInputTextChange = {},
            onSendMessage = {}
        )
    }
}

@Preview(name = "Avatar Tutor Dark", showBackground = true)
@Composable
fun AvatarTutorPreviewDark() {
    PraktikaTheme(darkTheme = true) {
        AvatarTutorContent(
            state = AvatarTutorUiState(),
            onBack = {},
            onToggleMic = {},
            onInputTextChange = {},
            onSendMessage = {}
        )
    }
}
