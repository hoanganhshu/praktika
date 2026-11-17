package com.nanova.language.meliya.presentation.screens.onboarding.personalized_plan

data class PersonalizedPlanUiState(
    val learnerName: String = "",
    val totalSegments: Int = 6,
    val completedSegments: Int = 6,
    val isLoading: Boolean = false
)
