package com.nanova.language.meliya.presentation.screens.vocabulary

import com.nanova.language.meliya.domain.model.WordOfDay

data class ExploreTopicItem(
    val id: String,
    val iconEmoji: String,
    val title: String,
    val cardCount: Int,
    val levelBadge: String,
    val isAdded: Boolean = false
)

data class VocabularyUiState(
    val title: String = "Vocabulary",
    val wordOfDay: WordOfDay? = null,
    val totalCardsForToday: Int = 0,
    val notStudiedCount: Int = 0,
    val learningCount: Int = 0,
    val masteredCount: Int = 0,
    val exploreTopics: List<ExploreTopicItem> = emptyList(),
    val selectedTab: Int = 2,
    val isLoading: Boolean = true
)
