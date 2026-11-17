package com.nanova.language.meliya.presentation.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.nanova.language.meliya.R
import com.nanova.language.meliya.data.datasource.MockPraktikaDataSource
import com.nanova.language.meliya.domain.model.PlanLesson
import com.nanova.language.meliya.domain.model.PlanLessonStatus
import com.nanova.language.meliya.presentation.screens.auth.AuthUiState
import com.nanova.language.meliya.presentation.screens.auth.LoginContent
import com.nanova.language.meliya.presentation.screens.adjustplan.AdjustPlanContent
import com.nanova.language.meliya.presentation.screens.adjustplan.AdjustPlanUiState
import com.nanova.language.meliya.presentation.screens.adjustplan.TopicModule
import com.nanova.language.meliya.presentation.screens.applanguage.AppLanguageContent
import com.nanova.language.meliya.presentation.screens.applanguage.AppLanguageItem
import com.nanova.language.meliya.presentation.screens.applanguage.AppLanguageUiState
import com.nanova.language.meliya.presentation.screens.learn_map.LearnMapScreen
import com.nanova.language.meliya.presentation.screens.library.PremiumContent
import com.nanova.language.meliya.presentation.screens.vocabulary.VocabularyContent
import com.nanova.language.meliya.presentation.screens.vocabulary.VocabularyUiState
import com.nanova.language.meliya.presentation.screens.vocabularydeck.VocabularyDeckContent
import com.nanova.language.meliya.presentation.screens.vocabularydeck.VocabularyDeckUiState
import com.nanova.language.meliya.presentation.screens.todayflashcard.TodayFlashcardContent
import com.nanova.language.meliya.presentation.screens.todayflashcard.TodayFlashcardUiState
import com.nanova.language.meliya.presentation.screens.pronunciation.PronunciationContent
import com.nanova.language.meliya.presentation.screens.pronunciation.PronunciationUiState
import com.nanova.language.meliya.presentation.screens.handwriting.HandwritingScreen
import com.nanova.language.meliya.presentation.screens.handwriting.HandwritingUiState
import com.nanova.language.meliya.presentation.screens.quiz.FlashcardQuizScreen
import com.nanova.language.meliya.presentation.screens.quiz.FlashcardQuizUiState
import com.nanova.language.meliya.presentation.screens.lesson.LessonNodeItem
import com.nanova.language.meliya.presentation.screens.lesson.LessonNodeType
import com.nanova.language.meliya.presentation.screens.lesson.LessonRoadmapContent
import com.nanova.language.meliya.presentation.screens.lesson.LessonRoadmapUiState
import com.nanova.language.meliya.presentation.screens.lesson.LessonStatus
import com.nanova.language.meliya.presentation.screens.nativelanguage.NativeLanguageContent
import com.nanova.language.meliya.presentation.screens.nativelanguage.NativeLanguageItem
import com.nanova.language.meliya.presentation.screens.nativelanguage.NativeLanguageUiState
import com.nanova.language.meliya.presentation.screens.notification.NotificationContent
import com.nanova.language.meliya.presentation.screens.notification.NotificationUiState
import com.nanova.language.meliya.presentation.screens.practice.PracticeScreenContent
import com.nanova.language.meliya.presentation.screens.practice.PracticeUiState
import com.nanova.language.meliya.presentation.screens.streak.DayStreakContent
import com.nanova.language.meliya.presentation.screens.streak.DayStreakUiState
import com.nanova.language.meliya.presentation.screens.streak.StreakCalendarDay

private const val PHONE_WIDTH = 393
private const val PHONE_HEIGHT = 852

