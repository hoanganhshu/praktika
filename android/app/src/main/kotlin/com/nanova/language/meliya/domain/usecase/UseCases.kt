package com.nanova.language.meliya.domain.usecase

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
import com.nanova.language.meliya.domain.repository.LanguageRepository
import com.nanova.language.meliya.domain.repository.PracticeRepository
import com.nanova.language.meliya.domain.repository.PremiumRepository
import com.nanova.language.meliya.domain.repository.TutorRepository
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.domain.repository.VocabularyRepository
import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.repository.ConversationRepository
import com.nanova.language.meliya.domain.repository.AppLanguageRepository
import com.nanova.language.meliya.domain.repository.DayStreakRepository
import com.nanova.language.meliya.domain.repository.LearningPlanRepository
import com.nanova.language.meliya.domain.repository.FlashcardRepository
import com.nanova.language.meliya.domain.repository.LessonRoadmapRepository
import com.nanova.language.meliya.domain.repository.LessonContentRepository
import com.nanova.language.meliya.domain.repository.LearnerProgressRepository
import com.nanova.language.meliya.domain.repository.AccountSettingsRepository
import com.nanova.language.meliya.domain.model.LearningPlan
import com.nanova.language.meliya.domain.model.StreakSummary
import com.nanova.language.meliya.domain.model.VocabularyFlashcard
import com.nanova.language.meliya.domain.model.LessonRoadmap
import com.nanova.language.meliya.domain.model.AccountSettingsData
import com.nanova.language.meliya.domain.model.WordOfDay
import com.nanova.language.meliya.domain.model.PracticeCampaign
import com.nanova.language.meliya.domain.model.PracticeCategory
import com.nanova.language.meliya.domain.model.CustomPracticeActivity
import com.nanova.language.meliya.domain.model.ChatMessage
import com.nanova.language.meliya.domain.model.LessonConversationSeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetLanguagesUseCase @Inject constructor(private val repository: LanguageRepository) {
    operator fun invoke(query: String = ""): Flow<List<Language>> {
        return if (query.isBlank()) {
            repository.getLanguages()
        } else {
            repository.searchLanguages(query)
        }
    }
}

class SelectLanguageUseCase @Inject constructor(private val repository: LanguageRepository) {
    suspend operator fun invoke(id: String) = repository.selectLanguage(id)
}

class GetSelectedLanguageUseCase @Inject constructor(private val repository: LanguageRepository) {
    operator fun invoke(): Flow<Language?> = repository.getSelectedLanguage()
}

class GetNativeLanguageUseCase @Inject constructor(private val repository: LanguageRepository) {
    operator fun invoke(): Flow<String> = repository.getNativeLanguage()
}

class SelectNativeLanguageUseCase @Inject constructor(private val repository: LanguageRepository) {
    suspend operator fun invoke(id: String) = repository.selectNativeLanguage(id)
}

class GetNativeLanguagesUseCase @Inject constructor(private val repository: LanguageRepository) {
    operator fun invoke(): Flow<List<Language>> = repository.getNativeLanguages()
}

class GetAvailableAppLanguagesUseCase @Inject constructor(private val repository: AppLanguageRepository) {
    operator fun invoke(): Flow<List<Language>> = repository.getAvailableLanguages()
}

class GetSelectedAppLanguageUseCase @Inject constructor(private val repository: AppLanguageRepository) {
    operator fun invoke(): Flow<String> = repository.getSelectedLanguageId()
}

class SelectAppLanguageUseCase @Inject constructor(private val repository: AppLanguageRepository) {
    suspend operator fun invoke(id: String) = repository.selectLanguage(id)
}

class ObserveDayStreakUseCase @Inject constructor(private val repository: DayStreakRepository) {
    operator fun invoke(): Flow<StreakSummary> = repository.observeStreak()
}

class ObserveLearningPlanUseCase @Inject constructor(private val repository: LearningPlanRepository) {
    operator fun invoke(): Flow<LearningPlan> = repository.observePlan()
}

class UpdateLearningPlanUseCase @Inject constructor(private val repository: LearningPlanRepository) {
    suspend operator fun invoke(dailyMinutes: Int, targetLevel: String) =
        repository.updatePlan(dailyMinutes, targetLevel)
}

class SelectPlanLessonUseCase @Inject constructor(private val repository: LearningPlanRepository) {
    suspend operator fun invoke(lessonId: String) = repository.selectLesson(lessonId)
}

class GetTodayFlashcardsUseCase @Inject constructor(private val repository: FlashcardRepository) {
    operator fun invoke(): Flow<List<VocabularyFlashcard>> = repository.observeCardsForToday()
}

class ToggleFlashcardBookmarkUseCase @Inject constructor(private val repository: FlashcardRepository) {
    suspend operator fun invoke(cardId: String) = repository.toggleBookmark(cardId)
}

class ReviewFlashcardUseCase @Inject constructor(private val repository: FlashcardRepository) {
    suspend operator fun invoke(cardId: String, quality: Int) = repository.review(cardId, quality)
}

class ObserveLessonRoadmapUseCase @Inject constructor(private val repository: LessonRoadmapRepository) {
    operator fun invoke(): Flow<LessonRoadmap> = repository.observeRoadmap()
}

