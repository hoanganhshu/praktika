package com.nanova.language.meliya.presentation.screens.onboarding.current_level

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingViolet
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading

data class LevelOption(
    val id: String,
    val label: String,
    val imageRes: Int
)

val defaultLevelOptions = listOf(
    LevelOption("beginner", "Complete beginner", R.drawable.level_one_leaf),
    LevelOption("basic", "Beginner", R.drawable.level_two_leaves),
    LevelOption("intermediate", "Pre-intermediate", R.drawable.level_sprout),
    LevelOption("upper", "Intermediate", R.drawable.level_young_tree),
    LevelOption("advanced", "Advanced", R.drawable.level_leafy_tree),
    LevelOption("fluent", "Fluent", R.drawable.level_mature_tree),
    LevelOption("native", "Near-native", R.drawable.level_apple_tree)
)

@Composable
fun CurrentLevelScreen(
    state: OnboardingStepState,
    options: List<LevelOption> = defaultLevelOptions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "What is your current\nlanguage level?",
            subtitle = ""
        )
        Spacer(Modifier.height(18.dp))
        LevelGrid(
            options = options,
            selected = state.selected,
            onToggle = state.onToggle
        )
    }
}

@Composable
private fun LevelGrid(
    options: List<LevelOption>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .height(494.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(options, key = { it.id }) { option ->
            val isSelected = option.id in selected
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .clickable { onToggle(option.id) }
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(option.imageRes),
                    contentDescription = option.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    text = option.label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Preview(name = "Current level", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun CurrentLevelPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        CurrentLevelScreen(
            state = OnboardingStepState(
                selected = setOf("intermediate")
            )
        )
    }
}
