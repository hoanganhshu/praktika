package com.nanova.language.meliya.presentation.screens.tutor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.usecase.CompleteOnboardingUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedTutorUseCase
import com.nanova.language.meliya.domain.usecase.GetTutorsUseCase
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import com.nanova.language.meliya.domain.usecase.SelectTutorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TutorUiState(
    val tutors: List<Tutor> = emptyList(),
    val selectedTutorId: String = "",
    val isLoading: Boolean = true,
    val previewAudioTutorId: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class TutorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getTutorsUseCase: GetTutorsUseCase,
    private val selectTutorUseCase: SelectTutorUseCase,
    private val getSelectedTutorUseCase: GetSelectedTutorUseCase,
    private val saveOnboardingAnswer: SaveOnboardingAnswerUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TutorUiState(
            selectedTutorId = savedStateHandle["selected_tutor_id"] ?: ""
        )
    )
    val uiState: StateFlow<TutorUiState> = _uiState.asStateFlow()

    init {
        loadTutors()
        getSelectedTutorUseCase().onEach { tutor ->
            if (tutor != null && _uiState.value.tutors.any { it.id == tutor.id }) {
                _uiState.update { it.copy(selectedTutorId = tutor.id) }
            }
        }.launchIn(viewModelScope)
    }

    fun loadTutors() {
        getTutorsUseCase().onEach { list ->
            _uiState.update { current ->
                val currentSelected = savedStateHandle.get<String>("selected_tutor_id")
                    ?.takeIf { id -> list.any { it.id == id } }
                    ?: current.selectedTutorId.takeIf { id -> list.any { it.id == id } }
                    .orEmpty()
                current.copy(
                    tutors = list,
                    selectedTutorId = currentSelected,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }.catch { error ->
            _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
        }.launchIn(viewModelScope)
    }

    fun selectTutor(id: String) {
        if (_uiState.value.tutors.none { it.id == id }) return
        savedStateHandle["selected_tutor_id"] = id
        _uiState.update { it.copy(selectedTutorId = id) }
        viewModelScope.launch {
            selectTutorUseCase(id)
        }
    }

    fun toggleAudioPreview(id: String) {
        _uiState.update { state ->
            val nextPreview = if (state.previewAudioTutorId == id) null else id
            state.copy(previewAudioTutorId = nextPreview)
        }
    }

    fun onContinue(): Boolean = _uiState.value.tutors.any { it.id == _uiState.value.selectedTutorId }

    fun completeOnboarding(onCompleted: () -> Unit) {
        val tutorId = _uiState.value.selectedTutorId
        if (tutorId.isBlank()) return
        viewModelScope.launch {
            selectTutorUseCase(tutorId)
            saveOnboardingAnswer(24, "selected_tutor", tutorId)
            if (completeOnboarding()) onCompleted()
        }
    }

}
