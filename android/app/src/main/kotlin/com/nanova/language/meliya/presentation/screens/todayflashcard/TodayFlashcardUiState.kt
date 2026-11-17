package com.nanova.language.meliya.presentation.screens.todayflashcard

data class TodayFlashcardItem(
    val id: String,
    val word: String,
    val phonetic: String,
    val definition: String,
    val vietnameseMeaning: String,
    val isBookmarked: Boolean = false
)

data class TodayFlashcardUiState(
    val title: String = "Cards for today",
    val cards: List<TodayFlashcardItem> = emptyList(),
    val currentIndex: Int = 0,
    val isDefinitionRevealed: Boolean = false,
    val isSpeaking: Boolean = false,
    val historyIndices: List<Int> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val currentCard: TodayFlashcardItem?
        get() = cards.getOrNull(currentIndex)

    val remainingCardsCount: Int
        get() = (cards.size - currentIndex - 1).coerceAtLeast(0)

    val canUndo: Boolean
        get() = historyIndices.isNotEmpty()
}
