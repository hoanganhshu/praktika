package com.nanova.language.meliya.presentation.screens.onboarding.interests

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun InterestsScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(12, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Interests", widthDp = 393, heightDp = 852)
@Composable
private fun InterestsPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(12)
