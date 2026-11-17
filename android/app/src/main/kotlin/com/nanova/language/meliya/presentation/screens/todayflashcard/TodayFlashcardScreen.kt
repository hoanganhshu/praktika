package com.nanova.language.meliya.presentation.screens.todayflashcard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R
import kotlinx.coroutines.launch
import kotlin.math.abs

// Color Tokens matching Stitch Screen Spec (Node: 55e42e6780a8431f8c88c7069961f96c)
private val ColorAppBg = Color(0xFF000000)
private val ColorCardBg = Color(0xFF232326)
private val ColorCardLayer1 = Color(0xFF1C1C1F)
private val ColorCardLayer2 = Color(0xFF141416)
private val ColorSubText = Color(0xFF7B7B80)
private val ColorPhonetic = Color(0xFF8F9096)
private val ColorBtnBg = Color(0xFF1F1F22)
private val ColorBtnInside = Color(0x14FFFFFF) // rgba(255, 255, 255, 0.08)
private val ColorActiveBookmark = Color(0xFFFBBF24)
private val ColorActiveSpeaker = Color(0xFF38BDF8)
private val ColorHomeIndicator = Color(0x4DFFFFFF) // rgba(255, 255, 255, 0.3)

@Composable
fun TodayFlashcardScreen(
    onBack: () -> Unit,
    viewModel: TodayFlashcardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    TodayFlashcardContent(
        uiState = uiState,
        onClose = onBack,
        onUndo = { viewModel.undoCard() },
        onCardTap = { viewModel.toggleCardTap() },
        onBookmarkToggle = { viewModel.toggleBookmark() },
        onPlayAudio = { viewModel.playPronunciation() },
        onNextCard = { viewModel.nextCard() }
    )
}

