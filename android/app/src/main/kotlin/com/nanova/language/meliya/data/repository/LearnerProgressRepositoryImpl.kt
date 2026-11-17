package com.nanova.language.meliya.data.repository

import com.nanova.language.meliya.data.local.LearnerIdentityProvider
import com.nanova.language.meliya.data.remote.PraktikaApiService
import com.nanova.language.meliya.domain.model.LessonProgress
import com.nanova.language.meliya.domain.model.ActivityAttemptResult
import com.nanova.language.meliya.domain.repository.LearnerProgressRepository
import javax.inject.Inject
import javax.inject.Singleton

/** Bridges anonymous device state to the learner profile owned by the backend. */
@Singleton
class LearnerProgressRepositoryImpl @Inject constructor(
    private val api: PraktikaApiService,
    private val learnerIdentity: LearnerIdentityProvider
) : LearnerProgressRepository {

    override suspend fun startLesson(lessonId: String): LessonProgress {
        val learnerId = learnerIdentity.getOrCreateId()
        val progress = api.startLesson(learnerId, lessonId)
        return LessonProgress(lessonId = progress.lessonId, status = progress.status, earnedXp = progress.earnedXp ?: 0)
    }

    override suspend fun recordActivityAttempt(activityId: String, score: Int?, passed: Boolean, answerPayload: String): ActivityAttemptResult {
        val result = api.recordActivityAttempt(
            learnerId = learnerIdentity.getOrCreateId(),
            activityId = activityId,
            request = com.nanova.language.meliya.data.remote.ActivityAttemptRequest(score, passed, answerPayload)
        )
        return ActivityAttemptResult(activityId, result.passed, result.score)
    }

    override suspend fun completeLesson(lessonId: String): LessonProgress {
        val result = api.completeLesson(learnerIdentity.getOrCreateId(), lessonId, com.nanova.language.meliya.data.remote.CompleteLessonRequest())
        return LessonProgress(result.lesson.lessonId, result.lesson.status, result.lesson.earnedXp ?: 0)
    }

}
