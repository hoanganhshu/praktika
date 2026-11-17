package com.nanova.language.meliya.presentation.screens.avatar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.usecase.GetSelectedLanguageUseCase
import com.nanova.language.meliya.domain.usecase.GetSelectedTutorUseCase
import com.nanova.language.meliya.domain.usecase.GetInitialConversationUseCase
import com.nanova.language.meliya.domain.usecase.ObserveOnboardingSessionUseCase
import com.nanova.language.meliya.domain.usecase.SendConversationMessageUseCase
import com.nanova.language.meliya.domain.usecase.GetLessonConversationSeedUseCase
import com.nanova.language.meliya.domain.usecase.StartLessonUseCase
import com.nanova.language.meliya.domain.usecase.RecordActivityAttemptUseCase
import com.nanova.language.meliya.domain.usecase.CompleteLessonUseCase
import com.nanova.language.meliya.domain.model.LessonPracticeActivity
import com.nanova.language.meliya.domain.model.LessonVocabularyEntry
import com.nanova.language.meliya.domain.model.LessonSentenceEntry
import com.nanova.language.meliya.domain.model.LessonGrammarEntry
import com.nanova.language.meliya.avatar.PracticePromptCatalog
import com.nanova.language.meliya.avatar.LeoAvatarContract
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class MessageSender {
    USER, TUTOR
}

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val translation: String? = null,
    val isPlayingAudio: Boolean = false,
    val isTranslated: Boolean = false,
    val audioUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class PracticeContext(
    val modeId: String,
    val scenarioId: String?,
    val topicId: String?,
    val tutorId: String?,
    val targetLanguageId: String?,
    val learnerLevel: String?
)

data class AvatarTutorUiState(
    val tutor: Tutor? = null,
    val isTutorSelectionResolved: Boolean = false,
    val tutorName: String = "",
    val practiceContext: PracticeContext? = null,
    val practicePrompt: String = "",
    val inputText: String = "",
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
    val isMicActive: Boolean = false,
    val isMuted: Boolean = false,
    val isCameraOn: Boolean = true,
    val isFullscreen: Boolean = false,
    val activeTutorText: String? = null,
    val activeTutorAudioUrl: String? = null,
    val hintPrompt: String = "What should I say?",
    val messages: List<ChatMessage> = emptyList(),
    val activities: List<LessonPracticeActivity> = emptyList(),
    val vocabulary: List<LessonVocabularyEntry> = emptyList(),
    val sentences: List<LessonSentenceEntry> = emptyList(),
    val grammar: List<LessonGrammarEntry> = emptyList(),
    val submittedActivityIds: Set<String> = emptySet(),
    val passedActivityIds: Set<String> = emptySet(),
    val lessonCompleted: Boolean = false,
    val completionXp: Int = 0
)

