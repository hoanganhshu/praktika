package com.nanova.language.meliya.presentation.screens.onboarding.target_level

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun TargetLevelScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(7, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Target level", widthDp = 393, heightDp = 852)
@Composable
private fun TargetLevelPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(7)
