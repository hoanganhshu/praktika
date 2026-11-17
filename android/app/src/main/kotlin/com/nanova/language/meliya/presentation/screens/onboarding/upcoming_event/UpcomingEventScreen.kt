package com.nanova.language.meliya.presentation.screens.onboarding.upcoming_event

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun UpcomingEventScreen(state: OnboardingStepState) {
    ChoiceQuestionBody(13, state)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Upcoming event", widthDp = 393, heightDp = 852)
@Composable
private fun UpcomingEventPreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(13)
