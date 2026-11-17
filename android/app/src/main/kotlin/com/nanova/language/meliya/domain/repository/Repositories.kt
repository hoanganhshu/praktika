package com.nanova.language.meliya.domain.repository

import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.model.PracticeModality
import com.nanova.language.meliya.domain.model.PracticeScenario
import com.nanova.language.meliya.domain.model.PremiumPlan
import com.nanova.language.meliya.domain.model.TopicCard
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.model.VocabularyItem
import com.nanova.language.meliya.domain.model.VocabularyCatalog
import com.nanova.language.meliya.domain.model.VocabularyDeck
import com.nanova.language.meliya.domain.model.ChatMessage
import com.nanova.language.meliya.domain.model.NotificationPreferences
import com.nanova.language.meliya.domain.model.StreakSummary
import com.nanova.language.meliya.domain.model.LearningPlan
import com.nanova.language.meliya.domain.model.VocabularyFlashcard
import com.nanova.language.meliya.domain.model.LessonRoadmap
import com.nanova.language.meliya.domain.model.WordOfDay
import com.nanova.language.meliya.domain.model.LessonConversationSeed
import com.nanova.language.meliya.domain.model.LessonProgress
import com.nanova.language.meliya.domain.model.PracticeCatalog
import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    fun getLanguages(): Flow<List<Language>>
    fun searchLanguages(query: String): Flow<List<Language>>
    suspend fun selectLanguage(id: String)
    fun getSelectedLanguage(): Flow<Language?>
    fun getNativeLanguage(): Flow<String> = kotlinx.coroutines.flow.flowOf("vi")
    suspend fun selectNativeLanguage(id: String) {}
    fun getNativeLanguages(): Flow<List<Language>> = kotlinx.coroutines.flow.flowOf(emptyList())
}

interface AppLanguageRepository {
    fun getAvailableLanguages(): Flow<List<Language>>
    fun getSelectedLanguageId(): Flow<String>
    suspend fun selectLanguage(id: String)
}

interface PracticeRepository {
    fun getCatalog(): Flow<PracticeCatalog>
    fun getModalities(): Flow<List<PracticeModality>>
    fun getScenarios(): Flow<List<PracticeScenario>>
    fun getTopicCards(): Flow<List<TopicCard>>
}

interface TutorRepository {
    fun getTutors(): Flow<List<Tutor>>
    suspend fun selectTutor(id: String)
    fun getSelectedTutor(): Flow<Tutor?>
}

interface UserRepository {
    fun getUserProfile(): Flow<UserProfile>
    suspend fun incrementStreak()
}

interface VocabularyRepository {
    fun getSurveyWords(): Flow<List<VocabularyItem>>
    fun getWordOfDay(): Flow<WordOfDay>
    fun getCatalog(): Flow<VocabularyCatalog>
    fun getDeck(deckId: String): Flow<VocabularyDeck?>
    suspend fun toggleWord(id: String)
}

interface PremiumRepository {
    fun getPlans(): Flow<List<PremiumPlan>>
}

interface OnboardingRepository {
    fun observeSession(): Flow<OnboardingSession>
    suspend fun saveAnswer(step: Int, key: String, value: String)
    suspend fun complete(): Boolean
}

interface ConversationRepository {
    fun getInitialMessages(): List<ChatMessage>
    suspend fun sendMessage(text: String, systemPrompt: String): ChatMessage
}

interface NotificationRepository {
    fun getNotificationPreferences(): Flow<NotificationPreferences>
    suspend fun setStreakReminder(enabled: Boolean)
    suspend fun setDailyReminder(enabled: Boolean)
    suspend fun setSmartReminder(enabled: Boolean)
    suspend fun setWordOfDayReminder(enabled: Boolean)
}

interface DayStreakRepository {
    fun observeStreak(): Flow<StreakSummary>
}

interface LearningPlanRepository {
    fun observePlan(): Flow<LearningPlan>
    suspend fun updatePlan(dailyMinutes: Int, targetLevel: String)
    suspend fun selectLesson(lessonId: String)
}

interface FlashcardRepository {
    fun observeCardsForToday(): Flow<List<VocabularyFlashcard>>
    suspend fun toggleBookmark(cardId: String)
    suspend fun review(cardId: String, quality: Int)
}

interface LessonRoadmapRepository {
    fun observeRoadmap(): Flow<LessonRoadmap>
}

interface LessonContentRepository {
    suspend fun getConversationSeed(lessonId: String): LessonConversationSeed
}

interface LearnerProgressRepository {
    /** Creates and persists the anonymous server profile when this device has none. */
    suspend fun startLesson(lessonId: String): LessonProgress
    /** Records an answer only after an explicit learner action; it never completes a lesson. */
    suspend fun recordActivityAttempt(activityId: String, score: Int?, passed: Boolean, answerPayload: String): com.nanova.language.meliya.domain.model.ActivityAttemptResult
    suspend fun completeLesson(lessonId: String): LessonProgress
}

interface AccountSettingsRepository {
    fun observeAccountSettings(): Flow<com.nanova.language.meliya.domain.model.AccountSettingsData>
    suspend fun setStreakWidgetAdded(added: Boolean)
}

data class OnboardingSession(
    val answersByStep: Map<Int, Map<String, String>> = emptyMap(),
    val isCompleted: Boolean = false
)
