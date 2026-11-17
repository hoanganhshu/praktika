package com.nanova.language.meliya

import com.nanova.language.meliya.presentation.screens.quiz.FlashcardQuizViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class FlashcardQuizViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: FlashcardQuizViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = FlashcardQuizViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initializesWithDefaultQuestionCorrectly() = runTest {
        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestionIndex)
        assertEquals("火车站", state.question.targetWord)
        assertEquals("huǒ chē zhàn", state.question.targetPinyin)
        assertEquals(4, state.question.options.size)
        assertNull(state.selectedOptionId)
        assertFalse(state.isChecked)
        assertFalse(state.isCheckButtonEnabled)
        assertNull(state.isAnswerCorrect)
        assertNull(state.feedbackMessage)
    }

    @Test
    fun selectOption_updatesSelectionAndEnablesCheckButton() = runTest {
        viewModel.selectOption("opt_bicycle")
        val state = viewModel.uiState.value

        assertEquals("opt_bicycle", state.selectedOptionId)
        assertTrue(state.isCheckButtonEnabled)
        assertFalse(state.isChecked)
    }

    @Test
    fun checkAnswer_withCorrectAnswer_evaluatesTrueAndShowsSuccess() = runTest {
        viewModel.selectOption("opt_train")
        viewModel.checkAnswer()
        val state = viewModel.uiState.value

        assertTrue(state.isChecked)
        assertEquals(true, state.isAnswerCorrect)
        assertNotNull(state.feedbackMessage)
        assertTrue(state.feedbackMessage.orEmpty().contains("Chính xác"))
        assertTrue(state.feedbackMessage.orEmpty().contains("火车站"))
    }

    @Test
    fun checkAnswer_withIncorrectAnswer_evaluatesFalseAndShowsError() = runTest {
        viewModel.selectOption("opt_idea")
        viewModel.checkAnswer()
        val state = viewModel.uiState.value

        assertTrue(state.isChecked)
        assertEquals(false, state.isAnswerCorrect)
        assertNotNull(state.feedbackMessage)
        assertTrue(state.feedbackMessage.orEmpty().contains("Chưa đúng"))
    }

    @Test
    fun nextQuestion_advancesQuestionState() = runTest {
        viewModel.selectOption("opt_train")
        viewModel.checkAnswer()
        assertTrue(viewModel.uiState.value.isChecked)

        viewModel.nextQuestion()
        val state = viewModel.uiState.value

        assertEquals(1, state.currentQuestionIndex)
        assertEquals("自行车", state.question.targetWord)
        assertNull(state.selectedOptionId)
        assertFalse(state.isChecked)
        assertNull(state.isAnswerCorrect)
        assertNull(state.feedbackMessage)
    }
}
