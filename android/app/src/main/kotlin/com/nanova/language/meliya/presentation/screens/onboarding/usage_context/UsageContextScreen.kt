package com.nanova.language.meliya.presentation.screens.onboarding.usage_context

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

data class UsageContextOption(
    val id: String,
    val label: String,
    val icon: String
)

val defaultUsageContextOptions = listOf(
    UsageContextOption("interview", "Job interviews", "💼"),
    UsageContextOption("travel", "Work presentations", "🗣️"),
    UsageContextOption("friends", "Partner negotiations", "🤝"),
    UsageContextOption("meetings", "Work meetings", "📊"),
    UsageContextOption("conference", "Industry conferences", "🎤"),
    UsageContextOption("network", "Professional networking", "🌐"),
    UsageContextOption("daily", "Casual conversation", "💬")
)

@Composable
fun UsageContextScreen(
    state: OnboardingStepState,
    options: List<UsageContextOption> = defaultUsageContextOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Where will you use\nthe new language?",
            subtitle = "Choose the situations that matter most to you"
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

@Preview(name = "Usage context", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun UsageContextPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        UsageContextScreen(
            state = OnboardingStepState(
                selected = setOf("interview", "meetings")
            )
        )
    }
}
