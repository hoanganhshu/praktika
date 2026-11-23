package com.nanova.language.meliya.presentation.screens.onboarding.interests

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

data class InterestOption(
    val id: String,
    val label: String,
    val icon: String
)

val defaultInterestOptions = listOf(
    InterestOption("shopping", "Shopping", "🛍️"),
    InterestOption("food", "Cooking", "🍳"),
    InterestOption("travel", "Sports", "⚽"),
    InterestOption("fashion", "Fashion", "👗"),
    InterestOption("yoga", "Yoga", "🧘"),
    InterestOption("work", "Work", "💼"),
    InterestOption("music", "Music", "🎵"),
    InterestOption("history", "History", "🏛️"),
    InterestOption("movies", "Movies", "🎬"),
    InterestOption("books", "Books", "📚")
)

@Composable
fun InterestsScreen(
    state: OnboardingStepState,
    options: List<InterestOption> = defaultInterestOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "What are your interests?",
            subtitle = "Choose topics you would like to discuss"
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

@Preview(name = "Interests", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun InterestsPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        InterestsScreen(
            state = OnboardingStepState(
                selected = setOf("food", "music", "movies")
            )
        )
    }
}
