package com.example.praktika.domain.repository

import com.example.praktika.domain.model.Language
import com.example.praktika.domain.model.PracticeModality
import com.example.praktika.domain.model.PracticeScenario
import com.example.praktika.domain.model.PremiumPlan
import com.example.praktika.domain.model.TopicCard
import com.example.praktika.domain.model.Tutor
import com.example.praktika.domain.model.UserProfile
import com.example.praktika.domain.model.VocabularyItem
import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    fun getLanguages(): Flow<List<Language>>
    fun searchLanguages(query: String): Flow<List<Language>>
    suspend fun selectLanguage(id: String)
    fun getSelectedLanguage(): Flow<Language?>
}

interface PracticeRepository {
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
    suspend fun toggleWord(id: String)
}

interface PremiumRepository {
    fun getPlans(): Flow<List<PremiumPlan>>
}
