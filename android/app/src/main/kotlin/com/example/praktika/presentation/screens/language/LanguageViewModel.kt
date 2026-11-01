package com.example.praktika.presentation.screens.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktika.domain.model.Language
import com.example.praktika.domain.usecase.GetLanguagesUseCase
import com.example.praktika.domain.usecase.SelectLanguageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class LanguageUiState(
    val languages: List<Language> = emptyList(),
    val selectedLanguageId: String? = "en",
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val isLoading: Boolean = false
)

class LanguageViewModel(
    private val getLanguagesUseCase: GetLanguagesUseCase,
    private val selectLanguageUseCase: SelectLanguageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LanguageUiState(isLoading = true))
    val uiState: StateFlow<LanguageUiState> = _uiState.asStateFlow()

    init {
        loadLanguages()
    }

    fun loadLanguages(query: String = "") {
        getLanguagesUseCase(query).onEach { list ->
            _uiState.value = _uiState.value.copy(
                languages = list,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.value = _uiState.value.copy(searchQuery = newQuery)
        loadLanguages(newQuery)
    }

    fun toggleSearch(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(
            isSearchOpen = isOpen,
            searchQuery = if (!isOpen) "" else _uiState.value.searchQuery
        )
        if (!isOpen) loadLanguages("")
    }

    fun selectLanguage(id: String) {
        _uiState.value = _uiState.value.copy(selectedLanguageId = id)
        viewModelScope.launch {
            selectLanguageUseCase(id)
        }
    }
}
