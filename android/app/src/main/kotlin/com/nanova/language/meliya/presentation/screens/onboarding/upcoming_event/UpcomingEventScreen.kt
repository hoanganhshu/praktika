package com.nanova.language.meliya.presentation.screens.onboarding.upcoming_event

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

data class UpcomingEventOption(
    val id: String,
    val label: String,
    val icon: String
)

val defaultUpcomingEventOptions = listOf(
    UpcomingEventOption("no", "I simply want to start learning", "🎯"),
    UpcomingEventOption("travel", "A trip abroad", "✈️"),
    UpcomingEventOption("interview", "A job interview", "☎️"),
    UpcomingEventOption("exam", "An upcoming exam", "📝"),
    UpcomingEventOption("abroad", "Studying or moving abroad", "🎓"),
    UpcomingEventOption("none", "No upcoming event", "✕")
)

@Composable
fun UpcomingEventScreen(
    state: OnboardingStepState,
    options: List<UpcomingEventOption> = defaultUpcomingEventOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Is there an important upcoming event\nyou want to prepare for?",
            subtitle = "Help us design your short-term learning plan"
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

@Preview(name = "Upcoming event", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun UpcomingEventPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        UpcomingEventScreen(
            state = OnboardingStepState(
                selected = setOf("no")
            )
        )
    }
}
