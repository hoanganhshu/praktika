package com.nanova.language.meliya.presentation.screens.onboarding.personalized_plan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nanova.language.meliya.core.designsystem.ContinueButtonBar
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.PlanBody
import com.nanova.language.meliya.presentation.screens.onboarding.common.onboardingPages

private val BackgroundPlan = Color(0xFF1E1A2B)

@Composable
fun PersonalizedPlanScreen(
    viewModel: PersonalizedPlanViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    PersonalizedPlanContent(uiState.learnerName, true, onContinue)
}

@Composable
internal fun PersonalizedPlanScreen(
    state: OnboardingStepState,
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {}
) = PersonalizedPlanContent(state.name, false, onContinue)

@Composable
private fun PersonalizedPlanContent(learnerName: String, showBottomBar: Boolean, onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(BackgroundPlan)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            PlanBody(onboardingPages.getValue(22), learnerName)
            Spacer(Modifier.height(100.dp))
        }
        if (showBottomBar) ContinueButtonBar(
            enabled = true,
            onClick = onContinue,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
        )
    }
}
