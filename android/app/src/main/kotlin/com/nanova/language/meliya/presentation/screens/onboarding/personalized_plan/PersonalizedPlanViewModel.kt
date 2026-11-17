package com.nanova.language.meliya.presentation.screens.onboarding.personalized_plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.ObserveOnboardingSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PersonalizedPlanViewModel @Inject constructor(
    private val observeOnboardingSessionUseCase: ObserveOnboardingSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalizedPlanUiState())
    val uiState: StateFlow<PersonalizedPlanUiState> = _uiState.asStateFlow()

    init {
        loadSessionData()
    }

    private fun loadSessionData() {
        viewModelScope.launch {
            observeOnboardingSessionUseCase().collect { session ->
                val name = session.answersByStep[15]?.get("user_name").orEmpty()
                _uiState.update { it.copy(learnerName = name) }
            }
        }
    }

    fun setLearnerName(name: String) {
        _uiState.update { it.copy(learnerName = name) }
    }
}
