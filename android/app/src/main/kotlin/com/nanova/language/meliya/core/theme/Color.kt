package com.nanova.language.meliya.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Bảng màu Praktika - Hỗ trợ cả 2 theme:
 * 1. "Lavender White" (Light)
 * 2. "Lavender Dark" (Dark)
 */
object PraktikaColors {
    // --- Light Theme: Lavender White ---
    val LightBackground = Color(0xFFFFFFFF)
    val LightSecondaryBg = Color(0xFFFAF8FF)
    val LightCard = Color(0xFFFFFFFF)
    val LightTextPrimary = Color(0xFF171717)
    val LightTextSecondary = Color(0xFF777777)
    val LightTextMuted = Color(0xFF9E9E9E)
    val LightBorder = Color(0xFFE9E4F2)
    val LightGlow = Color(0x38A875F5)

    // --- Dark Theme: Lavender Dark ---
    val DarkBackground = Color(0xFF0E0C15)
    val DarkSecondaryBg = Color(0xFF161322)
    val DarkCard = Color(0xFF1C182B)
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0xFFA39EB8)
    val DarkTextMuted = Color(0xFF756E8A)
    val DarkBorder = Color(0xFF2B253E)
    val DarkGlow = Color(0x47A875F5)
    val DarkPill = Color(0xFF2A223E)

    // --- Lavender Palette (Unified) ---
    val LavenderMain = Color(0xFFA875F5)        // Màu chính
    val LavenderDark = Color(0xFF8B5CF6)        // Màu đậm
    val LavenderLight = Color(0xFFC9A7FF)       // Màu sáng
    val LavenderVeryLight = Color(0xFFF1E8FF)   // Màu nhạt
    val LavenderEnd = Color(0xFFC084FC)         // Điểm cuối gradient CTA

    // CTA Gradient 135 độ: #8B5CF6 -> #A875F5 -> #C084FC
    val PrimaryCtaGradient = Brush.linearGradient(
        colors = listOf(LavenderDark, LavenderMain, LavenderEnd)
    )

    // Accent Colors
    val EmeraldSuccess = Color(0xFF10B981)
    val AmberWarning = Color(0xFFF59E0B)
    val RoseDanger = Color(0xFFEF4444)
    val BlueAccent = Color(0xFF3B82F6)
}
