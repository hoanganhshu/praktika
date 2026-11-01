package com.example.praktika.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktika.domain.model.UserProfile
import com.example.praktika.domain.usecase.GetUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

data class UserProfileUiState(
    val userProfile: UserProfile? = null,
    val selectedNavIndex: Int = 3,
    val isLoading: Boolean = true
)

class UserProfileViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        getUserProfileUseCase().onEach { profile ->
            _uiState.value = _uiState.value.copy(
                userProfile = profile,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun onTabSelected(index: Int) {
        _uiState.value = _uiState.value.copy(selectedNavIndex = index)
    }
}
