package com.example.praktika.presentation.screens.tutor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.praktika.core.designsystem.PraktikaPrimaryButton
import com.example.praktika.core.designsystem.PraktikaSelectableCard
import com.example.praktika.core.designsystem.PraktikaTopBar
import com.example.praktika.core.theme.PraktikaColors
import com.example.praktika.core.theme.PraktikaTheme
import com.example.praktika.core.theme.PraktikaThemeAccessor
import com.example.praktika.data.datasource.MockPraktikaDataSource
import com.example.praktika.domain.model.Tutor

@Composable
fun TutorSelectionScreen(
    viewModel: TutorViewModel,
    onBack: () -> Unit,
    onContinue: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    TutorSelectionContent(
        state = state,
        onBack = onBack,
        onSelectTutor = viewModel::selectTutor,
        onContinue = { onContinue(state.selectedTutorId) }
    )
}

@Composable
fun TutorSelectionContent(
    state: TutorUiState,
    onBack: () -> Unit,
    onSelectTutor: (String) -> Unit,
    onContinue: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 120.dp)
        ) {
            // Top Bar with 6-segment progress (Step 5 of 6)
            PraktikaTopBar(
                onBackClick = onBack,
                currentStep = 5,
                totalSteps = 6
            )

            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Chọn gia sư AI đồng hành cùng bạn",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = colors.textPrimary,
                    letterSpacing = (-0.4).sp,
                    lineHeight = 30.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Mỗi gia sư có phong cách trò chuyện và chất giọng bản xứ riêng biệt để bạn luyện phản xạ tốt nhất.",
                    fontSize = 13.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tutor List Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                for (tutor in state.tutors) {
                    val isSelected = tutor.id == state.selectedTutorId
                    TutorSelectionCard(
                        tutor = tutor,
                        isSelected = isSelected,
                        onClick = { onSelectTutor(tutor.id) }
                    )
                }
            }
        }

        // Sticky Bottom CTA
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.background.copy(alpha = 0f),
                            colors.background.copy(alpha = 0.9f),
                            colors.background
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            PraktikaPrimaryButton(
                text = "Chọn gia sư này & Tiếp tục",
                onClick = onContinue
            )
        }
    }
}

@Composable
fun TutorSelectionCard(
    tutor: Tutor,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    PraktikaSelectableCard(
        isSelected = isSelected,
        onClick = onClick,
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tutor Avatar
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PraktikaColors.LavenderVeryLight)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) PraktikaColors.LavenderMain else colors.border,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (tutor.id) {
                            "alisha" -> "👩‍💼"
                            "emma" -> "👩‍🎓"
                            "liam" -> "👨‍💻"
                            else -> "👨‍💼"
                        },
                        fontSize = 28.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tutor.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = PraktikaColors.AmberWarning,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${tutor.rating}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = tutor.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PraktikaColors.LavenderMain
                    )
                }

                if (isSelected) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = PraktikaColors.LavenderMain,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tutor.description,
                fontSize = 12.5.sp,
                color = colors.textSecondary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tags Pill Row
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (tag in tutor.tags) {
                    Text(
                        text = tag,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) PraktikaColors.LavenderMain else colors.textMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isSelected) PraktikaColors.LavenderVeryLight.copy(alpha = 0.8f)
                                else colors.secondaryBackground
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Tutor Selection Light", showBackground = true)
@Composable
fun TutorSelectionPreviewLight() {
    PraktikaTheme(darkTheme = false) {
        TutorSelectionContent(
            state = TutorUiState(tutors = MockPraktikaDataSource.tutors),
            onBack = {},
            onSelectTutor = {},
            onContinue = {}
        )
    }
}

@Preview(name = "Tutor Selection Dark", showBackground = true)
@Composable
fun TutorSelectionPreviewDark() {
    PraktikaTheme(darkTheme = true) {
        TutorSelectionContent(
            state = TutorUiState(tutors = MockPraktikaDataSource.tutors),
            onBack = {},
            onSelectTutor = {},
            onContinue = {}
        )
    }
}
