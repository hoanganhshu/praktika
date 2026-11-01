package com.example.praktika.domain.model

data class Language(
    val id: String,
    val name: String,
    val nativeName: String,
    val flagEmoji: String,
    val isPopular: Boolean = false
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

data class TopicCard(
    val id: String,
    val title: String,
    val category: String,
    val tutorName: String,
    val tutorAvatarUrl: String,
    val lessonCount: Int,
    val accentTag: String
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

data class UserProfile(
    val name: String,
    val level: String,
    val avatarUrl: String,
    val streakDays: Int,
    val rememberedWords: Int,
    val conversationMinutes: Int,
    val currentTutor: Tutor,
    val targetLanguage: String
)

data class VocabularyItem(
    val id: String,
    val word: String,
    val phonetic: String,
    val vietnameseMeaning: String,
    val isSelected: Boolean = false
)

data class PremiumPlan(
    val id: String,
    val name: String,
    val price: String,
    val billingCycle: String,
    val savingsBadge: String? = null,
    val isDefault: Boolean = false
)
