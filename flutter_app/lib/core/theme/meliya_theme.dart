import 'package:flutter/material.dart';

abstract final class MeliyaColors {
  static const background = Color(0xFF0C0C0E);
  static const card = Color(0xFF18191D);
  static const border = Color(0xFF272830);
  static const purple = Color(0xFF7C4DFF);
  static const lavender = Color(0xFFA875F5);
  static const secondary = Color(0xFFA1A1AA);
  static const muted = Color(0xFF71717A);
}

abstract final class MeliyaTheme {
  static ThemeData get dark => ThemeData(
    brightness: Brightness.dark,
    useMaterial3: true,
    scaffoldBackgroundColor: MeliyaColors.background,
    colorScheme: const ColorScheme.dark(
      primary: MeliyaColors.purple,
      secondary: MeliyaColors.lavender,
      surface: MeliyaColors.card,
    ),
    textTheme: const TextTheme(
      titleLarge: TextStyle(fontWeight: FontWeight.w700, letterSpacing: -0.4),
      titleMedium: TextStyle(fontWeight: FontWeight.w700),
    ),
  );
}
