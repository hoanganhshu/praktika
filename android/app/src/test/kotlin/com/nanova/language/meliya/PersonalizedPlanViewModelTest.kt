package com.nanova.language.meliya

import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.usecase.ObserveOnboardingSessionUseCase
import com.nanova.language.meliya.presentation.screens.onboarding.personalized_plan.PersonalizedPlanViewModel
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PersonalizedPlanViewModelTest {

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
    fun loadsLearnerNameFromSession() = runTest(testDispatcher) {
        val fakeSession = OnboardingSession(
            answersByStep = mapOf(15 to mapOf("user_name" to "Hoang Anh"))
        )
        val fakeRepo = object : OnboardingRepository {
            override fun observeSession() = flowOf(fakeSession)
            override suspend fun saveAnswer(step: Int, key: String, value: String) = Unit
            override suspend fun complete() = true
        }

        val viewModel = PersonalizedPlanViewModel(ObserveOnboardingSessionUseCase(fakeRepo))
        advanceUntilIdle()

        assertEquals("Hoang Anh", viewModel.uiState.value.learnerName)
        assertEquals(6, viewModel.uiState.value.totalSegments)
        assertEquals(6, viewModel.uiState.value.completedSegments)
    }

    @Test
    fun updatesLearnerNameManually() = runTest(testDispatcher) {
        val fakeRepo = object : OnboardingRepository {
            override fun observeSession() = flowOf(OnboardingSession())
            override suspend fun saveAnswer(step: Int, key: String, value: String) = Unit
            override suspend fun complete() = true
        }

        val viewModel = PersonalizedPlanViewModel(ObserveOnboardingSessionUseCase(fakeRepo))
        advanceUntilIdle()

        viewModel.setLearnerName("Minh Chau")
        assertEquals("Minh Chau", viewModel.uiState.value.learnerName)
    }
}
