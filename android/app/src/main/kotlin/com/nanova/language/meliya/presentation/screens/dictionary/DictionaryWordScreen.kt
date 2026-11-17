package com.nanova.language.meliya.presentation.screens.dictionary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.VocabularyItem
import com.nanova.language.meliya.domain.usecase.GetVocabularySurveyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DictionaryWordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val words: GetVocabularySurveyUseCase,
) : ViewModel() {
    private val wordId = savedStateHandle.get<String>("wordId").orEmpty()
    val word = words().map { list -> list.firstOrNull { it.id == wordId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun toggleSaved() {
        viewModelScope.launch { words.toggle(wordId) }
    }
}

@Composable
fun DictionaryWordScreen(
    onBack: () -> Unit,
    viewModel: DictionaryWordViewModel = hiltViewModel(),
) {
    val word by viewModel.word.collectAsState()
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = Color.White)
            }
            Text("Tra từ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        word?.let {
            DictionaryWordContent(it, viewModel::toggleSaved)
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Không tìm thấy từ", color = Color(0xFF92929D))
        }
    }
}

@Composable
private fun DictionaryWordContent(word: VocabularyItem, onToggleSaved: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF7641FA), Color(0xFF39236B))))
                .padding(22.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(word.word, color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Bold)
                    Text(word.phonetic, color = Color.White.copy(alpha = .78f), fontSize = 18.sp)
                }
                IconButton(onClick = onToggleSaved, modifier = Modifier.background(Color.White.copy(.13f), CircleShape)) {
                    Icon(
                        if (word.isSelected) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        "Lưu từ",
                        tint = Color.White,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(word.vietnameseMeaning, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        DictionaryInfoCard("Phát âm") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF7140F8)), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, "Nghe phát âm", tint = Color.White)
                }
                Column {
                    Text(word.phonetic, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Chạm để nghe phát âm chuẩn", color = Color(0xFF92929D), fontSize = 13.sp)
                }
            }
        }
        DictionaryInfoCard("Thông tin từ") {
            Text("Hán tự: ${word.word}", color = Color.White, fontSize = 15.sp)
            Text("Pinyin: ${word.phonetic}", color = Color.White, fontSize = 15.sp)
            Text("Nghĩa: ${word.vietnameseMeaning}", color = Color.White, fontSize = 15.sp)
        }
        DictionaryInfoCard("Ví dụ") {
            Text("Nội dung ví dụ và giải thích sẽ được lấy từ dữ liệu từ điển cho từ ${word.word}.", color = Color(0xFFD4D4DA), fontSize = 15.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun DictionaryInfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF17171B))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        content()
    }
}
