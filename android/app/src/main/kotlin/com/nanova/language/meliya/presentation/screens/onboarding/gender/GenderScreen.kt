package com.nanova.language.meliya.presentation.screens.onboarding.gender

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun GenderScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(4, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Gender", widthDp = 393, heightDp = 852)
@Composable
private fun GenderPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(4)
