package com.nanova.language.meliya.data.local.datasource

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.nanova.language.meliya.data.local.dto.LessonsResponseDto
import com.nanova.language.meliya.data.local.dto.StudyPlanDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeLessonRoadmapDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    /**
     * Deliberately uses the Meliya-owned JSON fixture while the local backend is unavailable.
     * The JSON IDs mirror the authored HSK 1 seed, so switching to Retrofit does not change
     * navigation IDs or turn the curriculum into the legacy English demo course.
     */
    fun getStudyPlan(): StudyPlanDto = readSection("lesson", "studyPlan", StudyPlanDto::class.java)

    fun getLessons(): LessonsResponseDto {
        val lesson = root().getAsJsonObject("lesson")
        return LessonsResponseDto(gson.fromJson(lesson.get("items"), Array<com.nanova.language.meliya.data.local.dto.LessonDto>::class.java).toList())
    }

    private fun root() = context.assets.open(DATA_FILE).bufferedReader().use { JsonParser.parseReader(it).asJsonObject }

    private fun <T> readSection(parent: String, child: String, type: Class<T>): T =
        checkNotNull(gson.fromJson(root().getAsJsonObject(parent).get(child), type)) {
            "Mock JSON section could not be parsed: $parent.$child"
        }

    private companion object {
        const val DATA_FILE = "mock/learning_data.json"
    }
}
