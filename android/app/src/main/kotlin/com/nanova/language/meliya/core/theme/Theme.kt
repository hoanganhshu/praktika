package com.nanova.language.meliya.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class PraktikaThemeColors(
    val background: Color,
    val secondaryBackground: Color,
    val card: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val cardSelectedBorder: Color,
    val cardSelectedBackground: Color,
    val glow: Color,
    val ctaGradient: Brush,
    val isDark: Boolean
)

val LocalPraktikaColors = staticCompositionLocalOf {
    PraktikaThemeColors(
        background = PraktikaColors.LightBackground,
        secondaryBackground = PraktikaColors.LightSecondaryBg,
        card = PraktikaColors.LightCard,
        textPrimary = PraktikaColors.LightTextPrimary,
        textSecondary = PraktikaColors.LightTextSecondary,
        textMuted = PraktikaColors.LightTextMuted,
        border = PraktikaColors.LightBorder,
        cardSelectedBorder = PraktikaColors.LavenderMain,
        cardSelectedBackground = PraktikaColors.LavenderVeryLight,
        glow = PraktikaColors.LightGlow,
        ctaGradient = PraktikaColors.PrimaryCtaGradient,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = PraktikaColors.LavenderMain,
    onPrimary = Color.White,
    background = PraktikaColors.LightBackground,
    surface = PraktikaColors.LightCard,
    onBackground = PraktikaColors.LightTextPrimary,
    onSurface = PraktikaColors.LightTextPrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = PraktikaColors.LavenderMain,
    onPrimary = Color.White,
    background = PraktikaColors.DarkBackground,
    surface = PraktikaColors.DarkCard,
    onBackground = PraktikaColors.DarkTextPrimary,
    onSurface = PraktikaColors.DarkTextPrimary
)

@Composable
fun PraktikaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val themeColors = if (darkTheme) {
        PraktikaThemeColors(
            background = PraktikaColors.DarkBackground,
            secondaryBackground = PraktikaColors.DarkSecondaryBg,
            card = PraktikaColors.DarkCard,
            textPrimary = PraktikaColors.DarkTextPrimary,
            textSecondary = PraktikaColors.DarkTextSecondary,
            textMuted = PraktikaColors.DarkTextMuted,
            border = PraktikaColors.DarkBorder,
            cardSelectedBorder = PraktikaColors.LavenderMain,
            cardSelectedBackground = PraktikaColors.DarkPill,
            glow = PraktikaColors.DarkGlow,
            ctaGradient = PraktikaColors.PrimaryCtaGradient,
            isDark = true
        )
    } else {
        PraktikaThemeColors(
            background = PraktikaColors.LightBackground,
            secondaryBackground = PraktikaColors.LightSecondaryBg,
            card = PraktikaColors.LightCard,
            textPrimary = PraktikaColors.LightTextPrimary,
            textSecondary = PraktikaColors.LightTextSecondary,
            textMuted = PraktikaColors.LightTextMuted,
            border = PraktikaColors.LightBorder,
            cardSelectedBorder = PraktikaColors.LavenderMain,
            cardSelectedBackground = PraktikaColors.LavenderVeryLight,
            glow = PraktikaColors.LightGlow,
            ctaGradient = PraktikaColors.PrimaryCtaGradient,
            isDark = false
        )
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalPraktikaColors provides themeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PraktikaTypography,
            shapes = PraktikaShapes,
            content = content
        )
    }
}

object PraktikaThemeAccessor {
    val colors: PraktikaThemeColors
        @Composable
        get() = LocalPraktikaColors.current
}
