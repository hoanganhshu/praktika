package com.nanova.language.meliya

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nanova.language.meliya.core.theme.PraktikaTheme
import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.presentation.screens.language.LanguageSelectionContent
import com.nanova.language.meliya.presentation.screens.language.LanguageUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LanguageSelectionUiTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun rendersLanguageChoicesAndContinueAction() {
        compose.setContent {
            PraktikaTheme(darkTheme = false) {
                LanguageSelectionContent(
                    state = LanguageUiState(languages = MockPraktikaDataSource.languages, selectedLanguageId = "en"),
                    onSearchChange = {}, onToggleSearch = {}, onSelectLanguage = {}, onContinue = {}
                )
            }
        }

        compose.onNodeWithText("Bạn muốn học ngôn ngữ nào?").assertIsDisplayed()
        compose.onNodeWithText("Bắt đầu ngay").assertIsDisplayed().performClick()
    }
}
