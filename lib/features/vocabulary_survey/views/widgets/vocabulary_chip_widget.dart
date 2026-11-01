import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/vocabulary_item_model.dart';

/// Widget biểu diễn một thẻ từ vựng (Word Chip / Tag) chuẩn Stitch
/// Có icon dấu '+' ở trước mỗi từ theo yêu cầu thiết kế mới
class VocabularyChipWidget extends StatelessWidget {
  final VocabularyItemModel item;
  final VoidCallback onTap;

  /// Tuỳ chọn chuyển sang dấu check khi được chọn (mặc định false: giữ nguyên dấu +)
  final bool changeToCheckOnSelect;

  const VocabularyChipWidget({
    super.key,
    required this.item,
    required this.onTap,
    this.changeToCheckOnSelect = false,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    final isSelected = item.isSelected;

    final IconData iconData = (changeToCheckOnSelect && isSelected)
        ? Icons.check_rounded
        : Icons.add_rounded;

    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(999),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 150),
          curve: Curves.easeOut,
          padding: const EdgeInsets.symmetric(horizontal: 13, vertical: 8.5),
          decoration: BoxDecoration(
            color: isSelected ? colors.primaryDark : colors.card,
            borderRadius: BorderRadius.circular(999),
            border: Border.all(
              color: isSelected ? colors.primaryDark : colors.border,
              width: 1,
            ),
            boxShadow: isSelected
                ? colors.glowShadow
                : (colors.isDark ? null : colors.cardShadow),
          ),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              // Icon dấu '+' ở trước mỗi từ vựng
              Icon(
                iconData,
                size: 15,
                color: isSelected ? Colors.white : colors.primaryDark,
              ),
              const SizedBox(width: 5),
              Text(
                item.hanzi,
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const [
                    'Microsoft YaHei',
                    'SimSun',
                    'sans-serif',
                  ],
                  fontSize: 15,
                  fontWeight: FontWeight.w700,
                  color: isSelected ? Colors.white : colors.textPrimary,
                ),
              ),
              if (item.pinyin.isNotEmpty) ...[
                const SizedBox(width: 4),
                Text(
                  item.pinyin,
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: const [
                      'Microsoft YaHei',
                      'sans-serif',
                    ],
                    fontSize: 14,
                    fontWeight: FontWeight.w400,
                    color: isSelected
                        ? const Color(0xE6FFFFFF)
                        : colors.textSecondary,
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}
