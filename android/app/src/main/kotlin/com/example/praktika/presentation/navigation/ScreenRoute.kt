package com.example.praktika.presentation.navigation

sealed interface ScreenRoute {
    data object LanguageSelection : ScreenRoute
    data object TutorSelection : ScreenRoute
    data object Practice : ScreenRoute
    data object AvatarTutor : ScreenRoute
    data object UserProfile : ScreenRoute
}
