package com.nanova.language.meliya.presentation.screens.onboarding.last_studied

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

data class LastStudiedOption(
    val id: String,
    val label: String,
    val imageRes: Int
)

val defaultLastStudiedOptions = listOf(
    LastStudiedOption("current", "Within the last 6 months", R.drawable.study_history_recent),
    LastStudiedOption("year", "1–2 years ago", R.drawable.study_history_years),
    LastStudiedOption("long", "More than 3 years ago", R.drawable.study_history_hourglass),
    LastStudiedOption("never", "I have never studied before", R.drawable.study_history_never)
)

@Composable
fun LastStudiedScreen(
    state: OnboardingStepState,
    options: List<LastStudiedOption> = defaultLastStudiedOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "When did you last study\na new language?",
            subtitle = "Help us design a learning path that suits you"
        )
        Spacer(Modifier.height(18.dp))
        options.forEach { option ->
            ChoiceRow(
                label = option.label,
                imageRes = option.imageRes,
                selected = option.id in state.selected,
                onClick = { state.onToggle(option.id) }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(name = "Last studied", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun LastStudiedPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        LastStudiedScreen(
            state = OnboardingStepState(
                selected = setOf("current")
            )
        )
    }
}