@Preview(name = "Login", group = "Account", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun LoginPreviewContent() {
    LoginContent(
        state = AuthUiState(email = "demo@meliya.app", password = "123456"),
        onEmailChange = {}, onPasswordChange = {}, onForgotPassword = {},
        onSubmitEmail = {}, onSubmitGoogle = {}, onToggleMode = {}
    )
}

@Preview(name = "Lesson roadmap", group = "Main", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun LessonRoadmapPreviewContent() {
    LessonRoadmapContent(
        uiState = LessonRoadmapUiState(
            languageName = "English",
            streakCount = 5,
            unitLevel = "A2",
            unitTopic = "Personal information",
            unitTitle = "Personal details vocabulary",
            nodes = listOf(
                LessonNodeItem("1", "Ranking", "Current lesson", LessonStatus.IN_PROGRESS, LessonNodeType.TROPHY, 20, 6, 0, "Present Simple: Be & Have"),
                LessonNodeItem("2", "Skimming", "Locked", LessonStatus.LOCKED, LessonNodeType.CLOSED_BOOK, 20, 7, 44, "Reading Application Forms"),
                LessonNodeItem("3", "Inferring meaning", "Locked", LessonStatus.LOCKED, LessonNodeType.READING, 20, 8)
            ),
            selectedNodeId = "2",
            isLoading = false
        ),
        onSelectLesson = {}, onUpgradeClick = {}, onLanguageClick = {}
    )
}

@Preview(name = "Journey map", group = "Main", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun LearnMapPreviewContent() = LearnMapScreen(onTabSelected = {}, onStartLesson = {})

@Preview(name = "Practice", group = "Main", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun PracticePreviewContent() {
    PracticeScreenContent(
        state = PracticeUiState(
            streakCount = 5,
            modalities = MockPraktikaDataSource.modalities,
            scenarios = MockPraktikaDataSource.scenarios,
            topicCards = MockPraktikaDataSource.topicCards,
            isLoading = false
        ),
        onStartConversation = {}, onTopicClick = {}
    )
}

@Preview(name = "Day streak", group = "Main", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun DayStreakPreviewContent() {
    DayStreakContent(
        uiState = DayStreakUiState(
            streakCount = 5,
            gemsCount = 3,
            currentMonthName = "November 2026",
            days = (1..30).map { StreakCalendarDay(it, isToday = it == 2, isStreakDay = it in 1..5) },
            isLoading = false
        ),
        onClose = {}, onDismissWidgetBanner = {}, onPrevMonth = {}, onNextMonth = {}
    )
}

@Preview(name = "Adjust plan", group = "Main", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun AdjustPlanPreviewContent() {
    AdjustPlanContent(
        uiState = AdjustPlanUiState(
            languageName = "English",
            levelCategory = "A2 · Education",
            currentTopic = TopicModule(
                "topic-1", "Personal Information", "Topic 1", lessons = listOf(
                    PlanLesson("l1", "Personal Details Vocabulary", PlanLessonStatus.IN_PROGRESS),
                    PlanLesson("l2", "Present Simple", PlanLessonStatus.LOCKED)
                )
            ),
            availableLanguages = listOf("English", "Spanish"),
            isLoading = false
        ),
        onBack = {}, onNavigateLanguage = {}, onToggleExpanded = { _ -> }, onSelectLesson = {},
        onOpenAdjustModal = {}, onCloseAdjustModal = {}, onSaveAdjustments = { _, _ -> }
    )
}

@Preview(name = "App language", group = "Settings", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun AppLanguagePreviewContent() {
    AppLanguageContent(
        uiState = AppLanguageUiState(
            languages = listOf(
                AppLanguageItem("en", "English", R.drawable.ic_flag_uk, true),
                AppLanguageItem("vi", "Tiếng Việt", R.drawable.ic_flag_vietnam)
            ),
            isLoading = false
        ), onBack = {}, onSelectLanguage = {}
    )
}

@Preview(name = "Native language", group = "Settings", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun NativeLanguagePreviewContent() {
    val languages = listOf(
        NativeLanguageItem("vi", "Tiếng Việt", R.drawable.ic_flag_vietnam, true),
        NativeLanguageItem("en", "English", R.drawable.ic_flag_uk)
    )
    NativeLanguageContent(
        uiState = NativeLanguageUiState(languages = languages, filteredLanguages = languages, isLoading = false),
        onBack = {}, onSearchQueryChange = {}, onSelectLanguage = {}
    )
}

@Preview(name = "Notifications", group = "Settings", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun NotificationPreviewContent() {
    NotificationContent(
        uiState = NotificationUiState(streakReminder = true, dailyReminder = true),
        onBack = {}, onToggleStreak = {}, onToggleDaily = {}, onToggleSmart = {}, onToggleWordOfDay = {}
    )
}

@Preview(name = "Vocabulary library", group = "Library", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun VocabularyLibraryPreviewContent() {
    VocabularyContent(
        uiState = VocabularyUiState(),
        onNavigateFlashcard = {},
        onNavigateWordOfDay = {},
        onToggleTopicAdded = {}
    )
}

@Preview(name = "Premium", group = "Library", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun PremiumPreviewContent() {
    PremiumContent(plans = MockPraktikaDataSource.premiumPlans, onBack = {})
}

@Preview(name = "Vocabulary deck", group = "Library", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun VocabularyDeckPreviewContent() {
    VocabularyDeckContent(
        uiState = VocabularyDeckUiState(),
        onBack = {},
        onBookmarkToggle = {},
        onAddCollectionToggle = {}
    )
}

@Preview(name = "Cards for today", group = "Flashcard", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun TodayFlashcardPreviewContent() {
    TodayFlashcardContent(
        uiState = TodayFlashcardUiState(),
        onClose = {},
        onUndo = {},
        onCardTap = {},
        onBookmarkToggle = {},
        onPlayAudio = {},
        onNextCard = {}
    )
}

@Preview(name = "Pronunciation", group = "Practice", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun PronunciationPreviewContent() {
    PronunciationContent(
        uiState = PronunciationUiState(),
        onBack = {},
        onNavigateHistory = {},
        onPreviousWord = {},
        onNextWord = {},
        onPlayNormalAudio = {},
        onPlaySlowAudio = {},
        onToggleRecording = {}
    )
}

@Preview(name = "Handwriting", group = "Practice", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun HandwritingPreviewContent() {
    HandwritingScreen(
        uiState = HandwritingUiState(),
        onBack = {},
        onSelectChar = {},
        onToggleFreeWrite = {},
        onToggleStrokeGuide = {},
        onToggleStrokeOrder = {},
        onPlayAudio = {},
        onAddStroke = { _, _, _ -> },
        onClearCanvas = {},
        onSearchQueryChange = {}
    )
}

@Preview(name = "Flashcard Picture Quiz", group = "Flashcard", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
internal fun FlashcardQuizPreviewContent() {
    FlashcardQuizScreen(
        uiState = FlashcardQuizUiState(),
        onClose = {},
        onSelectOption = {},
        onCheckAnswer = {},
        onNextQuestion = {}
    )
}
