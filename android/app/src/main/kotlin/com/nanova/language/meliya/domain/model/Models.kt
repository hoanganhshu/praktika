package com.nanova.language.meliya.domain.model

import java.time.LocalDate

data class Language(
    val id: String,
    val name: String,
    val nativeName: String,
    val flagEmoji: String,
    val isPopular: Boolean = false,
    val isEmptySlot: Boolean = false
)

data class PracticeModality(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val badge: String? = null
)

data class PracticeScenario(
    val id: String,
    val title: String,
    val durationText: String,
    val level: String,
    val iconEmoji: String
)

data class PracticeSessionConfig(
    val modeId: String,
    val scenarioId: String? = null,
    val topicId: String? = null
)

data class LessonConversationSeed(
    val lessonTitle: String,
    val hintPrompt: String,
    val messages: List<LessonConversationLine>,
    val activities: List<LessonPracticeActivity> = emptyList(),
    val vocabulary: List<LessonVocabularyEntry> = emptyList(),
    val sentences: List<LessonSentenceEntry> = emptyList(),
    val grammar: List<LessonGrammarEntry> = emptyList()
)

/** A server-authored lesson step. Its content is deliberately kept small and UI-neutral. */
data class LessonPracticeActivity(
    val id: String,
    val type: String,
    val instructionVi: String,
    val prompt: String? = null,
    val options: List<String> = emptyList(),
    val correctIndex: Int? = null,
    val targetText: String? = null,
    val targetPinyin: String? = null,
    val passScore: Int
)

data class LessonVocabularyEntry(
    val simplified: String,
    val pinyin: String,
    val vietnameseMeaning: String,
    val exampleZh: String? = null,
    val exampleVi: String? = null
)

data class LessonSentenceEntry(
    val chineseText: String,
    val pinyin: String,
    val vietnameseText: String
)

data class LessonGrammarEntry(
    val title: String,
    val explanationVi: String,
    val pattern: String? = null
)

data class LessonProgress(
    val lessonId: String,
    val status: String,
    val earnedXp: Int = 0
)

data class ActivityAttemptResult(
    val activityId: String,
    val passed: Boolean,
    val score: Int?
)

data class LessonConversationLine(
    val id: String,
    val sender: String,
    val text: String,
    val translation: String
)

data class TopicCard(
    val id: String,
    val title: String,
    val category: String,
    val tutorName: String,
    val tutorAvatarUrl: String,
    val lessonCount: Int,
    val accentTag: String
)

data class PracticeCampaign(
    val id: String,
    val title: String,
    val subtitle: String,
    val ctaTitle: String,
    val isPremium: Boolean
)

data class PracticeActivity(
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

data class PracticeCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageKey: String,
    val activityCount: Int,
    val activities: List<PracticeActivity>,
    val cdnImage: String = ""
)

data class PracticeCategory(
    val id: String,
    val title: String,
    val displayOrder: Int,
    val collections: List<PracticeCollection>
)

data class CustomPracticeActivity(
    val id: String,
    val title: String,
    val activityType: String,
    val topic: String,
    val iconEmoji: String
)

data class PracticeCatalog(
    val campaign: PracticeCampaign?,
    val fastScenarios: List<PracticeScenario>,
    val categories: List<PracticeCategory>,
    val customActivities: List<CustomPracticeActivity>
)

data class Tutor(
    val id: String,
    val name: String,
    val accent: String,
    val avatarUrl: String,
    val tags: List<String>,
    val description: String,
    val rating: Double,
    val previewVideoPrompt: String
)

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val timestamp: String,
    val audioDurationSeconds: Int = 3,
    val audioUrl: String? = null
)

data class UserProfile(
    val name: String,
    val level: String,
    val avatarUrl: String,
    val streakDays: Int,
    val rememberedWords: Int,
    val conversationMinutes: Int,
    val currentTutor: Tutor,
    val targetLanguage: String,
    val email: String = "",
    val bestStreakDays: Int = 0,
    val weeklyActiveDates: Set<LocalDate> = emptySet(),
    val completedLessonsCount: Int = 0,
    val recentLessons: List<CompletedLesson> = emptyList()
)

