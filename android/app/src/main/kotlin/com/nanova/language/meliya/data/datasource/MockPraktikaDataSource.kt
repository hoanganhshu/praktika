package com.nanova.language.meliya.data.datasource

import com.nanova.language.meliya.domain.model.Language
import com.nanova.language.meliya.domain.model.PracticeModality
import com.nanova.language.meliya.domain.model.PracticeScenario
import com.nanova.language.meliya.domain.model.PremiumPlan
import com.nanova.language.meliya.domain.model.TopicCard
import com.nanova.language.meliya.domain.model.Tutor
import com.nanova.language.meliya.domain.model.UserProfile
import com.nanova.language.meliya.domain.model.VocabularyItem

object MockPraktikaDataSource {

    val languages = listOf(
        Language("es", "Español", "Tây Ban Nha", "🇪🇸", isPopular = true),
        Language("ja", "日本語", "Tiếng Nhật", "🇯🇵", isPopular = true),
        Language("fr", "Français", "Tiếng Pháp", "🇫🇷"),
        Language("de", "Deutsch", "Tiếng Đức", "🇩🇪"),
        Language("ko", "한국어", "Tiếng Hàn", "🇰🇷", isPopular = true),
        Language("pt-pt", "Português", "Bồ Đào Nha", "🇵🇹"),
        Language("zh", "中文", "Tiếng Trung", "🇨🇳"),
        Language("th", "ไทย", "Tiếng Thái", "🇹🇭"),
        Language("en", "English", "Tiếng Anh", "🇬🇧", isPopular = true)
    )

    val nativeLanguages = listOf(
        Language("vi", "Vietnamese", "Tiếng Việt", "🇻🇳"),
        Language("en", "English", "English", "🇬🇧"),
        Language("it", "Italian", "Italiano", "🇮🇹"),
        Language("pt_br", "Portuguese (Brazil)", "Português (Brasil)", "🇧🇷"),
        Language("es", "Spanish", "Español", "🇪🇸"),
        Language("ja", "Japanese", "日本語", "🇯🇵"),
        Language("ko", "Korean", "한국어", "🇰🇷"),
        Language("tr", "Turkish", "Türkçe", "🇹🇷"),
        Language("fr", "French", "Français", "🇫🇷"),
        Language("de", "German", "Deutsch", "🇩🇪"),
        Language("pl", "Polish", "Polski", "🇵🇱"),
        Language("pt", "Portuguese", "Português", "🇵🇹")
    )

    val appLanguages = listOf(
        Language("en", "English", "English", "🇬🇧"),
        Language("ja", "Japanese", "日本語", "🇯🇵"),
        Language("it", "Italian", "Italiano", "🇮🇹"),
        Language("ko", "Korean", "한국어", "🇰🇷"),
        Language("fr", "French", "Français", "🇫🇷"),
        Language("es", "Spanish", "Español", "🇪🇸"),
        Language("tr", "Turkish", "Türkçe", "🇹🇷"),
        Language("de", "German", "Deutsch", "🇩🇪"),
        Language("pl", "Polish", "Polski", "🇵🇱"),
        Language("pt", "Portuguese", "Português", "🇵🇹"),
        Language("vi", "Vietnamese", "Tiếng Việt", "🇻🇳")
    )

    val modalities = listOf(
        PracticeModality("discussion", "Discussion", "", "💬"),
        PracticeModality("roleplay", "Role-play", "", "🎭"),
        PracticeModality("debate", "Debate", "", "⚖️"),
        PracticeModality("interview", "Interview", "", "🪪")
    )

    val scenarios = listOf(
        PracticeScenario("visa", "Visa Application Questions", "", "", "🛂"),
        PracticeScenario("document", "Document", "", "", "📄"),
        PracticeScenario("booking_test", "Booking a Language Test", "", "", "📝"),
        PracticeScenario("job_interview", "Job Interview", "", "", "💼")
    )

