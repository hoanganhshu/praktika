package com.nanova.language.meliya.data.mapper

import com.nanova.language.meliya.data.local.dto.LessonDto
import com.nanova.language.meliya.data.local.dto.LessonsResponseDto
import com.nanova.language.meliya.data.local.dto.StudyPlanDto
import com.nanova.language.meliya.domain.model.LessonRoadmap
import com.nanova.language.meliya.domain.model.RoadmapLesson
import com.nanova.language.meliya.domain.model.RoadmapLessonStatus
import com.nanova.language.meliya.domain.model.RoadmapLessonType
import javax.inject.Inject

class LessonRoadmapMapper @Inject constructor() {
    fun map(studyPlan: StudyPlanDto, lessonsResponse: LessonsResponseDto): LessonRoadmap {
        val orderedUnits = studyPlan.categories
            .sortedBy { it.displayOrder }
            .flatMap { category -> category.units.sortedBy { it.displayOrder } }
        val unitById = orderedUnits.associateBy { it.id }
        val unitOrder = orderedUnits.mapIndexed { index, unit -> unit.id to index }.toMap()

        val orderedLessonDtos = lessonsResponse.items
            .filter { it.unitId in unitById }
            .sortedWith(compareBy<LessonDto>({ unitOrder[it.unitId] ?: Int.MAX_VALUE }, { it.displayOrder }))

        val lessons = orderedLessonDtos
            .mapIndexed { index, lesson ->
                val previousUnitId = orderedLessonDtos.getOrNull(index - 1)?.unitId
                lesson.toDomain(
                    sectionTitle = unitById[lesson.unitId]?.name.takeIf { lesson.unitId != previousUnitId }
                )
            }

        val activeLesson = lessons.firstOrNull { it.status == RoadmapLessonStatus.IN_PROGRESS }
            ?: lessons.firstOrNull { it.status != RoadmapLessonStatus.LOCKED }
            ?: lessons.firstOrNull()
        val activeUnit = activeLesson?.unitId?.let(unitById::get) ?: orderedUnits.firstOrNull()

        return LessonRoadmap(
            languageName = studyPlan.languageName,
            level = studyPlan.currentLevel,
            topic = studyPlan.categories.firstOrNull()?.name.orEmpty(),
            currentLessonTitle = activeUnit?.name ?: activeLesson?.title.orEmpty(),
            nodes = lessons,
            isVip = studyPlan.isVip,
            id = studyPlan.id,
            courseId = studyPlan.courseId,
            studyLanguage = studyPlan.studyLanguage,
            targetLevel = studyPlan.targetLevel
        )
    }

    private fun LessonDto.toDomain(sectionTitle: String?) = RoadmapLesson(
        id = id,
        title = name,
        subtitle = subtitle,
        status = status.toRoadmapStatus(),
        type = activityType.toRoadmapType(),
        experiencePoints = experiencePoints,
        durationMinutes = durationMinutes,
        sectionTitle = sectionTitle,
        unitId = unitId,
        activityId = activityId,
        displayOrder = displayOrder,
        description = description,
        isReplayable = isReplayable,
        isPremium = isPremium,
        pinnedAvatarId = pinnedAvatarId,
        progressPercent = latestSession?.progressPercent ?: 0,
        latestSessionId = latestSession?.id
    )

    private fun String.toRoadmapStatus() = when (uppercase()) {
        "COMPLETED" -> RoadmapLessonStatus.COMPLETED
        "IN_PROGRESS", "AVAILABLE", "STARTED" -> RoadmapLessonStatus.IN_PROGRESS
        else -> RoadmapLessonStatus.LOCKED
    }

    private fun String.toRoadmapType() = when (uppercase()) {
        "VOCABULARY" -> RoadmapLessonType.VOCABULARY
        "GRAMMAR" -> RoadmapLessonType.GRAMMAR
        "READING" -> RoadmapLessonType.READING
        "SPEAKING" -> RoadmapLessonType.PRESENTATION
        "TARGET" -> RoadmapLessonType.TARGET
        "INTERESTS" -> RoadmapLessonType.TARGET
        "COMMUNICATION" -> RoadmapLessonType.TARGET
        "REVIEW", "MILESTONE" -> RoadmapLessonType.TROPHY
        "LISTENING" -> RoadmapLessonType.CLOSED_BOOK
        else -> RoadmapLessonType.CLOSED_BOOK
    }
}
