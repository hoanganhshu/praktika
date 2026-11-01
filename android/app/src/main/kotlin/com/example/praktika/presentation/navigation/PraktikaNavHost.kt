package com.example.praktika.presentation.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.praktika.presentation.screens.avatar.AvatarTutorScreen
import com.example.praktika.presentation.screens.avatar.AvatarTutorViewModel
import com.example.praktika.presentation.screens.language.LanguageSelectionScreen
import com.example.praktika.presentation.screens.language.LanguageViewModel
import com.example.praktika.presentation.screens.practice.PracticeScreen
import com.example.praktika.presentation.screens.practice.PracticeViewModel
import com.example.praktika.presentation.screens.profile.UserProfileScreen
import com.example.praktika.presentation.screens.profile.UserProfileViewModel
import com.example.praktika.presentation.screens.tutor.TutorSelectionScreen
import com.example.praktika.presentation.screens.tutor.TutorViewModel

@Composable
fun PraktikaNavHost(
    modifier: Modifier = Modifier,
    startRoute: ScreenRoute = ScreenRoute.LanguageSelection
) {
    var currentRoute by remember { mutableStateOf(startRoute) }

    AnimatedContent(
        targetState = currentRoute,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "PraktikaNavTransition",
        modifier = modifier
    ) { route ->
        when (route) {
            ScreenRoute.LanguageSelection -> LanguageSelectionScreen(
                viewModel = viewModel<LanguageViewModel>(),
                onContinue = { currentRoute = ScreenRoute.TutorSelection }
            )

            ScreenRoute.TutorSelection -> TutorSelectionScreen(
                viewModel = viewModel<TutorViewModel>(),
                onBack = { currentRoute = ScreenRoute.LanguageSelection },
                onContinue = { currentRoute = ScreenRoute.Practice }
            )

            ScreenRoute.Practice -> PracticeScreen(
                viewModel = viewModel<PracticeViewModel>(),
                onStartConversation = { currentRoute = ScreenRoute.AvatarTutor },
                onNavigateToTutor = { currentRoute = ScreenRoute.TutorSelection },
                onNavigateToProfile = { currentRoute = ScreenRoute.UserProfile },
                onNavigateToVocabulary = { }
            )

            ScreenRoute.AvatarTutor -> AvatarTutorScreen(
                viewModel = viewModel<AvatarTutorViewModel>(),
                onBack = { currentRoute = ScreenRoute.Practice }
            )

            ScreenRoute.UserProfile -> UserProfileScreen(
                viewModel = viewModel<UserProfileViewModel>(),
                onNavigateToPractice = { currentRoute = ScreenRoute.Practice },
                onNavigateToPremium = { },
                onNavigateToTutor = { currentRoute = ScreenRoute.TutorSelection }
            )
        }
    }
}
