package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.VocabularyFlashcard
import com.nanova.language.meliya.domain.repository.FlashcardRepository
import com.nanova.language.meliya.domain.usecase.GetTodayFlashcardsUseCase
import com.nanova.language.meliya.domain.usecase.ToggleFlashcardBookmarkUseCase
import com.nanova.language.meliya.presentation.screens.todayflashcard.TodayFlashcardViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class TodayFlashcardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeFlashcardRepo

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeFlashcardRepo()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): TodayFlashcardViewModel {
        return TodayFlashcardViewModel(
            getTodayCards = GetTodayFlashcardsUseCase(fakeRepository),
            toggleBookmarkUseCase = ToggleFlashcardBookmarkUseCase(fakeRepository)
        )
    }

    @Test
    fun initializesWithDefaultChineseFlashcardDeck() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Cards for today", state.title)
        assertEquals(14, state.cards.size)
        assertEquals(0, state.currentIndex)
        assertEquals(13, state.remainingCardsCount)
        assertFalse(state.isDefinitionRevealed)
        assertFalse(state.isSpeaking)
        assertFalse(state.canUndo)

        val firstCard = state.currentCard
        assertNotNull(firstCard)
        assertEquals("觉得", firstCard?.word)
        assertEquals("/tɕyɛ̌ tɤ/", firstCard?.phonetic)
        assertEquals("Cảm thấy, cho rằng", firstCard?.vietnameseMeaning)
        assertFalse(firstCard?.isBookmarked ?: true)
    }

    @Test
    fun toggleCardTap_togglesDefinitionVisibility() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        // Initially definition is hidden
        assertFalse(viewModel.uiState.value.isDefinitionRevealed)

        // Tap once -> revealed
        viewModel.toggleCardTap()
        assertTrue(viewModel.uiState.value.isDefinitionRevealed)

        // Tap again -> hidden
        viewModel.toggleCardTap()
        assertFalse(viewModel.uiState.value.isDefinitionRevealed)
    }

    @Test
    fun toggleBookmark_togglesBookmarkOnCurrentCard() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.currentCard?.isBookmarked ?: true)

        viewModel.toggleBookmark()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.currentCard?.isBookmarked ?: false)

        viewModel.toggleBookmark()
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.currentCard?.isBookmarked ?: true)
    }

    @Test
    fun nextCardAndUndo_navigatesCardStackHistoryProperly() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.currentIndex)
        assertEquals(13, viewModel.uiState.value.remainingCardsCount)
        assertFalse(viewModel.uiState.value.canUndo)

        // Move to card 2
        viewModel.nextCard()
        assertEquals(1, viewModel.uiState.value.currentIndex)
        assertEquals(12, viewModel.uiState.value.remainingCardsCount)
        assertEquals("汽车", viewModel.uiState.value.currentCard?.word)
        assertTrue(viewModel.uiState.value.canUndo)

        // Move to card 3
        viewModel.nextCard()
        assertEquals(2, viewModel.uiState.value.currentIndex)
        assertEquals(11, viewModel.uiState.value.remainingCardsCount)
        assertEquals("锻炼", viewModel.uiState.value.currentCard?.word)

        // Undo back to card 2
        viewModel.undoCard()
        assertEquals(1, viewModel.uiState.value.currentIndex)
        assertEquals("汽车", viewModel.uiState.value.currentCard?.word)

        // Undo back to card 1
        viewModel.undoCard()
        assertEquals(0, viewModel.uiState.value.currentIndex)
        assertEquals("觉得", viewModel.uiState.value.currentCard?.word)
        assertFalse(viewModel.uiState.value.canUndo)
    }

    @Test
    fun playPronunciation_togglesSpeakingStateWithTimeout() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSpeaking)

        viewModel.playPronunciation()
        assertTrue(viewModel.uiState.value.isSpeaking)

        // Advance past delay(1000)
        testDispatcher.scheduler.advanceTimeBy(1050)
        assertFalse(viewModel.uiState.value.isSpeaking)
    }

    private class FakeFlashcardRepo : FlashcardRepository {
        val cardsFlow = MutableStateFlow(
            listOf(
                VocabularyFlashcard("c1", "觉得", "/tɕyɛ̌ tɤ/", "to feel; to think", "Cảm thấy, cho rằng"),
                VocabularyFlashcard("c2", "汽车", "/tɕʰî tʂʰɤ́/", "car", "Xe ô tô"),
                VocabularyFlashcard("c3", "锻炼", "/twân ljɛ̂n/", "to exercise", "Rèn luyện"),
            ) + (4..14).map { index ->
                VocabularyFlashcard("c$index", "词$index", "/ci/", "word $index", "Từ $index")
            }
        )

        override fun observeCardsForToday(): Flow<List<VocabularyFlashcard>> = cardsFlow

        override suspend fun toggleBookmark(cardId: String) {
            val list = cardsFlow.value.toMutableList()
            val index = list.indexOfFirst { it.id == cardId }
            if (index != -1) {
                list[index] = list[index].copy(isBookmarked = !list[index].isBookmarked)
                cardsFlow.value = list
            }
        }

        override suspend fun review(cardId: String, quality: Int) {}
    }
}
