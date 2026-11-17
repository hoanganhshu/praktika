package com.nanova.language.meliya

import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.repository.AppLanguageRepository
import com.nanova.language.meliya.domain.usecase.GetAvailableAppLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedAppLanguageUseCase
import com.nanova.language.meliya.domain.usecase.SelectAppLanguageUseCase
import com.nanova.language.meliya.presentation.screens.applanguage.AppLanguageViewModel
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
class AppLanguageViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeAppLanguageRepository()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun createViewModel() = AppLanguageViewModel(
        GetAvailableAppLanguagesUseCase(repository),
        GetSelectedAppLanguageUseCase(repository),
        SelectAppLanguageUseCase(repository)
    )

    @Test fun loadsAvailableLanguagesAndStoredSelection() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("en", viewModel.uiState.value.selectedLanguageCode)
        assertTrue(viewModel.uiState.value.languages.first { it.code == "en" }.isSelected)
        assertFalse(viewModel.uiState.value.languages.first { it.code == "vi" }.isSelected)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test fun selectionIsPersistedAndObservedBackIntoState() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.selectLanguage("ja")
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("ja", repository.selectedCode.value)
        assertEquals("ja", viewModel.uiState.value.selectedLanguageCode)
        assertTrue(viewModel.uiState.value.languages.first { it.code == "ja" }.isSelected)
    }

    @Test fun ignoresUnsupportedLanguageCode() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.selectLanguage("xx")
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("en", repository.selectedCode.value)
    }
}

private class FakeAppLanguageRepository : AppLanguageRepository {
    val selectedCode = MutableStateFlow("en")
    override fun getAvailableLanguages(): Flow<List<Language>> = MutableStateFlow(MockPraktikaDataSource.appLanguages)
    override fun getSelectedLanguageId(): Flow<String> = selectedCode
    override suspend fun selectLanguage(id: String) { selectedCode.value = id }
}
