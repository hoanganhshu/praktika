package com.nanova.language.meliya.presentation.screens.vocabularydeck

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.GetVocabularyDeckUseCase
import com.nanova.language.meliya.domain.usecase.GetVocabularySurveyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VocabularyDeckViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeck: GetVocabularyDeckUseCase,
    private val getWords: GetVocabularySurveyUseCase
) : ViewModel() {

    private val initialDeckId: String = savedStateHandle.get<String>("deckId") ?: "topic_fitness"

    private val _uiState = MutableStateFlow(
        VocabularyDeckUiState(deckId = initialDeckId)
    )
    val uiState = _uiState.asStateFlow()

    init {
        loadDeck(initialDeckId)
    }

    fun loadDeck(deckId: String) {
        viewModelScope.launch {
            getDeck(deckId).collect { deck ->
                if (deck != null) _uiState.update { current ->
                    current.copy(
                        deckId = deck.id,
                        title = deck.title,
                        emoji = deck.iconEmoji,
                        cards = deck.words.map { word ->
                            VocabularyDeckCardItem(word.id, word.word, word.phonetic, word.vietnameseMeaning, word.isSelected)
                        },
                        notStudiedCount = if (deck.wordIds.isNotEmpty()) deck.wordIds.size else deck.words.size,
                        learningCount = 0,
                        masteredCount = 0,
                        isAddedToCollections = deck.isAdded,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun toggleBookmark(cardId: String) {
        viewModelScope.launch { getWords.toggle(cardId) }
        _uiState.update { current ->
            current.copy(
                cards = current.cards.map { card ->
                    if (card.id == cardId) card.copy(isBookmarked = !card.isBookmarked) else card
                }
            )
        }
    }

    fun toggleCollectionAdded() {
        _uiState.update { current ->
            current.copy(isAddedToCollections = !current.isAddedToCollections)
        }
    }

}
