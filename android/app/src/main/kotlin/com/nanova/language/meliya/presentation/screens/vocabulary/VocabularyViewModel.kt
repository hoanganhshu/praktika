package com.nanova.language.meliya.presentation.screens.vocabulary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.GetVocabularyCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VocabularyViewModel @Inject constructor(
    private val getCatalog: GetVocabularyCatalogUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(VocabularyUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                getCatalog().collect { catalog ->
                    val todayWords = catalog.words.filter { it.id in catalog.todayWordIds }
                    _uiState.update {
                        it.copy(
                            wordOfDay = catalog.wordOfDay,
                            totalCardsForToday = todayWords.size,
                            notStudiedCount = todayWords.size,
                            learningCount = 0,
                            masteredCount = 0,
                            exploreTopics = catalog.decks.map { deck ->
                                ExploreTopicItem(
                                    id = deck.id,
                                    iconEmoji = deck.iconEmoji,
                                    title = deck.title,
                                    cardCount = deck.words.size,
                                    levelBadge = "HSK ${deck.hskLevel}",
                                    isAdded = deck.isAdded
                                )
                            },
                            isLoading = false
                        )
                    }
                }
            } catch (_: Exception) {
                // Keep default
            }
        }
    }

    fun toggleTopicAdded(topicId: String) {
        _uiState.update { current ->
            val updated = current.exploreTopics.map { topic ->
                if (topic.id == topicId) topic.copy(isAdded = !topic.isAdded) else topic
            }
            current.copy(exploreTopics = updated)
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }
}
