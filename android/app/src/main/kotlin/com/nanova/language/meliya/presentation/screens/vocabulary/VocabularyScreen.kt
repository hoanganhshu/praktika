package com.nanova.language.meliya.presentation.screens.vocabulary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.designsystem.PraktikaBottomNav

// Color Tokens matching Stitch Screen Spec:
private val ColorAppDark = Color(0xFF000000)
private val ColorCardDark = Color(0xFF1E1E22)
private val ColorCardDepth1 = Color(0xFF1C1C20)
private val ColorCardDepth2 = Color(0xFF161619)
private val ColorExploreCardBg = Color(0xFF202024)
private val ColorAccentPurple = Color(0xFF6A47FD)
private val ColorDivider = Color(0xFF2D2D33)
private val ColorSubText = Color(0xFF8E8E93)
private val ColorLevelBadgeBg = Color(0xFF1C537B)
private val ColorLevelBadgeText = Color(0xFF55BCFF)
private val ColorHomeBar = Color(0x33FFFFFF)

@Composable
fun VocabularyScreen(
    onBack: () -> Unit = {},
    onNavigateFlashcard: () -> Unit = {},
    onNavigateWordOfDay: () -> Unit = onNavigateFlashcard,
    onNavigatePractice: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    onNavigateLearn: () -> Unit = {},
    onTopicDeckClick: (String) -> Unit = {},
    showBottomBar: Boolean = false,
    viewModel: VocabularyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    VocabularyContent(
        uiState = uiState,
        onNavigateFlashcard = onNavigateFlashcard,
        onNavigateWordOfDay = onNavigateWordOfDay,
        onToggleTopicAdded = { viewModel.toggleTopicAdded(it) },
        onTopicClick = onTopicDeckClick,
        showBottomBar = showBottomBar,
        onTabSelected = { index ->
            viewModel.selectTab(index)
            when (index) {
                0 -> onNavigateLearn()
                1 -> onNavigatePractice()
                2 -> { /* Current screen */ }
                3 -> onNavigateProfile()
            }
        }
    )
}

@Composable
fun VocabularyContent(
    uiState: VocabularyUiState,
    onNavigateFlashcard: () -> Unit,
    onNavigateWordOfDay: () -> Unit,
    onToggleTopicAdded: (String) -> Unit,
    onTopicClick: (String) -> Unit = {},
    showBottomBar: Boolean = false,
    onTabSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAppDark)
            .statusBarsPadding()
    ) {
        // Main Scrollable Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header: Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.title,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            }

            // Word of the Day Banner Card
            WordOfTheDayBanner(
                word = uiState.wordOfDay?.word.orEmpty(),
                onClick = onNavigateWordOfDay
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Cards for Today Study Deck Widget (with 3D Stack Depth)
            TodayCardsDeckWidget(
                totalCount = uiState.totalCardsForToday,
                notStudiedCount = uiState.notStudiedCount,
                learningCount = uiState.learningCount,
                masteredCount = uiState.masteredCount,
                onStudyClick = onNavigateFlashcard
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Explore Section
            ExploreSection(
                topics = uiState.exploreTopics,
                onTopicToggle = onToggleTopicAdded,
                onTopicClick = onTopicClick
            )

            Spacer(modifier = Modifier.height(20.dp))

        }

        // Optional Bottom Navigation Bar
        if (showBottomBar) {
            PraktikaBottomNav(
                selectedIndex = uiState.selectedTab,
                onTabSelected = onTabSelected
            )
        }
    }
}

@Composable
private fun WordOfTheDayBanner(
    word: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = Color(0x4D6A47FD))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF6A47FD),
                        Color(0xFF7B54FD),
                        Color(0xFFB077FE)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Artistic Translucent Watermark Character
        Text(
            text = "文",
            fontSize = 115.sp,
            fontWeight = FontWeight.Black,
            color = Color.White.copy(alpha = 0.15f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-30).dp, y = 28.dp)
                .rotate(6f)
                .scale(1.15f)
        )

        // Card Content
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Word of the day",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.75f),
                    letterSpacing = 0.3.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = word,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            }

            // Circular Chevron Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open word of the day",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TodayCardsDeckWidget(
    totalCount: Int,
    notStudiedCount: Int,
    learningCount: Int,
    masteredCount: Int,
    onStudyClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Stacked Card Depth Illusion (Layers behind main card)
        // Layer 2 (Furthest back)
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .fillMaxWidth(0.72f)
                .height(40.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(ColorCardDepth2)
        )

        // Layer 1 (Middle)
        Box(
            modifier = Modifier
                .offset(y = (-7).dp)
                .fillMaxWidth(0.88f)
                .height(48.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(ColorCardDepth1)
        )

        // Main Card Surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(ColorCardDark)
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(30.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Big Counter Display
                Text(
                    text = "$totalCount",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 56.sp
                )
                Text(
                    text = "Cards for today",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorSubText,
                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                )

                // Metric Badges Row (3 columns divided by ColorDivider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetricColumn(
                        emoji = "🗂️",
                        count = notStudiedCount,
                        label = "Not studied",
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(ColorDivider)
                    )

                    MetricColumn(
                        emoji = "🕒",
                        count = learningCount,
                        label = "Learning",
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(ColorDivider)
                    )

                    MetricColumn(
                        emoji = "🎓",
                        count = masteredCount,
                        label = "Mastered",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Study Action Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(10.dp, CircleShape, spotColor = Color(0x666A47FD))
                        .clip(CircleShape)
                        .background(ColorAccentPurple)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onStudyClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_open_book),
                            contentDescription = "Study icon",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Study",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(
    emoji: String,
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, fontSize = 14.sp)
            Text(
                text = "$count",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = ColorSubText
        )
    }
}


@Composable
private fun ExploreSection(
    topics: List<ExploreTopicItem>,
    onTopicToggle: (String) -> Unit,
    onTopicClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Explore",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.3).sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.clickable { /* View all topics */ }
            ) {
                Text(
                    text = "All",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorSubText
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "View all explore topics",
                    tint = ColorSubText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 2-Card Horizontal Row (first 2 topics from list)
        val displayTopics = topics.take(2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            displayTopics.forEach { topic ->
                ExploreCard(
                    topic = topic,
                    onToggle = { onTopicToggle(topic.id) },
                    onClick = { onTopicClick(topic.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ExploreCard(
    topic: ExploreTopicItem,
    onToggle: () -> Unit,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(184.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(ColorExploreCardBg)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Emoji Visual + Circular Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = topic.iconEmoji,
                    fontSize = 36.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (topic.isAdded) ColorAccentPurple else Color(0xFF2E2E34))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggle
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (topic.isAdded) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = "Add topic deck",
                        tint = if (topic.isAdded) Color.White else Color(0xFFA6A6AA),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Bottom Column: Title & Stats Row
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = topic.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${topic.cardCount} cards",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = ColorSubText
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ColorLevelBadgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = topic.levelBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorLevelBadgeText,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }
    }
}
