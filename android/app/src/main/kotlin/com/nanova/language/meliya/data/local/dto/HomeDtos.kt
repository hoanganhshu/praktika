package com.nanova.language.meliya.data.local.dto

import com.nanova.language.meliya.data.remote.PracticeModalityDto
import com.nanova.language.meliya.data.remote.PracticeScenarioDto
import com.nanova.language.meliya.data.remote.TopicCardDto

data class PracticeCatalogDto(
    val modalities: List<PracticeModalityDto>,
    val scenarios: List<PracticeScenarioDto>,
    val topics: List<TopicCardDto>,
    val campaign: PracticeCampaignDto? = null,
    val categories: List<PracticeCategoryDto> = emptyList(),
    val customActivities: List<CustomPracticeActivityDto> = emptyList()
)

data class PracticeCampaignDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val ctaTitle: String,
    val isPremium: Boolean
)

data class PracticeCategoryDto(
    val id: String,
    val title: String,
    val displayOrder: Int,
    val collections: List<PracticeCollectionDto>
)

data class PracticeCollectionDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageKey: String,
    val activityCount: Int,
    val activities: List<PracticeActivityDto>,
    val cdnImage: String = ""
)

data class PracticeActivityDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val activityType: String,
    val iconEmoji: String,
    val durationMinutes: Int,
    val level: String,
    val isPremium: Boolean,
    val cdnImage: String = "",
    val localImageKey: String = ""
)

data class CustomPracticeActivityDto(
    val id: String,
    val title: String,
    val activityType: String,
    val topic: String,
    val iconEmoji: String
)

data class UserProfileDto(
    val name: String,
    val level: String,
    val avatarUrl: String,
    val streakDays: Int,
    val rememberedWords: Int,
    val conversationMinutes: Int,
    val targetLanguage: String,
    val email: String,
    val bestStreakDays: Int,
    val weeklyActiveDaysAgo: List<Long>,
    val streakDates: List<String> = emptyList(),
    val completedLessonsCount: Int,
    val currentTutor: TutorDto,
    val recentLessons: List<CompletedLessonDto>
)

data class TutorDto(
    val id: String,
    val name: String,
    val accent: String,
    val avatarUrl: String,
    val tags: List<String>,
    val description: String,
    val rating: Double,
    val previewVideoPrompt: String
)

data class CompletedLessonDto(
    val id: String,
    val title: String,
    val category: String,
    val completedDaysAgo: Long = 0,
    val completedAt: String? = null
)

data class VocabularyCatalogDto(
    val wordOfDay: WordOfDayDto,
    val words: List<VocabularyItemDto>,
    val decks: List<VocabularyDeckDto> = emptyList(),
    val currentLearningNodeId: String = "",
    val todayWordIds: List<String> = emptyList()
)

data class VocabularyItemDto(
    val id: String,
    val word: String,
    val phonetic: String,
    val vietnameseMeaning: String,
    val definition: String = "",
    val sourceNodeIds: List<String> = emptyList()
)

data class VocabularyDeckDto(
    val id: String,
    val title: String,
    val iconEmoji: String,
    val hskLevel: Int = 1,
    val wordIds: List<String>,
    val isAdded: Boolean = false
)

data class WordOfDayDto(
    val id: String,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaning: String,
    val definition: String,
    val example: String,
    val exampleTranslation: String
)
