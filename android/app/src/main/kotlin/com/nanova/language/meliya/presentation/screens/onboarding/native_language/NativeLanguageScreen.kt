package com.nanova.language.meliya.presentation.screens.onboarding.native_language

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun NativeLanguageScreen(state: OnboardingStepState) {
    NativeLanguageBody(state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Native language", widthDp = 393, heightDp = 852)
@Composable
private fun NativeLanguageOnboardingPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(2)
