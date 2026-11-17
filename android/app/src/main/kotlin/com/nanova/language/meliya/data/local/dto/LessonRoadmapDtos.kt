package com.nanova.language.meliya.data.local.dto

data class StudyPlanDto(
    val id: String,
    val courseId: String,
    val languageName: String,
    val studyLanguage: String,
    val currentLevel: String,
    val targetLevel: String,
    val status: String,
    val isVip: Boolean,
    val categories: List<StudyPlanCategoryDto>
)

data class StudyPlanCategoryDto(
    val id: String,
    val name: String,
    val description: String,
    val displayOrder: Int,
    val status: String,
    val units: List<StudyPlanUnitDto>
)

data class StudyPlanUnitDto(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val emoji: String,
    val type: String,
    val displayOrder: Int,
    val status: String,
    val progressPercent: Int,
    val lessonCount: Int
)

data class LessonsResponseDto(
    val items: List<LessonDto>
)

data class LessonDto(
    val id: String,
    val unitId: String,
    val activityId: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val activityType: String,
    val displayOrder: Int,
    val status: String,
    val experiencePoints: Int,
    val durationMinutes: Int,
    val isReplayable: Boolean,
    val isPremium: Boolean,
    val pinnedAvatarId: String?,
    val latestSession: LessonSessionDto?
)

data class LessonSessionDto(
    val id: String,
    val status: String,
    val score: Int?,
    val progressPercent: Int,
    val completedAt: String?
)
