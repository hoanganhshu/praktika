package com.nanova.language.meliya.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.core.designsystem.PraktikaBottomNav
import com.nanova.language.meliya.domain.model.PracticeSessionConfig
import com.nanova.language.meliya.presentation.screens.lesson.LessonRoadmapScreen
import com.nanova.language.meliya.presentation.screens.vocabulary.VocabularyScreen
import com.nanova.language.meliya.presentation.screens.practice.PracticeScreen
import com.nanova.language.meliya.presentation.screens.practice.PracticeViewModel
import com.nanova.language.meliya.presentation.screens.profile.UserProfileScreen
import com.nanova.language.meliya.presentation.screens.profile.UserProfileViewModel

/**
 * Root của bốn tab chính. Tab hiện tại chỉ nằm trong remember nên không được
 * phục hồi sau process death; bottom navigation chỉ được tạo đúng một lần ở đây.
 */
@Composable
fun HomeScreen(
    onStartConversation: (PracticeSessionConfig) -> Unit,
    onNavigateToTutor: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToFlashcard: () -> Unit,
    onNavigateToAdjustPlan: () -> Unit,
    onNavigateToStreak: () -> Unit,
    onNavigateToWordOfDay: () -> Unit,
    onNavigateToCompletedLessons: () -> Unit,
    onNavigateToPracticeCollections: () -> Unit,
    onNavigateToPracticeCollection: (String) -> Unit,
    onNavigateToVocabularyDeck: (String) -> Unit = {},
    practiceViewModel: PracticeViewModel = hiltViewModel(),
    profileViewModel: UserProfileViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(HomeTab.Lesson.index) }

    HomeScaffold(
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it }
    ) {
        when (selectedTab) {
            HomeTab.Lesson.index -> LessonRoadmapScreen(
                onStartLesson = {
                    onStartConversation(PracticeSessionConfig(modeId = "lesson", topicId = it))
                },
                onUpgradeClick = onNavigateToPremium,
                onAdjustPlanClick = onNavigateToAdjustPlan,
                onStreakClick = onNavigateToStreak
            )

            HomeTab.Practice.index -> PracticeScreen(
                viewModel = practiceViewModel,
                onStartConversation = onStartConversation,
                onNavigateCollections = onNavigateToPracticeCollections,
                onNavigateCollection = onNavigateToPracticeCollection
            )

            HomeTab.Library.index -> VocabularyScreen(
                onBack = { selectedTab = HomeTab.Lesson.index },
                onNavigatePractice = { selectedTab = HomeTab.Practice.index },
                onNavigateFlashcard = onNavigateToFlashcard,
                onNavigateWordOfDay = onNavigateToWordOfDay,
                onTopicDeckClick = onNavigateToVocabularyDeck
            )

            HomeTab.Profile.index -> UserProfileScreen(
                viewModel = profileViewModel,
                onNavigateToPremium = onNavigateToPremium,
                onNavigateToTutor = onNavigateToTutor,
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToCompletedLessons = onNavigateToCompletedLessons,
                onNavigateToStreak = onNavigateToStreak
            )
        }
    }
}

@Composable
private fun HomeScaffold(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        PraktikaBottomNav(
            selectedIndex = selectedTab,
            onTabSelected = onTabSelected
        )
    }
}

private enum class HomeTab(val index: Int) {
    Lesson(0), Practice(1), Library(2), Profile(3)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Home", widthDp = 393, heightDp = 852)
@Composable
private fun HomeScreenPreview() {
    HomeScaffold(selectedTab = 0, onTabSelected = {}) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xFF0C0C0E)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Lesson content", color = Color.White)
        }
    }
}
