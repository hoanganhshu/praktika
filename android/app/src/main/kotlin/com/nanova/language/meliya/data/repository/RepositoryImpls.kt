package com.nanova.language.meliya.data.repository

import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.data.local.UserPreferencesDataSource
import com.nanova.language.meliya.data.local.PracticeDashboardCacheDataSource
import com.nanova.language.meliya.data.local.datasource.FakeHomeDataSource
import com.nanova.language.meliya.data.remote.PracticeRemoteDataSource
import com.nanova.language.meliya.data.remote.PraktikaApiService
import com.nanova.language.meliya.domain.model.*
import com.nanova.language.meliya.domain.repository.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource
) : LanguageRepository {
    private val languages = MockPraktikaDataSource.languages
    override fun getLanguages(): Flow<List<Language>> = flowOf(languages)
    override fun searchLanguages(query: String): Flow<List<Language>> {
        val normalized = query.trim().lowercase()
        return flowOf(languages.filter {
            it.name.lowercase().contains(normalized) || it.nativeName.lowercase().contains(normalized)
        })
    }
    override suspend fun selectLanguage(id: String) = preferences.setSelectedLanguage(id)
    override fun getSelectedLanguage(): Flow<Language?> =
        preferences.selectedLanguageId.map { id -> languages.find { it.id == id } }
    override fun getNativeLanguage(): Flow<String> = preferences.nativeLanguageId
    override fun getNativeLanguages(): Flow<List<Language>> = flowOf(MockPraktikaDataSource.nativeLanguages)
    override suspend fun selectNativeLanguage(id: String) = preferences.setNativeLanguage(id)
}

@Singleton
class AppLanguageRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource
) : com.nanova.language.meliya.domain.repository.AppLanguageRepository {
    override fun getAvailableLanguages(): Flow<List<Language>> = flowOf(MockPraktikaDataSource.appLanguages)
    override fun getSelectedLanguageId(): Flow<String> = preferences.appLanguageId
    override suspend fun selectLanguage(id: String) {
        if (MockPraktikaDataSource.appLanguages.any { it.id == id }) preferences.setAppLanguage(id)
    }
}

@Singleton
class PracticeRepositoryImpl @Inject constructor(
    private val fakeHomeDataSource: FakeHomeDataSource
) : PracticeRepository {
    private val catalog by lazy { fakeHomeDataSource.getPracticeCatalog() }

    override fun getModalities(): Flow<List<PracticeModality>> = flowOf(catalog.modalities.map {
        PracticeModality(it.id, it.title, it.subtitle, it.iconEmoji, it.badge)
    })
    override fun getScenarios(): Flow<List<PracticeScenario>> = flowOf(catalog.scenarios.map {
        PracticeScenario(it.id, it.title, it.durationText, it.level, it.iconEmoji)
    })
    override fun getTopicCards(): Flow<List<TopicCard>> = flowOf(catalog.topics.map {
        TopicCard(it.id, it.title, it.category, it.tutorName, it.tutorAvatarUrl, it.lessonCount, it.accentTag)
    })
    override fun getCatalog(): Flow<PracticeCatalog> = flow {
        emit(
            PracticeCatalog(
                campaign = catalog.campaign?.let { PracticeCampaign(it.id, it.title, it.subtitle, it.ctaTitle, it.isPremium) },
                fastScenarios = catalog.scenarios.map { PracticeScenario(it.id, it.title, it.durationText, it.level, it.iconEmoji) },
                categories = catalog.categories.sortedBy { it.displayOrder }.map { category ->
                    PracticeCategory(category.id, category.title, category.displayOrder, category.collections.map { collection ->
                        PracticeCollection(
                            collection.id,
                            collection.title,
                            collection.subtitle,
                            collection.imageKey,
                            collection.activityCount,
                            collection.activities.map { activity ->
                                PracticeActivity(
                                    activity.id,
                                    activity.title,
                                    activity.subtitle,
                                    activity.activityType,
                                    activity.iconEmoji,
                                    activity.durationMinutes,
                                    activity.level,
                                    activity.isPremium,
                                    activity.cdnImage,
                                    activity.localImageKey
                                )
                            },
                            collection.cdnImage
                        )
                    })
                },
                customActivities = catalog.customActivities.map { CustomPracticeActivity(it.id, it.title, it.activityType, it.topic, it.iconEmoji) }
            )
        )
    }
}