    val topicCards = listOf(
        TopicCard(
            id = "lifestyle_restaurant",
            title = "Restaurant",
            category = "Lifestyle",
            tutorName = "",
            tutorAvatarUrl = "drawable:restaurant_lifestyle",
            lessonCount = 26,
            accentTag = ""
        ),
        TopicCard(
            id = "art_teaser",
            title = "",
            category = "Art",
            tutorName = "",
            tutorAvatarUrl = "",
            lessonCount = 0,
            accentTag = ""
        )
    )

    val tutors = listOf(
        Tutor(
            id = "leo",
            name = "Leo",
            accent = "Multilingual",
            avatarUrl = "drawable:tutor_leo",
            tags = listOf("Warm", "Patient", "Clear"),
            description = "Short, natural replies prepared for speech",
            rating = 5.0,
            previewVideoPrompt = "avatars/leo_idle_24fps.mp4"
        ),
        Tutor(
            id = "stella",
            name = "Stella",
            accent = "Multilingual",
            avatarUrl = "drawable:tutor_stella",
            tags = listOf("Friendly", "Patient", "Clear"),
            description = "A friendly tutor for natural daily conversation",
            rating = 5.0,
            previewVideoPrompt = "avatars/stella_idle_24fps.mp4"
        )
    )

    val defaultUserProfile = UserProfile(
        name = "Hoàng Anh",
        level = "B1 - Intermediate",
        avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
        streakDays = 0,
        rememberedWords = 0,
        conversationMinutes = 0,
        currentTutor = tutors[0],
        targetLanguage = "English",
        email = "hoanganh4709@gmail.com",
        bestStreakDays = 2,
        weeklyActiveDates = setOf(java.time.LocalDate.now().minusDays(1)),
        completedLessonsCount = 2,
        recentLessons = listOf(
            com.nanova.language.meliya.domain.model.CompletedLesson(
                id = "lesson_1",
                title = "Warmup: 2 truths ...",
                category = "Lesson",
                completedAt = java.time.LocalDate.of(2024, 3, 5)
            )
        )
    )

    val surveyWords = listOf(
        VocabularyItem("v1", "Resilience", "/rɪˈzɪl.jəns/", "Khả năng phục hồi, kiên cường", false),
        VocabularyItem("v2", "Elaborate", "/iˈlæb.ər.ət/", "Tỉ mỉ, trau chuốt, phức tạp", false),
        VocabularyItem("v3", "Pragmatic", "/præɡˈmæt.ɪk/", "Thực dụng, mang tính thực tế", false),
        VocabularyItem("v4", "Ambiguity", "/ˌæm.bɪˈɡjuː.ə.ti/", "Sự mơ hồ, không rõ ràng", false),
        VocabularyItem("v5", "Coherent", "/kəʊˈhɪə.rənt/", "Mạch lạc, chặt chẽ", false),
        VocabularyItem("v6", "Frugal", "/ˈfruː.ɡəl/", "Tiết kiệm, thanh đạm", false),
        VocabularyItem("v7", "Inevitable", "/ɪnˈev.ɪ.tə.bəl/", "Không thể tránh khỏi", false),
        VocabularyItem("v8", "Subtle", "/ˈsʌt.əl/", "Tinh tế, khéo léo", false),
        VocabularyItem("v9", "Plausible", "/ˈplɔː.zə.bəl/", "Hợp lý, đáng tin cậy", false),
        VocabularyItem("v10", "Vulnerable", "/ˈvʌl.nər.ə.bəl/", "Dễ bị tổn thương", false)
    )

    val premiumPlans = listOf(
        PremiumPlan(
            id = "annual",
            name = "1 Year Plan",
            price = "99,000 VND / month",
            billingCycle = "Billed 1,188,000 VND annually",
            savingsBadge = "SAVE 50%",
            isDefault = true
        ),
        PremiumPlan(
            id = "monthly",
            name = "1 Month Plan",
            price = "199,000 VND / month",
            billingCycle = "Billed monthly, cancel anytime",
            savingsBadge = null,
            isDefault = false
        )
    )
}
