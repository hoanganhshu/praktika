package com.nanova.language.meliya.presentation.screens.avatar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

class AvatarSpeechState(
    val speechStatus: String?,
    val partialTranscript: String,
    val toggleMic: () -> Unit
)

@Composable
fun rememberAvatarSpeechController(
    isMicActive: Boolean,
    onMicStateChange: (Boolean) -> Unit,
    onInputTextChange: (String) -> Unit
): AvatarSpeechState {
    val context = LocalContext.current
    var speechStatus by remember { mutableStateOf<String?>(null) }
    var partialTranscript by remember { mutableStateOf("") }
    var startAfterPermission by remember { mutableStateOf(false) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    val recognitionIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
    }

    fun startRecognition() {
        if (speechRecognizer == null) {
            speechStatus = "Thiết bị không hỗ trợ nhận diện giọng nói"
            return
        }
        partialTranscript = ""
        speechStatus = "Đang chuẩn bị micro…"
        onMicStateChange(true)
        speechRecognizer.startListening(recognitionIntent)
    }

    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && startAfterPermission) startRecognition()
        else if (!granted) speechStatus = "Cần quyền micro để nhận diện giọng nói"
        startAfterPermission = false
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { speechStatus = "Đang nghe…" }
            override fun onBeginningOfSpeech() { speechStatus = "Đang nhận giọng nói…" }
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                speechStatus = "Đang nhận diện…"
                onMicStateChange(false)
            }
            override fun onError(error: Int) {
                onMicStateChange(false)
                speechStatus = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Không nghe rõ, hãy thử lại"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Không phát hiện giọng nói"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Chưa có quyền sử dụng micro"
                    else -> "Nhận diện thất bại, hãy thử lại"
                }
            }
            override fun onResults(results: Bundle?) {
                val transcript = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.trim().orEmpty()
                onMicStateChange(false)
                partialTranscript = ""
                if (transcript.isNotBlank()) {
                    onInputTextChange(transcript)
                    speechStatus = "Đã nhận diện — kiểm tra rồi bấm gửi"
                } else speechStatus = "Không nghe rõ, hãy thử lại"
            }
            override fun onPartialResults(partialResults: Bundle?) {
                partialTranscript = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                speechStatus = if (partialTranscript.isBlank()) "Đang nghe…" else "Đang nhận: $partialTranscript"
            }
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        onDispose {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
    }

    val toggleMic: () -> Unit = {
        if (isMicActive) {
            speechRecognizer?.stopListening()
            speechStatus = "Đang nhận diện…"
        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startRecognition()
        } else {
            startAfterPermission = true
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    return remember(speechStatus, partialTranscript, toggleMic) {
        AvatarSpeechState(speechStatus, partialTranscript, toggleMic)
    }
}
