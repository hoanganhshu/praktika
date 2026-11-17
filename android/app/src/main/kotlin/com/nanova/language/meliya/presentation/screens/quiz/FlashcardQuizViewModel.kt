package com.nanova.language.meliya.presentation.screens.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.R
import com.nanova.language.meliya.domain.model.VocabularyItem
import com.nanova.language.meliya.domain.usecase.GetVocabularyDeckUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashcardQuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeck: GetVocabularyDeckUseCase?
) : ViewModel() {

    constructor() : this(SavedStateHandle(), null)

    private var questions = FlashcardQuizUiState.defaultQuestions
    private val _uiState = MutableStateFlow(
        FlashcardQuizUiState(
            currentQuestionIndex = 0,
            totalQuestions = questions.size,
            progressPercent = 1f / questions.size.coerceAtLeast(1),
            question = questions.first()
        )
    )
    val uiState: StateFlow<FlashcardQuizUiState> = _uiState.asStateFlow()

    init {
        val deckId = savedStateHandle.get<String>("deckId") ?: "topic_fitness"
        viewModelScope.launch {
            getDeck?.invoke(deckId)?.collect { deck ->
                val generated = deck?.words?.take(8)?.mapIndexed { index, target ->
                    createQuestion(target, deck.words, index)
                }.orEmpty()
                if (generated.isNotEmpty()) {
                    questions = generated
                    resetQuiz()
                }
            }
        }
    }

    private fun createQuestion(target: VocabularyItem, words: List<VocabularyItem>, index: Int): QuizQuestion {
        val choices = (words.filterNot { it.id == target.id }.shuffled().take(3) + target).shuffled()
        val icons = listOf(
            R.drawable.ic_quiz_bicycle,
            R.drawable.ic_quiz_lightbulb,
            R.drawable.ic_quiz_soccer,
            R.drawable.ic_quiz_train_station
        )
        val options = choices.mapIndexed { optionIndex, word ->
            QuizOption(
                id = "${index}_${word.id}",
                meaning = word.vietnameseMeaning,
                word = word.word,
                pinyin = word.phonetic,
                iconRes = icons[optionIndex % icons.size],
                isCorrect = word.id == target.id
            )
        }
        return QuizQuestion(
            id = "q_${target.id}",
            targetWord = target.word,
            targetPinyin = target.phonetic,
            isNew = index == 0,
            options = options,
            correctOptionId = options.first { it.isCorrect }.id
        )
    }

    fun selectOption(optionId: String) {
        if (_uiState.value.isChecked) return
        _uiState.update { it.copy(selectedOptionId = optionId) }
    }

    fun checkAnswer() {
        val current = _uiState.value
        val selectedId = current.selectedOptionId ?: return
        val isCorrect = selectedId == current.question.correctOptionId
        val correctOption = current.question.options.firstOrNull { it.id == current.question.correctOptionId }
        val correctMeaning = correctOption?.meaning?.replace("\n", " ").orEmpty()

        val feedback = if (isCorrect) {
            "Chính xác! ${current.question.targetWord} có nghĩa là \"$correctMeaning\""
        } else {
            "Chưa đúng. ${current.question.targetWord} có nghĩa là \"$correctMeaning\""
        }

        _uiState.update {
            it.copy(
                isChecked = true,
                isAnswerCorrect = isCorrect,
                feedbackMessage = feedback
            )
        }
    }

    fun nextQuestion() {
        val current = _uiState.value
        val nextIndex = current.currentQuestionIndex + 1
        if (nextIndex < questions.size) {
            val nextQ = questions[nextIndex]
            val newProgress = (nextIndex + 1).toFloat() / questions.size.toFloat()
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIndex,
                    question = nextQ,
                    progressPercent = newProgress,
                    selectedOptionId = null,
                    isChecked = false,
                    isAnswerCorrect = null,
                    feedbackMessage = null
                )
            }
        } else {
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    fun resetQuiz() {
        _uiState.update {
            FlashcardQuizUiState(
                currentQuestionIndex = 0,
                totalQuestions = questions.size,
            progressPercent = 1f / questions.size.coerceAtLeast(1),
                question = questions.first()
            )
        }
    }
}
