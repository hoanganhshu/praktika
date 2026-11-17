package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_a1

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun VocabularyA1Screen(state: OnboardingStepState) {
    VocabularyBody(17, onboardingPages.getValue(17), state.selected, state.onToggle)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Vocabulary A1", widthDp = 393, heightDp = 852)
@Composable
private fun VocabularyA1Preview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(17)
