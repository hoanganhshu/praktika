package com.nanova.language.meliya.presentation.screens.pronunciation

data class PronunciationWordItem(
    val id: String,
    val hanzi: String,
    val pinyin: String,
    val vietnameseMeaning: String
)

data class CommunityScorerItem(
    val id: String,
    val name: String,
    val score: Double = 100.0,
    val hasCrown: Boolean = true,
    val isPandaAvatar: Boolean = false
)

data class PronunciationUiState(
    val motto: String = "Có công mài sắt, có ngày nên kim",
    val words: List<PronunciationWordItem> = defaultWords,
    val currentIndex: Int = 0,
    val topScorers: List<CommunityScorerItem> = defaultTopScorers,
    val isRecording: Boolean = false,
    val isPlayingNormalAudio: Boolean = false,
    val isPlayingSlowAudio: Boolean = false,
    val lastRecordedScore: Double? = null,
    val feedbackMessage: String? = null,
    val recognizedText: String? = null,
    val recognizedPinyin: String? = null,
    val isLoading: Boolean = false
) {
    val currentWord: PronunciationWordItem?
        get() = words.getOrNull(currentIndex)

    val hasPrevious: Boolean
        get() = currentIndex > 0

    val hasNext: Boolean
        get() = currentIndex < words.lastIndex

    companion object {
        val defaultWords = listOf(
            PronunciationWordItem(
                id = "p_1",
                hanzi = "进",
                pinyin = "jìn",
                vietnameseMeaning = "tiến; tiến lên; tiến vào"
            ),
            PronunciationWordItem(
                id = "p_2",
                hanzi = "出",
                pinyin = "chū",
                vietnameseMeaning = "ra; xuất; đi ra ngoài"
            ),
            PronunciationWordItem(
                id = "p_3",
                hanzi = "来",
                pinyin = "lái",
                vietnameseMeaning = "đến; tới; lại đây"
            ),
            PronunciationWordItem(
                id = "p_4",
                hanzi = "去",
                pinyin = "qù",
                vietnameseMeaning = "đi; đi đến; rời đi"
            ),
            PronunciationWordItem(
                id = "p_5",
                hanzi = "好",
                pinyin = "hǎo",
                vietnameseMeaning = "tốt; hay; đẹp; được"
            )
        )

        val defaultTopScorers = listOf(
            CommunityScorerItem(
                id = "user_1",
                name = "Net Nguyen",
                score = 100.0,
                hasCrown = true,
                isPandaAvatar = false
            ),
            CommunityScorerItem(
                id = "user_2",
                name = "diepngocn...",
                score = 100.0,
                hasCrown = true,
                isPandaAvatar = true
            ),
            CommunityScorerItem(
                id = "user_3",
                name = "Minh Anh",
                score = 98.5,
                hasCrown = true,
                isPandaAvatar = true
            )
        )
    }
}
