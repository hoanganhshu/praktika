package com.nanova.language.meliya.presentation.screens.vocabularydeck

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ExploreBg = Color.Black
private val ExploreCard = Color(0xFF17171B)
private val ExploreBorder = Color(0xFF2B2B31)
private val ExplorePurple = Color(0xFF7140F8)
private val ExploreMuted = Color(0xFF92929D)

private enum class WordSort { ORIGINAL, ALPHABETICAL, SAVED_FIRST }

@Composable
fun ExploreVocabularyDeckContent(
    uiState: VocabularyDeckUiState,
    onBack: () -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onWritingClick: () -> Unit,
    onPronunciationClick: () -> Unit,
    onFlashcardClick: () -> Unit,
    onReviewClick: () -> Unit,
    onAddWordClick: () -> Unit,
    onWordClick: (VocabularyDeckCardItem) -> Unit,
) {
    var sort by remember { mutableStateOf(WordSort.ORIGINAL) }
    var compactList by remember { mutableStateOf(true) }
    val cards = remember(uiState.cards, sort) {
        when (sort) {
            WordSort.ORIGINAL -> uiState.cards
            WordSort.ALPHABETICAL -> uiState.cards.sortedBy { it.pinyin.lowercase() }
            WordSort.SAVED_FIRST -> uiState.cards.sortedByDescending { it.isBookmarked }
        }
    }

    Column(Modifier.fillMaxSize().background(ExploreBg)) {
        ExploreHeader(uiState.title, uiState.emoji, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "Luyện tập",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PracticeShortcut("Tập viết", Icons.Default.Edit, onWritingClick, Modifier.weight(1f))
                    PracticeShortcut("Phát âm", Icons.AutoMirrored.Filled.VolumeUp, onPronunciationClick, Modifier.weight(1f))
                    PracticeShortcut("Flashcard", Icons.Default.Style, onFlashcardClick, Modifier.weight(1f))
                    PracticeShortcut("Ôn tập", Icons.Default.Refresh, onReviewClick, Modifier.weight(1f))
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Danh sách từ", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("${cards.size} từ trong bộ này", color = ExploreMuted, fontSize = 13.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoundTool(Icons.Default.Add, "Thêm từ", onAddWordClick)
                        RoundTool(Icons.Default.SortByAlpha, "Sắp xếp") {
                            sort = when (sort) {
                                WordSort.ORIGINAL -> WordSort.ALPHABETICAL
                                WordSort.ALPHABETICAL -> WordSort.SAVED_FIRST
                                WordSort.SAVED_FIRST -> WordSort.ORIGINAL
                            }
                        }
                        RoundTool(
                            if (compactList) Icons.Default.GridView else Icons.Default.ViewList,
                            "Kiểu hiển thị",
                        ) { compactList = !compactList }
                    }
                }
            }
            items(cards, key = { it.id }) { card ->
                VocabularyListRow(
                    card = card,
                    expanded = !compactList,
                    onClick = { onWordClick(card) },
                    onBookmark = { onBookmarkToggle(card.id) },
                )
            }
        }
    }
}

@Composable
private fun ExploreHeader(title: String, emoji: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(ExploreCard).clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = Color.White)
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Khám phá và luyện tập từ vựng", color = ExploreMuted, fontSize = 13.sp)
        }
        Text(emoji, fontSize = 25.sp)
    }
}

@Composable
private fun PracticeShortcut(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(ExploreCard)
            .border(1.dp, ExploreBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(ExplorePurple.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
            Icon(icon, title, tint = Color(0xFFB69BFF), modifier = Modifier.size(21.dp))
        }
        Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun RoundTool(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(ExploreCard)
            .border(1.dp, ExploreBorder, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun VocabularyListRow(
    card: VocabularyDeckCardItem,
    expanded: Boolean,
    onClick: () -> Unit,
    onBookmark: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(ExploreCard)
            .border(1.dp, ExploreBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (expanded) 17.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(if (expanded) 58.dp else 48.dp).clip(RoundedCornerShape(15.dp))
                .background(ExplorePurple.copy(alpha = .16f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(card.word, color = Color.White, fontSize = if (expanded) 24.sp else 21.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(card.pinyin, color = Color(0xFFB69BFF), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(card.meaning, color = Color.White.copy(alpha = .86f), fontSize = 14.sp)
            if (expanded) Text("Chạm để mở tra từ", color = ExploreMuted, fontSize = 11.sp)
        }
        Icon(
            if (card.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            "Lưu từ",
            tint = if (card.isBookmarked) Color(0xFFB69BFF) else ExploreMuted,
            modifier = Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onBookmark).padding(7.dp),
        )
    }
}