@HiltViewModel
class AvatarTutorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getSelectedTutor: GetSelectedTutorUseCase,
    private val getSelectedLanguage: GetSelectedLanguageUseCase,
    private val observeOnboarding: ObserveOnboardingSessionUseCase,
    private val getInitialConversation: GetInitialConversationUseCase,
    private val sendConversationMessage: SendConversationMessageUseCase,
    private val getLessonConversationSeed: GetLessonConversationSeedUseCase,
    private val startLesson: StartLessonUseCase,
    private val recordActivityAttempt: RecordActivityAttemptUseCase,
    private val completeLesson: CompleteLessonUseCase,
    private val practicePromptCatalog: PracticePromptCatalog? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AvatarTutorUiState(inputText = savedStateHandle[INPUT_TEXT] ?: DEFAULT_TEXT)
    )
    val uiState: StateFlow<AvatarTutorUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { state -> state.copy(messages = getInitialConversation().map { it.toUiMessage() }) }
        if (LeoAvatarContract.USE_FIXED_CHECKPOINT_AUDIO) {
            _uiState.update {
                it.copy(
                    activeTutorText = FIXED_CHECK_TEXT,
                    activeTutorAudioUrl = LeoAvatarContract.CHECKPOINT_TEST_AUDIO_ASSET,
                )
            }
        }
        val mode = savedStateHandle.get<String>("mode") ?: "free_conversation"
        val lessonId = savedStateHandle.get<String>("topic")?.takeIf { it.isNotBlank() }
        if (!LeoAvatarContract.USE_FIXED_CHECKPOINT_AUDIO && mode == "lesson" && lessonId != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isGenerating = true, errorMessage = null) }
                runCatching {
                    val seed = getLessonConversationSeed(lessonId)
                    startLesson(lessonId)
                    seed
                }.onSuccess { seed ->
                    val lessonMessages = seed.messages.map { line ->
                        ChatMessage(
                            id = line.id,
                            sender = if (line.sender.equals("user", true)) MessageSender.USER else MessageSender.TUTOR,
                            text = line.text,
                            translation = line.translation,
                        )
                    }
                    val firstTutor = lessonMessages.firstOrNull { it.sender == MessageSender.TUTOR }
                    _uiState.update { current ->
                        current.copy(
                            messages = lessonMessages,
                            hintPrompt = seed.hintPrompt,
                            activities = seed.activities,
                            vocabulary = seed.vocabulary,
                            sentences = seed.sentences,
                            grammar = seed.grammar,
                            activeTutorText = firstTutor?.text,
                            isGenerating = false,
                            errorMessage = null,
                        )
                    }
                }.onFailure { error ->
                    android.util.Log.e("LessonBootstrap", "Unable to start lesson", error)
                    _uiState.update { it.copy(
                        isGenerating = false,
                        errorMessage = error.message ?: "Unable to start the lesson."
                    ) }
                }
            }
        }
        viewModelScope.launch {
            combine(getSelectedTutor(), getSelectedLanguage(), observeOnboarding()) { tutor, language, session ->
                Triple(tutor, language, session)
            }.collect { (tutor, language, session) ->
                val mode = savedStateHandle.get<String>("mode") ?: "free_conversation"
                val context = PracticeContext(
                    modeId = mode,
                    scenarioId = savedStateHandle.get<String>("scenario")?.ifBlank { null },
                    topicId = savedStateHandle.get<String>("topic")?.ifBlank { null },
                    tutorId = tutor?.id,
                    targetLanguageId = language?.id,
                    learnerLevel = session.answersByStep[6]?.get("answer")
                )
                _uiState.update { current ->
                    val prompt = practicePromptCatalog?.resolve(
                        modeId = context.modeId,
                        scenarioId = context.scenarioId,
                        topicId = context.topicId,
                        targetLanguageId = context.targetLanguageId,
                        learnerLevel = context.learnerLevel,
                    ).orEmpty()
                    current.copy(
                        tutor = tutor,
                        isTutorSelectionResolved = true,
                        tutorName = tutor?.name ?: current.tutorName,
                        practiceContext = context,
                        practicePrompt = prompt,
                        hintPrompt = if (mode == "lesson") current.hintPrompt else prompt
                            .substringAfter("SESSION INSTRUCTION:")
                            .lineSequence()
                            .firstOrNull { it.isNotBlank() }
                            ?.trim()
                            .orEmpty()
                            .ifBlank { current.hintPrompt }
                    )
                }
            }
        }
    }

    fun onInputTextChange(value: String) {
        savedStateHandle[INPUT_TEXT] = value
        _uiState.update { it.copy(inputText = value, errorMessage = null) }
    }

    fun toggleMic() {
        _uiState.update { it.copy(isMicActive = !it.isMicActive) }
    }

    fun setMicActive(active: Boolean) {
        _uiState.update { it.copy(isMicActive = active) }
    }

    fun toggleMute() {
        _uiState.update { it.copy(isMuted = !it.isMuted) }
    }

    fun toggleCamera() {
        _uiState.update { it.copy(isCameraOn = !it.isCameraOn) }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun toggleTranslation(messageId: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) msg.copy(isTranslated = !msg.isTranslated) else msg
                }
            )
        }
    }

    fun playMessageAudio(messageId: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) msg.copy(isPlayingAudio = !msg.isPlayingAudio)
                    else msg.copy(isPlayingAudio = false)
                }
            )
        }
    }

    fun sendUserMessage(text: String) {
        val trimmedText = text.trim()
        if (trimmedText.isBlank() || _uiState.value.isGenerating) return
        val newMsg = ChatMessage(
            id = "msg_user_${System.currentTimeMillis()}",
            sender = MessageSender.USER,
            text = trimmedText
        )
        savedStateHandle[INPUT_TEXT] = ""
        _uiState.update { it.copy(messages = it.messages + newMsg, inputText = "") }
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, errorMessage = null) }
            if (LeoAvatarContract.USE_FIXED_CHECKPOINT_AUDIO) {
                val tutorReply = ChatMessage(
                    id = "fixed_check_${System.currentTimeMillis()}",
                    sender = MessageSender.TUTOR,
                    text = FIXED_CHECK_TEXT,
                    audioUrl = LeoAvatarContract.CHECKPOINT_TEST_AUDIO_ASSET,
                )
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages + tutorReply,
                        activeTutorText = tutorReply.text,
                        activeTutorAudioUrl = tutorReply.audioUrl,
                        isGenerating = false,
                        errorMessage = null,
                    )
                }
                return@launch
            }
            val prompt = _uiState.value.practicePrompt.ifBlank {
                practicePromptCatalog?.resolve("free_conversation", null, null, null, null).orEmpty()
            }
            runCatching { sendConversationMessage(trimmedText, prompt) }
                .onSuccess { reply ->
                    _uiState.update { state ->
                        val tutorReply = reply.toUiMessage()
                        state.copy(
                            messages = state.messages + tutorReply,
                            activeTutorText = tutorReply.text,
                            activeTutorAudioUrl = tutorReply.audioUrl,
                            isGenerating = false
                        )
                    }
                }
                .onFailure { error ->
                    android.util.Log.e("GeminiDirect", "Unable to answer learner", error)
                    _uiState.update { it.copy(isGenerating = false, errorMessage = error.message ?: "Unable to send the message.") }
                }
        }
    }

    fun speak() {
        if (_uiState.value.inputText.isBlank() || _uiState.value.isGenerating) return
        _uiState.update {
            it.copy(
                isGenerating = false,
                errorMessage = "The LiteAvatar service is not running. Start the local bridge before generating video."
            )
        }
    }

    fun submitActivity(activity: LessonPracticeActivity, selectedIndex: Int? = null) {
        if (activity.id in _uiState.value.submittedActivityIds) return
        val correct = activity.correctIndex
        val passed = correct == null || selectedIndex == correct
        val score = if (passed) 100 else 0
        viewModelScope.launch {
            runCatching {
                val payload = if (selectedIndex == null) "{\"action\":\"learner_confirmed_practice\"}"
                else "{\"selectedIndex\":$selectedIndex}"
                recordActivityAttempt(activity.id, score, passed, payload)
            }.onSuccess { result ->
                _uiState.update {
                    it.copy(
                        submittedActivityIds = it.submittedActivityIds + activity.id,
                        passedActivityIds = if (result.passed) it.passedActivityIds + activity.id else it.passedActivityIds
                    )
                }
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Unable to save this activity result.") }
            }
        }
    }

    fun completeCurrentLesson() {
        val lessonId = _uiState.value.practiceContext?.topicId ?: return
        val state = _uiState.value
        if (state.activities.isNotEmpty() && state.activities.any { it.id !in state.passedActivityIds }) return
        viewModelScope.launch {
            runCatching { completeLesson(lessonId) }
                .onSuccess { progress ->
                    _uiState.update { it.copy(lessonCompleted = true, completionXp = progress.earnedXp, errorMessage = null) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.message ?: "Unable to complete this lesson.") }
                }
        }
    }

    private companion object {
        const val INPUT_TEXT = "avatar_input_text"
        const val DEFAULT_TEXT = ""
        const val FIXED_CHECK_TEXT = "Đây là audio kiểm tra cố định của Leo. Video này không gọi API, dùng để kiểm tra riêng phần ghép môi."
    }
}

private fun com.nanova.language.meliya.domain.model.ChatMessage.toUiMessage() = ChatMessage(
    id = id,
    sender = if (sender.equals("user", ignoreCase = true)) MessageSender.USER else MessageSender.TUTOR,
    text = text,
    audioUrl = audioUrl
)
