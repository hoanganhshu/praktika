package com.nanova.language.meliya.data.datasource

import com.nanova.language.meliya.domain.model.StreakSummary
import com.nanova.language.meliya.domain.model.VocabularyFlashcard
import java.time.LocalDate

/** Replace this source with remote/local sources when the corresponding backend endpoints exist. */
object MockFeatureDataSource {
    val accountEmail = "hoanganh4709@gmail.com"
    val accountId = "usr_4709_praktika"

    fun streak(today: LocalDate = LocalDate.now()) = StreakSummary(
        currentStreak = 5,
        gemCount = 1,
        activeDates = (0L..4L).map { today.minusDays(it) }.toSet()
    )

    val cardsForToday = listOf(
        VocabularyFlashcard("c1", "apply", "/əˈplaɪ/", "Make a formal application or request; put into operation.", "Nộp đơn, ứng tuyển; áp dụng vào thực tế."),
        VocabularyFlashcard("c2", "resilience", "/rɪˈzɪl.jəns/", "The capacity to recover quickly from difficulties; toughness.", "Khả năng phục hồi, kiên cường."),
        VocabularyFlashcard("c3", "elaborate", "/iˈlæb.ə.rət/", "Involving many carefully arranged parts or details; detailed and complicated.", "Tỉ mỉ, trau chuốt, phức tạp."),
        VocabularyFlashcard("c4", "pragmatic", "/præɡˈmæt.ɪk/", "Dealing with things sensibly and realistically in a practical way.", "Thực dụng, mang tính thực tế."),
        VocabularyFlashcard("c5", "ambiguity", "/ˌæm.bɪˈɡjuː.ə.ti/", "The quality of being open to more than one interpretation; inexactness.", "Sự mơ hồ, không rõ ràng."),
        VocabularyFlashcard("c6", "coherent", "/kəʊˈhɪə.rənt/", "Logical and consistent; forming a unified whole.", "Mạch lạc, chặt chẽ."),
        VocabularyFlashcard("c7", "frugal", "/ˈfruː.ɡəl/", "Sparing or economical with regard to money or food.", "Tiết kiệm, thanh đạm."),
        VocabularyFlashcard("c8", "inevitable", "/ɪnˈev.ɪ.tə.bəl/", "Certain to happen; unavoidable.", "Không thể tránh khỏi."),
        VocabularyFlashcard("c9", "subtle", "/ˈsʌt.əl/", "So delicate or precise as to be difficult to analyze or describe.", "Tinh tế, khéo léo."),
        VocabularyFlashcard("c10", "plausible", "/ˈplɔː.zə.bəl/", "Seeming reasonable or probable.", "Hợp lý, đáng tin cậy."),
        VocabularyFlashcard("c11", "vulnerable", "/ˈvʌl.nər.ə.bəl/", "Susceptible to physical or emotional attack or harm.", "Dễ bị tổn thương.")
    )
}
