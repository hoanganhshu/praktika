package com.nanova.language.meliya.presentation.screens.vocabularydeck

data class VocabularyDeckCardItem(
    val id: String,
    val word: String,
    val pinyin: String = "",
    val meaning: String,
    val isBookmarked: Boolean = false,
    val isStudied: Boolean = false,
    val isMastered: Boolean = false
)

data class VocabularyDeckUiState(
    val deckId: String = "",
    val title: String = "",
    val emoji: String = "",
    val notStudiedCount: Int = 0,
    val learningCount: Int = 0,
    val masteredCount: Int = 0,
    val cards: List<VocabularyDeckCardItem> = emptyList(),
    val isAddedToCollections: Boolean = false,
    val isLoading: Boolean = true
)
