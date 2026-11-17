package com.nanova.language.meliya.presentation.screens.pronunciation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.GetVocabularyDeckUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PronunciationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeck: GetVocabularyDeckUseCase?
) : ViewModel() {

    constructor() : this(SavedStateHandle(), null)

    private val _uiState = MutableStateFlow(PronunciationUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val deckId = savedStateHandle.get<String>("deckId") ?: "topic_fitness"
        viewModelScope.launch {
            getDeck?.invoke(deckId)?.collect { deck ->
                if (deck != null) {
                    _uiState.update { state ->
                        state.copy(
                            words = deck.words.map { word ->
                                PronunciationWordItem(word.id, word.word, word.phonetic, word.vietnameseMeaning)
                            },
                            currentIndex = 0,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun nextWord() {
        _uiState.update { state ->
            if (state.hasNext) {
                state.copy(
                    currentIndex = state.currentIndex + 1,
                    lastRecordedScore = null,
                    feedbackMessage = null,
                    recognizedText = null,
                    recognizedPinyin = null
                )
            } else state
        }
    }

    fun previousWord() {
        _uiState.update { state ->
            if (state.hasPrevious) {
                state.copy(
                    currentIndex = state.currentIndex - 1,
                    lastRecordedScore = null,
                    feedbackMessage = null,
                    recognizedText = null,
                    recognizedPinyin = null
                )
            } else state
        }
    }

    fun playNormalAudio() {
        _uiState.update { it.copy(isPlayingNormalAudio = true, isPlayingSlowAudio = false) }
        viewModelScope.launch {
            delay(1200)
            _uiState.update { it.copy(isPlayingNormalAudio = false) }
        }
    }

    fun playSlowAudio() {
        _uiState.update { it.copy(isPlayingSlowAudio = true, isPlayingNormalAudio = false) }
        viewModelScope.launch {
            delay(1800)
            _uiState.update { it.copy(isPlayingSlowAudio = false) }
        }
    }

    fun toggleRecording() {
        if (_uiState.value.isRecording) {
            stopRecording()
        } else {
            startRecording()
        }
    }

    fun startRecording() {
        _uiState.update { it.copy(isRecording = true, feedbackMessage = "Đang lắng nghe...") }
    }

    fun stopRecording() {
        _uiState.update { it.copy(isRecording = false, feedbackMessage = "Đang phân tích phát âm...") }
    }

    fun onRecognitionResult(transcript: String) {
        val spoken = transcript.trim()
        val current = _uiState.value.currentWord
        val recognizedWord = _uiState.value.words.firstOrNull {
            it.hanzi == spoken || spoken.contains(it.hanzi) || it.hanzi.contains(spoken)
        }
        val exact = current != null && (spoken == current.hanzi || spoken.contains(current.hanzi))
        val score = if (exact) 100.0 else if (recognizedWord != null) 45.0 else 20.0
        _uiState.update {
            it.copy(
                isRecording = false,
                recognizedText = spoken,
                recognizedPinyin = recognizedWord?.pinyin ?: "Chưa xác định được pinyin",
                lastRecordedScore = score,
                feedbackMessage = if (exact) "Phát âm đúng" else "Chưa khớp, hãy so sánh pinyin bên dưới"
            )
        }
    }

    fun onRecognitionError(message: String) {
        _uiState.update { it.copy(isRecording = false, feedbackMessage = message) }
    }
}
