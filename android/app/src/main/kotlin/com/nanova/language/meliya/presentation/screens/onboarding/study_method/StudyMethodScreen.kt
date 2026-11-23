package com.nanova.language.meliya.presentation.screens.onboarding.study_method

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

data class StudyMethodOption(
    val id: String,
    val label: String,
    val icon: String
)

val defaultStudyMethodOptions = listOf(
    StudyMethodOption("app", "Mobile apps", "📱"),
    StudyMethodOption("tutor", "Online tutors", "🧑‍🏫"),
    StudyMethodOption("school", "Language school", "🏫"),
    StudyMethodOption("online", "Online courses", "💻"),
    StudyMethodOption("youtube", "YouTube", "▶️"),
    StudyMethodOption("movies", "Movies", "🎞️"),
    StudyMethodOption("music", "Music", "🎧")
)

@Composable
fun StudyMethodScreen(
    state: OnboardingStepState,
    options: List<StudyMethodOption> = defaultStudyMethodOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "How have you studied before?",
            subtitle = "Choose every method you have tried"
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

@Preview(name = "Study method", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun StudyMethodPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        StudyMethodScreen(
            state = OnboardingStepState(
                selected = setOf("app", "youtube")
            )
        )
    }
}