@Composable
fun TodayFlashcardContent(
    uiState: TodayFlashcardUiState,
    onClose: () -> Unit,
    onUndo: () -> Unit,
    onCardTap: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onPlayAudio: () -> Unit,
    onNextCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAppBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Navigation Bar
            TodayFlashcardTopBar(
                title = uiState.title,
                remainingCards = uiState.remainingCardsCount,
                canUndo = uiState.canUndo,
                onClose = onClose,
                onUndo = onUndo
            )

            // 2. Physical 3D Stacked Card Deck
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                TodayFlashcardDeck(
                    cards = uiState.cards,
                    currentIndex = uiState.currentIndex,
                    isDefinitionRevealed = uiState.isDefinitionRevealed,
                    isSpeaking = uiState.isSpeaking,
                    onCardTap = onCardTap,
                    onBookmarkToggle = onBookmarkToggle,
                    onPlayAudio = onPlayAudio,
                    onSwipe = onNextCard
                )
            }

            // 3. Optional Bottom Next Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // If definition is revealed, offer Next Card action
                if (uiState.isDefinitionRevealed && uiState.currentIndex < uiState.cards.lastIndex) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ColorBtnBg)
                            .clickable(onClick = onNextCard)
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Next card →",
                            fontSize = 14.sp,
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
private fun TodayFlashcardTopBar(
    title: String,
    remainingCards: Int,
    canUndo: Boolean,
    onClose: () -> Unit,
    onUndo: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Close Button (Left)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ColorBtnBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close cards",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        // Center Title & Status
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.2).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$remainingCards cards left",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = ColorSubText
            )
        }

        // Undo Button (Right)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ColorBtnBg)
                .clickable(
                    enabled = canUndo,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onUndo
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_undo_deck),
                contentDescription = "Undo card",
                tint = if (canUndo) Color.White else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TodayFlashcardDeck(
    cards: List<TodayFlashcardItem>,
    currentIndex: Int,
    isDefinitionRevealed: Boolean,
    isSpeaking: Boolean,
    onCardTap: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onPlayAudio: () -> Unit,
    onSwipe: () -> Unit
) {
    val card = cards.getOrNull(currentIndex)
    val nextCard = cards.getOrNull(currentIndex + 1)
    val thirdCard = cards.getOrNull(currentIndex + 2)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val dragX = remember(card?.id) { Animatable(0f) }
    val swipeThreshold = screenWidthPx * 0.28f
    val scaleAnim by animateFloatAsState(
        targetValue = if (isSpeaking) 1.02f else 1.0f,
        label = "deckScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(520.dp)
            .scale(scaleAnim),
        contentAlignment = Alignment.Center
    ) {
        thirdCard?.let {
            FlashcardSurface(
                card = it,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = 0.88f; scaleY = 0.88f; translationY = 30.dp.toPx() },
                background = ColorCardLayer2,
                showActions = false
            )
        }

        nextCard?.let {
            val revealProgress = (abs(dragX.value) / swipeThreshold).coerceIn(0f, 1f)
            FlashcardSurface(
                card = it,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 0.94f + (0.06f * revealProgress)
                        scaleX = scale
                        scaleY = scale
                        translationY = (16f * (1f - revealProgress)).dp.toPx()
                    },
                background = ColorCardLayer1,
                showActions = false
            )
        }

        // Active Top Flashcard (100% width, #232326, rounded 44dp, deep shadow)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = dragX.value
                    rotationZ = dragX.value / 45f
                    alpha = 1f - (abs(dragX.value) / (screenWidthPx * 1.5f)).coerceIn(0f, 0.35f)
                }
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(44.dp),
                    spotColor = Color.Black.copy(alpha = 0.85f)
                )
                .clip(RoundedCornerShape(44.dp))
                .background(ColorCardBg)
                .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(44.dp))
                .pointerInput(card?.id) {
                    detectDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (abs(dragX.value) >= swipeThreshold && card != null) {
                                    val target = if (dragX.value > 0) screenWidthPx * 1.6f else -screenWidthPx * 1.6f
                                    dragX.animateTo(target, tween(220))
                                    onSwipe()
                                    dragX.snapTo(0f)
                                } else {
                                    dragX.animateTo(0f, tween(180))
                                }
                            }
                        },
                        onDragCancel = { scope.launch { dragX.animateTo(0f, tween(180)) } },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch { dragX.snapTo(dragX.value + dragAmount.x) }
                        }
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCardTap
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Card Header Row: Bookmark (Left) + Audio Speaker (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bookmark Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ColorBtnInside)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onBookmarkToggle
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (card?.isBookmarked == true) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Bookmarked",
                                tint = ColorActiveBookmark,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_flashcard_bookmark),
                                contentDescription = "Bookmark card",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Audio Pronunciation Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ColorBtnInside)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onPlayAudio
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_flashcard_speaker),
                            contentDescription = "Listen to pronunciation",
                            tint = if (isSpeaking) ColorActiveSpeaker else Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Central Vocabulary Word & Phonetics
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-12).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Chinese Characters (e.g. 觉得)
                    Text(
                        text = card?.word.orEmpty(),
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pronunciation IPA (e.g. /tɕyɛ̌ tɤ/)
                    Text(
                        text = card?.phonetic.orEmpty(),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Normal,
                        color = ColorPhonetic,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.Center
                    )

                    // Definition & Vietnamese Meaning revealed on tap
                    AnimatedVisibility(
                        visible = isDefinitionRevealed,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = card?.vietnameseMeaning.orEmpty(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFC4B5FD),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = card?.definition.orEmpty(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF9E9EA4),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Empty footer space inside card to preserve optical center
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                )
            }
        }
    }
}

@Composable
private fun FlashcardSurface(
    card: TodayFlashcardItem,
    modifier: Modifier,
    background: Color,
    showActions: Boolean
) {
    Box(
        modifier = modifier
            .shadow(18.dp, RoundedCornerShape(44.dp), spotColor = Color.Black.copy(alpha = 0.7f))
            .clip(RoundedCornerShape(44.dp))
            .background(background)
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(44.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(card.word, color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(card.phonetic, color = ColorPhonetic, fontSize = 18.sp)
        }
        if (showActions) Unit
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Cards for today", widthDp = 393, heightDp = 852)
@Composable
private fun TodayFlashcardScreenPreview() {
    TodayFlashcardContent(
        uiState = TodayFlashcardUiState(),
        onClose = {},
        onUndo = {},
        onCardTap = {},
        onBookmarkToggle = {},
        onPlayAudio = {},
        onNextCard = {}
    )
}
