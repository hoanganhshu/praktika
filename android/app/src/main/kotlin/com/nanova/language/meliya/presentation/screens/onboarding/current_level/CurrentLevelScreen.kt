package com.nanova.language.meliya.presentation.screens.onboarding.current_level

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun CurrentLevelScreen(state: OnboardingStepState) {
    CurrentLevelBody(state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Current level", widthDp = 393, heightDp = 852)
@Composable
private fun CurrentLevelPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(6)
