package com.nanova.language.meliya

import androidx.compose.ui.geometry.Offset
import com.nanova.language.meliya.presentation.screens.handwriting.HandwritingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class HandwritingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: HandwritingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HandwritingViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initializesWithDefaultCharacterAndSettings() = runTest {
        val state = viewModel.uiState.value

        assertEquals("进", state.selectedChar.char)
        assertEquals("jìn", state.selectedChar.pinyin)
        assertTrue(state.isFreeWriteEnabled)
        assertTrue(state.showStrokeGuide)
        assertFalse(state.showStrokeOrder)
        assertTrue(state.drawnStrokes.isEmpty())
        assertEquals(8, state.availableCharacters.size)
    }

    @Test
    fun selectCharacter_updatesSelectionAndResetsStrokes() = runTest {
        // Add a stroke to the canvas
        viewModel.addStroke(listOf(Offset(10f, 10f), Offset(20f, 20f)))
        assertEquals(1, viewModel.uiState.value.drawnStrokes.size)

        // Select a different character
        viewModel.selectCharacter("穿")
        val state = viewModel.uiState.value

        assertEquals("穿", state.selectedChar.char)
        assertEquals("chuān", state.selectedChar.pinyin)
        assertTrue(state.drawnStrokes.isEmpty())
    }

    @Test
    fun togglesFreeWriteGuideAndStrokeOrder() = runTest {
        // Free write
        assertTrue(viewModel.uiState.value.isFreeWriteEnabled)
        viewModel.toggleFreeWrite()
        assertFalse(viewModel.uiState.value.isFreeWriteEnabled)
        viewModel.toggleFreeWrite()
        assertTrue(viewModel.uiState.value.isFreeWriteEnabled)

        // Stroke guide
        assertTrue(viewModel.uiState.value.showStrokeGuide)
        viewModel.toggleStrokeGuide()
        assertFalse(viewModel.uiState.value.showStrokeGuide)

        // Stroke order
        assertFalse(viewModel.uiState.value.showStrokeOrder)
        viewModel.toggleStrokeOrder()
        assertTrue(viewModel.uiState.value.showStrokeOrder)
    }

    @Test
    fun managesCanvasStrokes_addUndoAndClear() = runTest {
        viewModel.addStroke(listOf(Offset(10f, 10f), Offset(20f, 20f)))
        viewModel.addStroke(listOf(Offset(30f, 30f), Offset(40f, 40f)))
        assertEquals(2, viewModel.uiState.value.drawnStrokes.size)

        viewModel.undoStroke()
        assertEquals(1, viewModel.uiState.value.drawnStrokes.size)

        viewModel.clearCanvas()
        assertTrue(viewModel.uiState.value.drawnStrokes.isEmpty())
    }

    @Test
    fun searchFilter_filtersCharactersByQuery() = runTest {
        // Filter by Hanzi char
        viewModel.updateSearchQuery("雪")
        assertEquals(1, viewModel.uiState.value.filteredCharacters.size)
        assertEquals("雪", viewModel.uiState.value.filteredCharacters.first().char)

        // Filter by Pinyin
        viewModel.updateSearchQuery("chuān")
        assertEquals(1, viewModel.uiState.value.filteredCharacters.size)
        assertEquals("穿", viewModel.uiState.value.filteredCharacters.first().char)

        // Reset query
        viewModel.updateSearchQuery("")
        assertEquals(8, viewModel.uiState.value.filteredCharacters.size)
    }
}
