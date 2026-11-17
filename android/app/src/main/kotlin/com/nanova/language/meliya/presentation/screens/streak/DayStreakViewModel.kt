package com.nanova.language.meliya.presentation.screens.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.StreakSummary
import com.nanova.language.meliya.domain.usecase.ObserveDayStreakUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DayStreakViewModel @Inject constructor(
    observeDayStreak: ObserveDayStreakUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DayStreakUiState())
    val uiState = _uiState.asStateFlow()
    private val currentMonth = YearMonth.now()
    private var viewedMonth = currentMonth
    private var summary: StreakSummary? = null

    init {
        observeDayStreak()
            .onEach { newSummary ->
                summary = newSummary
                publishCalendar()
            }
            .catch { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
            .launchIn(viewModelScope)
    }

    fun dismissWidgetBanner() {
        _uiState.update { it.copy(isWidgetBannerVisible = false) }
    }

    fun nextMonth() {
        if (viewedMonth < currentMonth) viewedMonth = viewedMonth.plusMonths(1)
        publishCalendar()
    }

    fun previousMonth() {
        viewedMonth = viewedMonth.minusMonths(1)
        publishCalendar()
    }

    private fun publishCalendar() {
        val streak = summary ?: return
        val firstDay = viewedMonth.atDay(1)
        val leadingDays = firstDay.dayOfWeek.value % 7 // Sunday-first calendar.
        val today = LocalDate.now()
        val days = buildList {
            repeat(leadingDays) { add(StreakCalendarDay(dayNumber = 0)) }
            for (day in 1..viewedMonth.lengthOfMonth()) {
                val date = viewedMonth.atDay(day)
                add(StreakCalendarDay(
                    dayNumber = day,
                    isToday = date == today,
                    isStreakDay = date in streak.activeDates,
                    isFutureDay = date.isAfter(today)
                ))
            }
        }
        _uiState.update {
            it.copy(
                streakCount = streak.currentStreak,
                gemsCount = streak.gemCount,
                currentMonthName = viewedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)),
                monthOffset = java.time.temporal.ChronoUnit.MONTHS.between(currentMonth, viewedMonth).toInt(),
                days = days,
                isLoading = false,
                errorMessage = null
            )
        }
    }
}
