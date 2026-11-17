package com.nanova.language.meliya.presentation.screens.streak

data class StreakCalendarDay(
    val dayNumber: Int,
    val isToday: Boolean = false,
    val isStreakDay: Boolean = false,
    val isFutureDay: Boolean = false
)

data class DayStreakUiState(
    val streakCount: Int = 0,
    val gemsCount: Int = 1,
    val currentMonthName: String = "",
    val monthOffset: Int = 0,
    val days: List<StreakCalendarDay> = emptyList(),
    val isWidgetBannerVisible: Boolean = true,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
