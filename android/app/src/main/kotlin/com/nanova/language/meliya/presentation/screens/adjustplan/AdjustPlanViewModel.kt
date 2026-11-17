package com.nanova.language.meliya.presentation.screens.adjustplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.ObserveLearningPlanUseCase
import com.nanova.language.meliya.domain.usecase.SelectPlanLessonUseCase
import com.nanova.language.meliya.domain.usecase.UpdateLearningPlanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdjustPlanViewModel @Inject constructor(
    observePlan: ObserveLearningPlanUseCase,
    private val updatePlan: UpdateLearningPlanUseCase,
    private val selectPlanLesson: SelectPlanLessonUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdjustPlanUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observePlan()
            .onEach { plan ->
                _uiState.update { current ->
                    current.copy(
                        languageName = plan.languageName,
                        levelCategory = plan.levelCategory,
                        currentTopic = TopicModule(
                            id = plan.topic.id,
                            title = plan.topic.title,
                            topicNumber = plan.topic.topicNumber,
                            isExpanded = current.currentTopic.isExpanded,
                            lessons = plan.topic.lessons
                        ),
                        topics = plan.topics.map { topic ->
                            TopicModule(
                                id = topic.id,
                                title = topic.title,
                                topicNumber = topic.topicNumber,
                                isExpanded = current.topics.firstOrNull { it.id == topic.id }?.isExpanded
                                    ?: (topic.id == plan.topics.firstOrNull()?.id),
                                lessons = topic.lessons,
                                units = topic.units.map { unit ->
                                    UnitModule(unit.id, unit.title, unit.type, unit.lessons)
                                }
                            )
                        },
                        availableLanguages = plan.availableLanguages,
                        selectedDailyMinutes = plan.dailyMinutes,
                        selectedTargetLevel = plan.targetLevel,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
            .catch { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message) } }
            .launchIn(viewModelScope)
    }

    fun toggleTopicExpanded(topicId: String) {
        _uiState.update { current ->
            current.copy(topics = current.topics.map { topic ->
                if (topic.id == topicId) topic.copy(isExpanded = !topic.isExpanded) else topic
            })
        }
    }

    fun selectLesson(lessonId: String) {
        if (_uiState.value.topics.flatMap { it.lessons }.none { it.id == lessonId && it.status != LessonItemStatus.LOCKED }) return
        viewModelScope.launch { selectPlanLesson(lessonId) }
    }

    fun openAdjustModal() = _uiState.update { it.copy(isAdjustingModalOpen = true) }

    fun closeAdjustModal() = _uiState.update { it.copy(isAdjustingModalOpen = false) }

    fun setDailyMinutes(minutes: Int) {
        _uiState.update { it.copy(selectedDailyMinutes = minutes.coerceIn(10, 30)) }
    }

    fun setTargetLevel(level: String) = _uiState.update { it.copy(selectedTargetLevel = level) }

    fun saveAdjustments(dailyMinutes: Int, targetLevel: String) {
        viewModelScope.launch {
            runCatching { updatePlan(dailyMinutes.coerceIn(10, 30), targetLevel) }
                .onSuccess { _uiState.update { it.copy(isAdjustingModalOpen = false, errorMessage = null) } }
                .onFailure { error -> _uiState.update { it.copy(errorMessage = error.message) } }
        }
    }
}
