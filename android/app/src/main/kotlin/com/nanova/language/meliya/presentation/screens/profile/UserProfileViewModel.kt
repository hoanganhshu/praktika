package com.nanova.language.meliya.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class StreakDay(
    val label: String,
    val isActive: Boolean,
    val hasFire: Boolean = isActive,
    val isToday: Boolean = false
)

data class CompletedLessonItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String
)

data class UserProfileUiState(
    val userName: String = "",
    val userEmail: String = "",
    val targetLanguage: String = "Chinese",
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val streakDaysList: List<StreakDay> = emptyList(),
    val tutorName: String = "",
    val tutorAccent: String = "",
    val completedCount: Int = 0,
    val recentLessons: List<CompletedLessonItem> = emptyList(),
    val selectedNavIndex: Int = 3,
    val isLoading: Boolean = false,
    val userProfile: UserProfile? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        getUserProfileUseCase().onEach { profile ->
            _uiState.update { current ->
                current.copy(
                    userProfile = profile,
                    userName = profile.name,
                    userEmail = profile.email,
                    targetLanguage = profile.targetLanguage,
                    currentStreakDays = profile.streakDays,
                    bestStreakDays = profile.bestStreakDays,
                    streakDaysList = buildWeeklyStreak(profile.weeklyActiveDates),
                    tutorName = profile.currentTutor.name,
                    tutorAccent = profile.currentTutor.accent,
                    completedCount = profile.completedLessonsCount,
                    recentLessons = profile.recentLessons.map { lesson ->
                        CompletedLessonItem(
                            id = lesson.id,
                            title = lesson.title,
                            category = lesson.category,
                            date = lesson.completedAt.format(
                                java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.ENGLISH)
                            )
                        )
                    },
                    isLoading = false,
                    errorMessage = null
                )
            }
        }.catch { error ->
            _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
        }.launchIn(viewModelScope)
    }

    fun selectNavTab(index: Int) {
        _uiState.update { it.copy(selectedNavIndex = index) }
    }

    private fun buildWeeklyStreak(activeDates: Set<java.time.LocalDate>): List<StreakDay> {
        val today = java.time.LocalDate.now()
        return (6 downTo 0).mapIndexed { index, daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val active = date in activeDates
            val label = when (date.dayOfWeek) {
                java.time.DayOfWeek.MONDAY -> "Th 2"
                java.time.DayOfWeek.TUESDAY -> "Th 3"
                java.time.DayOfWeek.WEDNESDAY -> "Th 4"
                java.time.DayOfWeek.THURSDAY -> "Th 5"
                java.time.DayOfWeek.FRIDAY -> "Th 6"
                java.time.DayOfWeek.SATURDAY -> "Th 7"
                java.time.DayOfWeek.SUNDAY -> "CN"
            }
            StreakDay(label = label, isActive = active, hasFire = active, isToday = date == today)
        }
    }
}
