import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/intermediate_vocab_item.dart';

/// Widget hiển thị thẻ từ vựng B1-B2 chuẩn thiết kế Stitch
/// Có icon dấu '+' ở trước mỗi từ theo yêu cầu thiết kế mới
class IntermediateVocabChip extends StatelessWidget {
  final IntermediateVocabItem item;
  final VoidCallback onTap;

  /// Tuỳ chọn chuyển sang dấu check khi được chọn (mặc định false: giữ nguyên dấu +)
  final bool changeToCheckOnSelect;

  const IntermediateVocabChip({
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
          duration: const Duration(milliseconds: 180),
          curve: const Cubic(0.4, 0.0, 0.2, 1.0),
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
          decoration: BoxDecoration(
            color: isSelected
                ? colors.primaryDark
                : colors.card,
            borderRadius: BorderRadius.circular(999),
            border: Border.all(
              color: isSelected
                  ? colors.primaryDark
                  : colors.border,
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
                  color: isSelected ? Colors.white : colors.textPrimary,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
