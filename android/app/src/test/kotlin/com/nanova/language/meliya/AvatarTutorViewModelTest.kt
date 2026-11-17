package com.nanova.language.meliya

import androidx.lifecycle.SavedStateHandle
import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.repository.LanguageRepository
import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.OnboardingSession
import com.nanova.language.meliya.domain.repository.ConversationRepository
import com.nanova.language.meliya.domain.model.ChatMessage
import com.nanova.language.meliya.domain.repository.TutorRepository
import com.nanova.language.meliya.domain.repository.LessonContentRepository
import com.nanova.language.meliya.domain.repository.LearnerProgressRepository
import com.nanova.language.meliya.domain.model.LessonConversationSeed
import com.nanova.language.meliya.domain.model.LessonConversationLine
import com.nanova.language.meliya.domain.model.LessonProgress
import com.nanova.language.meliya.domain.model.LessonPracticeActivity
import com.nanova.language.meliya.domain.usecase.GetSelectedLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedTutorUseCase
import com.nanova.language.meliya.domain.usecase.ObserveOnboardingSessionUseCase
import com.nanova.language.meliya.domain.usecase.GetInitialConversationUseCase
import com.nanova.language.meliya.domain.usecase.SendConversationMessageUseCase
import com.nanova.language.meliya.domain.usecase.GetLessonConversationSeedUseCase
import com.nanova.language.meliya.domain.usecase.StartLessonUseCase
import com.nanova.language.meliya.domain.usecase.RecordActivityAttemptUseCase
import com.nanova.language.meliya.domain.usecase.CompleteLessonUseCase
import com.nanova.language.meliya.presentation.screens.avatar.AvatarTutorViewModel
import com.nanova.language.meliya.presentation.screens.avatar.MessageSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AvatarTutorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeTutorRepo = FakeAvatarTutorRepository()
    private val fakeLangRepo = FakeAvatarLanguageRepository()
    private val fakeOnboardingRepo = FakeAvatarOnboardingRepository()

    private val getSelectedTutorUseCase = GetSelectedTutorUseCase(fakeTutorRepo)
    private val getSelectedLanguageUseCase = GetSelectedLanguageUseCase(fakeLangRepo)
    private val observeOnboardingUseCase = ObserveOnboardingSessionUseCase(fakeOnboardingRepo)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        args: Map<String, Any> = mapOf("mode" to "free_conversation"),
        learnerProgressRepository: LearnerProgressRepository = FakeLearnerProgressRepository()
    ): AvatarTutorViewModel {
        val handle = SavedStateHandle(args)
        return AvatarTutorViewModel(
            savedStateHandle = handle,
            getSelectedTutor = getSelectedTutorUseCase,
            getSelectedLanguage = getSelectedLanguageUseCase,
            observeOnboarding = observeOnboardingUseCase,
            getInitialConversation = GetInitialConversationUseCase(FakeConversationRepository()),
            sendConversationMessage = SendConversationMessageUseCase(FakeConversationRepository()),
            getLessonConversationSeed = GetLessonConversationSeedUseCase(FakeLessonContentRepository()),
            startLesson = StartLessonUseCase(learnerProgressRepository),
            recordActivityAttempt = RecordActivityAttemptUseCase(learnerProgressRepository),
            completeLesson = CompleteLessonUseCase(learnerProgressRepository)
        )
    }

    @Test
    fun verifiesInitialTalkingState() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Tama", state.tutorName)
        assertFalse(state.isMicActive)
        assertFalse(state.isMuted)
        assertTrue(state.isCameraOn)
        assertFalse(state.isFullscreen)
        assertEquals("What should I say?", state.hintPrompt)

        // Verify conversation transcript matching Stitch design f006
        assertEquals(3, state.messages.size)
        assertEquals(MessageSender.USER, state.messages[0].sender)
        assertEquals("I want to learn about my country.", state.messages[0].text)

        assertEquals(MessageSender.TUTOR, state.messages[1].sender)
        assertTrue(state.messages[1].text.contains("That sounds great, Myname!"))

        assertEquals(MessageSender.TUTOR, state.messages[2].sender)
        assertTrue(state.messages[2].text.contains("Can you tell me the name of your country?"))
    }

    @Test
    fun togglesControlsCorrectly() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        // Toggle Mic
        assertFalse(viewModel.uiState.value.isMicActive)
        viewModel.toggleMic()
        assertTrue(viewModel.uiState.value.isMicActive)
        viewModel.toggleMic()
        assertFalse(viewModel.uiState.value.isMicActive)

        // Toggle Mute
        assertFalse(viewModel.uiState.value.isMuted)
        viewModel.toggleMute()
        assertTrue(viewModel.uiState.value.isMuted)

        // Toggle Camera
        assertTrue(viewModel.uiState.value.isCameraOn)
        viewModel.toggleCamera()
        assertFalse(viewModel.uiState.value.isCameraOn)

        // Toggle Fullscreen
        assertFalse(viewModel.uiState.value.isFullscreen)
        viewModel.toggleFullscreen()
        assertTrue(viewModel.uiState.value.isFullscreen)
    }

    @Test
    fun togglesTranslationAndAudioForMessages() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val msgId = "msg_tutor_1"

        // Translation
        assertFalse(viewModel.uiState.value.messages.first { it.id == msgId }.isTranslated)
        viewModel.toggleTranslation(msgId)
        assertTrue(viewModel.uiState.value.messages.first { it.id == msgId }.isTranslated)
        viewModel.toggleTranslation(msgId)
        assertFalse(viewModel.uiState.value.messages.first { it.id == msgId }.isTranslated)

        // Audio playback
        assertFalse(viewModel.uiState.value.messages.first { it.id == msgId }.isPlayingAudio)
        viewModel.playMessageAudio(msgId)
        assertTrue(viewModel.uiState.value.messages.first { it.id == msgId }.isPlayingAudio)
        viewModel.playMessageAudio(msgId)
        assertFalse(viewModel.uiState.value.messages.first { it.id == msgId }.isPlayingAudio)
    }

    @Test
    fun sendsUserMessageSuccessfully() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val initialCount = viewModel.uiState.value.messages.size
        viewModel.sendUserMessage("My country is Vietnam!")

        val state = viewModel.uiState.value
        assertEquals(initialCount + 1, state.messages.size)
        assertEquals("My country is Vietnam!", state.messages.last().text)
        assertEquals(MessageSender.USER, state.messages.last().sender)
    }

    @Test
    fun loadsAuthoredConversationWhenStartedFromLesson() = runTest {
        val progress = FakeLearnerProgressRepository()
        val viewModel = createViewModel(
            args = mapOf("mode" to "lesson", "topic" to "lesson-1"),
            learnerProgressRepository = progress
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Hãy nói: Xin chào!", state.hintPrompt)
        assertEquals("你好！", state.messages.first().text)
        assertEquals("Xin chào!", state.messages.first().translation)
        assertEquals("lesson-1", progress.startedLessonId)
    }

    @Test
    fun recordsAnActivityOnlyAfterTheLearnerSubmitsIt() = runTest {
        val progress = FakeLearnerProgressRepository()
        val viewModel = createViewModel(
            args = mapOf("mode" to "lesson", "topic" to "lesson-1"),
            learnerProgressRepository = progress
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val activity = viewModel.uiState.value.activities.single()
        viewModel.submitActivity(activity, selectedIndex = 0)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(activity.id, progress.attemptedActivityId)
        assertTrue(progress.attemptPassed)
        assertTrue(activity.id in viewModel.uiState.value.submittedActivityIds)
    }

    @Test
    fun completesLessonOnlyAfterAllActivitiesPass() = runTest {
        val progress = FakeLearnerProgressRepository()
        val viewModel = createViewModel(
            args = mapOf("mode" to "lesson", "topic" to "lesson-1"),
            learnerProgressRepository = progress
        )
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.completeCurrentLesson()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(null, progress.completedLessonId)

        val activity = viewModel.uiState.value.activities.single()
        viewModel.submitActivity(activity, selectedIndex = 0)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.completeCurrentLesson()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("lesson-1", progress.completedLessonId)
        assertTrue(viewModel.uiState.value.lessonCompleted)
        assertEquals(20, viewModel.uiState.value.completionXp)
    }
}

private class FakeConversationRepository : ConversationRepository {
    override fun getInitialMessages() = listOf(
        ChatMessage("msg_user_1", "user", "I want to learn about my country.", "9:45"),
        ChatMessage("msg_tutor_1", "tutor", "That sounds great, Myname! We can talk about your country and practice English together", "9:46"),
        ChatMessage("msg_tutor_2", "tutor", "Can you tell me the name of your country? Then, I can ask you some questions or share some facts about it", "9:46")
    )
    override suspend fun sendMessage(text: String, systemPrompt: String) =
        ChatMessage("reply", "tutor", "Let's keep practicing.", "9:47")
}

private class FakeLessonContentRepository : LessonContentRepository {
    override suspend fun getConversationSeed(lessonId: String) = LessonConversationSeed(
        lessonTitle = "Xin chào!",
        hintPrompt = "Hãy nói: Xin chào!",
        messages = listOf(
            LessonConversationLine("line-1", "tutor", "你好！", "Xin chào!"),
            LessonConversationLine("line-2", "user", "你好！", "Xin chào!")
        ),
        activities = listOf(
            LessonPracticeActivity("activity-1", "MULTIPLE_CHOICE", "Chọn lời chào đúng.", "Bạn sẽ nói gì?", listOf("你好！", "再见！"), 0, null, null, 70)
        )
    )
}

private class FakeLearnerProgressRepository : LearnerProgressRepository {
    var startedLessonId: String? = null
    var attemptedActivityId: String? = null
    var attemptPassed: Boolean = false
    var completedLessonId: String? = null

    override suspend fun startLesson(lessonId: String): LessonProgress {
        startedLessonId = lessonId
        return LessonProgress(lessonId, "IN_PROGRESS")
    }

    override suspend fun recordActivityAttempt(activityId: String, score: Int?, passed: Boolean, answerPayload: String): com.nanova.language.meliya.domain.model.ActivityAttemptResult {
        attemptedActivityId = activityId
        attemptPassed = passed
        return com.nanova.language.meliya.domain.model.ActivityAttemptResult(activityId, passed, score)
    }

    override suspend fun completeLesson(lessonId: String): LessonProgress {
        completedLessonId = lessonId
        return LessonProgress(lessonId, "COMPLETED", 20)
    }
}

private class FakeAvatarTutorRepository : TutorRepository {
    private val tutorFlow = MutableStateFlow<Tutor?>(
        Tutor("t1", "Tama", "Standard", "", emptyList(), "", 4.9, "")
    )
    override fun getTutors(): Flow<List<Tutor>> = MutableStateFlow(listOf(tutorFlow.value!!))
    override suspend fun selectTutor(id: String) {}
    override fun getSelectedTutor(): Flow<Tutor?> = tutorFlow
}

private class FakeAvatarLanguageRepository : LanguageRepository {
    private val langFlow = MutableStateFlow<Language?>(
        Language("en", "English", "Tiếng Anh", "🇬🇧")
    )
    override fun getLanguages(): Flow<List<Language>> = MutableStateFlow(listOf(langFlow.value!!))
    override fun searchLanguages(query: String): Flow<List<Language>> = MutableStateFlow(listOf(langFlow.value!!))
    override suspend fun selectLanguage(id: String) {}
    override fun getSelectedLanguage(): Flow<Language?> = langFlow
}

private class FakeAvatarOnboardingRepository : OnboardingRepository {
    private val sessionFlow = MutableStateFlow(
        OnboardingSession(
            answersByStep = mapOf(6 to mapOf("answer" to "B1")),
            isCompleted = false
        )
    )
    override fun observeSession(): Flow<OnboardingSession> = sessionFlow
    override suspend fun saveAnswer(step: Int, key: String, value: String) {}
    override suspend fun complete(): Boolean = true
}
