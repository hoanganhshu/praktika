package com.nanova.language.meliya.presentation.screens.tutor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.nanova.language.meliya.core.designsystem.PraktikaPrimaryButton
import com.nanova.language.meliya.core.theme.PraktikaTheme
import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.domain.model.Tutor

private val BgDark = Color(0xFF000000)
private val CardBg = Color(0xFF141416)
private val CardBorderInactive = Color(0x1AFFFFFF)
private val CardBorderActive = Color(0xFF7048E8)
private val DismissBtnBg = Color(0xFF1C1C1E)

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
        onToggleAudioPreview = viewModel::toggleAudioPreview,
        onContinue = {
            if (viewModel.onContinue()) {
                viewModel.completeOnboarding { onContinue(state.selectedTutorId) }
            }
        }
    )
}

@Composable
fun TutorSelectionContent(
    state: TutorUiState,
    onBack: () -> Unit,
    onSelectTutor: (String) -> Unit,
    onToggleAudioPreview: (String) -> Unit = {},
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Top Navigation Header
            TopNavigationHeader(
                title = "Pick your AI tutor",
                onBack = onBack
            )

            // 2. 2-Column Tutor Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(state.tutors, key = { it.id }) { tutor ->
                    val isSelected = tutor.id == state.selectedTutorId
                    val isAudioPlaying = state.previewAudioTutorId == tutor.id

                    TutorGridCard(
                        tutor = tutor,
                        isSelected = isSelected,
                        isAudioPlaying = isAudioPlaying,
                        onSelect = { onSelectTutor(tutor.id) },
                        onAudioClick = { onToggleAudioPreview(tutor.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // 3. Bottom Sticky Bar with Action Button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f),
                            Color.Black
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PraktikaPrimaryButton(
                text = "Continue",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )

        }
    }
}

@Composable
private fun TopNavigationHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dismiss / Close Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DismissBtnBg)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(18.dp)
            )
        }

        // Centered Screen Title
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.3).sp,
            modifier = Modifier
                .weight(1f)
                .padding(end = 40.dp)
        )
    }
}

@Composable
private fun TutorGridCard(
    tutor: Tutor,
    isSelected: Boolean,
    isAudioPlaying: Boolean,
    onSelect: () -> Unit,
    onAudioClick: () -> Unit
) {
    val borderColor = if (isSelected) CardBorderActive else CardBorderInactive

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { onSelect() }
    ) {
        // Tutor Portrait Image
        val avatarRes = when (tutor.id) {
            "stella" -> R.drawable.tutor_stella
            else -> R.drawable.tutor_leo
        }

        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = "${tutor.name} - AI Tutor",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter
        )

        // Top-Right Status Badge (Checkmark if selected, lock icon otherwise)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) CardBorderActive else Color.Black.copy(alpha = 0.40f)
                )
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lock_badge),
                    contentDescription = "Locked",
                    tint = Color.White.copy(alpha = 0.90f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Bottom Gradient Overlay for text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.85f)
                        ),
                        startY = 140f
                    )
                )
        )

        // Bottom Tutor Details: Name & Accent
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = tutor.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.2).sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.clickable { onAudioClick() }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_speaker_small),
                    contentDescription = "Preview voice",
                    tint = if (isAudioPlaying) Color(0xFF7048E8) else Color.White.copy(alpha = 0.80f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = tutor.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Preview(name = "Pick your AI Tutor Screen", showBackground = true)
@Composable
private fun TutorSelectionPreview() {
    PraktikaTheme(darkTheme = true) {
        TutorSelectionContent(
            state = TutorUiState(tutors = MockPraktikaDataSource.tutors),
            onBack = {},
            onSelectTutor = {},
            onContinue = {}
        )
    }
}
