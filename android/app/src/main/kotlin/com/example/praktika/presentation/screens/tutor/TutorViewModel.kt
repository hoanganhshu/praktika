package com.example.praktika.presentation.screens.tutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktika.domain.model.Tutor
import com.example.praktika.domain.usecase.GetTutorsUseCase
import com.example.praktika.domain.usecase.SelectTutorUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class TutorUiState(
    val tutors: List<Tutor> = emptyList(),
    val selectedTutorId: String = "alisha",
    val isLoading: Boolean = true
)

class TutorViewModel(
    private val getTutorsUseCase: GetTutorsUseCase,
    private val selectTutorUseCase: SelectTutorUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutorUiState())
    val uiState: StateFlow<TutorUiState> = _uiState.asStateFlow()

    init {
        loadTutors()
    }

    fun loadTutors() {
        getTutorsUseCase().onEach { list ->
            _uiState.value = _uiState.value.copy(
                tutors = list,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun selectTutor(id: String) {
        _uiState.value = _uiState.value.copy(selectedTutorId = id)
        viewModelScope.launch {
            selectTutorUseCase(id)
        }
    }
}
