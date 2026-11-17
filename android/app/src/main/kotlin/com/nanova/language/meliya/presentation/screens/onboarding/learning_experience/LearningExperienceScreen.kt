package com.nanova.language.meliya.presentation.screens.onboarding.learning_experience

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun LearningExperienceScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(8, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Learning experience", widthDp = 393, heightDp = 852)
@Composable
private fun LearningExperiencePreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(8)
