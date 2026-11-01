package com.example.praktika.domain.usecase

import com.example.praktika.domain.model.Language
import com.example.praktika.domain.model.PracticeModality
import com.example.praktika.domain.model.PracticeScenario
import com.example.praktika.domain.model.PremiumPlan
import com.example.praktika.domain.model.TopicCard
import com.example.praktika.domain.model.Tutor
import com.example.praktika.domain.model.UserProfile
import com.example.praktika.domain.model.VocabularyItem
import com.example.praktika.domain.repository.LanguageRepository
import com.example.praktika.domain.repository.PracticeRepository
import com.example.praktika.domain.repository.PremiumRepository
import com.example.praktika.domain.repository.TutorRepository
import com.example.praktika.domain.repository.UserRepository
import com.example.praktika.domain.repository.VocabularyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetLanguagesUseCase(private val repository: LanguageRepository) {
    operator fun invoke(query: String = ""): Flow<List<Language>> {
        return if (query.isBlank()) {
            repository.getLanguages()
        } else {
            repository.searchLanguages(query)
        }
    }
}

class SelectLanguageUseCase(private val repository: LanguageRepository) {
    suspend operator fun invoke(id: String) = repository.selectLanguage(id)
}

data class PracticeDashboardData(
    val streakCount: Int,
    val modalities: List<PracticeModality>,
    val scenarios: List<PracticeScenario>,
    val topicCards: List<TopicCard>
)

class GetPracticeDashboardUseCase(
    private val practiceRepository: PracticeRepository,
    private val userRepository: UserRepository
) {
    operator fun invoke(): Flow<PracticeDashboardData> {
        return combine(
            userRepository.getUserProfile(),
            practiceRepository.getModalities(),
            practiceRepository.getScenarios(),
            practiceRepository.getTopicCards()
        ) { user, modalities, scenarios, topics ->
            PracticeDashboardData(
                streakCount = user.streakDays,
                modalities = modalities,
                scenarios = scenarios,
                topicCards = topics
            )
        }
    }
}

class GetTutorsUseCase(private val tutorRepository: TutorRepository) {
    operator fun invoke(): Flow<List<Tutor>> = tutorRepository.getTutors()
}

class SelectTutorUseCase(private val tutorRepository: TutorRepository) {
    suspend operator fun invoke(id: String) = tutorRepository.selectTutor(id)
}

class GetUserProfileUseCase(private val userRepository: UserRepository) {
    operator fun invoke(): Flow<UserProfile> = userRepository.getUserProfile()
}

class GetVocabularySurveyUseCase(private val vocabularyRepository: VocabularyRepository) {
    operator fun invoke(): Flow<List<VocabularyItem>> = vocabularyRepository.getSurveyWords()
    suspend fun toggle(id: String) = vocabularyRepository.toggleWord(id)
}

class GetPremiumPlansUseCase(private val premiumRepository: PremiumRepository) {
    operator fun invoke(): Flow<List<PremiumPlan>> = premiumRepository.getPlans()
}
