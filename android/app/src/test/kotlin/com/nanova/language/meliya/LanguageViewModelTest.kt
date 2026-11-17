package com.nanova.language.meliya

import androidx.lifecycle.SavedStateHandle
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.repository.LanguageRepository
import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.usecase.GetLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedLanguageUseCase
import com.nanova.language.meliya.domain.usecase.SaveOnboardingAnswerUseCase
import com.nanova.language.meliya.domain.usecase.SelectLanguageUseCase
import com.nanova.language.meliya.presentation.screens.language.LanguageViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageViewModelTest {
    @Test
    fun restoresSelectionAndSearchFromSavedState() = runTest {
        val handle = SavedStateHandle(mapOf("selected_language_id" to "vi", "search_query" to "viet"))
        val languageRepository = FakeLangLanguageRepository()
        val onboardingRepository = FakeLangOnboardingRepository()
        val viewModel = LanguageViewModel(
            handle,
            GetLanguagesUseCase(languageRepository),
            SelectLanguageUseCase(languageRepository),
            GetSelectedLanguageUseCase(languageRepository),
            SaveOnboardingAnswerUseCase(onboardingRepository)
        )

        assertEquals("vi", viewModel.uiState.value.selectedLanguageId)
        assertEquals("viet", viewModel.uiState.value.searchQuery)
        assertTrue(viewModel.onContinue())
    }
}

private class FakeLangOnboardingRepository : OnboardingRepository {
    override fun observeSession() = flowOf(OnboardingSession())
    override suspend fun saveAnswer(step: Int, key: String, value: String) = Unit
    override suspend fun complete() = false
}

private class FakeLangLanguageRepository : LanguageRepository {
    private val languages = listOf(Language("vi", "Vietnamese", "Tiếng Việt", "🇻🇳"))
    override fun getLanguages(): Flow<List<Language>> = flowOf(languages)
    override fun searchLanguages(query: String): Flow<List<Language>> = flowOf(languages.filter { it.name.contains(query, true) })
    override suspend fun selectLanguage(id: String) = Unit
    override fun getSelectedLanguage(): Flow<Language?> = flowOf(languages.first())
}
