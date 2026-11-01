import 'package:flutter/material.dart';

class AppColors {
  // --- Light Theme: Lavender White ---
  static const Color lightBackground = Color(0xFFFFFFFF);
  static const Color lightSecondaryBg = Color(0xFFFAF8FF);
  static const Color lightCard = Color(0xFFFFFFFF);
  static const Color lightTextPrimary = Color(0xFF171717);
  static const Color lightTextSecondary = Color(0xFF777777);
  static const Color lightTextMuted = Color(0xFF9E9E9E);
  static const Color lightBorder = Color(0xFFE9E4F2);
  static const Color lightGlow = Color(0x38A875F5); // rgba(168, 117, 245, 0.22)

  // --- Dark Theme: Lavender Dark ---
  static const Color darkBackground = Color(0xFF0E0C15);
  static const Color darkSecondaryBg = Color(0xFF161322);
  static const Color darkCard = Color(0xFF1C182B);
  static const Color darkTextPrimary = Color(0xFFFFFFFF);
  static const Color darkTextSecondary = Color(0xFFA39EB8);
  static const Color darkTextMuted = Color(0xFF756E8A);
  static const Color darkBorder = Color(0xFF2B253E);
  static const Color darkGlow = Color(0x47A875F5); // rgba(168, 117, 245, 0.28)
  static const Color darkPill = Color(0xFF2A223E);

  // --- Lavender Palette (Unified) ---
  static const Color lavenderMain = Color(0xFFA875F5); // Màu chính
  static const Color lavenderDark = Color(0xFF8B5CF6); // Màu đậm
  static const Color lavenderLight = Color(0xFFC9A7FF); // Màu sáng
  static const Color lavenderVeryLight = Color(0xFFF1E8FF); // Màu rất nhạt
  static const Color lavenderEnd = Color(0xFFC084FC); // Điểm cuối gradient CTA

  // CTA Gradient 135 độ: #8B5CF6 -> #A875F5 -> #C084FC
  static const LinearGradient primaryCtaGradient = LinearGradient(
    begin: Alignment.topLeft,
    end: Alignment.bottomRight,
    colors: [lavenderDark, lavenderMain, lavenderEnd],
  );

  // Backward compatibility aliases
  static const Color background = lightBackground;
  static const Color cardDark = lightCard;
  static const Color cardSelectedBg = lavenderVeryLight;
  static const Color brand500 = lavenderMain;
  static const Color brand600 = lavenderDark;
  static const Color brandGradientStart = lavenderDark;
  static const Color brandGradientEnd = lavenderEnd;
  static const Color textPrimary = lightTextPrimary;
  static const Color textSecondary = lightTextSecondary;
  static const Color searchIcon = lightTextSecondary;

  // Flags & Accents (Preserved for national flags)
  static const Color navyUk = Color(0xFF012169);
  static const Color redUk = Color(0xFFC8102E);
  static const Color redSpain = Color(0xFFAA151B);
  static const Color yellowSpain = Color(0xFFF1BF00);
  static const Color redJapan = Color(0xFFBC002D);
  static const Color blueFrance = Color(0xFF002654);
  static const Color redFrance = Color(0xFFED2939);
  static const Color redGermany = Color(0xFFDD0000);
  static const Color yellowGermany = Color(0xFFFFCE00);
  static const Color redKorea = Color(0xFFCD2E3A);
  static const Color blueKorea = Color(0xFF0047A0);
  static const Color greenItaly = Color(0xFF009246);
  static const Color redItaly = Color(0xFFCE2B37);
  static const Color greenPortugal = Color(0xFF006600);
  static const Color redPortugal = Color(0xFFFF0000);
  static const Color greenBrazil = Color(0xFF009C3B);
  static const Color yellowBrazil = Color(0xFFFFDF00);
  static const Color blueBrazil = Color(0xFF002776);
  static const Color redChina = Color(0xFFDE2910);
  static const Color yellowChina = Color(0xFFFFDE00);
  static const Color blueRussia = Color(0xFF0039A6);
  static const Color redRussia = Color(0xFFD52B1E);
  static const Color redThailand = Color(0xFFA51931);
  static const Color blueThailand = Color(0xFF2D2A4A);
}
