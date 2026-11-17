package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.VocabularyCatalog
import com.nanova.language.meliya.domain.model.VocabularyDeck
import com.nanova.language.meliya.domain.model.VocabularyItem
import com.nanova.language.meliya.domain.model.WordOfDay
import com.nanova.language.meliya.domain.repository.VocabularyRepository
import com.nanova.language.meliya.domain.usecase.GetVocabularyCatalogUseCase
import com.nanova.language.meliya.presentation.screens.vocabulary.VocabularyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VocabularyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeVocabularyRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeVocabularyRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        repository: VocabularyRepository = fakeRepository
    ): VocabularyViewModel {
        return VocabularyViewModel(
            getCatalog = GetVocabularyCatalogUseCase(repository)
        )
    }

    @Test
    fun initializesWithDefaultTitleAndExploreTopics() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Vocabulary", state.title)
        assertEquals(4, state.exploreTopics.size)
        assertEquals("topic_fitness", state.exploreTopics[0].id)
        assertFalse(state.exploreTopics[0].isAdded)
        assertEquals("topic_health", state.exploreTopics[1].id)
    }

    @Test
    fun loadsWordOfDayFromRepository() = runTest {
        val testWord = WordOfDay(
            id = "w1",
            word = "你好",
            phonetic = "nǐ hǎo",
            partOfSpeech = "phr.",
            meaning = "Hello",
            definition = "Used as a greeting",
            example = "你好吗？",
            exampleTranslation = "How are you?"
        )
        fakeRepository.catalogFlow.value = fakeRepository.catalogFlow.value.copy(wordOfDay = testWord)

        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.wordOfDay)
        assertEquals("你好", state.wordOfDay?.word)
        assertEquals("Hello", state.wordOfDay?.meaning)
    }

    @Test
    fun calculatesTotalNotStudiedAndMasteredCardsCorrectly() = runTest {
        val words = listOf(
            VocabularyItem(id = "1", word = "一", phonetic = "yī", vietnameseMeaning = "Một", isSelected = true),
            VocabularyItem(id = "2", word = "二", phonetic = "èr", vietnameseMeaning = "Hai", isSelected = true),
            VocabularyItem(id = "3", word = "三", phonetic = "sān", vietnameseMeaning = "Ba", isSelected = false),
            VocabularyItem(id = "4", word = "四", phonetic = "sì", vietnameseMeaning = "Bốn", isSelected = false),
            VocabularyItem(id = "5", word = "五", phonetic = "wǔ", vietnameseMeaning = "Năm", isSelected = false)
        )
        fakeRepository.catalogFlow.value = fakeRepository.catalogFlow.value.copy(
            words = words,
            todayWordIds = listOf("1", "2", "3", "4", "5")
        )

        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(5, state.totalCardsForToday)
        assertEquals(5, state.notStudiedCount)
    }

    @Test
    fun toggleTopicAdded_updatesExploreTopicState() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        // Initially false
        assertFalse(viewModel.uiState.value.exploreTopics.first { it.id == "topic_fitness" }.isAdded)

        // Toggle to true
        viewModel.toggleTopicAdded("topic_fitness")
        assertTrue(viewModel.uiState.value.exploreTopics.first { it.id == "topic_fitness" }.isAdded)

        // Toggle back to false
        viewModel.toggleTopicAdded("topic_fitness")
        assertFalse(viewModel.uiState.value.exploreTopics.first { it.id == "topic_fitness" }.isAdded)
    }

    @Test
    fun selectTab_updatesUiStateSelectedTab() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(0)
        assertEquals(0, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(3)
        assertEquals(3, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun handlesRepositoryErrorGracefullyWithoutCrashing() = runTest {
        val failingRepo = object : VocabularyRepository {
            override fun getSurveyWords(): Flow<List<VocabularyItem>> = flow {
                throw RuntimeException("Network error")
            }

            override fun getWordOfDay(): Flow<WordOfDay> = flow {
                throw RuntimeException("Network error")
            }

            override fun getCatalog(): Flow<VocabularyCatalog> = flow {
                throw RuntimeException("Network error")
            }

            override fun getDeck(deckId: String): Flow<VocabularyDeck?> = flow {
                throw RuntimeException("Network error")
            }

            override suspend fun toggleWord(id: String) {}
        }

        val viewModel = createViewModel(failingRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        // Verify fallback values remain intact
        val state = viewModel.uiState.value
        assertEquals(0, state.totalCardsForToday)
        assertEquals(0, state.notStudiedCount)
        assertEquals(0, state.masteredCount)
    }

    private class FakeVocabularyRepository : VocabularyRepository {
        val wordsFlow = MutableStateFlow<List<VocabularyItem>>(emptyList())
        val wordOfDayFlow = MutableStateFlow(
            WordOfDay(
                id = "default",
                word = "汽车",
                phonetic = "qì chē",
                partOfSpeech = "n.",
                meaning = "Xe ô tô",
                definition = "A road vehicle typically with four wheels",
                example = "这是一辆汽车",
                exampleTranslation = "Đây là một chiếc xe ô tô"
            )
        )
        val catalogFlow = MutableStateFlow(
            VocabularyCatalog(
                wordOfDay = wordOfDayFlow.value,
                words = emptyList(),
                decks = listOf(
                    VocabularyDeck("topic_fitness", "Fitness", "💪", 1, emptyList(), emptyList(), false),
                    VocabularyDeck("topic_health", "Health", "🥗", 2, emptyList(), emptyList(), false),
                    VocabularyDeck("topic_food", "Food", "🍜", 1, emptyList(), emptyList(), false),
                    VocabularyDeck("topic_travel", "Travel", "✈️", 2, emptyList(), emptyList(), false)
                ),
                currentLearningNodeId = "1",
                todayWordIds = emptyList()
            )
        )

        override fun getSurveyWords(): Flow<List<VocabularyItem>> = wordsFlow

        override fun getWordOfDay(): Flow<WordOfDay> = wordOfDayFlow

        override fun getCatalog(): Flow<VocabularyCatalog> = catalogFlow

        override fun getDeck(deckId: String): Flow<VocabularyDeck?> = flowOf(catalogFlow.value.decks.firstOrNull { it.id == deckId })

        override suspend fun toggleWord(id: String) {
            val current = wordsFlow.value.toMutableList()
            val index = current.indexOfFirst { it.id == id }
            if (index != -1) {
                current[index] = current[index].copy(isSelected = !current[index].isSelected)
                wordsFlow.value = current
            }
        }
    }
}
