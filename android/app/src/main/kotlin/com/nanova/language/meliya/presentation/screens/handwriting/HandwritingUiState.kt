package com.nanova.language.meliya.presentation.screens.handwriting

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class HanziCharacter(
    val char: String,
    val pinyin: String,
    val meaning: String,
    val strokeCount: Int = 7,
    val radical: String = "辶",
    val strokes: List<String> = emptyList(),
    val strokeMedians: List<List<Offset>> = emptyList()
)

data class StrokePath(
    val points: List<Offset>,
    val color: Color = Color.White,
    val strokeWidth: Float = 16f
)

data class HandwritingUiState(
    val selectedChar: HanziCharacter = defaultCharacters.first(),
    val availableCharacters: List<HanziCharacter> = defaultCharacters,
    val isFreeWriteEnabled: Boolean = true,
    val showStrokeGuide: Boolean = true,
    val showStrokeOrder: Boolean = false,
    val isPlayingAudio: Boolean = false,
    val searchQuery: String = "",
    val drawnStrokes: List<StrokePath> = emptyList(),
    val currentStrokeOrderIndex: Int = 0,
    val strokeFeedback: String? = null
) {
    val expectedStroke: List<Offset>
        get() = selectedChar.strokeMedians.getOrNull(currentStrokeOrderIndex).orEmpty()

    val isCharacterCompleted: Boolean
        get() = selectedChar.strokeMedians.isNotEmpty() && currentStrokeOrderIndex >= selectedChar.strokeMedians.size

    val filteredCharacters: List<HanziCharacter>
        get() = if (searchQuery.isBlank()) {
            availableCharacters
        } else {
            availableCharacters.filter {
                it.char.contains(searchQuery, ignoreCase = true) ||
                    it.pinyin.contains(searchQuery, ignoreCase = true) ||
                    it.meaning.contains(searchQuery, ignoreCase = true)
            }
        }

    companion object {
        val defaultCharacters = listOf(
            HanziCharacter(char = "进", pinyin = "jìn", meaning = "Tiến; tiến lên; tiến vào", strokeCount = 7, radical = "辶"),
            HanziCharacter(char = "穿", pinyin = "chuān", meaning = "Mặc; xỏ; xuyên qua", strokeCount = 9, radical = "穴"),
            HanziCharacter(char = "度", pinyin = "dù", meaning = "Độ; lần; mức độ", strokeCount = 9, radical = "广"),
            HanziCharacter(char = "零", pinyin = "líng", meaning = "Số không; lẻ", strokeCount = 13, radical = "雨"),
            HanziCharacter(char = "雪", pinyin = "xuě", meaning = "Tuyết", strokeCount = 11, radical = "雨"),
            HanziCharacter(char = "妻", pinyin = "qī", meaning = "Vợ; thê tử", strokeCount = 8, radical = "女"),
            HanziCharacter(char = "子", pinyin = "zǐ", meaning = "Con; đứa con; hạt", strokeCount = 3, radical = "子"),
            HanziCharacter(char = "得", pinyin = "dé", meaning = "Được; đạt được", strokeCount = 11, radical = "彳")
        )
    }
}
