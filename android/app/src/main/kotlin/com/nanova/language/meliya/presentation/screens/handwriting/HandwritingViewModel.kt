package com.nanova.language.meliya.presentation.screens.handwriting

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.usecase.GetVocabularyDeckUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder
import javax.inject.Inject

@HiltViewModel
class HandwritingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeck: GetVocabularyDeckUseCase?
) : ViewModel() {

    constructor() : this(SavedStateHandle(), null)

    private val _uiState = MutableStateFlow(HandwritingUiState())
    val uiState: StateFlow<HandwritingUiState> = _uiState.asStateFlow()

    init {
        val deckId = savedStateHandle.get<String>("deckId") ?: "topic_fitness"
        viewModelScope.launch {
            getDeck?.invoke(deckId)?.collect { deck ->
                val characters = deck?.words.orEmpty().flatMap { word ->
                    val glyphs = word.word.codePoints().toArray().map { String(Character.toChars(it)) }
                        .filter { glyph -> glyph.any { it.code in 0x3400..0x9FFF } }
                    val syllables = word.phonetic.trim().split(Regex("\\s+"))
                    glyphs.mapIndexed { index, glyph ->
                        HanziCharacter(
                            char = glyph,
                            pinyin = syllables.getOrNull(index) ?: word.phonetic,
                            meaning = word.vietnameseMeaning,
                            strokeCount = 0,
                            radical = ""
                        )
                    }
                }.distinctBy { it.char }
                if (characters.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            selectedChar = characters.first(),
                            availableCharacters = characters,
                            drawnStrokes = emptyList(),
                            currentStrokeOrderIndex = 0,
                            strokeFeedback = null
                        )
                    }
                    loadStrokeData(characters.first().char)
                }
            }
        }
    }

    fun selectCharacter(char: String) {
        val target = _uiState.value.availableCharacters.firstOrNull { it.char == char }
            ?: return
        _uiState.update { current ->
            current.copy(
                selectedChar = target,
                drawnStrokes = emptyList(),
                currentStrokeOrderIndex = 0
                ,strokeFeedback = null
            )
        }
        viewModelScope.launch { loadStrokeData(char) }
    }

    fun toggleFreeWrite() {
        _uiState.update { it.copy(isFreeWriteEnabled = !it.isFreeWriteEnabled) }
    }

    fun toggleStrokeGuide() {
        _uiState.update { it.copy(showStrokeGuide = !it.showStrokeGuide) }
    }

    fun toggleStrokeOrder() {
        _uiState.update { current ->
            val nextState = !current.showStrokeOrder
            current.copy(
                showStrokeOrder = nextState,
                currentStrokeOrderIndex = if (nextState) 1 else 0
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun addStroke(points: List<Offset>) {
        if (points.isEmpty()) return
        _uiState.update { current ->
            current.copy(
                drawnStrokes = current.drawnStrokes + StrokePath(points = points)
            )
        }
    }

    fun submitStroke(points: List<Offset>, width: Float, height: Float) {
        if (points.isEmpty()) return
        val expected = _uiState.value.expectedStroke
        val isCorrect = matchesExpectedStroke(points, expected, width, height)
        _uiState.update { current ->
            if (isCorrect) {
                current.copy(
                    drawnStrokes = current.drawnStrokes + StrokePath(
                        points = points,
                        color = androidx.compose.ui.graphics.Color(0xFF34D399)
                    ),
                    currentStrokeOrderIndex = current.currentStrokeOrderIndex + 1,
                    strokeFeedback = "Đúng nét ${current.currentStrokeOrderIndex + 1}"
                )
            } else {
                current.copy(strokeFeedback = "Nét chưa đúng vị trí, hãy viết đè theo chữ mẫu")
            }
        }
    }

    private suspend fun loadStrokeData(char: String) {
        val medians = withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(char, Charsets.UTF_8.name())
                val json = JSONObject(java.net.URL("https://cdn.jsdelivr.net/npm/hanzi-writer-data@2.0.1/$encoded.json").readText())
                val source = json.getJSONArray("medians")
                List(source.length()) { strokeIndex ->
                    val stroke = source.getJSONArray(strokeIndex)
                    List(stroke.length()) { pointIndex ->
                        val point = stroke.getJSONArray(pointIndex)
                        Offset(point.getDouble(0).toFloat(), point.getDouble(1).toFloat())
                    }
                }
            }.getOrDefault(emptyList())
        }
        _uiState.update { state ->
            val updated = state.availableCharacters.map {
                if (it.char == char) it.copy(strokeMedians = medians, strokeCount = medians.size) else it
            }
            state.copy(
                availableCharacters = updated,
                selectedChar = updated.firstOrNull { it.char == char } ?: state.selectedChar,
                strokeFeedback = if (medians.isEmpty()) "Không tải được dữ liệu nét, hãy kiểm tra mạng" else "Bắt đầu từ nét số 1"
            )
        }
    }

    private fun matchesExpectedStroke(
        user: List<Offset>,
        expectedRaw: List<Offset>,
        width: Float,
        height: Float
    ): Boolean {
        if (user.size < 3 || expectedRaw.size < 2 || width <= 0f || height <= 0f) return false
        val expected = expectedRaw.map { Offset(it.x / 1024f * width, (900f - it.y) / 900f * height) }
        val startDistance = (user.first() - expected.first()).getDistance()
        val endDistance = (user.last() - expected.last()).getDistance()
        if (startDistance > width * .20f || endDistance > width * .24f) return false
        val averageDistance = user.sumOf { point ->
            expected.minOf { target -> (point - target).getDistance().toDouble() }
        } / user.size
        return averageDistance <= width * .13f
    }

    fun clearCanvas() {
        _uiState.update { it.copy(drawnStrokes = emptyList()) }
    }

    fun undoStroke() {
        _uiState.update { current ->
            if (current.drawnStrokes.isNotEmpty()) {
                current.copy(drawnStrokes = current.drawnStrokes.dropLast(1))
            } else {
                current
            }
        }
    }

    fun playAudio() {
        viewModelScope.launch {
            _uiState.update { it.copy(isPlayingAudio = true) }
            delay(1200)
            _uiState.update { it.copy(isPlayingAudio = false) }
        }
    }
}
