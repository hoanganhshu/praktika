package com.example.praktika.presentation.screens.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.praktika.domain.model.PracticeModality
import com.example.praktika.domain.model.PracticeScenario
import com.example.praktika.domain.model.TopicCard
import com.example.praktika.domain.usecase.PracticeDashboardData

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    onStartConversation: () -> Unit,
    onNavigateToTutor: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToVocabulary: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    PracticeScreenContent(
        state = state,
        onTabSelected = { idx ->
            viewModel.onTabSelected(idx)
            when (idx) {
                1 -> onNavigateToVocabulary()
                3 -> onNavigateToProfile()
            }
        },
        onStartConversation = onStartConversation,
        onTopicClick = { onNavigateToTutor() }
    )
}

@Composable
fun PracticeScreenContent(
    state: PracticeUiState,
    onTabSelected: (Int) -> Unit,
    onStartConversation: () -> Unit,
    onTopicClick: (TopicCard) -> Unit
) {
    val colors = PraktikaThemeAccessor.colors
    val scrollState = rememberScrollState()
    val data = state.data ?: PracticeDashboardData(
        streakCount = 7,
        modalities = MockPraktikaDataSource.modalities,
        scenarios = MockPraktikaDataSource.scenarios,
        topicCards = MockPraktikaDataSource.topicCards
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 140.dp)
        ) {
            // Mock iOS Status Bar
            MockStatusBar()

            // Header Section: Title & Streak Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thực hành",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = colors.textPrimary,
                    letterSpacing = (-0.6).sp
                )

                // Streak Badge (water droplet 💧)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.secondaryBackground)
                        .border(1.dp, colors.border, RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(text = "💧", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${data.streakCount}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }

            // 4 Core Practice Modalities (Grid 2x2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val chunked = data.modalities.chunked(2)
                for (row in chunked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (modality in row) {
                            ModalityCard(
                                modality = modality,
                                modifier = Modifier.weight(1f),
                                onClick = onStartConversation
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Scenarios Section (Tình huống nhanh)
            Text(
                text = "Tình huống nhanh",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            val row1 = data.scenarios.take(3)
            val row2 = data.scenarios.drop(3)

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(row1) { scenario ->
                    ScenarioCard(scenario = scenario, onClick = onStartConversation)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(row2) { scenario ->
                    ScenarioCard(scenario = scenario, onClick = onStartConversation)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Topic Cards (Chủ đề học sâu: Lối sống, Nghệ thuật)
            Text(
                text = "Chủ đề học chuyên sâu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                for (topic in data.topicCards) {
                    TopicCardItem(topic = topic, onClick = { onTopicClick(topic) })
                }
            }
        }

        // Floating Action Button ("Bắt đầu trò chuyện tự do")
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 78.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(999.dp),
                    spotColor = PraktikaColors.LavenderMain.copy(alpha = 0.45f)
                )
                .clip(RoundedCornerShape(999.dp))
                .background(colors.ctaGradient)
                .clickable { onStartConversation() }
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Bắt đầu trò chuyện tự do",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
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

@Composable
fun MockStatusBar() {
    val colors = PraktikaThemeAccessor.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "9:45",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "5G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "63% 🔋", fontSize = 11.sp, color = colors.textSecondary)
        }
    }
}

@Composable
fun ModalityCard(
    modality: PracticeModality,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = modality.iconEmoji, fontSize = 24.sp)
                modality.badge?.let {
                    Text(
                        text = it,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PraktikaColors.LavenderMain,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(PraktikaColors.LavenderVeryLight)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = modality.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Text(
                text = modality.subtitle,
                fontSize = 11.5.sp,
                color = colors.textSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun ScenarioCard(
    scenario: PracticeScenario,
    onClick: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text = scenario.iconEmoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = scenario.title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = scenario.durationText, fontSize = 11.sp, color = colors.textMuted)
                Text(text = " • ", fontSize = 11.sp, color = colors.textMuted)
                Text(text = scenario.level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PraktikaColors.LavenderMain)
            }
        }
    }
}

@Composable
fun TopicCardItem(
    topic: TopicCard,
    onClick: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.category.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = PraktikaColors.LavenderMain,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "${topic.lessonCount} bài học",
                    fontSize = 12.sp,
                    color = colors.textMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = topic.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PraktikaColors.LavenderVeryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "👩‍🏫", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Gia sư: ${topic.tutorName} (${topic.accentTag})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Preview(name = "Practice Screen Light", showBackground = true)
@Composable
fun PracticeScreenPreviewLight() {
    PraktikaTheme(darkTheme = false) {
        PracticeScreenContent(
            state = PracticeUiState(),
            onTabSelected = {},
            onStartConversation = {},
            onTopicClick = {}
        )
    }
}

@Preview(name = "Practice Screen Dark", showBackground = true)
@Composable
fun PracticeScreenPreviewDark() {
    PraktikaTheme(darkTheme = true) {
        PracticeScreenContent(
            state = PracticeUiState(),
            onTabSelected = {},
            onStartConversation = {},
            onTopicClick = {}
        )
    }
}
