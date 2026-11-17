package com.nanova.language.meliya.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.ObserveOnboardingSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val observeOnboarding: ObserveOnboardingSessionUseCase
) : ViewModel() {
    private val _destination = MutableStateFlow<String?>(null)
    val destination = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val isCompleted = observeOnboarding().first().isCompleted
            _destination.value = if (isCompleted) ScreenRoute.Home else ScreenRoute.LanguageSelection
        }
    }
}
