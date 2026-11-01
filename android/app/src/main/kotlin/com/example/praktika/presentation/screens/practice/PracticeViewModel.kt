package com.example.praktika.presentation.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktika.domain.usecase.GetPracticeDashboardUseCase
import com.example.praktika.domain.usecase.PracticeDashboardData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

data class PracticeUiState(
    val data: PracticeDashboardData? = null,
    val selectedNavIndex: Int = 0,
    val isLoading: Boolean = true
)

class PracticeViewModel(
    private val getPracticeDashboardUseCase: GetPracticeDashboardUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        getPracticeDashboardUseCase().onEach { dashboardData ->
            _uiState.value = _uiState.value.copy(
                data = dashboardData,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun onTabSelected(index: Int) {
        _uiState.value = _uiState.value.copy(selectedNavIndex = index)
    }
}
