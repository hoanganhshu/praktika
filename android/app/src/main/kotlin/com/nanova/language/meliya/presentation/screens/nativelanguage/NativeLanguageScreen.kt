package com.nanova.language.meliya.presentation.screens.nativelanguage

import com.nanova.language.meliya.R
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Stitch Color Palette
private val AppBg = Color(0xFF000000)
private val CardBg = Color(0xFF161619)
private val CardSelectedBg = Color(0xFF1A1428)
private val BorderSelected = Color(0xFF7C3AED)
private val SearchBg = Color(0xFF17171B)
private val SearchPlaceholder = Color(0xFF6B6B75)
private val SearchIconColor = Color(0xFF71717A)
private val BackBtnBg = Color(0xFF1E1E24)
private val HomeBarColor = Color(0xFF3A3A3C)

@Composable
fun NativeLanguageScreen(
    viewModel: NativeLanguageViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    NativeLanguageContent(
        uiState = uiState,
        onBack = onBack,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onSelectLanguage = viewModel::selectLanguage
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "Native language", widthDp = 393, heightDp = 852)
@Composable
private fun NativeLanguageScreenPreview() =
    com.nanova.language.meliya.presentation.preview.NativeLanguagePreviewContent()

@Composable
fun NativeLanguageContent(
    uiState: NativeLanguageUiState,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Navigation TopBar
            NativeLanguageHeader(onBack = onBack)

            // 2. Search Section
            NativeLanguageSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )

            // 3. Language List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                items(
                    items = uiState.filteredLanguages,
                    key = { it.code }
                ) { language ->
                    NativeLanguageCardItem(
                        language = language,
                        onClick = { onSelectLanguage(language.code) }
                    )
                }
            }

        }
    }
}

@Composable
private fun NativeLanguageHeader(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        // Back Button
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(40.dp)
                .clip(CircleShape)
                .background(BackBtnBg)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Screen Title
        Text(
            text = stringResource(R.string.native_language_title),
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            letterSpacing = (-0.3).sp,
            textAlign = TextAlign.Center
        )

        // Empty spacer for symmetric alignment
        Spacer(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(40.dp)
        )
    }
}

@Composable
private fun NativeLanguageSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SearchBg)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.action_search),
                tint = SearchIconColor,
                modifier = Modifier.size(18.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.action_search),
                        fontSize = 16.sp,
                        color = SearchPlaceholder
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 16.sp
                    ),
                    cursorBrush = SolidColor(BorderSelected),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.action_clear),
                    tint = SearchPlaceholder,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun NativeLanguageCardItem(
    language: NativeLanguageItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg by animateColorAsState(
        targetValue = if (language.isSelected) CardSelectedBg else CardBg,
        animationSpec = tween(durationMillis = 200),
        label = "cardBg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (language.isSelected) BorderSelected else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )

    val borderWidth = if (language.isSelected) 1.5.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(borderWidth, borderColor, RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Flag Icon Container
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(30.dp)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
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
