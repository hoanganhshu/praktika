package com.nanova.language.meliya.presentation.screens.quiz

import androidx.annotation.DrawableRes
import com.nanova.language.meliya.R

data class QuizOption(
    val id: String,
    val meaning: String,
    val word: String,
    val pinyin: String,
    @DrawableRes val iconRes: Int,
    val imageUrl: String? = null,
    val isCorrect: Boolean = false
)

data class QuizQuestion(
    val id: String,
    val targetWord: String,
    val targetPinyin: String,
    val promptPrefix: String = "Từ nào có nghĩa là:",
    val isNew: Boolean = true,
    val options: List<QuizOption>,
    val correctOptionId: String
)

data class FlashcardQuizUiState(
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 4,
    val progressPercent: Float = 0.24f,
    val question: QuizQuestion = defaultQuestions.first(),
    val selectedOptionId: String? = null,
    val isChecked: Boolean = false,
    val isAnswerCorrect: Boolean? = null,
    val feedbackMessage: String? = null,
    val isCompleted: Boolean = false
) {
    val isCheckButtonEnabled: Boolean
        get() = selectedOptionId != null

    companion object {
        val defaultQuestions = listOf(
            QuizQuestion(
                id = "q_huochezhan",
                targetWord = "火车站",
                targetPinyin = "huǒ chē zhàn",
                promptPrefix = "Từ nào có nghĩa là:",
                isNew = true,
                options = listOf(
                    QuizOption(
                        id = "opt_bicycle",
                        meaning = "xe đạp; thiết mã",
                        word = "自行车",
                        pinyin = "zì xíng chē",
                        iconRes = R.drawable.ic_quiz_bicycle,
                        isCorrect = false
                    ),
                    QuizOption(
                        id = "opt_idea",
                        meaning = "thú vị; ý nghĩa",
                        word = "有意思",
                        pinyin = "yǒu yì si",
                        iconRes = R.drawable.ic_quiz_lightbulb,
                        isCorrect = false
                    ),
                    QuizOption(
                        id = "opt_soccer",
                        meaning = "đá bóng; chơi\nbóng đá",
                        word = "踢足球",
                        pinyin = "tī zú qiú",
                        iconRes = R.drawable.ic_quiz_soccer,
                        isCorrect = false
                    ),
                    QuizOption(
                        id = "opt_train",
                        meaning = "ga tàu; nhà ga",
                        word = "火车站",
                        pinyin = "huǒ chē zhàn",
                        iconRes = R.drawable.ic_quiz_train_station,
                        isCorrect = true
                    )
                ),
                correctOptionId = "opt_train"
            ),
            QuizQuestion(
                id = "q_zixingche",
                targetWord = "自行车",
                targetPinyin = "zì xíng chē",
                promptPrefix = "Từ nào có nghĩa là:",
                isNew = false,
                options = listOf(
                    QuizOption(
                        id = "opt_bicycle_2",
                        meaning = "xe đạp; thiết mã",
                        word = "自行车",
                        pinyin = "zì xíng chē",
                        iconRes = R.drawable.ic_quiz_bicycle,
                        isCorrect = true
                    ),
                    QuizOption(
                        id = "opt_train_2",
                        meaning = "ga tàu; nhà ga",
                        word = "火车站",
                        pinyin = "huǒ chē zhàn",
                        iconRes = R.drawable.ic_quiz_train_station,
                        isCorrect = false
                    ),
                    QuizOption(
                        id = "opt_soccer_2",
                        meaning = "đá bóng; chơi bóng đá",
                        word = "踢足球",
                        pinyin = "tī zú qiú",
                        iconRes = R.drawable.ic_quiz_soccer,
                        isCorrect = false
                    ),
                    QuizOption(
                        id = "opt_idea_2",
                        meaning = "thú vị; ý nghĩa",
                        word = "有意思",
                        pinyin = "yǒu yì si",
                        iconRes = R.drawable.ic_quiz_lightbulb,
                        isCorrect = false
                    )
                ),
                correctOptionId = "opt_bicycle_2"
            )
        )
    }
}
