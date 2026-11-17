package com.nanova.language.meliya.presentation.screens.onboarding.learning_goal

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun LearningGoalScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(5, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Learning goal", widthDp = 393, heightDp = 852)
@Composable
private fun LearningGoalPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(5)
