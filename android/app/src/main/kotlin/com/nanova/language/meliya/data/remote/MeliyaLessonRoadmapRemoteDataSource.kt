package com.nanova.language.meliya.data.remote

import com.nanova.language.meliya.data.local.dto.LessonDto
import com.nanova.language.meliya.data.local.dto.LessonsResponseDto
import com.nanova.language.meliya.data.local.dto.StudyPlanCategoryDto
import com.nanova.language.meliya.data.local.dto.StudyPlanDto
import com.nanova.language.meliya.data.local.dto.StudyPlanUnitDto
import com.nanova.language.meliya.data.local.LearnerIdentityProvider
import javax.inject.Inject
import javax.inject.Singleton

/** Adapts the authored backend contract to the existing, UI-independent roadmap DTOs. */
@Singleton
class MeliyaLessonRoadmapRemoteDataSource @Inject constructor(
    private val api: PraktikaApiService,
    private val learnerIdentity: LearnerIdentityProvider
) {
    suspend fun load(): Pair<StudyPlanDto, LessonsResponseDto> {
        val course = api.getLearningCourses()
            .filter { it.isPublished && it.learningLanguageCode == "zh" && it.nativeLanguageCode == "vi" }
            .minByOrNull { it.displayOrder }
            ?: error("No published Chinese-Vietnamese learning course is available")
        val tree = api.getLearningCourseTree(course.id)
        val progressByLesson = api.getCourseLessonProgress(
            learnerId = learnerIdentity.getOrCreateId(),
            courseId = course.id
        ).associateBy { it.lessonId }
        val categories = tree.categories.map { category ->
            StudyPlanCategoryDto(
                id = category.id,
                name = category.title,
                description = category.description,
                displayOrder = category.displayOrder,
                status = "AVAILABLE",
                units = category.units.map { unit ->
                    StudyPlanUnitDto(
                        id = unit.id,
                        name = unit.title,
                        subtitle = unit.learningObjective,
                        description = unit.learningObjective,
                        emoji = "",
                        type = "LESSON",
                        displayOrder = unit.displayOrder,
                        status = "AVAILABLE",
                        progressPercent = 0,
                        lessonCount = unit.lessons.size
                    )
                }
            )
        }
        val authoredLessons = tree.categories
            .sortedBy { it.displayOrder }
            .flatMap { category -> category.units.sortedBy { it.displayOrder } }
            .flatMap { unit -> unit.lessons.sortedBy { it.displayOrder }.map { unit to it } }
        val lessons = authoredLessons.mapIndexed { globalIndex, (unit, lesson) ->
            val remoteStatus = progressByLesson[lesson.id]?.status
            LessonDto(
                id = lesson.id,
                unitId = unit.id,
                activityId = lesson.slug,
                name = lesson.title,
                subtitle = lesson.subtitle.orEmpty(),
                description = lesson.learningObjective,
                activityType = if (globalIndex % 3 == 0) "VOCABULARY" else "SPEAKING",
                displayOrder = lesson.displayOrder,
                // The existing roadmap has no separate AVAILABLE visual state; it is rendered as the active node.
                status = when (remoteStatus) {
                    "COMPLETED" -> "COMPLETED"
                    "IN_PROGRESS", "AVAILABLE" -> "IN_PROGRESS"
                    "LOCKED" -> "LOCKED"
                    else -> if (globalIndex == 0) "IN_PROGRESS" else "LOCKED"
                },
                experiencePoints = lesson.awardXp,
                durationMinutes = lesson.estimatedMinutes,
                isReplayable = true,
                isPremium = false,
                pinnedAvatarId = null,
                latestSession = null
            )
        }
        return StudyPlanDto(
            id = tree.id,
            courseId = tree.id,
            languageName = "Chinese",
            studyLanguage = tree.learningLanguageCode,
            currentLevel = tree.hskBand,
            targetLevel = tree.hskBand,
            status = "ACTIVE",
            isVip = false,
            categories = categories
        ) to LessonsResponseDto(lessons)
    }
}