class ObserveAccountSettingsUseCase @Inject constructor(private val repository: AccountSettingsRepository) {
    operator fun invoke(): Flow<AccountSettingsData> = repository.observeAccountSettings()
}

class SetStreakWidgetAddedUseCase @Inject constructor(private val repository: AccountSettingsRepository) {
    suspend operator fun invoke(added: Boolean) = repository.setStreakWidgetAdded(added)
}

data class PracticeDashboardData(
    val streakCount: Int,
    val modalities: List<PracticeModality>,
    val scenarios: List<PracticeScenario>,
    val topicCards: List<TopicCard>,
    val campaign: PracticeCampaign? = null,
    val categories: List<PracticeCategory> = emptyList(),
    val customActivities: List<CustomPracticeActivity> = emptyList()
)

class GetPracticeDashboardUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository,
    private val userRepository: UserRepository
) {
    operator fun invoke(): Flow<PracticeDashboardData> {
        return combine(
            userRepository.getUserProfile(),
            practiceRepository.getCatalog(),
            practiceRepository.getModalities(),
            practiceRepository.getTopicCards()
        ) { user, catalog, modalities, topics ->
            PracticeDashboardData(
                streakCount = user.streakDays,
                modalities = modalities,
                scenarios = catalog.fastScenarios,
                topicCards = topics,
                campaign = catalog.campaign,
                categories = catalog.categories,
                customActivities = catalog.customActivities
            )
        }
    }
}

class GetTutorsUseCase @Inject constructor(private val tutorRepository: TutorRepository) {
    operator fun invoke(): Flow<List<Tutor>> = tutorRepository.getTutors()
}

class SelectTutorUseCase @Inject constructor(private val tutorRepository: TutorRepository) {
    suspend operator fun invoke(id: String) = tutorRepository.selectTutor(id)
}

class GetSelectedTutorUseCase @Inject constructor(private val repository: TutorRepository) {
    operator fun invoke(): Flow<Tutor?> = repository.getSelectedTutor()
}

class GetUserProfileUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(): Flow<UserProfile> = userRepository.getUserProfile()
}

class GetVocabularySurveyUseCase @Inject constructor(private val vocabularyRepository: VocabularyRepository) {
    operator fun invoke(): Flow<List<VocabularyItem>> = vocabularyRepository.getSurveyWords()
    suspend fun toggle(id: String) = vocabularyRepository.toggleWord(id)
}

class GetWordOfDayUseCase @Inject constructor(private val repository: VocabularyRepository) {
    operator fun invoke(): Flow<WordOfDay> = repository.getWordOfDay()
}

class GetVocabularyCatalogUseCase @Inject constructor(private val repository: VocabularyRepository) {
    operator fun invoke(): Flow<VocabularyCatalog> = repository.getCatalog()
}

class GetVocabularyDeckUseCase @Inject constructor(private val repository: VocabularyRepository) {
    operator fun invoke(deckId: String): Flow<VocabularyDeck?> = repository.getDeck(deckId)
}

class GetPremiumPlansUseCase @Inject constructor(private val premiumRepository: PremiumRepository) {
    operator fun invoke(): Flow<List<PremiumPlan>> = premiumRepository.getPlans()
}

class ObserveOnboardingSessionUseCase @Inject constructor(private val repository: OnboardingRepository) {
    operator fun invoke(): Flow<OnboardingSession> = repository.observeSession()
}

class SaveOnboardingAnswerUseCase @Inject constructor(private val repository: OnboardingRepository) {
    suspend operator fun invoke(step: Int, key: String, value: String) = repository.saveAnswer(step, key, value)
}

class CompleteOnboardingUseCase @Inject constructor(private val repository: OnboardingRepository) {
    suspend operator fun invoke(): Boolean = repository.complete()
}

class GetInitialConversationUseCase @Inject constructor(private val repository: ConversationRepository) {
    operator fun invoke(): List<ChatMessage> = repository.getInitialMessages()
}

class GetLessonConversationSeedUseCase @Inject constructor(private val repository: LessonContentRepository) {
    suspend operator fun invoke(lessonId: String): LessonConversationSeed = repository.getConversationSeed(lessonId)
}

class StartLessonUseCase @Inject constructor(private val repository: LearnerProgressRepository) {
    suspend operator fun invoke(lessonId: String) = repository.startLesson(lessonId)
}

class RecordActivityAttemptUseCase @Inject constructor(private val repository: LearnerProgressRepository) {
    suspend operator fun invoke(activityId: String, score: Int?, passed: Boolean, answerPayload: String) =
        repository.recordActivityAttempt(activityId, score, passed, answerPayload)
}

class CompleteLessonUseCase @Inject constructor(private val repository: LearnerProgressRepository) {
    suspend operator fun invoke(lessonId: String) = repository.completeLesson(lessonId)
}

class SendConversationMessageUseCase @Inject constructor(private val repository: ConversationRepository) {
    suspend operator fun invoke(text: String, systemPrompt: String): ChatMessage =
        repository.sendMessage(text, systemPrompt)
}