@Singleton
class TutorRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource
) : TutorRepository {
    private val fallbackTutors = MockPraktikaDataSource.tutors

    // Tutor picker must render immediately. The only supported tutor is packaged locally,
    // so this screen never waits for the profile API or decodes a preview video.
    override fun getTutors(): Flow<List<Tutor>> = flowOf(fallbackTutors)
    override suspend fun selectTutor(id: String) {
        if (fallbackTutors.any { it.id == id }) preferences.setSelectedTutor(id)
    }
    override fun getSelectedTutor(): Flow<Tutor?> =
        combine(preferences.selectedTutorId, getTutors()) { selectedId, list ->
            list.find { it.id == selectedId }
        }
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    fakeHomeDataSource: FakeHomeDataSource
) : UserRepository {
    private val profile = MutableStateFlow(fakeHomeDataSource.getUserProfile().let { dto ->
        UserProfile(
            name = dto.name,
            level = dto.level,
            avatarUrl = dto.avatarUrl,
            streakDays = dto.streakDays,
            rememberedWords = dto.rememberedWords,
            conversationMinutes = dto.conversationMinutes,
            currentTutor = Tutor(
                dto.currentTutor.id, dto.currentTutor.name, dto.currentTutor.accent,
                dto.currentTutor.avatarUrl, dto.currentTutor.tags, dto.currentTutor.description,
                dto.currentTutor.rating, dto.currentTutor.previewVideoPrompt
            ),
            targetLanguage = dto.targetLanguage,
            email = dto.email,
            bestStreakDays = dto.bestStreakDays,
            weeklyActiveDates = if (dto.streakDates.isNotEmpty()) {
                dto.streakDates.map(java.time.LocalDate::parse).toSet()
            } else dto.weeklyActiveDaysAgo.map { java.time.LocalDate.now().minusDays(it) }.toSet(),
            completedLessonsCount = dto.completedLessonsCount,
            recentLessons = dto.recentLessons.map {
                CompletedLesson(
                    it.id,
                    it.title,
                    it.category,
                    it.completedAt?.let(java.time.LocalDate::parse)
                        ?: java.time.LocalDate.now().minusDays(it.completedDaysAgo)
                )
            }
        )
    })
    // Profile remains local while the backend environment has not been provisioned. This prevents
    // any lesson UI from blocking or mutating itself based on an unavailable API.
    override fun getUserProfile(): Flow<UserProfile> = profile.asStateFlow()
    override suspend fun incrementStreak() {
        profile.value = profile.value.copy(streakDays = profile.value.streakDays + 1)
    }
}

