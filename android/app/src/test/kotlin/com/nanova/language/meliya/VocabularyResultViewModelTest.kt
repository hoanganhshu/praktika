package com.nanova.language.meliya

import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_result.VocabularyResultViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
class VocabularyResultViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validatesEmailCorrectly() = runTest(testDispatcher) {
        val fakeRepo = FakeOnboardingRepo()
        val viewModel = VocabularyResultViewModel(SaveOnboardingAnswerUseCase(fakeRepo))

        assertFalse(viewModel.uiState.value.isValidEmail)

        viewModel.onEmailChanged("invalid-email")
        assertFalse(viewModel.uiState.value.isValidEmail)

        viewModel.onEmailChanged("user@example.com")
        assertTrue(viewModel.uiState.value.isValidEmail)
        assertEquals("user@example.com", viewModel.uiState.value.email)
    }

    @Test
    fun submitsValidEmailSuccessfully() = runTest(testDispatcher) {
        val fakeRepo = FakeOnboardingRepo()
        val viewModel = VocabularyResultViewModel(SaveOnboardingAnswerUseCase(fakeRepo))

        var callbackCalled = false
        var savedEmail = ""

        viewModel.onEmailChanged("test@praktika.ai")
        viewModel.submit { email ->
            callbackCalled = true
            savedEmail = email
        }
        advanceUntilIdle()

        assertTrue(callbackCalled)
        assertEquals("test@praktika.ai", savedEmail)
        assertEquals("test@praktika.ai", fakeRepo.savedAnswers[20]?.get("email"))
        assertTrue(viewModel.uiState.value.isSubmitted)
    }

    @Test
    fun rejectsSubmissionWhenEmailInvalid() = runTest(testDispatcher) {
        val fakeRepo = FakeOnboardingRepo()
        val viewModel = VocabularyResultViewModel(SaveOnboardingAnswerUseCase(fakeRepo))

        var callbackCalled = false
        viewModel.onEmailChanged("not-an-email")
        viewModel.submit {
            callbackCalled = true
        }
        advanceUntilIdle()

        assertFalse(callbackCalled)
        assertFalse(viewModel.uiState.value.isSubmitted)
        assertEquals("Invalid email address", viewModel.uiState.value.errorMessage)
    }
}

private class FakeOnboardingRepo : OnboardingRepository {
    val savedAnswers = mutableMapOf<Int, MutableMap<String, String>>()

    override fun observeSession() = flowOf(OnboardingSession())

    override suspend fun saveAnswer(step: Int, key: String, value: String) {
        val map = savedAnswers.getOrPut(step) { mutableMapOf() }
        map[key] = value
    }

    override suspend fun complete() = true
}
