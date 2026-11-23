package com.nanova.language.meliya.presentation.screens.onboarding.target_level

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.presentation.screens.onboarding.common.ChoiceRow
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingInk
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading

data class TargetLevelOption(
    val id: String,
    val label: String,
    val detail: String,
    val imageRes: Int
)

val defaultTargetLevelOptions = listOf(
    TargetLevelOption("target_basic", "Basic communication", "Handle everyday situations", R.drawable.target_message),
    TargetLevelOption("target_work", "Confidence at work", "Meetings, presentations, and conversations with colleagues", R.drawable.target_work),
    TargetLevelOption("target_natural", "Natural conversation", "Speak comfortably with native speakers", R.drawable.target_conversation),
    TargetLevelOption("target_travel", "Independent travel", "Handle situations abroad on your own", R.drawable.target_globe),
    TargetLevelOption("target_study", "Study and exams", "Follow lectures and read study materials", R.drawable.target_study),
    TargetLevelOption("target_advanced", "Professional fluency", "Use the language flexibly in your field", R.drawable.target_star)
)

@Composable
fun TargetLevelScreen(
    state: OnboardingStepState,
    options: List<TargetLevelOption> = defaultTargetLevelOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "What level do you want to reach?",
            subtitle = "Choose the proficiency goal you want to achieve"
        )
        Spacer(Modifier.height(18.dp))
        options.forEach { option ->
            ChoiceRow(
                label = option.label,
                detail = option.detail,
                imageRes = option.imageRes,
                selected = option.id in state.selected,
                onClick = { state.onToggle(option.id) }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(name = "Target level", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun TargetLevelPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        TargetLevelScreen(
            state = OnboardingStepState(
                selected = setOf("target_natural")
            )
        )
    }
}
