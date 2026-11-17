package com.nanova.language.meliya

import androidx.lifecycle.SavedStateHandle
import com.nanova.language.meliya.domain.model.VocabularyCatalog
import com.nanova.language.meliya.domain.model.VocabularyDeck
import com.nanova.language.meliya.domain.model.VocabularyItem
import com.nanova.language.meliya.domain.model.WordOfDay
import com.nanova.language.meliya.domain.repository.VocabularyRepository
import com.nanova.language.meliya.domain.usecase.GetVocabularyDeckUseCase
import com.nanova.language.meliya.domain.usecase.GetVocabularySurveyUseCase
import com.nanova.language.meliya.presentation.screens.vocabularydeck.VocabularyDeckViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
class VocabularyDeckViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeRepo = FakeVocabularyRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(deckId: String = "topic_fitness"): VocabularyDeckViewModel {
        val savedStateHandle = SavedStateHandle(mapOf("deckId" to deckId))
        return VocabularyDeckViewModel(
            savedStateHandle = savedStateHandle,
            getDeck = GetVocabularyDeckUseCase(fakeRepo),
            getWords = GetVocabularySurveyUseCase(fakeRepo)
        )
    }

    @Test
    fun initializesWithDefaultFitnessDeck() = runTest {
        val viewModel = createViewModel("topic_fitness")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("topic_fitness", state.deckId)
        assertEquals("健身", state.title)
        assertEquals("💪", state.emoji)
        assertEquals(30, state.notStudiedCount)
        assertEquals(0, state.learningCount)
        assertEquals(0, state.masteredCount)
        assertEquals(6, state.cards.size)
        assertEquals("锻炼", state.cards[0].word)
        assertEquals("tập luyện", state.cards[0].meaning)
        assertFalse(state.cards[0].isBookmarked)
        assertFalse(state.isAddedToCollections)
    }

    @Test
    fun loadDeck_loadsHealthTopicCorrectly() = runTest {
        val viewModel = createViewModel("topic_health")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("topic_health", state.deckId)
        assertEquals("健康与保健", state.title)
        assertEquals("🏥", state.emoji)
        assertEquals(30, state.notStudiedCount)
        assertEquals("医生", state.cards[0].word)
    }

    @Test
    fun toggleBookmark_togglesCardBookmarkState() = runTest {
        val viewModel = createViewModel("topic_fitness")
        testDispatcher.scheduler.advanceUntilIdle()

        // Initially false
        assertFalse(viewModel.uiState.value.cards.first { it.id == "fitness_1" }.isBookmarked)

        // Toggle to true
        viewModel.toggleBookmark("fitness_1")
        assertTrue(viewModel.uiState.value.cards.first { it.id == "fitness_1" }.isBookmarked)

        // Toggle back to false
        viewModel.toggleBookmark("fitness_1")
        assertFalse(viewModel.uiState.value.cards.first { it.id == "fitness_1" }.isBookmarked)
    }

    @Test
    fun toggleCollectionAdded_togglesCollectionState() = runTest {
        val viewModel = createViewModel("topic_fitness")
        testDispatcher.scheduler.advanceUntilIdle()

        // Initially false
        assertFalse(viewModel.uiState.value.isAddedToCollections)

        // Toggle to true
        viewModel.toggleCollectionAdded()
        assertTrue(viewModel.uiState.value.isAddedToCollections)

        // Toggle back to false
        viewModel.toggleCollectionAdded()
        assertFalse(viewModel.uiState.value.isAddedToCollections)
    }

    private class FakeVocabularyRepository : VocabularyRepository {
        val decks = listOf(
            VocabularyDeck(
                id = "topic_fitness",
                title = "健身",
                iconEmoji = "💪",
                hskLevel = 1,
                wordIds = List(30) { "fitness_$it" },
                words = listOf(
                    VocabularyItem("fitness_1", "锻炼", "duàn liàn", "tập luyện", false),
                    VocabularyItem("fitness_2", "跑步", "pǎo bù", "chạy bộ", false),
                    VocabularyItem("fitness_3", "游泳", "yóu yǒng", "bơi lội", false),
                    VocabularyItem("fitness_4", "瑜伽", "yú jiā", "yoga", false),
                    VocabularyItem("fitness_5", "肌肉", "jī ròu", "cơ bắp", false),
                    VocabularyItem("fitness_6", "力量", "lì liàng", "sức mạnh", false)
                ),
                isAdded = false
            ),
            VocabularyDeck(
                id = "topic_health",
                title = "健康与保健",
                iconEmoji = "🏥",
                hskLevel = 2,
                wordIds = List(30) { "health_$it" },
                words = listOf(
                    VocabularyItem("health_1", "医生", "yī shēng", "bác sĩ", false)
                ),
                isAdded = false
            )
        )

        override fun getSurveyWords(): Flow<List<VocabularyItem>> = flowOf(emptyList())

        override fun getWordOfDay(): Flow<WordOfDay> = flowOf(
            WordOfDay("1", "词", "cí", "n.", "Từ ngữ", "word", "生词", "từ mới")
        )

        override fun getCatalog(): Flow<VocabularyCatalog> = flowOf(
            VocabularyCatalog(
                wordOfDay = WordOfDay("1", "词", "cí", "n.", "Từ ngữ", "word", "生词", "từ mới"),
                words = emptyList(),
                decks = decks,
                currentLearningNodeId = "1",
                todayWordIds = emptyList()
            )
        )

        override fun getDeck(deckId: String): Flow<VocabularyDeck?> = flowOf(decks.firstOrNull { it.id == deckId })

        override suspend fun toggleWord(id: String) {}
    }
}
