// lib/features/dictionary/views/widgets/word_of_the_day_banner.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/dictionary_model.dart';

/// Thẻ 'Từ của ngày' với nền chuyển sắc tím, chữ thư pháp chìm mờ và nút chuyển hướng
class WordOfTheDayBanner extends StatelessWidget {
  final WordOfTheDay wordOfTheDay;
  final VoidCallback? onTap;

  const WordOfTheDayBanner({
    super.key,
    required this.wordOfTheDay,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 4, 20, 0),
      child: GestureDetector(
        onTap: onTap,
        child: Container(
          height: 118,
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(26),
            gradient: AppColors.primaryCtaGradient,
            boxShadow: colors.glowShadow,
          ),
          clipBehavior: Clip.antiAlias,
          child: Stack(
            children: [
              // Chữ Hán/Thư pháp chìm lớn phía góc phải (Watermark)
              Positioned(
                right: -10,
                top: -30,
                child: IgnorePointer(
                  child: Text(
                    wordOfTheDay.watermarkLetter,
                    style: const TextStyle(
                      fontFamily: 'serif',
                      fontSize: 160,
                      height: 1.0,
                      fontWeight: FontWeight.w800,
                      color: Color(0x26FFFFFF),
                    ),
                  ),
                ),
              ),

              // Nội dung hiển thị bên trái & nút bấm bên phải
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 20),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    // Thông tin: Danh mục + Từ vựng nổi bật
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Text(
                          wordOfTheDay.categoryTitle,
                          style: const TextStyle(
                            fontFamily: 'Inter',
                            fontFamilyFallback: ['Segoe UI', 'Roboto', 'sans-serif'],
                            fontSize: 14,
                            fontWeight: FontWeight.w500,
                            color: Color(0xCCFFFFFF),
                            letterSpacing: 0.2,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          wordOfTheDay.word,
                          style: const TextStyle(
                            fontFamily: 'Inter',
                            fontFamilyFallback: ['Segoe UI', 'Roboto', 'sans-serif'],
                            fontSize: 30,
                            fontWeight: FontWeight.w700,
                            color: Colors.white,
                            letterSpacing: -0.5,
                          ),
                        ),
                      ],
                    ),

                    // Nút tròn Chevron bên phải
                    Container(
                      width: 40,
                      height: 40,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: const Color(0x33FFFFFF),
                        border: Border.all(
                          color: const Color(0x33FFFFFF),
                          width: 1,
                        ),
                      ),
                      child: const Center(
                        child: Icon(
                          Icons.chevron_right_rounded,
                          size: 24,
                          color: Colors.white,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
