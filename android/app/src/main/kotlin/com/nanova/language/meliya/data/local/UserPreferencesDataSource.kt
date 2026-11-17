package com.nanova.language.meliya.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.nanova.language.meliya.domain.model.NotificationPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val selectedLanguageId: Flow<String> = dataStore.data.map { preferences ->
        preferences[SELECTED_LANGUAGE_ID] ?: "en"
    }

    val nativeLanguageId: Flow<String> = dataStore.data.map { preferences ->
        preferences[NATIVE_LANGUAGE_ID] ?: "vi"
    }

    val appLanguageId: Flow<String> = dataStore.data.map { preferences ->
        preferences[APP_LANGUAGE_ID] ?: "en"
    }

    val isStreakWidgetAdded: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[STREAK_WIDGET_ADDED] ?: false
    }

    val selectedTutorId: Flow<String> = dataStore.data.map { preferences ->
        preferences[SELECTED_TUTOR_ID] ?: "leo"
    }

    val savedVocabularyIds: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[SAVED_VOCABULARY_IDS] ?: emptySet()
    }

    /** Server-side profile ID. This is deliberately separate from Firebase/Auth identity. */
    val learnerId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[LEARNER_ID]?.takeIf { it.isNotBlank() }
    }

    val notificationPreferences: Flow<NotificationPreferences> = dataStore.data.map { preferences ->
        NotificationPreferences(
            isStreakReminderEnabled = preferences[STREAK_REMINDER_ENABLED] ?: true,
            isDailyReminderEnabled = preferences[DAILY_REMINDER_ENABLED] ?: false,
            isSmartReminderEnabled = preferences[SMART_REMINDER_ENABLED] ?: false,
            isWordOfDayReminderEnabled = preferences[WORD_OF_DAY_REMINDER_ENABLED] ?: false
        )
    }

    val onboardingSession = dataStore.data.map { preferences ->
        val answers = preferences.asMap().mapNotNull { (key, value) ->
            val rawKey = key.name
            if (!rawKey.startsWith(ONBOARDING_ANSWER_PREFIX) || value !is String) return@mapNotNull null
            val parts = rawKey.removePrefix(ONBOARDING_ANSWER_PREFIX).split('.', limit = 2)
            val step = parts.firstOrNull()?.toIntOrNull() ?: return@mapNotNull null
            val answerKey = parts.getOrNull(1) ?: return@mapNotNull null
            Triple(step, answerKey, value)
        }.groupBy({ it.first }, { it.second to it.third }).mapValues { (_, entries) -> entries.toMap() }
        com.nanova.language.meliya.domain.repository.OnboardingSession(
            answersByStep = answers,
            isCompleted = preferences[ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun setSelectedLanguage(id: String) {
        dataStore.edit { it[SELECTED_LANGUAGE_ID] = id }
    }

    suspend fun setSelectedTutor(id: String) {
        dataStore.edit { it[SELECTED_TUTOR_ID] = id }
    }

    suspend fun toggleSavedVocabulary(id: String) {
        dataStore.edit { preferences ->
            val current = preferences[SAVED_VOCABULARY_IDS].orEmpty()
            preferences[SAVED_VOCABULARY_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun setLearnerId(id: String) {
        dataStore.edit { it[LEARNER_ID] = id }
    }

    suspend fun saveOnboardingAnswer(step: Int, key: String, value: String) {
        val safeKey = key.replace('.', '_')
        dataStore.edit { it[stringPreferencesKey("$ONBOARDING_ANSWER_PREFIX${step.coerceIn(1, 24)}.$safeKey")] = value }
    }

    suspend fun completeOnboarding(): Boolean {
        var completed = false
        dataStore.edit { preferences ->
            val requiredAnswers = listOf(
                "1.target_language", "2.answer", "3.answer", "4.answer", "5.answer",
                "6.answer", "7.answer", "10.answer", "11.answer", "15.user_name", "24.selected_tutor"
            )
            val hasRequiredAnswers = requiredAnswers.all { key ->
                preferences[stringPreferencesKey("$ONBOARDING_ANSWER_PREFIX$key")]
                    ?.isNotBlank() == true
            }
            completed = hasRequiredAnswers
            preferences[ONBOARDING_COMPLETED] = hasRequiredAnswers
        }
        return completed
    }

    suspend fun setStreakReminder(enabled: Boolean) {
        dataStore.edit { it[STREAK_REMINDER_ENABLED] = enabled }
    }

    suspend fun setDailyReminder(enabled: Boolean) {
        dataStore.edit { it[DAILY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setSmartReminder(enabled: Boolean) {
        dataStore.edit { it[SMART_REMINDER_ENABLED] = enabled }
    }

    suspend fun setWordOfDayReminder(enabled: Boolean) {
        dataStore.edit { it[WORD_OF_DAY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setNativeLanguage(id: String) {
        dataStore.edit { it[NATIVE_LANGUAGE_ID] = id }
    }

    suspend fun setAppLanguage(id: String) {
        dataStore.edit { it[APP_LANGUAGE_ID] = id }
    }

    suspend fun setStreakWidgetAdded(added: Boolean) {
        dataStore.edit { it[STREAK_WIDGET_ADDED] = added }
    }

    private companion object {
        val SELECTED_LANGUAGE_ID = stringPreferencesKey("selected_language_id")
        val NATIVE_LANGUAGE_ID = stringPreferencesKey("native_language_id")
        val APP_LANGUAGE_ID = stringPreferencesKey("app_language_id")
        val STREAK_WIDGET_ADDED = booleanPreferencesKey("streak_widget_added")
        val SELECTED_TUTOR_ID = stringPreferencesKey("selected_tutor_id")
        val SAVED_VOCABULARY_IDS = stringSetPreferencesKey("saved_vocabulary_ids")
        val LEARNER_ID = stringPreferencesKey("meliya_learner_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val STREAK_REMINDER_ENABLED = booleanPreferencesKey("streak_reminder_enabled")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val SMART_REMINDER_ENABLED = booleanPreferencesKey("smart_reminder_enabled")
        val WORD_OF_DAY_REMINDER_ENABLED = booleanPreferencesKey("word_of_day_reminder_enabled")
        const val ONBOARDING_ANSWER_PREFIX = "onboarding_answer_"
    }
}
