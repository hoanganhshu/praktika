package com.nanova.language.meliya.presentation.screens.wordofday

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.WordOfDay
import com.nanova.language.meliya.domain.usecase.GetWordOfDayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class WordOfDayViewModel @Inject constructor(getWordOfDay: GetWordOfDayUseCase) : ViewModel() {
    val word = getWordOfDay().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun WordOfDayScreen(onBack: () -> Unit, viewModel: WordOfDayViewModel = hiltViewModel()) {
    val word by viewModel.word.collectAsState()
    Column(Modifier.fillMaxSize().background(Color(0xFF0B0B0F)).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Text("Word of the day", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(28.dp))
        word?.let { WordCard(it) }
    }
}

@Composable
private fun WordCard(word: WordOfDay) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF7134F5), Color(0xFF33245F))))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(word.word, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text("${word.phonetic} · ${word.partOfSpeech}", color = Color.White.copy(.75f), fontSize = 14.sp)
            }
            Icon(Icons.Default.VolumeUp, "Pronounce", tint = Color.White, modifier = Modifier.clip(CircleShape).background(Color.White.copy(.14f)).padding(12.dp))
        }
        Text(word.meaning, color = Color(0xFFE4CEFF), fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(word.definition, color = Color.White.copy(.9f), fontSize = 15.sp, lineHeight = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text(word.example, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(word.exampleTranslation, color = Color.White.copy(.7f), fontSize = 14.sp)
    }
}
