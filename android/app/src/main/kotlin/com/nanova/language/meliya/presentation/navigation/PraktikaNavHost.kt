package com.nanova.language.meliya.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.DialogNavigator
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nanova.language.meliya.presentation.screens.auth.LoginScreen
import com.nanova.language.meliya.presentation.screens.avatar.AvatarTutorScreen
import com.nanova.language.meliya.presentation.screens.language.LanguageSelectionScreen
import com.nanova.language.meliya.presentation.screens.onboarding.OnboardingFlowScreen
import com.nanova.language.meliya.presentation.screens.home.HomeScreen
import com.nanova.language.meliya.presentation.screens.settings.SettingsScreen
import com.nanova.language.meliya.presentation.screens.notification.NotificationScreen
import com.nanova.language.meliya.presentation.screens.applanguage.AppLanguageScreen
import com.nanova.language.meliya.presentation.screens.nativelanguage.NativeLanguageScreen
import com.nanova.language.meliya.presentation.screens.adjustplan.AdjustPlanScreen
import com.nanova.language.meliya.presentation.screens.streak.DayStreakScreen
import com.nanova.language.meliya.presentation.screens.tutor.TutorSelectionScreen
import com.nanova.language.meliya.presentation.screens.library.PremiumScreen
import com.nanova.language.meliya.presentation.screens.wordofday.WordOfDayScreen
import com.nanova.language.meliya.presentation.screens.completedlessons.CompletedLessonsScreen
import com.nanova.language.meliya.presentation.screens.practicecollections.PracticeCollectionsScreen
import com.nanova.language.meliya.presentation.screens.practicecollections.PracticeCollectionDetailsScreen
import com.nanova.language.meliya.presentation.screens.vocabularydeck.VocabularyDeckScreen
import com.nanova.language.meliya.presentation.screens.dictionary.DictionaryWordScreen
import com.nanova.language.meliya.presentation.screens.pronunciation.PronunciationScreen
import com.nanova.language.meliya.presentation.screens.handwriting.HandwritingRoute
import com.nanova.language.meliya.presentation.screens.quiz.FlashcardQuizRoute
import com.nanova.language.meliya.presentation.screens.todayflashcard.TodayFlashcardScreen
import com.nanova.language.meliya.presentation.screens.profile.UserProfileViewModel
import com.nanova.language.meliya.presentation.screens.practice.PracticeViewModel
import com.nanova.language.meliya.domain.model.PracticeSessionConfig
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun PraktikaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberEphemeralNavController()
) {
    NavHost(
        navController = navController,
        startDestination = ScreenRoute.Startup,
        modifier = modifier.statusBarsPadding()
    ) {
        composable(ScreenRoute.Startup) {
            val startupViewModel: StartupViewModel = hiltViewModel()
            val destination by startupViewModel.destination.collectAsState()
            LaunchedEffect(destination) {
                destination?.let { target ->
                    navController.navigate(target) {
                        popUpTo(ScreenRoute.Startup) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
        composable(ScreenRoute.Login) {
            LoginScreen(
                viewModel = hiltViewModel(),
                onAuthenticated = {
                    navController.navigate(ScreenRoute.LanguageSelection) {
                        popUpTo(ScreenRoute.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(ScreenRoute.LanguageSelection) {
            LanguageSelectionScreen(
                viewModel = hiltViewModel(),
                onContinue = {
                    navController.navigate(ScreenRoute.OnboardingFlow)
                }
            )
        }

        composable(ScreenRoute.OnboardingFlow) {
            OnboardingFlowScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onComplete = { navController.navigate(ScreenRoute.TutorSelection) }
            )
        }

        composable(ScreenRoute.TutorSelection) {
            val returnToConversation = navController.previousBackStackEntry
                ?.destination?.route == ScreenRoute.AvatarTutor
            TutorSelectionScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onContinue = {
                    if (returnToConversation) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(ScreenRoute.LearnMap) {
                            popUpTo(ScreenRoute.LanguageSelection) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(ScreenRoute.Home) {
            HomeScreen(
                onStartConversation = { config: PracticeSessionConfig ->
                    navController.navigate(
                        ScreenRoute.avatarTutor(config.modeId, config.scenarioId, config.topicId)
                    )
                },
                onNavigateToTutor = { navController.navigate(ScreenRoute.TutorSelection) },
                onNavigateToPremium = { navController.navigate(ScreenRoute.Premium) },
                onNavigateToSettings = { navController.navigate(ScreenRoute.Settings) },
                onNavigateToFlashcard = { navController.navigate(ScreenRoute.TodayFlashcard) },
                onNavigateToAdjustPlan = { navController.navigate(ScreenRoute.AdjustPlan) },
                onNavigateToStreak = { navController.navigate(ScreenRoute.DayStreak) },
                onNavigateToWordOfDay = { navController.navigate(ScreenRoute.WordOfDay) },
                onNavigateToCompletedLessons = { navController.navigate(ScreenRoute.CompletedLessons) },
                onNavigateToPracticeCollections = { navController.navigate(ScreenRoute.PracticeCollections) },
                onNavigateToPracticeCollection = { navController.navigate(ScreenRoute.practiceCollectionDetails(it)) },
                onNavigateToVocabularyDeck = { navController.navigate(ScreenRoute.vocabularyDeck(it)) }
            )
        }

        composable(
            route = ScreenRoute.AvatarTutor,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType; defaultValue = "free_conversation" },
                navArgument("scenario") { type = NavType.StringType; defaultValue = "" },
                navArgument("topic") { type = NavType.StringType; defaultValue = "" }
            )
        ) {
            AvatarTutorScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onTutorRequired = {
                    navController.navigate(ScreenRoute.TutorSelection) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(ScreenRoute.Settings) {
            SettingsScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onNavigateToTutor = { navController.navigate(ScreenRoute.TutorSelection) },
                onNavigateToPremium = { navController.navigate(ScreenRoute.Premium) },
                onNavigateToLanguage = { navController.navigate(ScreenRoute.AppLanguage) },
                onNavigateToNativeLanguage = { navController.navigate(ScreenRoute.NativeLanguage) },
                onNavigateToNotifications = { navController.navigate(ScreenRoute.Notifications) },
                onSignOut = {
                    navController.navigate(ScreenRoute.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoute.Notifications) {
            NotificationScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoute.AppLanguage) {
            AppLanguageScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoute.NativeLanguage) {
            NativeLanguageScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoute.TodayFlashcard) {
            TodayFlashcardScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoute.AdjustPlan) {
            AdjustPlanScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onNavigateLanguage = { navController.navigate(ScreenRoute.LanguageSelection) },
                onStartLesson = { lessonId ->
                    navController.navigate(ScreenRoute.Home) {
                        popUpTo(ScreenRoute.Home) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ScreenRoute.DayStreak) {
            DayStreakScreen(
                viewModel = hiltViewModel(),
                onClose = { navController.popBackStack() }
            )
        }

        composable(ScreenRoute.Premium) {
            PremiumScreen(onBack = { navController.popBackStack() })
        }

        composable(ScreenRoute.WordOfDay) {
            WordOfDayScreen(onBack = { navController.popBackStack() })
        }

        composable(ScreenRoute.CompletedLessons) {
            CompletedLessonsScreen(
                onBack = { navController.popBackStack() },
                viewModel = hiltViewModel<UserProfileViewModel>()
            )
        }

        composable(ScreenRoute.PracticeCollections) {
            PracticeCollectionsScreen(
                onBack = { navController.popBackStack() },
                onOpenCollection = { navController.navigate(ScreenRoute.practiceCollectionDetails(it)) },
                viewModel = hiltViewModel<PracticeViewModel>()
            )
        }

        composable(
            route = ScreenRoute.PracticeCollectionDetails,
            arguments = listOf(navArgument("collectionId") { type = NavType.StringType })
        ) { entry ->
            PracticeCollectionDetailsScreen(
                collectionId = entry.arguments?.getString("collectionId").orEmpty(),
                onBack = { navController.popBackStack() },
                onStartConversation = { config ->
                    navController.navigate(ScreenRoute.avatarTutor(config.modeId, config.scenarioId, config.topicId))
                },
                viewModel = hiltViewModel<PracticeViewModel>()
            )
        }

        composable(
            route = ScreenRoute.VocabularyDeck,
            arguments = listOf(
                navArgument("deckId") {
                    type = NavType.StringType
                    defaultValue = "topic_fitness"
                }
            )
        ) { entry ->
            val deckId = entry.arguments?.getString("deckId") ?: "topic_fitness"
            VocabularyDeckScreen(
                deckId = deckId,
                onBack = { navController.popBackStack() },
                onNavigatePronunciation = { navController.navigate(ScreenRoute.pronunciation(it)) },
                onNavigateHandwriting = { navController.navigate(ScreenRoute.handwriting(it)) },
                onNavigateFlashcard = { navController.navigate(ScreenRoute.TodayFlashcard) },
                onNavigateReview = { navController.navigate(ScreenRoute.flashcardQuiz(it)) },
                onNavigateWordLookup = { navController.navigate(ScreenRoute.dictionaryWord(it)) },
            )
        }

        composable(ScreenRoute.Pronunciation, arguments = listOf(navArgument("deckId") { type = NavType.StringType })) {
            PronunciationScreen(onBack = { navController.popBackStack() })
        }

        composable(ScreenRoute.Handwriting, arguments = listOf(navArgument("deckId") { type = NavType.StringType })) {
            HandwritingRoute(onBack = { navController.popBackStack() })
        }

        composable(ScreenRoute.FlashcardQuiz, arguments = listOf(navArgument("deckId") { type = NavType.StringType })) {
            FlashcardQuizRoute(onClose = { navController.popBackStack() })
        }

        composable(
            route = ScreenRoute.DictionaryWord,
            arguments = listOf(navArgument("wordId") { type = NavType.StringType })
        ) {
            DictionaryWordScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun rememberEphemeralNavController(): NavHostController {
    val context = LocalContext.current
    return remember(context) {
        NavHostController(context).apply {
            navigatorProvider.addNavigator(ComposeNavigator())
            navigatorProvider.addNavigator(DialogNavigator())
        }
    }
}