data class CompletedLesson(
    val id: String,
    val title: String,
    val category: String,
    val completedAt: LocalDate
)

data class VocabularyItem(
    val id: String,
    val word: String,
    val phonetic: String,
    val vietnameseMeaning: String,
    val isSelected: Boolean = false
)

data class VocabularyDeck(
    val id: String,
    val title: String,
    val iconEmoji: String,
    val hskLevel: Int,
    val wordIds: List<String>,
    val words: List<VocabularyItem>,
    val isAdded: Boolean = false
)

data class VocabularyCatalog(
    val wordOfDay: WordOfDay,
    val words: List<VocabularyItem>,
    val decks: List<VocabularyDeck>,
    val currentLearningNodeId: String,
    val todayWordIds: List<String>
)

data class WordOfDay(
    val id: String,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaning: String,
    val definition: String,
    val example: String,
    val exampleTranslation: String
)

data class PremiumPlan(
    val id: String,
    val name: String,
    val price: String,
    val billingCycle: String,
    val savingsBadge: String? = null,
    val isDefault: Boolean = false
)

data class NotificationPreferences(
    val isStreakReminderEnabled: Boolean = true,
    val isDailyReminderEnabled: Boolean = false,
    val isSmartReminderEnabled: Boolean = false,
    val isWordOfDayReminderEnabled: Boolean = false
)

data class StreakSummary(
    val currentStreak: Int,
    val gemCount: Int,
    val activeDates: Set<LocalDate>
)

enum class PlanLessonStatus { COMPLETED, IN_PROGRESS, LOCKED }

data class PlanLesson(
    val id: String,
    val title: String,
    val status: PlanLessonStatus
)

data class PlanUnit(
    val id: String,
    val title: String,
    val type: String,
    val lessons: List<PlanLesson>
)

data class PlanTopic(
    val id: String,
    val title: String,
    val topicNumber: String,
    val lessons: List<PlanLesson>,
    val units: List<PlanUnit> = emptyList()
)

data class LearningPlan(
    val languageName: String,
    val levelCategory: String,
    val topic: PlanTopic,
    val topics: List<PlanTopic> = listOf(topic),
    val availableLanguages: List<String>,
    val dailyMinutes: Int,
    val targetLevel: String
)

data class VocabularyFlashcard(
    val id: String,
    val word: String,
    val phonetic: String,
    val definition: String,
    val vietnameseMeaning: String,
    val isBookmarked: Boolean = false
)

enum class RoadmapLessonStatus { COMPLETED, IN_PROGRESS, LOCKED }
enum class RoadmapLessonType {
    TROPHY, CLOSED_BOOK, READING, TARGET, GRAMMAR, PRESENTATION, VOCABULARY
}

data class RoadmapLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: RoadmapLessonStatus,
    val type: RoadmapLessonType,
    val experiencePoints: Int,
    val durationMinutes: Int,
    val sectionTitle: String? = null,
    val unitId: String = "",
    val activityId: String = "",
    val displayOrder: Int = 0,
    val description: String = "",
    val isReplayable: Boolean = true,
    val isPremium: Boolean = false,
    val pinnedAvatarId: String? = null,
    val progressPercent: Int = 0,
    val latestSessionId: String? = null
)

data class LessonRoadmap(
    val languageName: String,
    val level: String,
    val topic: String,
    val currentLessonTitle: String,
    val nodes: List<RoadmapLesson>,
    val isVip: Boolean = false,
    val id: String = "",
    val courseId: String = "",
    val studyLanguage: String = "",
    val targetLevel: String = ""
)

data class AccountSettingsData(
    val email: String,
    val userId: String,
    val isStreakWidgetAdded: Boolean = false
)
