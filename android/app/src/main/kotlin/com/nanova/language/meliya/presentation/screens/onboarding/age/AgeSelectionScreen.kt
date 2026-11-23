package com.nanova.language.meliya.presentation.screens.onboarding.age

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingInk
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingPanel
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingPanel2
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingViolet
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading
import com.nanova.language.meliya.presentation.screens.onboarding.common.SmallBadge

data class AgeOption(
    val id: String,
    val label: String,
    val imageRes: Int
)

val defaultAgeOptions = listOf(
    AgeOption("6-19", "6–19 years old", R.drawable.age_6_19),
    AgeOption("20-29", "20–29 years old", R.drawable.age_20_29),
    AgeOption("30-44", "30–44 years old", R.drawable.age_30_44),
    AgeOption("45+", "45+ years old", R.drawable.age_45_plus)
)

@Composable
fun AgeSelectionScreen(
    state: OnboardingStepState,
    options: List<AgeOption> = defaultAgeOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Start speaking a new language",
            subtitle = "Plan based on your language goals",
            isLargeTitle = true
        )
        Spacer(Modifier.height(14.dp))
        Spacer(Modifier.height(15.dp))
        AgeGrid(
            options = options,
            selected = state.selected,
            onToggle = state.onToggle
        )
    }
}

@Composable
private fun AgeGrid(
    options: List<AgeOption>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(options, key = { it.id }) { option ->
            val isSelected = option.id in selected
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = 1.5.dp,
                                color = OnboardingViolet,
                                shape = RoundedCornerShape(14.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onToggle(option.id) }
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(option.imageRes),
                    contentDescription = option.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Text(
                    text = option.label,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }
    }
}

@Preview(name = "Age selection", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun AgeSelectionPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        AgeSelectionScreen(
            state = OnboardingStepState(
                selected = setOf("20-29")
            )
        )
    }
}
