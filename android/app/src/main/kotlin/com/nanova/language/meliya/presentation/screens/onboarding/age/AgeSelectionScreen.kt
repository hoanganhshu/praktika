package com.nanova.language.meliya.presentation.screens.onboarding.age

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun AgeSelectionScreen(state: OnboardingStepState) {
    AgeSelectionBody(state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Age selection", widthDp = 393, heightDp = 852)
@Composable
private fun AgeSelectionPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(3)
