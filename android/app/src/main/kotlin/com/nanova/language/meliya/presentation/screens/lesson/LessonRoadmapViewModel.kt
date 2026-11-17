package com.nanova.language.meliya.presentation.screens.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.RoadmapLesson
import com.nanova.language.meliya.domain.model.RoadmapLessonStatus
import com.nanova.language.meliya.domain.usecase.GetUserProfileUseCase
import com.nanova.language.meliya.domain.usecase.ObserveLessonRoadmapUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class LessonRoadmapViewModel @Inject constructor(
    observeRoadmap: ObserveLessonRoadmapUseCase,
    getUserProfile: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LessonRoadmapUiState())
    val uiState = _uiState.asStateFlow()

    init {
        combine(observeRoadmap(), getUserProfile()) { roadmap, profile -> roadmap to profile }
            .onEach { (roadmap, profile) ->
                val nodes = roadmap.nodes.mapIndexed { index, node -> node.toUiItem(index) }
                _uiState.update { current ->
                    val selectedId = current.selectedNodeId
                        .takeIf { id -> nodes.any { it.id == id && it.status != LessonStatus.LOCKED } }
                        ?: nodes.firstOrNull { it.status == LessonStatus.IN_PROGRESS }?.id
                        ?: nodes.firstOrNull { it.status == LessonStatus.COMPLETED }?.id.orEmpty()
                    current.copy(
                        languageName = roadmap.languageName,
                        streakCount = profile.streakDays,
                        isVip = roadmap.isVip,
                        unitLevel = roadmap.level,
                        unitTopic = roadmap.topic,
                        unitTitle = roadmap.currentLessonTitle,
                        nodes = nodes,
                        selectedNodeId = selectedId,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
            .catch { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message) } }
            .launchIn(viewModelScope)
    }

    fun selectLesson(nodeId: String) {
        val target = _uiState.value.nodes.firstOrNull { it.id == nodeId }
        if (target != null && target.status != LessonStatus.LOCKED) {
            _uiState.update { it.copy(selectedNodeId = nodeId) }
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    private fun RoadmapLesson.toUiItem(index: Int) = LessonNodeItem(
        id = id,
        title = title,
        subtitle = subtitle,
        status = when (status) {
            RoadmapLessonStatus.COMPLETED -> LessonStatus.COMPLETED
            RoadmapLessonStatus.IN_PROGRESS -> LessonStatus.IN_PROGRESS
            RoadmapLessonStatus.LOCKED -> LessonStatus.LOCKED
        },
        type = LessonNodeType.valueOf(type.name),
        xp = experiencePoints,
        durationMinutes = durationMinutes,
        horizontalOffsetDp = listOf(0, 44, 0, -44)[index % 4],
        sectionTitle = sectionTitle,
        progressPercent = progressPercent,
        isPremium = isPremium
    )
}