@Singleton
class VocabularyRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource,
    private val fakeHomeDataSource: FakeHomeDataSource
) : VocabularyRepository {
    override fun getSurveyWords(): Flow<List<VocabularyItem>> =
        combine(preferences.savedVocabularyIds, dictionaryWords()) { savedIds, words ->
            words.map { it.copy(isSelected = it.id in savedIds) }
        }

    override fun getWordOfDay(): Flow<WordOfDay> = dictionaryWords().map { words ->
        val dto = fakeHomeDataSource.getVocabulary().wordOfDay
        WordOfDay(
            id = dto.id,
            word = dto.word,
            phonetic = dto.phonetic,
            partOfSpeech = dto.partOfSpeech,
            meaning = dto.meaning,
            definition = dto.definition,
            example = dto.example,
            exampleTranslation = dto.exampleTranslation
        )
    }

    override fun getCatalog(): Flow<VocabularyCatalog> =
        combine(preferences.savedVocabularyIds, flow { emit(fakeHomeDataSource.getVocabulary()) }) { savedIds, dto ->
            val words = dto.words.map { item ->
                VocabularyItem(item.id, item.word, item.phonetic, item.vietnameseMeaning, item.id in savedIds)
            }
            val byId = words.associateBy(VocabularyItem::id)
            VocabularyCatalog(
                wordOfDay = WordOfDay(
                    dto.wordOfDay.id, dto.wordOfDay.word, dto.wordOfDay.phonetic,
                    dto.wordOfDay.partOfSpeech, dto.wordOfDay.meaning, dto.wordOfDay.definition,
                    dto.wordOfDay.example, dto.wordOfDay.exampleTranslation
                ),
                words = words,
                decks = dto.decks.map { deck ->
                    VocabularyDeck(
                        deck.id, deck.title, deck.iconEmoji, deck.hskLevel, deck.wordIds,
                        deck.wordIds.mapNotNull(byId::get), deck.isAdded
                    )
                },
                currentLearningNodeId = dto.currentLearningNodeId,
                todayWordIds = dto.todayWordIds
            )
        }

    override fun getDeck(deckId: String): Flow<VocabularyDeck?> =
        getCatalog().map { catalog -> catalog.decks.firstOrNull { it.id == deckId } }

    override suspend fun toggleWord(id: String) {
        preferences.toggleSavedVocabulary(id)
    }

    private fun dictionaryWords(): Flow<List<VocabularyItem>> = flow {
        emit(fakeHomeDataSource.getVocabulary().words.map { item ->
            VocabularyItem(item.id, item.word, item.phonetic, item.vietnameseMeaning)
        })
    }

    private companion object {
        // Hand-authored development fallback, used only while the local API is unavailable.
        val fallbackWords = listOf(
            VocabularyItem("local-nihao", "你好", "nǐ hǎo", "xin chào"),
            VocabularyItem("local-xiexie", "谢谢", "xiè xie", "cảm ơn"),
            VocabularyItem("local-zaijian", "再见", "zài jiàn", "tạm biệt")
        )
    }
}

@Singleton
class PremiumRepositoryImpl @Inject constructor() : PremiumRepository {
    override fun getPlans(): Flow<List<PremiumPlan>> = flowOf(MockPraktikaDataSource.premiumPlans)
}

@Singleton
class OnboardingRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource
) : OnboardingRepository {
    override fun observeSession(): Flow<OnboardingSession> = preferences.onboardingSession
    override suspend fun saveAnswer(step: Int, key: String, value: String) = preferences.saveOnboardingAnswer(step, key, value)
    override suspend fun complete(): Boolean = preferences.completeOnboarding()
}

@Singleton
class ConversationRepositoryImpl @Inject constructor(
    private val api: PraktikaApiService,
    private val tts: com.nanova.language.meliya.data.remote.TtsAudioRemoteDataSource,
) : ConversationRepository {
    override fun getInitialMessages(): List<ChatMessage> = emptyList()

    override suspend fun sendMessage(text: String, systemPrompt: String): ChatMessage {
        val replyText = api.sendConversationMessage(
            com.nanova.language.meliya.data.remote.ConversationRequestDto(text, systemPrompt)
        ).text
        val audioUrl = awaitTtsUrl(tts.request(replyText, "vi-VN", "leo"))?.let { url ->
            if (url.startsWith("http")) url else com.nanova.language.meliya.BuildConfig.MELIYA_BASE_URL.trimEnd('/') + "/" + url.trimStart('/')
        }
        return ChatMessage(
            id = "tutor_${System.currentTimeMillis()}",
            sender = "tutor",
            text = replyText,
            timestamp = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
            audioUrl = audioUrl
        )
    }

    private suspend fun awaitTtsUrl(initial: com.nanova.language.meliya.data.remote.TtsAudioStatusDto): String? {
        var current = initial
        repeat(60) {
            when (current.status.uppercase()) {
                "READY" -> return current.storageUrl
                "FAILED" -> error(current.errorMessage ?: "TTS generation failed")
            }
            delay(250)
            current = tts.status(current.cacheKey)
        }
        error("TTS generation timed out")
    }
}

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataSource
) : NotificationRepository {
    override fun getNotificationPreferences(): Flow<NotificationPreferences> = preferences.notificationPreferences
    override suspend fun setStreakReminder(enabled: Boolean) = preferences.setStreakReminder(enabled)
    override suspend fun setDailyReminder(enabled: Boolean) = preferences.setDailyReminder(enabled)
    override suspend fun setSmartReminder(enabled: Boolean) = preferences.setSmartReminder(enabled)
    override suspend fun setWordOfDayReminder(enabled: Boolean) = preferences.setWordOfDayReminder(enabled)
}
