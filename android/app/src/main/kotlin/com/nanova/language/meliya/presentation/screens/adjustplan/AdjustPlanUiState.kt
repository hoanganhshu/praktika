package com.nanova.language.meliya.presentation.screens.adjustplan

import com.nanova.language.meliya.domain.model.PlanLesson
import com.nanova.language.meliya.domain.model.PlanLessonStatus

typealias LessonItemStatus = PlanLessonStatus
typealias PlanLessonItem = PlanLesson


data class AdjustPlanUiState(
    val languageName: String = "",
    val levelCategory: String = "",
    val currentTopic: TopicModule = TopicModule("", "", "", lessons = emptyList()),
    val topics: List<TopicModule> = emptyList(),
    val availableLanguages: List<String> = emptyList(),
    val isAdjustingModalOpen: Boolean = false,
    val selectedDailyMinutes: Int = 15,
    val selectedTargetLevel: String = "HSK 1",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class TopicModule(
    val id: String,
    val title: String,
    val topicNumber: String,
    val isExpanded: Boolean = true,
    val lessons: List<PlanLessonItem>,
    val units: List<UnitModule> = emptyList()
)

data class UnitModule(
    val id: String,
    val title: String,
    val type: String,
    val lessons: List<PlanLessonItem>
)
