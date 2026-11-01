package com.example.praktika.presentation.screens.language

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.praktika.core.designsystem.PraktikaPrimaryButton
import com.example.praktika.core.designsystem.PraktikaSearchBar
import com.example.praktika.core.designsystem.PraktikaSelectableCard
import com.example.praktika.core.theme.PraktikaTheme
import com.example.praktika.core.theme.PraktikaThemeAccessor
import com.example.praktika.data.datasource.MockPraktikaDataSource
import com.example.praktika.data.repository.LanguageRepositoryImpl
import com.example.praktika.domain.model.Language
import com.example.praktika.domain.usecase.GetLanguagesUseCase
import com.example.praktika.domain.usecase.SelectLanguageUseCase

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
            state.selectedLanguageId?.let { onContinue(it) }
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
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Bạn muốn học ngôn ngữ nào?",
                    style = androidx.compose.ui.text.TextStyle(
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Chọn ngôn ngữ bạn muốn bắt đầu chinh phục ngay hôm nay",
                    style = androidx.compose.ui.text.TextStyle(
                        color = colors.textSecondary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (state.isSearchOpen) {
                    PraktikaSearchBar(
                        query = state.searchQuery,
                        onQueryChange = onSearchChange
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(
                            onClick = { onToggleSearch(true) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.secondaryBackground)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Tìm kiếm",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Grid of Languages
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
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

        // Sticky Bottom CTA with gradient overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.background.copy(alpha = 0f),
                            colors.background.copy(alpha = 0.85f),
                            colors.background
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            PraktikaPrimaryButton(
                text = "Bắt đầu ngay",
                enabled = state.selectedLanguageId != null,
                onClick = onContinue
            )
        }
    }
}

@Composable
fun LanguageCardItem(
    item: Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    PraktikaSelectableCard(
        isSelected = isSelected,
        onClick = onClick,
        cornerRadius = 16.dp,
        modifier = Modifier.fillMaxWidth().height(108.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = item.flagEmoji,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.name,
                fontSize = 13.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = item.nativeName,
                fontSize = 11.sp,
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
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
