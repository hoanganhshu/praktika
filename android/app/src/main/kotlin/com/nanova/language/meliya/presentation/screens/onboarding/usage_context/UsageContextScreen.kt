package com.nanova.language.meliya.presentation.screens.onboarding.usage_context

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun UsageContextScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(11, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Usage context", widthDp = 393, heightDp = 852)
@Composable
private fun UsageContextPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(11)
