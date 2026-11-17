package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_result

data class VocabularyResultUiState(
    val email: String = "",
    val isValidEmail: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSubmitted: Boolean = false,
    val totalSegments: Int = 6,
    val completedSegments: Int = 6
)
