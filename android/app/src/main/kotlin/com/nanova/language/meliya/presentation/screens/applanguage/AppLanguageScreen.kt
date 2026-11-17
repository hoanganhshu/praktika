package com.nanova.language.meliya.presentation.screens.applanguage

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Stitch Color Palette
private val AppDark = Color(0xFF000000)
private val CardDark = Color(0xFF161618)
private val CardBorderUnselected = Color(0x0AFFFFFF)
private val SelectedCardBg = Color(0xFF1D1538)
private val SelectedBorder = Color(0xFF7C5CF6)
private val BackBtnBg = Color(0xFF1E1E22)

@Composable
fun AppLanguageScreen(
    viewModel: AppLanguageViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AppLanguageContent(
        uiState = uiState,
        onBack = onBack,
        onSelectLanguage = viewModel::selectLanguage
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "App language", widthDp = 393, heightDp = 852)
@Composable
private fun AppLanguageScreenPreview() =
    com.nanova.language.meliya.presentation.preview.AppLanguagePreviewContent()

@Composable
fun AppLanguageContent(
    uiState: AppLanguageUiState,
    onBack: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top App Bar / Header
            AppLanguageHeader(onBack = onBack)

            // 2. Language List Section
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = uiState.languages,
                    key = { it.code }
                ) { language ->
                    LanguageItemCard(
                        language = language,
                        onClick = { onSelectLanguage(language.code) }
                    )
                }
            }

        }
    }
}

@Composable
private fun AppLanguageHeader(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Back Button
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(44.dp)
                .clip(CircleShape)
                .background(BackBtnBg)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Go back",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Title
        Text(
            text = "App language",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = (-0.4).sp,
            textAlign = TextAlign.Center
        )

        // Balanced spacer
        Spacer(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(44.dp)
        )
    }
}

@Composable
private fun LanguageItemCard(
    language: AppLanguageItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg by animateColorAsState(
        targetValue = if (language.isSelected) SelectedCardBg else CardDark,
        animationSpec = tween(durationMillis = 200),
        label = "cardBg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (language.isSelected) SelectedBorder else CardBorderUnselected,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )

    val borderWidth = if (language.isSelected) 2.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Flag Icon Container
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(34.dp)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Image(
                    painter = painterResource(id = language.flagRes),
                    contentDescription = language.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Language Name
            Text(
                text = language.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                letterSpacing = 0.2.sp
            )
        }
    }
}
