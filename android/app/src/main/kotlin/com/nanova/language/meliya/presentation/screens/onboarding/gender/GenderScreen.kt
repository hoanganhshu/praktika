package com.nanova.language.meliya.presentation.screens.onboarding.gender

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

data class GenderOption(
    val id: String,
    val label: String,
    val detail: String,
    val icon: String
)

val defaultGenderOptions = listOf(
    GenderOption("male", "Male", "He / him", "👨🏻"),
    GenderOption("female", "Female", "She / her", "👩🏻"),
    GenderOption("other", "Prefer not to say", "Keep it private", "🤔")
)

@Composable
fun GenderScreen(
    state: OnboardingStepState,
    options: List<GenderOption> = defaultGenderOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "What is your gender?",
            subtitle = "Our tutors want to address you correctly"
        )
        Spacer(Modifier.height(26.dp))
        options.forEach { option ->
            ChoiceRow(
                label = option.label,
                detail = option.detail,
                icon = option.icon,
                selected = option.id in state.selected,
                onClick = { state.onToggle(option.id) }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(name = "Gender", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun GenderPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        GenderScreen(
            state = OnboardingStepState(
                selected = setOf("female")
            )
        )
    }
}
