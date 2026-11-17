package com.nanova.language.meliya.presentation.screens.onboarding.learner_name

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun LearnerNameScreen(state: OnboardingStepState) {
    NameBody(onboardingPages.getValue(15), state.name, state.onName)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Learner name", widthDp = 393, heightDp = 852)
@Composable
private fun LearnerNamePreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(15)
