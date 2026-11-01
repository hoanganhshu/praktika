package com.example.praktika.data.repository

import com.example.praktika.data.datasource.MockPraktikaDataSource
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class LanguageRepositoryImpl : LanguageRepository {
    private val languages = MockPraktikaDataSource.languages
    private val selectedLanguageId = MutableStateFlow<String?>("en")

    override fun getLanguages(): Flow<List<Language>> = flowOf(languages)

    override fun searchLanguages(query: String): Flow<List<Language>> {
        val q = query.trim().lowercase()
        val filtered = languages.filter {
            it.name.lowercase().contains(q) || it.nativeName.lowercase().contains(q)
        }
        return flowOf(filtered)
    }

    override suspend fun selectLanguage(id: String) {
        selectedLanguageId.value = id
    }

    override fun getSelectedLanguage(): Flow<Language?> =
        selectedLanguageId.map { id -> languages.find { it.id == id } }
}

class PracticeRepositoryImpl : PracticeRepository {
    override fun getModalities(): Flow<List<PracticeModality>> =
        flowOf(MockPraktikaDataSource.modalities)

    override fun getScenarios(): Flow<List<PracticeScenario>> =
        flowOf(MockPraktikaDataSource.scenarios)

    override fun getTopicCards(): Flow<List<TopicCard>> =
        flowOf(MockPraktikaDataSource.topicCards)
}

class TutorRepositoryImpl : TutorRepository {
    private val tutors = MockPraktikaDataSource.tutors
    private val selectedTutorId = MutableStateFlow<String?>("alisha")

    override fun getTutors(): Flow<List<Tutor>> = flowOf(tutors)

    override suspend fun selectTutor(id: String) {
        selectedTutorId.value = id
    }

    override fun getSelectedTutor(): Flow<Tutor?> =
        selectedTutorId.map { id -> tutors.find { it.id == id } }
}

class UserRepositoryImpl : UserRepository {
    private val userProfileState = MutableStateFlow(MockPraktikaDataSource.defaultUserProfile)

    override fun getUserProfile(): Flow<UserProfile> = userProfileState.asStateFlow()

    override suspend fun incrementStreak() {
        val current = userProfileState.value
        userProfileState.value = current.copy(streakDays = current.streakDays + 1)
    }
}

class VocabularyRepositoryImpl : VocabularyRepository {
    private val wordsState = MutableStateFlow(MockPraktikaDataSource.surveyWords)

    override fun getSurveyWords(): Flow<List<VocabularyItem>> = wordsState.asStateFlow()

    override suspend fun toggleWord(id: String) {
        val current = wordsState.value
        wordsState.value = current.map {
            if (it.id == id) it.copy(isSelected = !it.isSelected) else it
        }
    }
}

class PremiumRepositoryImpl : PremiumRepository {
    override fun getPlans(): Flow<List<PremiumPlan>> = flowOf(MockPraktikaDataSource.premiumPlans)
}
