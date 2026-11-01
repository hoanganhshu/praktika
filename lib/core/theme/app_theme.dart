import 'package:flutter/material.dart';
import 'app_colors.dart';

/// Bảng màu thích ứng động theo Theme (Light: Lavender White, Dark: Lavender Dark)
class AppPalette {
  final bool isDark;
  final Color background;
  final Color secondaryBackground;
  final Color card;
  final Color cardSelected;
  final Color textPrimary;
  final Color textSecondary;
  final Color textMuted;
  final Color border;
  final Color primary;
  final Color primaryDark;
  final Color primaryLight;
  final Color primaryVeryLight;
  final LinearGradient ctaGradient;
  final Color glowColor;
  final List<BoxShadow> glowShadow;
  final List<BoxShadow> cardShadow;
  final Color navBackground;
  final Color navBorder;
  final Color navUnselected;
  final Color navSelected;
  final Color iconBadgeBg;
  final Color homeIndicator;

  const AppPalette({
    required this.isDark,
    required this.background,
    required this.secondaryBackground,
    required this.card,
    required this.cardSelected,
    required this.textPrimary,
    required this.textSecondary,
    required this.textMuted,
    required this.border,
    required this.primary,
    required this.primaryDark,
    required this.primaryLight,
    required this.primaryVeryLight,
    required this.ctaGradient,
    required this.glowColor,
    required this.glowShadow,
    required this.cardShadow,
    required this.navBackground,
    required this.navBorder,
    required this.navUnselected,
    required this.navSelected,
    required this.iconBadgeBg,
    required this.homeIndicator,
  });

  /// Theme Light: "Lavender White"
  static const AppPalette light = AppPalette(
    isDark: false,
    background: AppColors.lightBackground, // #FFFFFF
    secondaryBackground: AppColors.lightSecondaryBg, // #FAF8FF
    card: AppColors.lightCard, // #FFFFFF
    cardSelected: AppColors.lavenderVeryLight, // #F1E8FF
    textPrimary: AppColors.lightTextPrimary, // #171717
    textSecondary: AppColors.lightTextSecondary, // #777777
    textMuted: AppColors.lightTextMuted, // #9E9E9E
    border: AppColors.lightBorder, // #E9E4F2
    primary: AppColors.lavenderMain, // #A875F5
    primaryDark: AppColors.lavenderDark, // #8B5CF6
    primaryLight: AppColors.lavenderLight, // #C9A7FF
    primaryVeryLight: AppColors.lavenderVeryLight, // #F1E8FF
    ctaGradient: AppColors.primaryCtaGradient, // 135 deg: #8B5CF6 -> #A875F5 -> #C084FC
    glowColor: AppColors.lightGlow, // rgba(168, 117, 245, 0.22)
    glowShadow: [
      BoxShadow(
        color: AppColors.lightGlow,
        blurRadius: 18,
        spreadRadius: 1,
        offset: Offset(0, 4),
      ),
    ],
    cardShadow: [
      BoxShadow(
        color: Color(0x0A44287A),
        blurRadius: 14,
        offset: Offset(0, 4),
      ),
    ],
    navBackground: Color(0xFFFFFFFF),
    navBorder: Color(0xFFE9E4F2),
    navUnselected: Color(0xFF8E8A9E),
    navSelected: AppColors.lavenderMain,
    iconBadgeBg: AppColors.lavenderVeryLight,
    homeIndicator: Color(0xFFCCCCCC),
  );

  /// Theme Dark: "Lavender Dark" (Thiết kế hài hòa, đồng bộ với Lavender White)
  static const AppPalette dark = AppPalette(
    isDark: true,
    background: AppColors.darkBackground, // #0E0C15
    secondaryBackground: AppColors.darkSecondaryBg, // #161322
    card: AppColors.darkCard, // #1C182B
    cardSelected: AppColors.darkPill, // #2A223E
    textPrimary: AppColors.darkTextPrimary, // #FFFFFF
    textSecondary: AppColors.darkTextSecondary, // #A39EB8
    textMuted: AppColors.darkTextMuted, // #756E8A
    border: AppColors.darkBorder, // #2B253E
    primary: AppColors.lavenderMain, // #A875F5
    primaryDark: AppColors.lavenderDark, // #8B5CF6
    primaryLight: AppColors.lavenderLight, // #C9A7FF
    primaryVeryLight: AppColors.darkPill, // #2A223E
    ctaGradient: AppColors.primaryCtaGradient,
    glowColor: AppColors.darkGlow, // rgba(168, 117, 245, 0.28)
    glowShadow: [
      BoxShadow(
        color: AppColors.darkGlow,
        blurRadius: 20,
        spreadRadius: 1,
        offset: Offset(0, 6),
      ),
    ],
    cardShadow: [
      BoxShadow(
        color: Color(0x26000000),
        blurRadius: 12,
        offset: Offset(0, 4),
      ),
    ],
    navBackground: Color(0xFF13101E),
    navBorder: Color(0xFF262038),
    navUnselected: Color(0xFF868098),
    navSelected: AppColors.lavenderMain,
    iconBadgeBg: Color(0xFF261F38),
    homeIndicator: Color(0xFF4A445C),
  );
}

/// Helper quản lý Theme
class AppTheme {
  /// Lấy palette hiện tại dựa trên Theme.of(context)
  static AppPalette of(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return isDark ? AppPalette.dark : AppPalette.light;
  }

  /// ThemeData cho Theme Light "Lavender White"
  static ThemeData get lightTheme => ThemeData(
        brightness: Brightness.light,
        scaffoldBackgroundColor: AppPalette.light.background,
        colorScheme: const ColorScheme.light(
          primary: AppColors.lavenderMain,
          surface: AppColors.lightCard,
          onSurface: AppColors.lightTextPrimary,
        ),
        fontFamily: 'Segoe UI',
        useMaterial3: true,
      );

  /// ThemeData cho Theme Dark "Lavender Dark"
  static ThemeData get darkTheme => ThemeData(
        brightness: Brightness.dark,
        scaffoldBackgroundColor: AppPalette.dark.background,
        colorScheme: const ColorScheme.dark(
          primary: AppColors.lavenderMain,
          surface: AppColors.darkCard,
          onSurface: AppColors.darkTextPrimary,
        ),
        fontFamily: 'Segoe UI',
        useMaterial3: true,
      );
}
