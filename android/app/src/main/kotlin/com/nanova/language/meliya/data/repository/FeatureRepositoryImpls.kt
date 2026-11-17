package com.nanova.language.meliya.data.repository

import com.nanova.language.meliya.data.datasource.MockFeatureDataSource
import com.nanova.language.meliya.data.local.datasource.LearningPlanFixtureDataSource
import com.nanova.language.meliya.domain.model.LearningPlan
import com.nanova.language.meliya.domain.model.PlanLessonStatus
import com.nanova.language.meliya.domain.model.StreakSummary
import com.nanova.language.meliya.domain.model.VocabularyFlashcard
import com.nanova.language.meliya.domain.model.AccountSettingsData
import com.nanova.language.meliya.domain.repository.DayStreakRepository
import com.nanova.language.meliya.domain.repository.FlashcardRepository
import com.nanova.language.meliya.domain.repository.LearningPlanRepository
import com.nanova.language.meliya.domain.repository.AccountSettingsRepository
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.data.local.UserPreferencesDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockDayStreakRepositoryImpl @Inject constructor() : DayStreakRepository {
    private val summary = MockFeatureDataSource.streak()
    override fun observeStreak(): Flow<StreakSummary> = flowOf(summary)
}

/** Uses server-backed profile streak; the calendar is derived from its consecutive-day invariant. */
@Singleton
class RemoteDayStreakRepositoryImpl @Inject constructor(
    private val users: UserRepository
) : DayStreakRepository {
    override fun observeStreak(): Flow<StreakSummary> = users.getUserProfile().map { profile ->
        val days = profile.streakDays.coerceAtLeast(0)
        StreakSummary(
            currentStreak = days,
            // Gems are not part of the backend profile schema yet; never fabricate a balance.
            gemCount = 0,
            activeDates = (0 until days).map { java.time.LocalDate.now().minusDays(it.toLong()) }.toSet()
        )
    }
}

@Singleton
class MockLearningPlanRepositoryImpl @Inject constructor(
    fixture: LearningPlanFixtureDataSource
) : LearningPlanRepository {
    private val plan = MutableStateFlow(fixture.get())

    override fun observePlan(): Flow<LearningPlan> = plan.asStateFlow()

    override suspend fun updatePlan(dailyMinutes: Int, targetLevel: String) {
        plan.update { current ->
            current.copy(
                dailyMinutes = dailyMinutes.coerceIn(10, 30),
                targetLevel = "HSK 1",
                levelCategory = "HSK 1 · giao tiếp cơ bản"
            )
        }
    }

    override suspend fun selectLesson(lessonId: String) {
        plan.update { current ->
            val requested = current.topics.flatMap { it.lessons }
                .firstOrNull { it.id == lessonId } ?: return@update current
            if (requested.status == PlanLessonStatus.LOCKED) return@update current
            val updatedTopics = current.topics.map { topic -> topic.copy(lessons = topic.lessons.map { lesson ->
                    when {
                        lesson.id == lessonId && lesson.status != PlanLessonStatus.COMPLETED ->
                            lesson.copy(status = PlanLessonStatus.IN_PROGRESS)
                        lesson.id != lessonId && lesson.status == PlanLessonStatus.IN_PROGRESS ->
                            lesson.copy(status = PlanLessonStatus.LOCKED)
                        else -> lesson
                    }
                })
            }
            current.copy(
                topics = updatedTopics,
                topic = updatedTopics.firstOrNull { topic -> topic.lessons.any { it.id == lessonId } }
                    ?: current.topic
            )
        }
    }
}

@Singleton
class MockFlashcardRepositoryImpl @Inject constructor() : FlashcardRepository {
    private val cards = MutableStateFlow(MockFeatureDataSource.cardsForToday)

    override fun observeCardsForToday(): Flow<List<VocabularyFlashcard>> = cards.asStateFlow()

    override suspend fun toggleBookmark(cardId: String) {
        cards.update { current -> current.map { card ->
            if (card.id == cardId) card.copy(isBookmarked = !card.isBookmarked) else card
        } }
    }

    override suspend fun review(cardId: String, quality: Int) {
        cards.update { current -> current.filterNot { it.id == cardId } }
    }
}

@Singleton
class MockAccountSettingsRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource
) : AccountSettingsRepository {
    override fun observeAccountSettings(): Flow<AccountSettingsData> = kotlinx.coroutines.flow.combine(
        flowOf(MockFeatureDataSource.accountEmail to MockFeatureDataSource.accountId),
        preferences.isStreakWidgetAdded
    ) { (email, userId), widgetAdded -> AccountSettingsData(email, userId, widgetAdded) }

    override suspend fun setStreakWidgetAdded(added: Boolean) = preferences.setStreakWidgetAdded(added)
}
