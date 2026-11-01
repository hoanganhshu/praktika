import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/advanced_vocab_item.dart';

/// Thẻ từ vựng trình độ nâng cao C1-C2 theo chuẩn thiết kế Stitch
/// Có icon dấu '+' ở trước mỗi từ theo yêu cầu thiết kế mới
class AdvancedVocabChip extends StatelessWidget {
  final AdvancedVocabItem item;
  final VoidCallback onTap;

  /// Tuỳ chọn chuyển sang dấu check khi được chọn (mặc định false: giữ nguyên dấu +)
  final bool changeToCheckOnSelect;

  const AdvancedVocabChip({
    super.key,
    required this.item,
    required this.onTap,
    this.changeToCheckOnSelect = false,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    final isSelected = item.isSelected;
    Color backgroundColor;
    Color borderColor;
    Color textColor;
    List<BoxShadow>? shadows;

    switch (item.selectionType) {
      case AdvancedVocabSelectionType.purple:
        backgroundColor = colors.isDark ? const Color(0x4D9333EA) : colors.primaryVeryLight;
        borderColor = colors.primaryDark;
        textColor = colors.isDark ? const Color(0xFFE9D5FF) : colors.primaryDark;
        shadows = colors.glowShadow;
        break;

      case AdvancedVocabSelectionType.green:
        backgroundColor = colors.isDark ? const Color(0x3310B981) : const Color(0xFFE6F9F0);
        borderColor = const Color(0xFF10B981);
        textColor = colors.isDark ? const Color(0xFFA7F3D0) : const Color(0xFF047857);
        shadows = const [
          BoxShadow(
            color: Color(0x3310B981),
            blurRadius: 10,
            spreadRadius: 0,
          ),
        ];
        break;

      case AdvancedVocabSelectionType.none:
        backgroundColor = colors.card;
        borderColor = colors.border;
        textColor = colors.textPrimary;
        shadows = (colors.isDark ? null : colors.cardShadow);
        break;
    }

    final IconData iconData = (changeToCheckOnSelect && isSelected)
        ? Icons.check_rounded
        : Icons.add_rounded;

    final Color iconColor = isSelected ? textColor : colors.primaryDark;

    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(999),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 180),
          curve: const Cubic(0.4, 0.0, 0.2, 1.0),
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
          decoration: BoxDecoration(
            color: backgroundColor,
            borderRadius: BorderRadius.circular(999),
            border: Border.all(
              color: borderColor,
              width: 1,
            ),
            boxShadow: shadows,
          ),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              // Icon dấu '+' ở trước mỗi từ vựng
              Icon(
                iconData,
                size: 15,
                color: iconColor,
              ),
              const SizedBox(width: 5),
              Text(
                item.displayText,
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const [
                    'Microsoft YaHei',
                    'SimSun',
                    'sans-serif',
                  ],
                  fontSize: 14,
                  fontWeight: FontWeight.w500,
                  color: textColor,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
