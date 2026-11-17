package com.nanova.language.meliya.presentation.screens.language

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.designsystem.ContinueButtonBar
import com.nanova.language.meliya.core.designsystem.PraktikaSearchBar
import com.nanova.language.meliya.core.designsystem.PraktikaSelectableCard
import com.nanova.language.meliya.core.theme.PraktikaTheme
import com.nanova.language.meliya.core.theme.PraktikaThemeAccessor
import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.data.repository.LanguageRepositoryImpl
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.usecase.GetLanguagesUseCase
import com.nanova.language.meliya.domain.usecase.SelectLanguageUseCase

@Composable
fun LanguageSelectionScreen(
    viewModel: LanguageViewModel,
    onContinue: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LanguageSelectionContent(
        state = state,
        onSearchChange = viewModel::onSearchQueryChange,
        onToggleSearch = viewModel::toggleSearch,
        onSelectLanguage = viewModel::selectLanguage,
        onContinue = {
            viewModel.onContinue(onContinue)
        }
    )
}

@Composable
fun LanguageSelectionContent(
    state: LanguageUiState,
    onSearchChange: (String) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onContinue: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp)
            ) {
                Text(
                    text = stringResource(R.string.language_select_title),
                    style = androidx.compose.ui.text.TextStyle(
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.language_select_subtitle),
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center
                )

            }

            // Grid of Languages
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(state.languages, key = { it.id }) { item ->
                    LanguageCardItem(
                        item = item,
                        isSelected = item.id == state.selectedLanguageId,
                        onClick = { onSelectLanguage(item.id) }
                    )
                }
            }
        }

        ContinueButtonBar(
            enabled = state.selectedLanguageId != null,
            onClick = onContinue,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun LanguageCardItem(
    item: Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors
    val languageLabel = stringResource(languageLabelRes(item.id))
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.88f)
            .clip(shape)
            .background(if (isSelected) Color(0xFF8F45FF).copy(alpha = 0.12f) else Color.Transparent)
            .border(
                width = if (isSelected) 1.2.dp else 0.dp,
                color = if (isSelected) Color(0xFF9A5BFF) else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = item.flagEmoji,
                fontSize = 39.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = languageLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        if (isSelected) {
            Box(Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 6.dp).size(15.dp).clip(CircleShape).background(Color(0xFF8F45FF)), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.accessibility_selected_mark),
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@StringRes
private fun languageLabelRes(id: String): Int = when (id) {
    "en" -> R.string.language_english
    "es" -> R.string.language_spanish
    "ja" -> R.string.language_japanese
    "fr" -> R.string.language_french
    "de" -> R.string.language_german
    "ko" -> R.string.language_korean
    "pt-pt" -> R.string.language_portuguese
    "zh" -> R.string.language_chinese
    "th" -> R.string.language_thai
    else -> R.string.language_english
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
fun LanguageSelectionScreenPreviewLight() {
    PraktikaTheme(darkTheme = false) {
        LanguageSelectionContent(
            state = LanguageUiState(
                languages = MockPraktikaDataSource.languages,
                selectedLanguageId = "en"
            ),
            onSearchChange = {},
            onToggleSearch = {},
            onSelectLanguage = {},
            onContinue = {}
        )
    }
}

@Preview(name = "Dark Mode", showBackground = true)
@Composable
fun LanguageSelectionScreenPreviewDark() {
    PraktikaTheme(darkTheme = true) {
        LanguageSelectionContent(
            state = LanguageUiState(
                languages = MockPraktikaDataSource.languages,
                selectedLanguageId = "en"
            ),
            onSearchChange = {},
            onToggleSearch = {},
            onSelectLanguage = {},
            onContinue = {}
        )
    }
}
