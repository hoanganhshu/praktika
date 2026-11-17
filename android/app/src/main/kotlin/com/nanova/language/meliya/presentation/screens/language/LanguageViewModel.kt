package com.nanova.language.meliya.presentation.screens.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.usecase.GetLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.SelectLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedLanguageUseCase
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LanguageUiState(
    val languages: List<Language> = emptyList(),
    val selectedLanguageId: String? = "en",
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getLanguagesUseCase: GetLanguagesUseCase,
    private val selectLanguageUseCase: SelectLanguageUseCase,
    private val getSelectedLanguageUseCase: GetSelectedLanguageUseCase,
    private val saveOnboardingAnswer: SaveOnboardingAnswerUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LanguageUiState(
        selectedLanguageId = savedStateHandle["selected_language_id"] ?: "en",
        searchQuery = savedStateHandle["search_query"] ?: "",
        isSearchOpen = savedStateHandle["is_search_open"] ?: false,
        isLoading = true
    ))
    val uiState: StateFlow<LanguageUiState> = _uiState.asStateFlow()

    init {
        loadLanguages(_uiState.value.searchQuery)
        getSelectedLanguageUseCase().onEach { language ->
            if (language != null) _uiState.value = _uiState.value.copy(selectedLanguageId = language.id)
        }.launchIn(viewModelScope)
    }

    fun loadLanguages(query: String = "") {
        getLanguagesUseCase(query).onEach { list ->
            _uiState.value = _uiState.value.copy(
                languages = if (_uiState.value.searchQuery.isBlank()) list else list.filterNot { it.isEmptySlot },
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChange(newQuery: String) {
        savedStateHandle["search_query"] = newQuery
        _uiState.value = _uiState.value.copy(searchQuery = newQuery)
        loadLanguages(newQuery)
    }

    fun toggleSearch(isOpen: Boolean) {
        savedStateHandle["is_search_open"] = isOpen
        _uiState.value = _uiState.value.copy(
            isSearchOpen = isOpen,
            searchQuery = if (!isOpen) "" else _uiState.value.searchQuery
        )
        if (!isOpen) loadLanguages("")
    }

    fun selectLanguage(id: String) {
        savedStateHandle["selected_language_id"] = id
        _uiState.value = _uiState.value.copy(selectedLanguageId = id)
        viewModelScope.launch {
            selectLanguageUseCase(id)
            saveOnboardingAnswer(1, "target_language", id)
        }
    }

    fun onContinue(onSaved: (String) -> Unit) {
        val id = _uiState.value.selectedLanguageId ?: return
        viewModelScope.launch {
            selectLanguageUseCase(id)
            saveOnboardingAnswer(1, "target_language", id)
            onSaved(id)
        }
    }

    fun onContinue(): Boolean = !_uiState.value.selectedLanguageId.isNullOrBlank()
}
