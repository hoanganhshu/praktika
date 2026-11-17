package com.nanova.language.meliya.presentation.screens.onboarding.superior_experience

import androidx.compose.runtime.Composable
import com.nanova.language.meliya.presentation.screens.onboarding.common.*

@Composable
internal fun SuperiorExperienceScreen(state: OnboardingStepState) {
    SuperiorBody(onboardingPages.getValue(23))
}

@androidx.compose.ui.tooling.preview.Preview(name = "Superior experience", widthDp = 393, heightDp = 852)
@Composable
private fun SuperiorExperiencePreview() = com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(23)
