package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.PracticeModality
import com.nanova.language.meliya.domain.model.PracticeScenario
import com.nanova.language.meliya.domain.model.TopicCard
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.repository.PracticeRepository
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.domain.usecase.GetPracticeDashboardUseCase
import com.nanova.language.meliya.presentation.screens.practice.PracticeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakePracticeRepository = FakePracticeRepository()
    private val fakeUserRepository = FakeUserRepository()
    private val getPracticeDashboardUseCase = GetPracticeDashboardUseCase(fakePracticeRepository, fakeUserRepository)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun verifiesInitialPracticeState() = runTest {
        val viewModel = PracticeViewModel(getPracticeDashboardUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(0, state.streakCount)
        assertEquals(1, state.selectedNavIndex)
        assertFalse(state.isLoading)

        assertEquals(4, state.modalities.size)
        assertEquals("Thảo luận", state.modalities[0].title)
        assertEquals("Nhập vai", state.modalities[1].title)
        assertEquals("Tranh luận", state.modalities[2].title)
        assertEquals("Phỏng vấn", state.modalities[3].title)

        assertEquals("Restaurant", state.topicCards[0].title)
        assertEquals("Lifestyle", state.topicCards[0].category)
        assertEquals(26, state.topicCards[0].lessonCount)
    }

    @Test
    fun updatesNavigationTab() = runTest {
        val viewModel = PracticeViewModel(getPracticeDashboardUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectTab(0)
        assertEquals(0, viewModel.uiState.value.selectedNavIndex)

        viewModel.selectTab(2)
        assertEquals(2, viewModel.uiState.value.selectedNavIndex)
    }

    @Test
    fun rendersEmptyListsFromSourceInsteadOfKeepingSampleFallback() = runTest {
        val viewModel = PracticeViewModel(getPracticeDashboardUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(4, viewModel.uiState.value.modalities.size)
        assertEquals(1, viewModel.uiState.value.topicCards.size)
    }
}

private class FakePracticeRepository : PracticeRepository {
    override fun getCatalog(): Flow<com.nanova.language.meliya.domain.model.PracticeCatalog> = flowOf(
        com.nanova.language.meliya.domain.model.PracticeCatalog(
            campaign = null,
            fastScenarios = listOf(
                PracticeScenario("visa", "Visa Application Questions", "", "", "🛂"),
                PracticeScenario("document", "Document", "", "", "📄")
            ),
            categories = emptyList(),
            customActivities = emptyList()
        )
    )

    override fun getModalities(): Flow<List<PracticeModality>> = flowOf(
        listOf(
            PracticeModality("discussion", "Thảo luận", "", "💬"),
            PracticeModality("roleplay", "Nhập vai", "", "🎭"),
            PracticeModality("debate", "Tranh luận", "", "⚖️"),
            PracticeModality("interview", "Phỏng vấn", "", "🪪")
        )
    )

    override fun getScenarios(): Flow<List<PracticeScenario>> = flowOf(
        listOf(
            PracticeScenario("visa", "Visa Application Questions", "", "", "🛂"),
            PracticeScenario("document", "Document", "", "", "📄")
        )
    )

    override fun getTopicCards(): Flow<List<TopicCard>> = flowOf(
        listOf(
            TopicCard(
                id = "lifestyle_restaurant",
                title = "Restaurant",
                category = "Lifestyle",
                tutorName = "",
                tutorAvatarUrl = "",
                lessonCount = 26,
                accentTag = ""
            )
        )
    )
}

private class FakeUserRepository : UserRepository {
    override fun getUserProfile(): Flow<UserProfile> = flowOf(
        UserProfile(
            name = "Test User",
            level = "A2",
            avatarUrl = "",
            streakDays = 0,
            rememberedWords = 100,
            conversationMinutes = 50,
            currentTutor = Tutor("t1", "Tama", "Standard", "", emptyList(), "", 0.0, ""),
            targetLanguage = "English"
        )
    )

    override suspend fun incrementStreak() = Unit
}
