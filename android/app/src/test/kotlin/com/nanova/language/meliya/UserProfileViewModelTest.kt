package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.domain.usecase.GetUserProfileUseCase
import com.nanova.language.meliya.presentation.screens.profile.UserProfileViewModel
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
class UserProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeUserRepository = FakeProfileUserRepository()
    private val getUserProfileUseCase = GetUserProfileUseCase(fakeUserRepository)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun verifiesInitialProfileState() = runTest {
        val viewModel = UserProfileViewModel(getUserProfileUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Myname", state.userName)
        assertEquals("", state.userEmail)
        assertEquals(0, state.currentStreakDays)
        assertEquals(0, state.bestStreakDays)
        assertEquals("Tama", state.tutorName)
        assertEquals("Standard", state.tutorAccent)
        assertEquals(3, state.selectedNavIndex)
        assertFalse(state.isLoading)

        // 7-day indicators
        assertEquals(7, state.streakDaysList.size)
        assertFalse(state.streakDaysList.any { it.isActive })

        // Completed lessons
        assertEquals(0, state.completedCount)
        assertTrue(state.recentLessons.isEmpty())
    }

    @Test
    fun updatesNavigationTab() = runTest {
        val viewModel = UserProfileViewModel(getUserProfileUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.selectedNavIndex)

        viewModel.selectNavTab(1)
        assertEquals(1, viewModel.uiState.value.selectedNavIndex)

        viewModel.selectNavTab(0)
        assertEquals(0, viewModel.uiState.value.selectedNavIndex)
    }

    @Test
    fun updatesStateWhenUserProfileChanges() = runTest {
        val viewModel = UserProfileViewModel(getUserProfileUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        fakeUserRepository.updateProfile(
            UserProfile(
                name = "Alex",
                level = "B2 - Nâng cao",
                avatarUrl = "",
                streakDays = 5,
                rememberedWords = 120,
                conversationMinutes = 45,
                currentTutor = Tutor("t1", "Tama", "British", "", emptyList(), "", 0.0, ""),
                targetLanguage = "English",
                email = "alex@example.com",
                bestStreakDays = 8,
                weeklyActiveDates = setOf(java.time.LocalDate.now()),
                completedLessonsCount = 3,
                recentLessons = listOf(
                    com.nanova.language.meliya.domain.model.CompletedLesson(
                        "completed_1", "Lesson 1", "Lesson", java.time.LocalDate.of(2026, 11, 1)
                    )
                )
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Alex", state.userName)
        assertEquals("alex@example.com", state.userEmail)
        assertEquals(5, state.currentStreakDays)
        assertEquals(8, state.bestStreakDays)
        assertEquals(3, state.completedCount)
        assertEquals("Lesson 1", state.recentLessons.single().title)
        assertEquals("Tama", state.tutorName)
        assertEquals("British", state.tutorAccent)
    }
}

private class FakeProfileUserRepository : UserRepository {
    private val profileFlow = MutableStateFlow(
        UserProfile(
            name = "Myname",
            level = "B1 - Intermediate",
            avatarUrl = "",
            streakDays = 0,
            rememberedWords = 0,
            conversationMinutes = 0,
            currentTutor = Tutor("t1", "Tama", "Standard", "", emptyList(), "", 0.0, ""),
            targetLanguage = "English"
        )
    )

    override fun getUserProfile(): Flow<UserProfile> = profileFlow

    override suspend fun incrementStreak() {
        val current = profileFlow.value
        profileFlow.value = current.copy(streakDays = current.streakDays + 1)
    }

    fun updateProfile(newProfile: UserProfile) {
        profileFlow.value = newProfile
    }
}
