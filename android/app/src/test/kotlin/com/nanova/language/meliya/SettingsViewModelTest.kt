package com.nanova.language.meliya

import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.domain.model.AccountSettingsData
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.model.NotificationPreferences
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.repository.AccountSettingsRepository
import com.nanova.language.meliya.domain.repository.AppLanguageRepository
import com.nanova.language.meliya.domain.repository.AuthRepository
import com.nanova.language.meliya.domain.repository.LanguageRepository
import com.nanova.language.meliya.domain.repository.NotificationRepository
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.domain.usecase.GetAvailableAppLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetNativeLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetNativeLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetNotificationPreferencesUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedAppLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetUserProfileUseCase
import com.nanova.language.meliya.domain.usecase.ObserveAccountSettingsUseCase
import com.nanova.language.meliya.domain.usecase.SetStreakWidgetAddedUseCase
import com.nanova.language.meliya.domain.usecase.SignOutUseCase
import com.nanova.language.meliya.presentation.screens.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val userRepository = FakeSettingsUserRepository()
    private val languageRepository = FakeSettingsLanguageRepository()
    private val appLanguageRepository = FakeSettingsAppLanguageRepository()
    private val notificationRepository = FakeSettingsNotificationRepository()
    private val accountRepository = FakeSettingsAccountRepository()
    private val authRepository = FakeSettingsAuthRepository()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun createViewModel() = SettingsViewModel(
        getUserProfile = GetUserProfileUseCase(userRepository),
        getNativeLanguages = GetNativeLanguagesUseCase(languageRepository),
        getNativeLanguage = GetNativeLanguageUseCase(languageRepository),
        getAvailableAppLanguages = GetAvailableAppLanguagesUseCase(appLanguageRepository),
        getSelectedAppLanguage = GetSelectedAppLanguageUseCase(appLanguageRepository),
        getNotificationPreferences = GetNotificationPreferencesUseCase(notificationRepository),
        observeAccountSettings = ObserveAccountSettingsUseCase(accountRepository),
        setStreakWidgetAdded = SetStreakWidgetAddedUseCase(accountRepository),
        signOutUseCase = SignOutUseCase(authRepository)
    )

    @Test fun combinesAccountPreferencesAndLanguageDataFromSources() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals("Myname", state.userName)
        assertEquals("hoanganh4709@gmail.com", state.userEmail)
        assertEquals(MockPraktikaDataSource.defaultUserProfile.currentTutor.name, state.tutorName)
        assertEquals("English", state.appLanguageName)
        assertEquals("Vietnamese", state.nativeLanguageName)
        assertTrue(state.notificationsEnabled)
        assertFalse(state.streakWidgetAdded)
        assertEquals(
            "${MockPraktikaDataSource.defaultUserProfile.targetLanguage} · ${MockPraktikaDataSource.defaultUserProfile.level.take(2)}",
            state.currentPlan
        )
        assertEquals("usr_4709_praktika", state.userId)
        assertFalse(state.isLoading)
    }

    @Test fun persistsStreakWidgetSetting() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.addStreakWidget()
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.streakWidgetAdded)
        assertTrue(accountRepository.account.value.isStreakWidgetAdded)
    }

    @Test fun copyUserIdFeedbackExpires() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.copyUserId()
        dispatcher.scheduler.runCurrent()
        assertTrue(viewModel.uiState.value.isUserIdCopied)
        advanceTimeBy(1801)
        dispatcher.scheduler.runCurrent()
        assertFalse(viewModel.uiState.value.isUserIdCopied)
    }

    @Test fun signsOutThroughAuthRepository() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.signOut()
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isSignedOut)
        assertTrue(authRepository.signedOut)
    }

    @Test fun appLanguageUpdatesFromObservedPreference() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        appLanguageRepository.selectedCode.value = "vi"
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Vietnamese", viewModel.uiState.value.appLanguageName)
    }
}

private class FakeSettingsUserRepository : UserRepository {
    private val profile = MutableStateFlow(MockPraktikaDataSource.defaultUserProfile.copy(name = "Myname"))
    override fun getUserProfile(): Flow<UserProfile> = profile.asStateFlow()
    override suspend fun incrementStreak() {}
}

private class FakeSettingsLanguageRepository : LanguageRepository {
    private val nativeCode = MutableStateFlow("vi")
    override fun getLanguages(): Flow<List<Language>> = MutableStateFlow(MockPraktikaDataSource.languages)
    override fun searchLanguages(query: String): Flow<List<Language>> = getLanguages()
    override suspend fun selectLanguage(id: String) {}
    override fun getSelectedLanguage(): Flow<Language?> = MutableStateFlow(null)
    override fun getNativeLanguage(): Flow<String> = nativeCode.asStateFlow()
    override suspend fun selectNativeLanguage(id: String) { nativeCode.value = id }
    override fun getNativeLanguages(): Flow<List<Language>> = MutableStateFlow(MockPraktikaDataSource.nativeLanguages)
}

private class FakeSettingsAppLanguageRepository : AppLanguageRepository {
    val selectedCode = MutableStateFlow("en")
    override fun getAvailableLanguages(): Flow<List<Language>> = MutableStateFlow(MockPraktikaDataSource.appLanguages)
    override fun getSelectedLanguageId(): Flow<String> = selectedCode.asStateFlow()
    override suspend fun selectLanguage(id: String) { selectedCode.value = id }
}

private class FakeSettingsNotificationRepository : NotificationRepository {
    private val preferences = MutableStateFlow(NotificationPreferences())
    override fun getNotificationPreferences(): Flow<NotificationPreferences> = preferences.asStateFlow()
    override suspend fun setStreakReminder(enabled: Boolean) { preferences.value = preferences.value.copy(isStreakReminderEnabled = enabled) }
    override suspend fun setDailyReminder(enabled: Boolean) { preferences.value = preferences.value.copy(isDailyReminderEnabled = enabled) }
    override suspend fun setSmartReminder(enabled: Boolean) { preferences.value = preferences.value.copy(isSmartReminderEnabled = enabled) }
    override suspend fun setWordOfDayReminder(enabled: Boolean) { preferences.value = preferences.value.copy(isWordOfDayReminderEnabled = enabled) }
}

private class FakeSettingsAccountRepository : AccountSettingsRepository {
    val account = MutableStateFlow(AccountSettingsData("hoanganh4709@gmail.com", "usr_4709_praktika"))
    override fun observeAccountSettings(): Flow<AccountSettingsData> = account.asStateFlow()
    override suspend fun setStreakWidgetAdded(added: Boolean) { account.value = account.value.copy(isStreakWidgetAdded = added) }
}

private class FakeSettingsAuthRepository : AuthRepository {
    var signedOut = false
    override suspend fun signInWithEmail(email: String, password: String) {}
    override suspend fun createAccount(email: String, password: String) {}
    override suspend fun sendPasswordReset(email: String) {}
    override suspend fun signInWithGoogle(context: android.content.Context) {}
    override suspend fun signOut() { signedOut = true }
}
