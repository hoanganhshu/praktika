package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.LearningPlan
import com.nanova.language.meliya.domain.model.PlanLesson
import com.nanova.language.meliya.domain.model.PlanLessonStatus
import com.nanova.language.meliya.domain.model.PlanTopic
import com.nanova.language.meliya.domain.repository.LearningPlanRepository
import com.nanova.language.meliya.domain.usecase.ObserveLearningPlanUseCase
import com.nanova.language.meliya.domain.usecase.SelectPlanLessonUseCase
import com.nanova.language.meliya.domain.usecase.UpdateLearningPlanUseCase
import com.nanova.language.meliya.presentation.screens.adjustplan.AdjustPlanViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdjustPlanViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeLearningPlanRepository()
    private lateinit var viewModel: AdjustPlanViewModel

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = AdjustPlanViewModel(
            ObserveLearningPlanUseCase(repository),
            UpdateLearningPlanUseCase(repository),
            SelectPlanLessonUseCase(repository)
        )
    }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun loadsPlanFromRepository() = runTest {
        dispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals("Chinese", state.languageName)
        assertEquals("HSK 1 · giao tiếp cơ bản", state.levelCategory)
        assertEquals("Làm quen và tự giới thiệu", state.currentTopic.title)
        assertEquals(3, state.currentTopic.lessons.size)
        assertEquals(PlanLessonStatus.IN_PROGRESS, state.currentTopic.lessons.first().status)
        assertFalse(state.isLoading)
    }

    @Test fun expandsAndCollapsesTopic() = runTest {
        dispatcher.scheduler.advanceUntilIdle()
        val topicId = viewModel.uiState.value.topics.first().id
        assertTrue(viewModel.uiState.value.topics.first().isExpanded)
        viewModel.toggleTopicExpanded(topicId)
        assertFalse(viewModel.uiState.value.topics.first().isExpanded)
    }

    @Test fun lockedLessonCannotBecomeCurrent() = runTest {
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.selectLesson("hsk1-2")
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(PlanLessonStatus.IN_PROGRESS, viewModel.uiState.value.currentTopic.lessons.first().status)
        assertEquals(PlanLessonStatus.LOCKED, viewModel.uiState.value.currentTopic.lessons[1].status)
    }

    @Test fun savesValidatedPlanAdjustments() = runTest {
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.openAdjustModal()
        viewModel.saveAdjustments(dailyMinutes = 35, targetLevel = "HSK 1")
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(30, viewModel.uiState.value.selectedDailyMinutes)
        assertEquals("HSK 1", viewModel.uiState.value.selectedTargetLevel)
        assertEquals("HSK 1 · giao tiếp cơ bản", viewModel.uiState.value.levelCategory)
        assertFalse(viewModel.uiState.value.isAdjustingModalOpen)
        assertEquals(30, repository.plan.value.dailyMinutes)
    }
}

private class FakeLearningPlanRepository : LearningPlanRepository {
    val plan = MutableStateFlow(
        LearningPlan(
            languageName = "Chinese",
            levelCategory = "HSK 1 · giao tiếp cơ bản",
            topic = PlanTopic(
                id = "hsk1-c01",
                title = "Làm quen và tự giới thiệu",
                topicNumber = "HSK 1 · Chủ đề 1",
                lessons = listOf(
                    PlanLesson("hsk1-1", "Xin chào!", PlanLessonStatus.IN_PROGRESS),
                    PlanLesson("hsk1-2", "Bạn khỏe không?", PlanLessonStatus.LOCKED),
                    PlanLesson("hsk1-3", "Một, hai, ba", PlanLessonStatus.LOCKED)
                )
            ),
            availableLanguages = listOf("Chinese"),
            dailyMinutes = 15,
            targetLevel = "HSK 1"
        )
    )
    override fun observePlan(): Flow<LearningPlan> = plan.asStateFlow()
    override suspend fun updatePlan(dailyMinutes: Int, targetLevel: String) {
        plan.value = plan.value.copy(
            dailyMinutes = dailyMinutes,
            targetLevel = "HSK 1",
            levelCategory = "HSK 1 · giao tiếp cơ bản"
        )
    }
    override suspend fun selectLesson(lessonId: String) {
        val lessons = plan.value.topic.lessons
        val target = lessons.firstOrNull { it.id == lessonId } ?: return
        if (target.status == PlanLessonStatus.LOCKED) return
        plan.value = plan.value.copy(topic = plan.value.topic.copy(lessons = lessons.map {
            when {
                it.id == lessonId && it.status != PlanLessonStatus.COMPLETED -> it.copy(status = PlanLessonStatus.IN_PROGRESS)
                it.status == PlanLessonStatus.IN_PROGRESS -> it.copy(status = PlanLessonStatus.LOCKED)
                else -> it
            }
        }))
    }
}
