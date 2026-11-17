package com.nanova.language.meliya.data.local.datasource

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.nanova.language.meliya.data.local.dto.LessonsResponseDto
import com.nanova.language.meliya.data.local.dto.StudyPlanDto
import com.nanova.language.meliya.domain.model.LearningPlan
import com.nanova.language.meliya.domain.model.PlanLesson
import com.nanova.language.meliya.domain.model.PlanLessonStatus
import com.nanova.language.meliya.domain.model.PlanTopic
import com.nanova.language.meliya.domain.model.PlanUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Meliya-owned offline plan, used only until the plan endpoint is available. */
@Singleton
class LearningPlanFixtureDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    fun get(): LearningPlan {
        val root = context.assets.open("mock/learning_data.json").bufferedReader().use { JsonParser.parseReader(it).asJsonObject }
        val lessonSection = root.getAsJsonObject("lesson")
        val studyPlan = gson.fromJson(lessonSection.get("studyPlan"), StudyPlanDto::class.java)
        val lessons = gson.fromJson(lessonSection.get("items"), Array<com.nanova.language.meliya.data.local.dto.LessonDto>::class.java).toList()
        val lessonsByUnit = lessons.groupBy { it.unitId }
        val topics = studyPlan.categories.sortedBy { it.displayOrder }.mapIndexed { index, category ->
            val units = category.units.sortedBy { it.displayOrder }.map { unit ->
                PlanUnit(
                    id = unit.id,
                    title = unit.name,
                    type = unit.type,
                    lessons = lessonsByUnit[unit.id].orEmpty().sortedBy { it.displayOrder }.map { lesson ->
                        PlanLesson(
                            id = lesson.id,
                            title = lesson.name,
                            status = when (lesson.status.uppercase()) {
                                "COMPLETED" -> PlanLessonStatus.COMPLETED
                                "IN_PROGRESS", "AVAILABLE", "STARTED" -> PlanLessonStatus.IN_PROGRESS
                                else -> PlanLessonStatus.LOCKED
                            }
                        )
                    }
                )
            }
            PlanTopic(
                id = category.id,
                title = category.name,
                topicNumber = "HSK 1 · Chủ đề ${index + 1}",
                lessons = units.flatMap { it.lessons },
                units = units
            )
        }
        val firstTopic = checkNotNull(topics.firstOrNull()) { "HSK 1 plan has no categories" }
        return LearningPlan(
            languageName = studyPlan.languageName,
            levelCategory = "HSK 1 · ${topics.size} chủ đề",
            topic = firstTopic,
            topics = topics,
            availableLanguages = listOf(studyPlan.languageName),
            dailyMinutes = 15,
            targetLevel = studyPlan.currentLevel
        )
    }

    private fun <T> read(path: String, type: Class<T>): T = context.assets.open(path)
        .bufferedReader()
        .use { reader -> checkNotNull(gson.fromJson(reader, type)) { "$path could not be parsed" } }
}
