package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_c1

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun VocabularyC1Screen(state: OnboardingStepState) {
    VocabularyBody(19, onboardingPages.getValue(19), state.selected, state.onToggle)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Vocabulary C1", widthDp = 393, heightDp = 852)
@Composable
private fun VocabularyC1Preview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(19)
