package com.nanova.language.meliya.presentation.screens.onboarding.learning_experience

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
import com.nanova.language.meliya.presentation.screens.onboarding.common.ChoiceRow
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingInk
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading

data class LearningExperienceOption(
    val id: String,
    val label: String,
    val icon: String
)

val defaultExperienceOptions = listOf(
    LearningExperienceOption("vocabulary", "It was too expensive", "💸"),
    LearningExperienceOption("forget", "I need more speaking practice", "🗣️"),
    LearningExperienceOption("motivation", "It was hard to find time and stay consistent", "⏰"),
    LearningExperienceOption("boring", "The course was too boring", "📚"),
    LearningExperienceOption("progress", "I didn't see progress", "📉"),
    LearningExperienceOption("schedule", "The schedule wasn't flexible", "🗓️")
)

@Composable
fun LearningExperienceScreen(
    state: OnboardingStepState,
    options: List<LearningExperienceOption> = defaultExperienceOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "How was your previous\nlearning experience?",
            subtitle = "Choose everything that applies to you"
        )
        Spacer(Modifier.height(18.dp))
        options.forEach { option ->
            ChoiceRow(
                label = option.label,
                icon = option.icon,
                selected = option.id in state.selected,
                onClick = { state.onToggle(option.id) }
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Preview(name = "Learning experience", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun LearningExperiencePreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        LearningExperienceScreen(
            state = OnboardingStepState(
                selected = setOf("forget", "motivation")
            )
        )
    }
}
