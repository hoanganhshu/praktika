package com.nanova.language.meliya.presentation.screens.onboarding.superior_experience

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingMuted
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading

@Composable
fun SuperiorExperienceScreen(
    state: OnboardingStepState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        QuestionHeading(
            title = "Meliya delivers a superior learning experience",
            subtitle = "It feels like learning with a real tutor, but is more affordable, flexible, and effective.",
            isLargeTitle = true
        )
        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF251641), OnboardingInk))),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.tutor_leo),
                    contentDescription = "Leo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .weight(1f)
                        .height(300.dp)
                        .clip(RoundedCornerShape(topStart = 90.dp, topEnd = 32.dp))
                )
                Image(
                    painter = painterResource(R.drawable.tutor_girl),
                    contentDescription = "Female tutor",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .weight(1f)
                        .height(300.dp)
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 90.dp))
                )
            }
        }
    }
}

@Preview(name = "Superior experience", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun SuperiorExperiencePreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        SuperiorExperienceScreen(
            state = OnboardingStepState()
        )
    }
}
