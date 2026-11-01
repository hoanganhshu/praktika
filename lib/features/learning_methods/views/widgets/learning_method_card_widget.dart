import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/learning_method_model.dart';
import 'learning_method_icon_widget.dart';

/// Thẻ phương pháp học (Learning Method Card)
/// Hỗ trợ cả 2 trạng thái: Được chọn (viền tím neon, bóng phát sáng, badge checkmark)
/// và Chưa chọn (viền mờ, badge vòng tròn)
class LearningMethodCardWidget extends StatelessWidget {
  final LearningMethodItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const LearningMethodCardWidget({
    super.key,
    required this.item,
    required this.isSelected,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        curve: Curves.easeInOut,
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 15),
        decoration: BoxDecoration(
          color: isSelected ? colors.cardSelected : colors.card,
          borderRadius: BorderRadius.circular(16),
          border: Border.all(
            color: isSelected ? colors.primaryDark : colors.border,
            width: isSelected ? 2.0 : 1.0,
          ),
          boxShadow: isSelected
              ? colors.glowShadow
              : (colors.isDark ? null : colors.cardShadow),
        ),
        child: Row(
          children: [
            // Biểu tượng cảm xúc độ nét cao
            LearningMethodIconWidget(iconType: item.iconType),
            const SizedBox(width: 14),

            // Tên phương pháp học
            Expanded(
              child: Text(
                item.title,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  color: isSelected
                      ? (colors.isDark ? Colors.white : colors.primaryDark)
                      : colors.textPrimary,
                  fontSize: 15.5,
                  fontWeight: isSelected ? FontWeight.w600 : FontWeight.w500,
                  letterSpacing: -0.2,
                ),
              ),
            ),
            const SizedBox(width: 8),

            // Huy hiệu lựa chọn (Checkmark hoặc Vòng tròn mờ)
            if (isSelected)
              Container(
                width: 24,
                height: 24,
                decoration: BoxDecoration(
                  color: colors.primaryDark,
                  shape: BoxShape.circle,
                ),
                child: const Icon(
                  Icons.check,
                  color: Colors.white,
                  size: 14,
                ),
              )
            else
              Container(
                width: 24,
                height: 24,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: colors.isDark
                        ? const Color(0x33FFFFFF)
                        : colors.border,
                    width: 1.2,
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}
