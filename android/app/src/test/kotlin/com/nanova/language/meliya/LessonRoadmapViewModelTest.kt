package com.nanova.language.meliya

import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.domain.model.LessonRoadmap
import com.nanova.language.meliya.domain.model.RoadmapLesson
import com.nanova.language.meliya.domain.model.RoadmapLessonStatus
import com.nanova.language.meliya.domain.model.RoadmapLessonType
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.repository.LessonRoadmapRepository
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.domain.usecase.GetUserProfileUseCase
import com.nanova.language.meliya.domain.usecase.ObserveLessonRoadmapUseCase
import com.nanova.language.meliya.presentation.screens.lesson.LessonNodeType
import com.nanova.language.meliya.presentation.screens.lesson.LessonRoadmapViewModel
import com.nanova.language.meliya.presentation.screens.lesson.LessonStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonRoadmapViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val roadmapRepository = FakeRoadmapRepository()
    private val userRepository = FakeRoadmapUserRepository()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun createViewModel() = LessonRoadmapViewModel(
        ObserveLessonRoadmapUseCase(roadmapRepository),
        GetUserProfileUseCase(userRepository)
    )

    @Test fun loadsRoadmapAndStreakFromRepositories() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals("English", state.languageName)
        assertEquals(7, state.streakCount)
        assertEquals("A2", state.unitLevel)
        assertEquals("Personal Information and Identification", state.unitTopic)
        assertEquals("ranking", state.selectedNodeId)
        assertEquals(8, state.nodes.size)
        assertEquals(LessonNodeType.TROPHY, state.selectedNode?.type)
        assertFalse(state.isLoading)
    }

    @Test fun allowsCurrentNodeSelection() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.selectLesson("ranking")
        assertEquals("ranking", viewModel.uiState.value.selectedNodeId)
        assertEquals(LessonStatus.IN_PROGRESS, viewModel.uiState.value.selectedNode?.status)
    }

    @Test fun preventsSelectionOfLockedNode() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.selectLesson("skimming")
        assertEquals("ranking", viewModel.uiState.value.selectedNodeId)
    }

    @Test fun tabSelectionUpdatesUiState() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.selectTab(2)
        assertEquals(2, viewModel.uiState.value.selectedTab)
    }

    @Test fun reactsToExternalStreakAndVipUpdates() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        roadmapRepository.roadmap.value = roadmapRepository.roadmap.value.copy(isVip = true)
        userRepository.profile.value = userRepository.profile.value.copy(streakDays = 12)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isVip)
        assertEquals(12, viewModel.uiState.value.streakCount)
    }
}

private class FakeRoadmapRepository : LessonRoadmapRepository {
    val roadmap = MutableStateFlow(testRoadmap())
    override fun observeRoadmap(): Flow<LessonRoadmap> = roadmap.asStateFlow()
}

private fun testRoadmap() = LessonRoadmap(
    languageName = "English",
    level = "A2",
    topic = "Personal Information and Identification",
    currentLessonTitle = "Personal Details Vocabulary",
    nodes = listOf(
        RoadmapLesson("ranking", "Ranking", "Current", RoadmapLessonStatus.IN_PROGRESS, RoadmapLessonType.TROPHY, 20, 6),
        RoadmapLesson("skimming", "Skimming", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.CLOSED_BOOK, 20, 7),
        RoadmapLesson("inferring", "Inferring", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.READING, 20, 8),
        RoadmapLesson("paraphrase", "Paraphrase", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.TARGET, 25, 8),
        RoadmapLesson("summary", "Summary", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.TROPHY, 30, 10),
        RoadmapLesson("grammar", "Grammar", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.GRAMMAR, 25, 8),
        RoadmapLesson("presentation", "Presentation", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.PRESENTATION, 30, 10),
        RoadmapLesson("vocabulary", "Vocabulary", "Locked", RoadmapLessonStatus.LOCKED, RoadmapLessonType.VOCABULARY, 30, 10)
    )
)

private class FakeRoadmapUserRepository : UserRepository {
    val profile = MutableStateFlow(MockPraktikaDataSource.defaultUserProfile.copy(streakDays = 7))
    override fun getUserProfile(): Flow<UserProfile> = profile.asStateFlow()
    override suspend fun incrementStreak() { profile.value = profile.value.copy(streakDays = profile.value.streakDays + 1) }
}
