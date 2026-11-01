// lib/features/dictionary/views/widgets/empty_vocabulary_state.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Trạng thái trống của Từ điển (Empty Vocabulary State) khi người dùng chưa có từ vựng nào
class EmptyVocabularyState extends StatelessWidget {
  final VoidCallback? onOpenLessons;

  const EmptyVocabularyState({
    super.key,
    this.onOpenLessons,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 32, vertical: 40),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        mainAxisAlignment: MainAxisAlignment.center,
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          // Biểu tượng dịch thuật (A + 文) màu tím lavender #A875F5
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: colors.secondaryBackground,
              shape: BoxShape.circle,
              boxShadow: colors.glowShadow,
              border: Border.all(
                color: colors.border,
                width: 1,
              ),
            ),
            child: Icon(
              Icons.translate_rounded,
              size: 52,
              color: colors.primary,
            ),
          ),
          const SizedBox(height: 24),

          // Tiêu đề: Xây dựng vốn từ vựng của bạn
          Text(
            'Xây dựng vốn từ vựng của bạn',
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Inter',
              fontFamilyFallback: const ['Segoe UI', 'Roboto', 'sans-serif'],
              fontSize: 22,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              letterSpacing: -0.3,
              height: 1.3,
            ),
          ),
          const SizedBox(height: 10),

          // Mô tả hướng dẫn
          ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 280),
            child: Text(
              'Hoàn thành một bài học để bắt đầu thu thập từ và cụm từ',
              textAlign: TextAlign.center,
              style: TextStyle(
                fontFamily: 'Inter',
                fontFamilyFallback: const ['Segoe UI', 'Roboto', 'sans-serif'],
                fontSize: 15,
                fontWeight: FontWeight.normal,
                color: colors.textSecondary,
                height: 1.5,
              ),
            ),
          ),
          const SizedBox(height: 32),

          // Nút bấm Mở bài học với gradient CTA 135 độ và glow nhẹ
          Container(
            decoration: BoxDecoration(
              gradient: colors.ctaGradient,
              borderRadius: BorderRadius.circular(999),
              boxShadow: colors.glowShadow,
            ),
            child: Material(
              color: Colors.transparent,
              borderRadius: BorderRadius.circular(999),
              child: InkWell(
                borderRadius: BorderRadius.circular(999),
                onTap: onOpenLessons,
                child: const Padding(
                  padding: EdgeInsets.symmetric(horizontal: 36, vertical: 14),
                  child: Text(
                    'Mở bài học',
                    style: TextStyle(
                      fontFamily: 'Inter',
                      fontFamilyFallback: ['Segoe UI', 'Roboto', 'sans-serif'],
                      fontSize: 16,
                      fontWeight: FontWeight.w600,
                      color: Colors.white,
                    ),
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
