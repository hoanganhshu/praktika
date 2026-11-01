import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/learning_experience_model.dart';
import 'experience_icon_widget.dart';

/// Thẻ tùy chọn trải nghiệm học ngôn ngữ (Experience Option Card)
/// Hỗ trợ trạng thái Được chọn (nền tím thẫm, viền tím neon, glow, checkmark)
/// và Chưa chọn (nền xám đen, viền mờ, vòng tròn trung tính)
class ExperienceOptionCardWidget extends StatelessWidget {
  final LearningExperienceItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const ExperienceOptionCardWidget({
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
            width: isSelected ? 1.5 : 1.0,
          ),
          boxShadow: isSelected
              ? colors.glowShadow
              : (colors.isDark ? null : colors.cardShadow),
        ),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            // Icon vector đại diện cho lý do
            ExperienceIconWidget(
              id: item.id,
              isSelected: isSelected,
            ),
            const SizedBox(width: 14),

            // Nội dung lý do
            Expanded(
              child: Text(
                item.text,
                style: TextStyle(
                  color: isSelected
                      ? (colors.isDark ? Colors.white : colors.primaryDark)
                      : colors.textPrimary,
                  fontSize: 15,
                  fontWeight: isSelected ? FontWeight.w700 : FontWeight.w600,
                  height: 1.35,
                  letterSpacing: -0.2,
                ),
              ),
            ),
            const SizedBox(width: 12),

            // Huy hiệu checkbox tròn (Checkmark tím hoặc Vòng tròn trung tính)
            if (isSelected)
              Container(
                width: 22,
                height: 22,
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
                width: 22,
                height: 22,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: colors.isDark
                        ? const Color(0xFF525252)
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
