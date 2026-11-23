import 'package:flutter/material.dart';

abstract final class MeliyaColors {
  // Backgrounds
  static const pureBlack = Color(0xFF000000);
  static const background = Color(0xFF0B0B0E);
  static const surfaceDark = Color(0xFF0E0E11);
  static const surfaceSheet = Color(0xFF111115);

  // Cards & elevated surfaces
  static const card = Color(0xFF16161B);
  static const cardElevated = Color(0xFF1C1C22);
  static const cardSecondary = Color(0xFF202026);
  static const buttonDark = Color(0xFF26262E);
  static const inputBg = Color(0xFF1E1E24);

  // Borders & dividers
  static const border = Color(0xFF26262F);
  static const borderSubtle = Color(0xFF1E1E26);
  static const divider = Color(0xFF23232C);

  // Brand Purple / Lavender accents
  static const purple = Color(0xFF7C4DFF);
  static const purpleVivid = Color(0xFF6C5CE7);
  static const purpleButton = Color(0xFF6C47FF);
  static const purpleDeep = Color(0xFF2A1E46);
  static const purpleBorder = Color(0xFF6D42FF);
  static const lavender = Color(0xFFA78BFA);
  static const lavenderLight = Color(0xFFC084FC);
  static const discordBlue = Color(0xFF5865F2);

  // Semantic accents
  static const green = Color(0xFF22C55E);
  static const greenScore = Color(0xFF10B981);
  static const orange = Color(0xFFF97316);
  static const amber = Color(0xFFF59E0B);
  static const red = Color(0xFFEF4444);
  static const blue = Color(0xFF38BDF8);

  // Typography colors
  static const textPrimary = Color(0xFFFFFFFF);
  static const textLight = Color(0xFFE5E7EB);
  static const textSecondary = Color(0xFF9CA3AF);
  static const textMuted = Color(0xFF6B7280);
}

abstract final class MeliyaTheme {
  static ThemeData get dark => ThemeData(
    brightness: Brightness.dark,
    useMaterial3: true,
    scaffoldBackgroundColor: MeliyaColors.pureBlack,
    colorScheme: const ColorScheme.dark(
      primary: MeliyaColors.purple,
      secondary: MeliyaColors.lavender,
      surface: MeliyaColors.card,
      error: MeliyaColors.red,
    ),
    appBarTheme: const AppBarTheme(
      backgroundColor: Colors.transparent,
      elevation: 0,
      scrolledUnderElevation: 0,
      centerTitle: true,
      foregroundColor: MeliyaColors.textPrimary,
    ),
    textTheme: const TextTheme(
      headlineMedium: TextStyle(
        fontSize: 28,
        fontWeight: FontWeight.w800,
        color: MeliyaColors.textPrimary,
        letterSpacing: -0.5,
      ),
      titleLarge: TextStyle(
        fontSize: 22,
        fontWeight: FontWeight.w700,
        color: MeliyaColors.textPrimary,
        letterSpacing: -0.4,
      ),
      titleMedium: TextStyle(
        fontSize: 16,
        fontWeight: FontWeight.w600,
        color: MeliyaColors.textPrimary,
      ),
      bodyMedium: TextStyle(fontSize: 14, color: MeliyaColors.textLight),
      bodySmall: TextStyle(fontSize: 12, color: MeliyaColors.textSecondary),
    ),
  );
}
