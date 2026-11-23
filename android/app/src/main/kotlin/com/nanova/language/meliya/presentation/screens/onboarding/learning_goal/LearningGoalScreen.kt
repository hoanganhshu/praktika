package com.nanova.language.meliya.presentation.screens.onboarding.learning_goal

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

data class LearningGoalOption(
    val id: String,
    val label: String,
    val icon: String
)

val defaultLearningGoalOptions = listOf(
    LearningGoalOption("career", "Career growth", "💼"),
    LearningGoalOption("travel", "Travel", "✈️"),
    LearningGoalOption("study", "Study abroad", "🎓"),
    LearningGoalOption("abroad", "Live abroad", "🌍"),
    LearningGoalOption("self", "Personal growth", "💪")
)

@Composable
fun LearningGoalScreen(
    state: OnboardingStepState,
    options: List<LearningGoalOption> = defaultLearningGoalOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Why do you want to learn a new language?",
            subtitle = "Choose your main goal so we can personalize your lessons"
        )
        Spacer(Modifier.height(18.dp))
        options.forEach { option ->
            ChoiceRow(
                label = option.label,
                icon = option.icon,
                selected = option.id in state.selected,
                onClick = { state.onToggle(option.id) }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(name = "Learning goal", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun LearningGoalPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        LearningGoalScreen(
            state = OnboardingStepState(
                selected = setOf("career")
            )
        )
    }
}
