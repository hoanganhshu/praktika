package com.nanova.language.meliya

import com.nanova.language.meliya.presentation.screens.pronunciation.PronunciationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PronunciationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: PronunciationViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = PronunciationViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initializesWithDefaultPronunciationState() = runTest {
        val state = viewModel.uiState.value

        assertEquals("Có công mài sắt, có ngày nên kim", state.motto)
        assertEquals(5, state.words.size)
        assertEquals(0, state.currentIndex)
        assertFalse(state.hasPrevious)
        assertTrue(state.hasNext)

        val firstWord = state.currentWord
        assertNotNull(firstWord)
        assertEquals("进", firstWord?.hanzi)
        assertEquals("jìn", firstWord?.pinyin)
        assertEquals("tiến; tiến lên; tiến vào", firstWord?.vietnameseMeaning)

        assertEquals(3, state.topScorers.size)
        assertEquals("Net Nguyen", state.topScorers[0].name)
        assertEquals(100.0, state.topScorers[0].score, 0.01)

        assertFalse(state.isRecording)
        assertFalse(state.isPlayingNormalAudio)
        assertFalse(state.isPlayingSlowAudio)
        assertNull(state.lastRecordedScore)
    }

    @Test
    fun nextAndPreviousWord_navigatesProperly() = runTest {
        assertEquals("进", viewModel.uiState.value.currentWord?.hanzi)

        // Navigate next
        viewModel.nextWord()
        assertEquals(1, viewModel.uiState.value.currentIndex)
        assertEquals("出", viewModel.uiState.value.currentWord?.hanzi)
        assertTrue(viewModel.uiState.value.hasPrevious)

        // Navigate next again
        viewModel.nextWord()
        assertEquals(2, viewModel.uiState.value.currentIndex)
        assertEquals("来", viewModel.uiState.value.currentWord?.hanzi)

        // Navigate previous
        viewModel.previousWord()
        assertEquals(1, viewModel.uiState.value.currentIndex)
        assertEquals("出", viewModel.uiState.value.currentWord?.hanzi)

        // Navigate previous to start
        viewModel.previousWord()
        assertEquals(0, viewModel.uiState.value.currentIndex)
        assertEquals("进", viewModel.uiState.value.currentWord?.hanzi)
        assertFalse(viewModel.uiState.value.hasPrevious)
    }

    @Test
    fun playNormalAndSlowAudio_togglesStateWithTimeout() = runTest {
        assertFalse(viewModel.uiState.value.isPlayingNormalAudio)

        viewModel.playNormalAudio()
        assertTrue(viewModel.uiState.value.isPlayingNormalAudio)
        assertFalse(viewModel.uiState.value.isPlayingSlowAudio)

        testDispatcher.scheduler.advanceTimeBy(1300)
        assertFalse(viewModel.uiState.value.isPlayingNormalAudio)

        viewModel.playSlowAudio()
        assertTrue(viewModel.uiState.value.isPlayingSlowAudio)
        assertFalse(viewModel.uiState.value.isPlayingNormalAudio)

        testDispatcher.scheduler.advanceTimeBy(1900)
        assertFalse(viewModel.uiState.value.isPlayingSlowAudio)
    }

    @Test
    fun recordingResult_showsRecognizedPinyinAndScore() = runTest {
        assertFalse(viewModel.uiState.value.isRecording)
        assertNull(viewModel.uiState.value.lastRecordedScore)

        // Start recording
        viewModel.toggleRecording()
        assertTrue(viewModel.uiState.value.isRecording)
        assertEquals("Đang lắng nghe...", viewModel.uiState.value.feedbackMessage)

        viewModel.onRecognitionResult("进")

        assertFalse(viewModel.uiState.value.isRecording)
        assertEquals(100.0, viewModel.uiState.value.lastRecordedScore ?: 0.0, 0.01)
        assertEquals("jìn", viewModel.uiState.value.recognizedPinyin)
        assertNotNull(viewModel.uiState.value.feedbackMessage)
    }
}
