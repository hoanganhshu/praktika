package com.example.praktika.data.datasource

import com.example.praktika.domain.model.Language
import com.example.praktika.domain.model.PracticeModality
import com.example.praktika.domain.model.PracticeScenario
import com.example.praktika.domain.model.PremiumPlan
import com.example.praktika.domain.model.TopicCard
import com.example.praktika.domain.model.Tutor
import com.example.praktika.domain.model.UserProfile
import com.example.praktika.domain.model.VocabularyItem

object MockPraktikaDataSource {

    val languages = listOf(
        Language("en", "Tiếng Anh", "English", "🇬🇧", isPopular = true),
        Language("es", "Tiếng Tây Ban Nha", "Español", "🇪🇸", isPopular = true),
        Language("fr", "Tiếng Pháp", "Français", "🇫🇷"),
        Language("de", "Tiếng Đức", "Deutsch", "🇩🇪"),
        Language("ja", "Tiếng Nhật", "日本語", "🇯🇵", isPopular = true),
        Language("ko", "Tiếng Hàn", "한국어", "🇰🇷", isPopular = true),
        Language("it", "Tiếng Ý", "Italiano", "🇮🇹"),
        Language("pt", "Tiếng Bồ Đào Nha", "Português", "🇧🇷"),
        Language("zh", "Tiếng Trung", "中文", "🇨🇳"),
        Language("ru", "Tiếng Nga", "Русский", "🇷🇺"),
        Language("th", "Tiếng Thái", "ไทย", "🇹🇭")
    )

    val modalities = listOf(
        PracticeModality("roleplay", "Đóng vai", "Tình huống thực tế đời sống", "🎭", "Phổ biến"),
        PracticeModality("daily_chat", "Trò chuyện", "Tán gẫu thoải mái cùng AI", "💬"),
        PracticeModality("pronunciation", "Phát âm", "Sửa lỗi chuẩn bản xứ", "🎙️", "Mới"),
        PracticeModality("grammar", "Ngữ pháp", "Áp dụng cấu trúc tự nhiên", "📖")
    )

    val scenarios = listOf(
        PracticeScenario("s1", "Phỏng vấn xin việc bằng tiếng Anh", "5 phút", "B1-B2", "💼"),
        PracticeScenario("s2", "Gọi món tại nhà hàng phương Tây", "3 phút", "A2", "🍽️"),
        PracticeScenario("s3", "Làm thủ tục tại sân bay quốc tế", "4 phút", "A2-B1", "✈️"),
        PracticeScenario("s4", "Gặp gỡ và làm quen bạn mới", "3 phút", "A1-A2", "☕"),
        PracticeScenario("s5", "Thương lượng giá và mua sắm", "4 phút", "B1", "🛍️"),
        PracticeScenario("s6", "Thuyết trình dự án công nghệ", "7 phút", "B2-C1", "📊")
    )

    val topicCards = listOf(
        TopicCard(
            id = "t1",
            title = "Lối sống & Thói quen thành công",
            category = "Lifestyle",
            tutorName = "Alisha",
            tutorAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
            lessonCount = 8,
            accentTag = "Mỹ"
        ),
        TopicCard(
            id = "t2",
            title = "Nghệ thuật & Văn hóa đương đại",
            category = "Art & Culture",
            tutorName = "Emma",
            tutorAvatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150",
            lessonCount = 6,
            accentTag = "Anh"
        )
    )

    val tutors = listOf(
        Tutor(
            id = "alisha",
            name = "Alisha",
            accent = "Giọng Anh-Mỹ chuẩn",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300",
            tags = listOf("Thân thiện", "Kiên nhẫn", "Giao tiếp hàng ngày"),
            description = "Luôn tạo không khí thoải mái, giúp bạn tự tin mở lời mà không sợ sai ngữ pháp.",
            rating = 4.9,
            previewVideoPrompt = "alisha-welcome.mp4"
        ),
        Tutor(
            id = "emma",
            name = "Emma",
            accent = "Giọng Anh-Anh thanh lịch",
            avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=300",
            tags = listOf("Học thuật", "Sâu sắc", "IELTS / Phỏng vấn"),
            description = "Chú trọng phát âm chuẩn Oxford và diễn đạt câu từ tinh tế, học thuật.",
            rating = 4.95,
            previewVideoPrompt = "emma-welcome.mp4"
        ),
        Tutor(
            id = "liam",
            name = "Liam",
            accent = "Giọng Anh-Mỹ trẻ trung",
            avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=300",
            tags = listOf("Năng động", "Hài hước", "Tiếng lóng & Idioms"),
            description = "Người bạn luyện nói sôi nổi, dạy bạn cách nói tự nhiên như người trẻ bản địa.",
            rating = 4.88,
            previewVideoPrompt = "liam-welcome.mp4"
        ),
        Tutor(
            id = "noah",
            name = "Noah",
            accent = "Giọng Anh-Úc phóng khoáng",
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300",
            tags = listOf("Kinh doanh", "Đàm phán", "Thực tế"),
            description = "Chuyên về đàm phán thương mại, thuyết trình và tiếng Anh công sở.",
            rating = 4.92,
            previewVideoPrompt = "noah-welcome.mp4"
        )
    )

    val defaultUserProfile = UserProfile(
        name = "Hoàng Anh",
        level = "B1 - Trung cấp",
        avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
        streakDays = 7,
        rememberedWords = 142,
        conversationMinutes = 85,
        currentTutor = tutors[0],
        targetLanguage = "Tiếng Anh"
    )

    val surveyWords = listOf(
        VocabularyItem("v1", "Resilience", "/rɪˈzɪl.jəns/", "Khả năng phục hồi, kiên cường", false),
        VocabularyItem("v2", "Elaborate", "/iˈlæb.ər.ət/", "Tỉ mỉ, trau chuốt, phức tạp", true),
        VocabularyItem("v3", "Pragmatic", "/præɡˈmæt.ɪk/", "Thực dụng, mang tính thực tế", false),
        VocabularyItem("v4", "Ambiguity", "/ˌæm.bɪˈɡjuː.ə.ti/", "Sự mơ hồ, không rõ ràng", true),
        VocabularyItem("v5", "Coherent", "/kəʊˈhɪə.rənt/", "Mạch lạc, chặt chẽ", false),
        VocabularyItem("v6", "Frugal", "/ˈfruː.ɡəl/", "Tiết kiệm, thanh đạm", false),
        VocabularyItem("v7", "Inevitable", "/ɪnˈev.ɪ.tə.bəl/", "Không thể tránh khỏi", true),
        VocabularyItem("v8", "Subtle", "/ˈsʌt.əl/", "Tinh tế, khéo léo", false),
        VocabularyItem("v9", "Plausible", "/ˈplɔː.zə.bəl/", "Hợp lý, đáng tin cậy", false),
        VocabularyItem("v10", "Vulnerable", "/ˈvʌl.nər.ə.bəl/", "Dễ bị tổn thương", true)
    )

    val premiumPlans = listOf(
        PremiumPlan(
            id = "annual",
            name = "Gói 1 Năm",
            price = "99.000 đ / tháng",
            billingCycle = "Thanh toán 1.188.000 đ mỗi năm",
            savingsBadge = "TIẾT KIỆM 50%",
            isDefault = true
        ),
        PremiumPlan(
            id = "monthly",
            name = "Gói 1 Tháng",
            price = "199.000 đ / tháng",
            billingCycle = "Thanh toán hàng tháng, hủy bất cứ lúc nào",
            savingsBadge = null,
            isDefault = false
        )
    )
}
