package com.example.praktika.presentation.screens.avatar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktika.data.datasource.MockPraktikaDataSource
import com.example.praktika.domain.model.Tutor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val sender: String, // "tutor" or "user"
    val text: String,
    val timestamp: String,
    val audioDurationSeconds: Int = 3
)

data class AvatarTutorUiState(
    val tutor: Tutor = MockPraktikaDataSource.tutors[0],
    val isSpeaking: Boolean = true,
    val isListening: Boolean = false,
    val inputText: String = "",
    val messages: List<ChatMessage> = listOf(
        ChatMessage("m1", "tutor", "Hello Hoang Anh! How was your day today? Are you ready to practice English?", "9:45"),
        ChatMessage("m2", "user", "I'm great! Today I worked on an Android project with Clean Architecture.", "9:46"),
        ChatMessage("m3", "tutor", "That sounds fascinating! Clean Architecture makes code maintainable and testable. What was the most interesting part for you?", "9:46")
    )
)

class AvatarTutorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AvatarTutorUiState())
    val uiState: StateFlow<AvatarTutorUiState> = _uiState.asStateFlow()

    fun onInputTextChange(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun toggleMic() {
        val nextListening = !_uiState.value.isListening
        _uiState.value = _uiState.value.copy(isListening = nextListening, isSpeaking = !nextListening)
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) return

        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = "user",
            text = text,
            timestamp = "9:47"
        )

        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMsg,
            inputText = "",
            isListening = false,
            isSpeaking = true
        )

        viewModelScope.launch {
            delay(1500)
            val replyMsg = ChatMessage(
                id = "tutor_${System.currentTimeMillis()}",
                sender = "tutor",
                text = "Excellent phrasing! Let's continue discussing your thoughts on Jetpack Compose.",
                timestamp = "9:47"
            )
            _uiState.value = _uiState.value.copy(
                messages = _uiState.value.messages + replyMsg,
                isSpeaking = true
            )
        }
    }
}
