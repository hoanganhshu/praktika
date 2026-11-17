package com.nanova.language.meliya

import androidx.lifecycle.SavedStateHandle
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.repository.TutorRepository
import com.nanova.language.meliya.domain.usecase.CompleteOnboardingUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedTutorUseCase
import com.nanova.language.meliya.domain.usecase.GetTutorsUseCase
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import com.nanova.language.meliya.domain.usecase.SelectTutorUseCase
import com.nanova.language.meliya.presentation.screens.tutor.TutorViewModel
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TutorSelectionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeTutorRepo = FakePickTutorRepository()
    private val fakeOnboardingRepo = FakePickOnboardingRepository()

    private val getTutorsUseCase = GetTutorsUseCase(fakeTutorRepo)
    private val selectTutorUseCase = SelectTutorUseCase(fakeTutorRepo)
    private val getSelectedTutorUseCase = GetSelectedTutorUseCase(fakeTutorRepo)
    private val saveOnboardingAnswer = SaveOnboardingAnswerUseCase(fakeOnboardingRepo)
    private val completeOnboarding = CompleteOnboardingUseCase(fakeOnboardingRepo)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        args: Map<String, Any> = emptyMap()
    ): TutorViewModel {
        val handle = SavedStateHandle(args)
        return TutorViewModel(
            savedStateHandle = handle,
            getTutorsUseCase = getTutorsUseCase,
            selectTutorUseCase = selectTutorUseCase,
            getSelectedTutorUseCase = getSelectedTutorUseCase,
            saveOnboardingAnswer = saveOnboardingAnswer,
            completeOnboarding = completeOnboarding
        )
    }

    @Test
    fun verifiesInitialTutorSelectionState() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("tama", state.selectedTutorId)
        assertTrue(state.tutors.size >= 4)
        assertEquals("Tama", state.tutors[0].name)
        assertEquals("Skye", state.tutors[1].name)
        assertEquals("Raven", state.tutors[2].name)
        assertEquals("Noah", state.tutors[3].name)
    }

    @Test
    fun selectsTutorSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectTutor("raven")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("raven", viewModel.uiState.value.selectedTutorId)
        assertTrue(viewModel.onContinue())
    }

    @Test
    fun ignoresTutorIdsNotReturnedByRepository() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        val selectedBefore = viewModel.uiState.value.selectedTutorId

        viewModel.selectTutor("unknown")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(selectedBefore, viewModel.uiState.value.selectedTutorId)
        assertTrue(viewModel.uiState.value.tutors.any { it.id == viewModel.uiState.value.selectedTutorId })
    }

    @Test
    fun togglesAudioPreview() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.previewAudioTutorId)

        viewModel.toggleAudioPreview("tama")
        assertEquals("tama", viewModel.uiState.value.previewAudioTutorId)

        viewModel.toggleAudioPreview("tama")
        assertNull(viewModel.uiState.value.previewAudioTutorId)
    }

    @Test
    fun completesOnboardingSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        var completed = false
        viewModel.selectTutor("skye")
        viewModel.completeOnboarding { completed = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(completed)
    }
}

private class FakePickTutorRepository : TutorRepository {
    private val tutorsList = listOf(
        Tutor("tama", "Tama", "Standard", "drawable:tutor_tama", listOf("Warm"), "", 4.9, ""),
        Tutor("skye", "Skye", "American", "drawable:tutor_skye", listOf("Bright"), "", 4.8, ""),
        Tutor("raven", "Raven", "American", "drawable:tutor_raven", listOf("Goth"), "", 4.9, ""),
        Tutor("noah", "Noah", "American", "drawable:tutor_noah", listOf("Tech"), "", 4.7, "")
    )
    private val selectedTutorFlow = MutableStateFlow<Tutor?>(tutorsList[0])

    override fun getTutors(): Flow<List<Tutor>> = MutableStateFlow(tutorsList)

    override suspend fun selectTutor(id: String) {
        selectedTutorFlow.value = tutorsList.find { it.id == id }
    }

    override fun getSelectedTutor(): Flow<Tutor?> = selectedTutorFlow
}

private class FakePickOnboardingRepository : OnboardingRepository {
    private val sessionFlow = MutableStateFlow(
        OnboardingSession(
            answersByStep = emptyMap(),
            isCompleted = false
        )
    )

    override fun observeSession(): Flow<OnboardingSession> = sessionFlow

    override suspend fun saveAnswer(step: Int, key: String, value: String) {
        val current = sessionFlow.value.answersByStep.toMutableMap()
        val stepMap = current[step]?.toMutableMap() ?: mutableMapOf()
        stepMap[key] = value
        current[step] = stepMap
        sessionFlow.value = sessionFlow.value.copy(answersByStep = current)
    }

    override suspend fun complete(): Boolean {
        sessionFlow.value = sessionFlow.value.copy(isCompleted = true)
        return true
    }
}
