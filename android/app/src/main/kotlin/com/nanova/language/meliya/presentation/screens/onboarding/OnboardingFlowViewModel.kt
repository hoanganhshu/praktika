package com.nanova.language.meliya.presentation.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.usecase.ObserveOnboardingSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingFlowViewModel @Inject constructor(
    private val saveOnboardingAnswer: SaveOnboardingAnswerUseCase,
    observeOnboardingSession: ObserveOnboardingSessionUseCase
) : ViewModel() {
    val session = observeOnboardingSession().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        OnboardingSession()
    )

    suspend fun saveAnswer(step: Int, key: String, value: String) =
        saveOnboardingAnswer(step, key, value)
}
