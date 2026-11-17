package com.nanova.language.meliya.data.mapper

import com.google.common.truth.Truth.assertThat
import com.nanova.language.meliya.data.local.dto.LessonDto
import com.nanova.language.meliya.data.local.dto.LessonsResponseDto
import com.nanova.language.meliya.data.local.dto.StudyPlanCategoryDto
import com.nanova.language.meliya.data.local.dto.StudyPlanDto
import com.nanova.language.meliya.data.local.dto.StudyPlanUnitDto
import com.nanova.language.meliya.domain.model.RoadmapLessonStatus
import com.nanova.language.meliya.domain.model.RoadmapLessonType
import org.junit.Test

class LessonRoadmapMapperTest {
    private val mapper = LessonRoadmapMapper()

    @Test
    fun `map orders units and lessons and preserves backend fields`() {
        val plan = StudyPlanDto(
            id = "plan",
            courseId = "course",
            languageName = "English",
            studyLanguage = "en",
            currentLevel = "A2",
            targetLevel = "B1",
            status = "IN_PROGRESS",
            isVip = false,
            categories = listOf(
                StudyPlanCategoryDto(
                    id = "category",
                    name = "Topic",
                    description = "Description",
                    displayOrder = 1,
                    status = "IN_PROGRESS",
                    units = listOf(
                        unit(id = "unit_2", name = "Second unit", order = 2),
                        unit(id = "unit_1", name = "First unit", order = 1)
                    )
                )
            )
        )
        val lessons = LessonsResponseDto(
            items = listOf(
                lesson(id = "lesson_2", unitId = "unit_1", order = 2, status = "IN_PROGRESS", type = "SPEAKING"),
                lesson(id = "lesson_3", unitId = "unit_2", order = 1, status = "LOCKED", type = "GRAMMAR"),
                lesson(id = "lesson_1", unitId = "unit_1", order = 1, status = "COMPLETED", type = "VOCABULARY")
            )
        )

        val result = mapper.map(plan, lessons)

        assertThat(result.nodes.map { it.id }).containsExactly("lesson_1", "lesson_2", "lesson_3").inOrder()
        assertThat(result.nodes[0].sectionTitle).isEqualTo("First unit")
        assertThat(result.nodes[1].sectionTitle).isNull()
        assertThat(result.nodes[2].sectionTitle).isEqualTo("Second unit")
        assertThat(result.nodes[1].status).isEqualTo(RoadmapLessonStatus.IN_PROGRESS)
        assertThat(result.nodes[1].type).isEqualTo(RoadmapLessonType.PRESENTATION)
        assertThat(result.currentLessonTitle).isEqualTo("First unit")
        assertThat(result.id).isEqualTo("plan")
    }

    private fun unit(id: String, name: String, order: Int) = StudyPlanUnitDto(
        id = id,
        name = name,
        subtitle = "Subtitle",
        description = "Description",
        emoji = "icon",
        type = "SPEAKING",
        displayOrder = order,
        status = "IN_PROGRESS",
        progressPercent = 0,
        lessonCount = 2
    )

    private fun lesson(
        id: String,
        unitId: String,
        order: Int,
        status: String,
        type: String
    ) = LessonDto(
        id = id,
        unitId = unitId,
        activityId = "activity_$id",
        name = id,
        subtitle = "Subtitle",
        description = "Description",
        activityType = type,
        displayOrder = order,
        status = status,
        experiencePoints = 20,
        durationMinutes = 5,
        isReplayable = true,
        isPremium = false,
        pinnedAvatarId = null,
        latestSession = null
    )
}
