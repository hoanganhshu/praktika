package com.nanova.language.meliya.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.BuildConfig
import com.nanova.language.meliya.R
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.usecase.GetAvailableAppLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetNativeLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetNativeLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedAppLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetUserProfileUseCase
import com.nanova.language.meliya.domain.usecase.ObserveAccountSettingsUseCase
import com.nanova.language.meliya.domain.usecase.GetNotificationPreferencesUseCase
import com.nanova.language.meliya.domain.usecase.SetStreakWidgetAddedUseCase
import com.nanova.language.meliya.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val userName: String = "",
    val userEmail: String = "",
    val nativeLanguageName: String = "",
    val nativeLanguageFlagRes: Int = R.drawable.ic_flag_vietnam,
    val appLanguageName: String = "",
    val appLanguageFlagRes: Int = R.drawable.ic_flag_uk,
    val tutorName: String = "",
    val notificationsEnabled: Boolean = false,
    val streakWidgetAdded: Boolean = false,
    val currentPlan: String = "",
    val targetLanguageFlagRes: Int = R.drawable.ic_flag_uk,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val userId: String = "",
    val isUserIdCopied: Boolean = false,
    val isLoading: Boolean = true,
    val isSignedOut: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getUserProfile: GetUserProfileUseCase,
    getNativeLanguages: GetNativeLanguagesUseCase,
    getNativeLanguage: GetNativeLanguageUseCase,
    getAvailableAppLanguages: GetAvailableAppLanguagesUseCase,
    getSelectedAppLanguage: GetSelectedAppLanguageUseCase,
    getNotificationPreferences: GetNotificationPreferencesUseCase,
    observeAccountSettings: ObserveAccountSettingsUseCase,
    private val setStreakWidgetAdded: SetStreakWidgetAddedUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getUserProfile().onEach { profile ->
            _uiState.update { current -> current.copy(
                userName = profile.name,
                tutorName = profile.currentTutor.name,
                currentPlan = "${profile.targetLanguage} · ${profile.level.take(2)}",
                targetLanguageFlagRes = flagResourceForTarget(profile.targetLanguage),
                isLoading = false
            ) }
        }.catch { error -> onError(error) }.launchIn(viewModelScope)

        combine(getNativeLanguages(), getNativeLanguage()) { languages, selectedCode ->
            languages.firstOrNull { it.id == selectedCode }
        }.onEach { language ->
            if (language != null) _uiState.update { it.copy(
                nativeLanguageName = language.name,
                nativeLanguageFlagRes = flagResource(language.id),
                isLoading = false
            ) }
        }.catch { error -> onError(error) }.launchIn(viewModelScope)

        combine(getAvailableAppLanguages(), getSelectedAppLanguage()) { languages, selectedCode ->
            languages.firstOrNull { it.id == selectedCode }
        }.onEach { language ->
            if (language != null) _uiState.update { it.copy(
                appLanguageName = language.name,
                appLanguageFlagRes = flagResource(language.id),
                isLoading = false
            ) }
        }.catch { error -> onError(error) }.launchIn(viewModelScope)

        getNotificationPreferences().onEach { preferences ->
            _uiState.update { it.copy(
                notificationsEnabled = preferences.isStreakReminderEnabled ||
                    preferences.isDailyReminderEnabled || preferences.isSmartReminderEnabled ||
                    preferences.isWordOfDayReminderEnabled,
                isLoading = false
            ) }
        }.catch { error -> onError(error) }.launchIn(viewModelScope)

        observeAccountSettings().onEach { account ->
            _uiState.update { it.copy(
                userEmail = account.email,
                userId = account.userId,
                streakWidgetAdded = account.isStreakWidgetAdded,
                isLoading = false
            ) }
        }.catch { error -> onError(error) }.launchIn(viewModelScope)
    }

    fun copyUserId() {
        if (_uiState.value.userId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUserIdCopied = true) }
            delay(1800)
            _uiState.update { it.copy(isUserIdCopied = false) }
        }
    }

    fun addStreakWidget() {
        viewModelScope.launch {
            runCatching { setStreakWidgetAdded(true) }
                .onFailure { error -> onError(error) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            runCatching { signOutUseCase() }
                .onSuccess { _uiState.update { it.copy(isSignedOut = true, errorMessage = null) } }
                .onFailure(::onError)
        }
    }

    private fun onError(error: Throwable) {
        _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
    }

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

    private fun flagResourceForTarget(languageName: String): Int = when (languageName.lowercase()) {
        "chinese", "tiếng trung", "中文" -> R.drawable.ic_flag_china
        "english", "tiếng anh" -> R.drawable.ic_flag_uk
        "spanish", "tiếng tây ban nha" -> R.drawable.ic_flag_spain
        "french", "tiếng pháp" -> R.drawable.ic_flag_france
        "german", "tiếng đức" -> R.drawable.ic_flag_germany
        "japanese", "tiếng nhật" -> R.drawable.ic_flag_japan
        "italian", "tiếng ý" -> R.drawable.ic_flag_italy
        else -> R.drawable.ic_flag_uk
    }
}
