package com.nanova.language.meliya.presentation.screens.onboarding.personalized_plan

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.core.designsystem.ContinueButtonBar
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingMuted
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingViolet

private val BackgroundPlan = Color(0xFF1E1A2B)

@Composable
fun PersonalizedPlanScreen(
    viewModel: PersonalizedPlanViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    PersonalizedPlanContent(
        learnerName = uiState.learnerName,
        showBottomBar = true,
        onContinue = onContinue
    )
}

@Composable
internal fun PersonalizedPlanScreen(
    state: OnboardingStepState,
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    PersonalizedPlanContent(
        learnerName = state.name,
        showBottomBar = false,
        onContinue = onContinue
    )
}

@Composable
fun PersonalizedPlanContent(
    learnerName: String = "",
    showBottomBar: Boolean = true,
    onContinue: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPlan)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            PlanChartSection(learnerName = learnerName)
            Spacer(Modifier.height(100.dp))
        }
        if (showBottomBar) {
            ContinueButtonBar(
                enabled = true,
                onClick = onContinue,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PlanChartSection(learnerName: String = "") {
    val title =
        "Your personalized plan is ready!"
    var started by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 1400),
        label = "plan-growth"
    )
    LaunchedEffect(Unit) { started = true }

    Spacer(Modifier.height(38.dp))
    Text(
        text = title,
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 28.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "We've built a learning path based on your goals.",
        color = OnboardingMuted,
        fontSize = 11.sp,
        lineHeight = 17.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(28.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF251A3C), Color(0xFF171421))))
            .padding(18.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp, bottom = 25.dp)
        ) {
            val baseline = size.height * 0.90f
            listOf(0.18f, 0.42f, 0.66f, 0.90f).forEach { y ->
                drawLine(
                    color = Color(0x335E5968),
                    start = Offset(0f, size.height * y),
                    end = Offset(size.width, size.height * y),
                    strokeWidth = 1.5f
                )
            }
            fun animatedY(target: Float) = baseline + (target - baseline) * progress
            val meliya = listOf(
                Offset(0f, animatedY(size.height * 0.88f)),
                Offset(size.width * 0.32f, animatedY(size.height * 0.70f)),
                Offset(size.width * 0.65f, animatedY(size.height * 0.40f)),
                Offset(size.width, animatedY(size.height * 0.10f))
            )
            val traditional = listOf(
                Offset(0f, animatedY(size.height * 0.88f)),
                Offset(size.width * 0.32f, animatedY(size.height * 0.80f)),
                Offset(size.width * 0.65f, animatedY(size.height * 0.68f)),
                Offset(size.width, animatedY(size.height * 0.55f))
            )
            for (i in 0 until meliya.lastIndex) {
                drawLine(OnboardingViolet, meliya[i], meliya[i + 1], 6f, cap = StrokeCap.Round)
            }
            for (i in 0 until traditional.lastIndex) {
                drawLine(Color(0xFFFF5B7F), traditional[i], traditional[i + 1], 5f, cap = StrokeCap.Round)
            }
            drawCircle(OnboardingViolet, 8f, meliya.last())
            drawCircle(Color(0xFFFF5B7F), 7f, traditional.last())
        }
        Text(
            text = "Meliya",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(OnboardingViolet)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
        Text(
            text = "Other apps",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = 36.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF5B7F))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        )
        Text(
            text = "Today",
            color = OnboardingMuted,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomStart)
        )
        Text(
            text = "Week 4",
            color = OnboardingMuted,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Preview(name = "Personalized plan", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF1E1A2B)
@Composable
private fun PersonalizedPlanPreview() {
    PersonalizedPlanContent(
        learnerName = "Hoàng Anh",
        showBottomBar = true,
        onContinue = {}
    )
}
