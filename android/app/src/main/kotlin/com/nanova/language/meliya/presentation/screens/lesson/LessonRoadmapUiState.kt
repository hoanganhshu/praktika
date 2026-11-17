package com.nanova.language.meliya.presentation.screens.lesson

enum class LessonStatus {
    COMPLETED,
    IN_PROGRESS,
    LOCKED
}

enum class LessonNodeType {
    TROPHY, CLOSED_BOOK, READING, TARGET, GRAMMAR, PRESENTATION, VOCABULARY
}

data class LessonNodeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: LessonStatus,
    val type: LessonNodeType,
    val xp: Int,
    val durationMinutes: Int,
    val horizontalOffsetDp: Int = 0,
    val sectionTitle: String? = null,
    val progressPercent: Int = 0,
    val isPremium: Boolean = false
)

data class LessonRoadmapUiState(
    val languageName: String = "",
    val streakCount: Int = 0,
    val isVip: Boolean = false,
    val unitLevel: String = "",
    val unitTopic: String = "",
    val unitTitle: String = "",
    val nodes: List<LessonNodeItem> = emptyList(),
    val selectedNodeId: String = "",
    val selectedTab: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val selectedNode: LessonNodeItem?
        get() = nodes.firstOrNull { it.id == selectedNodeId }

}
