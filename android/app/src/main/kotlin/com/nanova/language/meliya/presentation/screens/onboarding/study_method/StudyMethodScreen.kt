package com.nanova.language.meliya.presentation.screens.onboarding.study_method

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun StudyMethodScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(9, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Study method", widthDp = 393, heightDp = 852)
@Composable
private fun StudyMethodPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(9)
