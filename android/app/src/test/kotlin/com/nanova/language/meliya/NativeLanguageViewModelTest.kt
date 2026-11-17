package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.repository.LanguageRepository
import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.domain.usecase.GetNativeLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetNativeLanguageUseCase
import com.nanova.language.meliya.domain.usecase.SelectNativeLanguageUseCase
import com.nanova.language.meliya.presentation.screens.nativelanguage.NativeLanguageViewModel
import com.nanova.language.meliya.core.locale.AppLocaleManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NativeLanguageViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeRepo = FakeNativeLangRepository()

    private val getNativeLanguageUseCase = GetNativeLanguageUseCase(fakeRepo)
    private val selectNativeLanguageUseCase = SelectNativeLanguageUseCase(fakeRepo)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): NativeLanguageViewModel {
        return NativeLanguageViewModel(
            getNativeLanguages = GetNativeLanguagesUseCase(fakeRepo),
            getNativeLanguage = getNativeLanguageUseCase,
            selectNativeLanguage = selectNativeLanguageUseCase,
            appLocaleManager = FakeAppLocaleManager()
        )
    }

    @Test
    fun initializesWithDefaultVietnameseSelection() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("vi", state.selectedLanguageCode)
        assertEquals("", state.searchQuery)
        assertFalse(state.isLoading)
        assertTrue(state.languages.isNotEmpty())

        val vietnamese = state.languages.first { it.code == "vi" }
        assertTrue(vietnamese.isSelected)

        val english = state.languages.first { it.code == "en" }
        assertFalse(english.isSelected)
    }

    @Test
    fun selectsDifferentLanguageUpdatesStateAndRepository() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectLanguage("en")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("en", state.selectedLanguageCode)

        val english = state.languages.first { it.code == "en" }
        assertTrue(english.isSelected)

        val vietnamese = state.languages.first { it.code == "vi" }
        assertFalse(vietnamese.isSelected)

        assertEquals("en", fakeRepo.selectedId)
    }

    @Test
    fun filtersLanguagesBySearchQuery() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.updateSearchQuery("spa")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.filteredLanguages.size)
        assertEquals("Spanish", viewModel.uiState.value.filteredLanguages[0].name)

        viewModel.updateSearchQuery("port")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.filteredLanguages.size)

        viewModel.updateSearchQuery("")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(12, viewModel.uiState.value.filteredLanguages.size)
    }

    @Test
    fun updatesStateWhenNativeLanguageFlowEmits() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        fakeRepo.emitNativeLanguage("ja")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("ja", state.selectedLanguageCode)

        val japanese = state.languages.first { it.code == "ja" }
        assertTrue(japanese.isSelected)
    }
}

private class FakeAppLocaleManager : AppLocaleManager() {
    override fun apply(languageCode: String) = Unit
}

private class FakeNativeLangRepository : LanguageRepository {
    var selectedId: String? = null
    private val nativeLanguageFlow = MutableStateFlow("vi")

    fun emitNativeLanguage(code: String) {
        nativeLanguageFlow.value = code
    }

    override fun getLanguages(): Flow<List<Language>> = MutableStateFlow(emptyList())
    override fun searchLanguages(query: String): Flow<List<Language>> = MutableStateFlow(emptyList())
    override suspend fun selectLanguage(id: String) {}
    override fun getSelectedLanguage(): Flow<Language?> = MutableStateFlow(null)

    override fun getNativeLanguage(): Flow<String> = nativeLanguageFlow
    override fun getNativeLanguages(): Flow<List<Language>> = MutableStateFlow(MockPraktikaDataSource.nativeLanguages)

    override suspend fun selectNativeLanguage(id: String) {
        selectedId = id
        nativeLanguageFlow.value = id
    }
}
