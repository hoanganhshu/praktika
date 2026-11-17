package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_b1

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun VocabularyB1Screen(state: OnboardingStepState) {
    VocabularyBody(18, onboardingPages.getValue(18), state.selected, state.onToggle)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Vocabulary B1", widthDp = 393, heightDp = 852)
@Composable
private fun VocabularyB1Preview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(18)
