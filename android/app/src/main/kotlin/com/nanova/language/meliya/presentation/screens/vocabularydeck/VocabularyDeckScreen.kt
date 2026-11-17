package com.nanova.language.meliya.presentation.screens.vocabularydeck

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R

// Color Tokens matching Stitch Screen Spec (Node: 80c4e74ac3f4450287cd201b8deaf1d0)
private val ColorAppBg = Color(0xFF000000)
private val ColorCardBg = Color(0xFF161617)
private val ColorStatsBg = Color(0xFF151516)
private val ColorStatsBorder = Color(0xFF232326)
private val ColorCardBorder = Color(0xFF232326)
private val ColorBtnBg = Color(0xFF211736)
private val ColorBtnBorder = Color(0x4D581C87)
private val ColorBtnText = Color(0xFFC4B5FD)
private val ColorAccentPurple = Color(0xFFA78BFA)
private val ColorTextSubtle = Color(0xFF8E8E93)
private val ColorIconCircle = Color(0xFF1C1C1E)
private val ColorBookmarkCircle = Color(0xFF26262A)
private val ColorStatDivider = Color(0xFF27272A)
private val ColorHomeIndicator = Color(0x33FFFFFF)

@Composable
fun VocabularyDeckScreen(
    deckId: String = "topic_fitness",
    onBack: () -> Unit,
    onNavigatePronunciation: (String) -> Unit = {},
    onNavigateHandwriting: (String) -> Unit = {},
    onNavigateFlashcard: (String) -> Unit = {},
    onNavigateReview: (String) -> Unit = {},
    onNavigateWordLookup: (String) -> Unit = {},
    viewModel: VocabularyDeckViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ExploreVocabularyDeckContent(
        uiState = uiState,
        onBack = onBack,
        onBookmarkToggle = { viewModel.toggleBookmark(it) },
        onWritingClick = { onNavigateHandwriting(deckId) },
        onPronunciationClick = { onNavigatePronunciation(deckId) },
        onFlashcardClick = { onNavigateFlashcard(deckId) },
        onReviewClick = { onNavigateReview(deckId) },
        onAddWordClick = {},
        onWordClick = { onNavigateWordLookup(it.id) },
    )
}

@Composable
fun VocabularyDeckContent(
    uiState: VocabularyDeckUiState,
    onBack: () -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onAddCollectionToggle: () -> Unit,
    onCardClick: (VocabularyDeckCardItem) -> Unit = {},
    onOptionsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAppBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Top Navigation Bar
            TopDeckNavigationBar(
                title = uiState.title,
                emoji = uiState.emoji,
                onBack = onBack,
                onOptionsClick = onOptionsClick
            )

            // 2. Scrollable Grid: Stats Summary + Vocabulary Cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Stats Card spanning both columns
                item(span = { GridItemSpan(2) }) {
                    StatsSummaryCard(
                        notStudiedCount = uiState.notStudiedCount,
                        learningCount = uiState.learningCount,
                        masteredCount = uiState.masteredCount
                    )
                }

                // Vocabulary Card Items
                items(uiState.cards, key = { it.id }) { card ->
                    DeckWordCard(
                        card = card,
                        onBookmarkClick = { onBookmarkToggle(card.id) },
                        onCardClick = { onCardClick(card) }
                    )
                }
            }
        }

        // 3. Fixed Bottom Sticky Action Container
        BottomActionPanel(
            isAdded = uiState.isAddedToCollections,
            onActionClick = onAddCollectionToggle,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun TopDeckNavigationBar(
    title: String,
    emoji: String,
    onBack: () -> Unit,
    onOptionsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ColorIconCircle)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Go back",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Page Title with Emoji
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.3).sp
            )
            Text(
                text = emoji,
                fontSize = 20.sp
            )
        }

        // More Options Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ColorIconCircle)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOptionsClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MoreHoriz,
                contentDescription = "More options",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun StatsSummaryCard(
    notStudiedCount: Int,
    learningCount: Int,
    masteredCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ColorStatsBg)
            .border(1.dp, ColorStatsBorder.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
            .padding(vertical = 16.dp, horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Not Studied Metric
            StatItem(
                count = notStudiedCount,
                label = "Not studied",
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_deck_cards),
                        contentDescription = "Not studied icon",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )

            // Divider 1
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(ColorStatDivider)
            )

            // Learning Metric
            StatItem(
                count = learningCount,
                label = "Learning",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Learning icon",
                        tint = Color(0xFFEAB308),
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )

            // Divider 2
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(ColorStatDivider)
            )

            // Mastered Metric
            StatItem(
                count = masteredCount,
                label = "Mastered",
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_grad_cap),
                        contentDescription = "Mastered icon",
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatItem(
    count: Int,
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon()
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
            fontWeight = FontWeight.Medium,
            color = ColorTextSubtle
        )
    }
}

@Composable
private fun DeckWordCard(
    card: VocabularyDeckCardItem,
    onBookmarkClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(ColorCardBg)
            .border(1.dp, ColorCardBorder.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCardClick
            )
            .padding(14.dp)
    ) {
        // Bookmark Button (Top Right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(32.dp)
                .clip(CircleShape)
                .background(ColorBookmarkCircle)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBookmarkClick
                ),
            contentAlignment = Alignment.Center
        ) {
            if (card.isBookmarked) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Bookmarked",
                    tint = ColorAccentPurple,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_flashcard_bookmark),
                    contentDescription = "Bookmark word",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // Center Word Information
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = card.word,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = card.meaning,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = ColorTextSubtle,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BottomActionPanel(
    isAdded: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        ColorAppBg.copy(alpha = 0.92f),
                        ColorAppBg
                    )
                )
            )
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Action Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(CircleShape)
                .background(ColorBtnBg)
                .border(1.dp, ColorBtnBorder, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onActionClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = "Collection status",
                    tint = ColorBtnText,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isAdded) "Added to my collections" else "Add to my collections",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorBtnText,
                    letterSpacing = 0.3.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Vocabulary deck", widthDp = 393, heightDp = 852)
@Composable
private fun VocabularyDeckPreview() {
    VocabularyDeckContent(
        uiState = VocabularyDeckUiState(),
        onBack = {},
        onBookmarkToggle = {},
        onAddCollectionToggle = {}
    )
}
