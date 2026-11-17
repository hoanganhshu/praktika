package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.NotificationPreferences
import com.nanova.language.meliya.domain.repository.NotificationRepository
import com.nanova.language.meliya.domain.usecase.GetNotificationPreferencesUseCase
import com.nanova.language.meliya.domain.usecase.SetDailyReminderUseCase
import com.nanova.language.meliya.domain.usecase.SetSmartReminderUseCase
import com.nanova.language.meliya.domain.usecase.SetStreakReminderUseCase
import com.nanova.language.meliya.domain.usecase.SetWordOfDayReminderUseCase
import com.nanova.language.meliya.presentation.screens.notification.NotificationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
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
class NotificationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeNotificationRepo = FakeNotifRepository()

    private val getNotificationPreferencesUseCase = GetNotificationPreferencesUseCase(fakeNotificationRepo)
    private val setStreakReminderUseCase = SetStreakReminderUseCase(fakeNotificationRepo)
    private val setDailyReminderUseCase = SetDailyReminderUseCase(fakeNotificationRepo)
    private val setSmartReminderUseCase = SetSmartReminderUseCase(fakeNotificationRepo)
    private val setWordOfDayReminderUseCase = SetWordOfDayReminderUseCase(fakeNotificationRepo)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): NotificationViewModel {
        return NotificationViewModel(
            getNotificationPreferencesUseCase = getNotificationPreferencesUseCase,
            setStreakReminderUseCase = setStreakReminderUseCase,
            setDailyReminderUseCase = setDailyReminderUseCase,
            setSmartReminderUseCase = setSmartReminderUseCase,
            setWordOfDayReminderUseCase = setWordOfDayReminderUseCase
        )
    }

    @Test
    fun initializesWithDefaultNotificationPreferences() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.streakReminder)
        assertFalse(state.dailyReminder)
        assertFalse(state.smartReminder)
        assertFalse(state.wordOfDayReminder)
        assertFalse(state.isLoading)
    }

    @Test
    fun togglesStreakReminderSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.streakReminder)

        viewModel.toggleStreakReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.streakReminder)
        assertFalse(fakeNotificationRepo.preferencesFlow.value.isStreakReminderEnabled)

        viewModel.toggleStreakReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.streakReminder)
        assertTrue(fakeNotificationRepo.preferencesFlow.value.isStreakReminderEnabled)
    }

    @Test
    fun togglesDailyReminderSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.dailyReminder)

        viewModel.toggleDailyReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.dailyReminder)
        assertTrue(fakeNotificationRepo.preferencesFlow.value.isDailyReminderEnabled)

        viewModel.toggleDailyReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.dailyReminder)
        assertFalse(fakeNotificationRepo.preferencesFlow.value.isDailyReminderEnabled)
    }

    @Test
    fun togglesSmartReminderSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.smartReminder)

        viewModel.toggleSmartReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.smartReminder)
        assertTrue(fakeNotificationRepo.preferencesFlow.value.isSmartReminderEnabled)

        viewModel.toggleSmartReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.smartReminder)
        assertFalse(fakeNotificationRepo.preferencesFlow.value.isSmartReminderEnabled)
    }

    @Test
    fun togglesWordOfDayReminderSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.wordOfDayReminder)

        viewModel.toggleWordOfDayReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.wordOfDayReminder)
        assertTrue(fakeNotificationRepo.preferencesFlow.value.isWordOfDayReminderEnabled)

        viewModel.toggleWordOfDayReminder()
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.wordOfDayReminder)
        assertFalse(fakeNotificationRepo.preferencesFlow.value.isWordOfDayReminderEnabled)
    }

    @Test
    fun updatesUiStateWhenPreferencesFlowEmits() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeNotificationRepo.emitPreferences(
            NotificationPreferences(
                isStreakReminderEnabled = false,
                isDailyReminderEnabled = true,
                isSmartReminderEnabled = true,
                isWordOfDayReminderEnabled = true
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.streakReminder)
        assertTrue(state.dailyReminder)
        assertTrue(state.smartReminder)
        assertTrue(state.wordOfDayReminder)
    }
}

private class FakeNotifRepository : NotificationRepository {
    val preferencesFlow = MutableStateFlow(NotificationPreferences())

    fun emitPreferences(prefs: NotificationPreferences) {
        preferencesFlow.value = prefs
    }

    override fun getNotificationPreferences(): Flow<NotificationPreferences> = preferencesFlow

    override suspend fun setStreakReminder(enabled: Boolean) {
        preferencesFlow.value = preferencesFlow.value.copy(isStreakReminderEnabled = enabled)
    }

    override suspend fun setDailyReminder(enabled: Boolean) {
        preferencesFlow.value = preferencesFlow.value.copy(isDailyReminderEnabled = enabled)
    }

    override suspend fun setSmartReminder(enabled: Boolean) {
        preferencesFlow.value = preferencesFlow.value.copy(isSmartReminderEnabled = enabled)
    }

    override suspend fun setWordOfDayReminder(enabled: Boolean) {
        preferencesFlow.value = preferencesFlow.value.copy(isWordOfDayReminderEnabled = enabled)
    }
}
