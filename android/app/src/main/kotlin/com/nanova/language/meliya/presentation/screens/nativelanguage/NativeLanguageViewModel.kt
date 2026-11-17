package com.nanova.language.meliya.presentation.screens.nativelanguage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.R
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.usecase.GetNativeLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetNativeLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.SelectNativeLanguageUseCase
import com.nanova.language.meliya.core.locale.AppLocaleManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NativeLanguageItem(
    val code: String,
    val name: String,
    val flagRes: Int,
    val isSelected: Boolean = false
)

data class NativeLanguageUiState(
    val searchQuery: String = "",
    val selectedLanguageCode: String = "vi",
    val languages: List<NativeLanguageItem> = emptyList(),
    val filteredLanguages: List<NativeLanguageItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class NativeLanguageViewModel @Inject constructor(
    getNativeLanguages: GetNativeLanguagesUseCase,
    getNativeLanguage: GetNativeLanguageUseCase,
    private val selectNativeLanguage: SelectNativeLanguageUseCase,
    private val appLocaleManager: AppLocaleManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(NativeLanguageUiState())
    val uiState = _uiState.asStateFlow()

    init {
        combine(getNativeLanguages(), getNativeLanguage()) { languages, selectedCode ->
            languages to selectedCode
        }.onEach { (languages, selectedCode) ->
            val items = languages.map { it.toUiItem(selectedCode) }
            _uiState.update { state ->
                state.copy(
                    selectedLanguageCode = selectedCode,
                    languages = items,
                    filteredLanguages = filterList(items, state.searchQuery),
                    isLoading = false,
                    errorMessage = null
                )
            }
        }.catch { error ->
            _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
        }.launchIn(viewModelScope)
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state -> state.copy(searchQuery = query, filteredLanguages = filterList(state.languages, query)) }
    }

    fun selectLanguage(code: String) {
        if (_uiState.value.languages.none { it.code == code }) return
        viewModelScope.launch {
            runCatching {
                selectNativeLanguage(code)
                appLocaleManager.apply(code)
            }
                .onFailure { error -> _uiState.update { it.copy(errorMessage = error.message) } }
        }
    }

    private fun filterList(items: List<NativeLanguageItem>, query: String): List<NativeLanguageItem> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return items
        return items.filter { it.name.contains(normalized, ignoreCase = true) }
    }

    private fun Language.toUiItem(selectedCode: String) = NativeLanguageItem(
        code = id,
        name = name,
        flagRes = flagResource(id),
        isSelected = id == selectedCode
    )

    private fun flagResource(code: String): Int = when (code) {
        "vi" -> R.drawable.ic_flag_vietnam
        "en" -> R.drawable.ic_flag_uk
        "it" -> R.drawable.ic_flag_italy
        "pt_br" -> R.drawable.ic_flag_brazil
        "es" -> R.drawable.ic_flag_spain
        "ja" -> R.drawable.ic_flag_japan
        "ko" -> R.drawable.ic_flag_korea
        "tr" -> R.drawable.ic_flag_turkey
        "fr" -> R.drawable.ic_flag_france
        "de" -> R.drawable.ic_flag_germany
        "pl" -> R.drawable.ic_flag_poland
        "pt" -> R.drawable.ic_flag_portugal
        else -> R.drawable.ic_flag_uk
    }
}
