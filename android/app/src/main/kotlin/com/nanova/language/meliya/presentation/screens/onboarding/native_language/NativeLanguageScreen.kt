package com.nanova.language.meliya.presentation.screens.onboarding.native_language

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingInk
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingMuted
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingPanel
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingPanel2
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingSearchField
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingViolet
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading
import com.nanova.language.meliya.presentation.screens.onboarding.common.SelectionCheckmark

data class LanguageOption(
    val id: String,
    val label: String,
    val detail: String,
    val flag: String
)

val defaultNativeLanguages = listOf(
    LanguageOption("vi", "Vietnamese", "Vietnamese", "🇻🇳"),
    LanguageOption("en", "English", "English", "🇬🇧"),
    LanguageOption("it", "Italiano", "Italian", "🇮🇹"),
    LanguageOption("pt", "Português", "Brazilian Portuguese", "🇧🇷"),
    LanguageOption("pt-pt", "Português", "European Portuguese", "🇵🇹"),
    LanguageOption("es", "Español", "Spanish", "🇪🇸"),
    LanguageOption("fr", "Français", "French", "🇫🇷"),
    LanguageOption("ja", "日本語", "Japanese", "🇯🇵")
)

@Composable
fun NativeLanguageScreen(
    state: OnboardingStepState,
    languages: List<LanguageOption> = defaultNativeLanguages,
    modifier: Modifier = Modifier
) {
    val filtered = languages.filter {
        it.label.contains(state.search, ignoreCase = true) ||
            it.detail.contains(state.search, ignoreCase = true)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "What is your native language?",
            subtitle = "Choose the language you are most comfortable with to personalize your experience."
        )
        Spacer(Modifier.height(14.dp))

        Spacer(Modifier.height(14.dp))
        filtered.forEach { language ->
            LanguageRow(
                language = language,
                isSelected = language.id in state.selected,
                onClick = { state.onToggle(language.id) }
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun LanguageRow(
    language: LanguageOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(shape)
            .background(OnboardingPanel)
            .border(
                width = if (isSelected) 1.dp else 0.7.dp,
                color = if (isSelected) OnboardingViolet else OnboardingPanel2,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(40.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(language.flag, fontSize = 23.sp, maxLines = 1)
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = language.label,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = language.detail,
                color = OnboardingMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        SelectionCheckmark(selected = isSelected)
    }
}

@Preview(name = "Native language", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun NativeLanguageOnboardingPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        NativeLanguageScreen(
            state = OnboardingStepState(
                selected = setOf("vi")
            )
        )
    }
}
