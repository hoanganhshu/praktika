package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VocabularyResultViewModel @Inject constructor(
    private val saveOnboardingAnswerUseCase: SaveOnboardingAnswerUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(VocabularyResultUiState())
    val uiState: StateFlow<VocabularyResultUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onEmailChanged(newEmail: String) {
        val trimmed = newEmail.trim()
        val isValid = trimmed.isNotEmpty() && emailRegex.matches(trimmed)
        _uiState.update {
            it.copy(
                email = newEmail,
                isValidEmail = isValid,
                errorMessage = null
            )
        }
    }

    fun submit(onSuccess: (String) -> Unit = {}) {
        val currentEmail = _uiState.value.email.trim()
        if (!emailRegex.matches(currentEmail)) {
            _uiState.update { it.copy(errorMessage = "Invalid email address") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                saveOnboardingAnswerUseCase(step = 20, key = "email", value = currentEmail)
                _uiState.update { it.copy(isLoading = false, isSubmitted = true) }
                onSuccess(currentEmail)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
