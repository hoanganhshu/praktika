package com.nanova.language.meliya.presentation.screens.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.GetNotificationPreferencesUseCase
import com.nanova.language.meliya.domain.usecase.SetDailyReminderUseCase
import com.nanova.language.meliya.domain.usecase.SetSmartReminderUseCase
import com.nanova.language.meliya.domain.usecase.SetStreakReminderUseCase
import com.nanova.language.meliya.domain.usecase.SetWordOfDayReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationUiState(
    val streakReminder: Boolean = true,
    val dailyReminder: Boolean = false,
    val smartReminder: Boolean = false,
    val wordOfDayReminder: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val getNotificationPreferencesUseCase: GetNotificationPreferencesUseCase,
    private val setStreakReminderUseCase: SetStreakReminderUseCase,
    private val setDailyReminderUseCase: SetDailyReminderUseCase,
    private val setSmartReminderUseCase: SetSmartReminderUseCase,
    private val setWordOfDayReminderUseCase: SetWordOfDayReminderUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        observeNotificationPreferences()
    }

    private fun observeNotificationPreferences() {
        getNotificationPreferencesUseCase().onEach { prefs ->
            _uiState.update { current ->
                current.copy(
                    streakReminder = prefs.isStreakReminderEnabled,
                    dailyReminder = prefs.isDailyReminderEnabled,
                    smartReminder = prefs.isSmartReminderEnabled,
                    wordOfDayReminder = prefs.isWordOfDayReminderEnabled,
                    isLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }

    fun toggleStreakReminder() {
        val next = !_uiState.value.streakReminder
        _uiState.update { it.copy(streakReminder = next) }
        viewModelScope.launch {
            setStreakReminderUseCase(next)
        }
    }

    fun toggleDailyReminder() {
        val next = !_uiState.value.dailyReminder
        _uiState.update { it.copy(dailyReminder = next) }
        viewModelScope.launch {
            setDailyReminderUseCase(next)
        }
    }

    fun toggleSmartReminder() {
        val next = !_uiState.value.smartReminder
        _uiState.update { it.copy(smartReminder = next) }
        viewModelScope.launch {
            setSmartReminderUseCase(next)
        }
    }

    fun toggleWordOfDayReminder() {
        val next = !_uiState.value.wordOfDayReminder
        _uiState.update { it.copy(wordOfDayReminder = next) }
        viewModelScope.launch {
            setWordOfDayReminderUseCase(next)
        }
    }
}
