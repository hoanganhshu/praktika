package com.nanova.language.meliya.presentation.screens.applanguage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.R
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.usecase.GetAvailableAppLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedAppLanguageUseCase
import com.nanova.language.meliya.domain.usecase.SelectAppLanguageUseCase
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

data class AppLanguageItem(
    val code: String,
    val name: String,
    val flagRes: Int,
    val isSelected: Boolean = false
)

data class AppLanguageUiState(
    val selectedLanguageCode: String = "en",
    val languages: List<AppLanguageItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class AppLanguageViewModel @Inject constructor(
    getAvailableLanguages: GetAvailableAppLanguagesUseCase,
    getSelectedLanguage: GetSelectedAppLanguageUseCase,
    private val selectLanguage: SelectAppLanguageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppLanguageUiState())
    val uiState = _uiState.asStateFlow()

    init {
        combine(getAvailableLanguages(), getSelectedLanguage()) { languages, selectedCode ->
            languages to selectedCode
        }.onEach { (languages, selectedCode) ->
            _uiState.update {
                it.copy(
                    selectedLanguageCode = selectedCode,
                    languages = languages.map { language -> language.toUiItem(selectedCode) },
                    isLoading = false,
                    errorMessage = null
                )
            }
        }.catch { error ->
            _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
        }.launchIn(viewModelScope)
    }

    fun selectLanguage(code: String) {
        if (_uiState.value.languages.none { it.code == code }) return
        viewModelScope.launch {
            runCatching { selectLanguage.invoke(code) }
                .onFailure { error -> _uiState.update { it.copy(errorMessage = error.message) } }
        }
    }

    private fun Language.toUiItem(selectedCode: String) = AppLanguageItem(
        code = id,
        name = name,
        flagRes = flagResource(id),
        isSelected = id == selectedCode
    )

    private fun flagResource(code: String): Int = when (code) {
        "vi" -> R.drawable.ic_flag_vietnam
        "en" -> R.drawable.ic_flag_uk
        "ja" -> R.drawable.ic_flag_japan
        "it" -> R.drawable.ic_flag_italy
        "ko" -> R.drawable.ic_flag_korea
        "fr" -> R.drawable.ic_flag_france
        "es" -> R.drawable.ic_flag_spain
        "tr" -> R.drawable.ic_flag_turkey
        "de" -> R.drawable.ic_flag_germany
        "pl" -> R.drawable.ic_flag_poland
        "pt" -> R.drawable.ic_flag_portugal
        else -> R.drawable.ic_flag_uk
    }
}
