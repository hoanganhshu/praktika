package com.nanova.language.meliya.presentation.screens.onboarding.last_studied

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun LastStudiedScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(10, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Last studied", widthDp = 393, heightDp = 852)
@Composable
private fun LastStudiedPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(10)
