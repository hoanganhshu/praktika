package com.example.praktika.presentation.screens.profile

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.praktika.core.designsystem.PraktikaBottomNav
import com.example.praktika.core.theme.PraktikaColors
import com.example.praktika.core.theme.PraktikaTheme
import com.example.praktika.core.theme.PraktikaThemeAccessor
import com.example.praktika.data.datasource.MockPraktikaDataSource
import com.example.praktika.domain.model.UserProfile

@Composable
fun UserProfileScreen(
    viewModel: UserProfileViewModel,
    onNavigateToPractice: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToTutor: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    UserProfileContent(
        state = state,
        onTabSelected = { idx ->
            viewModel.onTabSelected(idx)
            if (idx == 0) onNavigateToPractice()
        },
        onNavigateToPremium = onNavigateToPremium,
        onNavigateToTutor = onNavigateToTutor
    )
}

@Composable
fun UserProfileContent(
    state: UserProfileUiState,
    onTabSelected: (Int) -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToTutor: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors
    val scrollState = rememberScrollState()
    val profile = state.userProfile ?: MockPraktikaDataSource.defaultUserProfile

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp)
        ) {
            // User Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(PraktikaColors.LavenderVeryLight)
                            .border(2.dp, PraktikaColors.LavenderMain, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👨‍🎓", fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = profile.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Trình độ: ${profile.level}",
                            fontSize = 13.sp,
                            color = PraktikaColors.LavenderMain,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.secondaryBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Cài đặt",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Streak Card (💧 7 ngày liên tiếp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Chuỗi ngày học liên tiếp",
                                fontSize = 13.sp,
                                color = colors.textSecondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "💧", fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${profile.streakDays} Ngày",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = colors.textPrimary
                                )
                            }
                        }

                        Text(
                            text = "Mục tiêu: 14 ngày",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PraktikaColors.LavenderMain,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(PraktikaColors.LavenderVeryLight)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 7-day mini tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
                        days.forEachIndexed { i, d ->
                            val active = i < profile.streakDays
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) PraktikaColors.LavenderMain else colors.secondaryBackground
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (active) "✓" else "",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = d,
                                    fontSize = 11.sp,
                                    color = if (active) colors.textPrimary else colors.textMuted
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tutor Card ("Gia sư của tôi")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    .clickable { onNavigateToTutor() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(PraktikaColors.LavenderVeryLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👩‍💼", fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gia sư đồng hành",
                            fontSize = 11.5.sp,
                            color = colors.textMuted,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = profile.currentTutor.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = profile.currentTutor.accent,
                            fontSize = 12.sp,
                            color = PraktikaColors.LavenderMain,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stats Card (Completed Lessons & Vocab)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(text = "📚", fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${profile.rememberedWords}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Từ vựng đã nhớ",
                            fontSize = 11.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(text = "⏱️", fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${profile.conversationMinutes}'",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Thời gian luyện nói",
                            fontSize = 11.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Upgrade Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.ctaGradient)
                    .clickable { onNavigateToPremium() }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nâng cấp Praktika Pro 👑",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Luyện nói AI không giới hạn thời gian & sửa lỗi chuyên sâu",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // Bottom Navigation Bar
        PraktikaBottomNav(
            selectedIndex = state.selectedNavIndex,
            onTabSelected = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Preview(name = "User Profile Light", showBackground = true)
@Composable
fun UserProfilePreviewLight() {
    PraktikaTheme(darkTheme = false) {
        UserProfileContent(
            state = UserProfileUiState(),
            onTabSelected = {},
            onNavigateToPremium = {},
            onNavigateToTutor = {}
        )
    }
}

@Preview(name = "User Profile Dark", showBackground = true)
@Composable
fun UserProfilePreviewDark() {
    PraktikaTheme(darkTheme = true) {
        UserProfileContent(
            state = UserProfileUiState(),
            onTabSelected = {},
            onNavigateToPremium = {},
            onNavigateToTutor = {}
        )
    }
}
