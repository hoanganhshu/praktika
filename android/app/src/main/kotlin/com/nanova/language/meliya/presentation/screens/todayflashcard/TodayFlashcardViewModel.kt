package com.nanova.language.meliya.presentation.screens.todayflashcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.GetTodayFlashcardsUseCase
import com.nanova.language.meliya.domain.usecase.ToggleFlashcardBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodayFlashcardViewModel @Inject constructor(
    private val getTodayCards: GetTodayFlashcardsUseCase,
    private val toggleBookmarkUseCase: ToggleFlashcardBookmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayFlashcardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadCards()
    }

    private fun loadCards() {
        viewModelScope.launch {
            try {
                getTodayCards().collect { domainCards ->
                    val mapped = domainCards.map {
                            TodayFlashcardItem(
                                id = it.id,
                                word = it.word,
                                phonetic = it.phonetic,
                                definition = it.definition,
                                vietnameseMeaning = it.vietnameseMeaning,
                                isBookmarked = it.isBookmarked
                            )
                        }
                    _uiState.update { current ->
                        current.copy(
                            cards = mapped,
                            currentIndex = current.currentIndex.coerceAtMost((mapped.size - 1).coerceAtLeast(0)),
                            isDefinitionRevealed = false,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(cards = emptyList(), currentIndex = 0, isLoading = false, errorMessage = error.message)
                }
            }
        }
    }

    fun toggleCardTap() {
        _uiState.update { it.copy(isDefinitionRevealed = !it.isDefinitionRevealed) }
    }

    fun toggleBookmark() {
        val currentCard = _uiState.value.currentCard ?: return
        viewModelScope.launch {
            try {
                toggleBookmarkUseCase(currentCard.id)
            } catch (_: Exception) {
                // local update
            }
        }
        _uiState.update { state ->
            val updatedCards = state.cards.mapIndexed { idx, card ->
                if (idx == state.currentIndex) card.copy(isBookmarked = !card.isBookmarked) else card
            }
            state.copy(cards = updatedCards)
        }
    }

    fun playPronunciation() {
        _uiState.update { it.copy(isSpeaking = true) }
        viewModelScope.launch {
            delay(1000)
            _uiState.update { it.copy(isSpeaking = false) }
        }
    }

    fun nextCard() {
        val state = _uiState.value
        if (state.currentIndex < state.cards.lastIndex) {
            val updatedHistory = state.historyIndices + state.currentIndex
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    isDefinitionRevealed = false,
                    historyIndices = updatedHistory
                )
            }
        }
    }

    fun undoCard() {
        val state = _uiState.value
        if (state.historyIndices.isNotEmpty()) {
            val prevIndex = state.historyIndices.last()
            val updatedHistory = state.historyIndices.dropLast(1)
            _uiState.update {
                it.copy(
                    currentIndex = prevIndex,
                    isDefinitionRevealed = false,
                    historyIndices = updatedHistory
                )
            }
        }
    }
}
