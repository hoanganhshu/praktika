import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/learning_goal_model.dart';
import 'goal_icon_widget.dart';

/// Thẻ lựa chọn mục tiêu học tập (Goal Card)
/// Hỗ trợ cả 2 trạng thái: Được chọn (viền tím + glow + dấu tích) và Chưa chọn (viền tối + vòng tròn radio)
class GoalCardWidget extends StatelessWidget {
  final LearningGoalItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const GoalCardWidget({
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
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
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
            // Biểu tượng bên trái
            GoalIconWidget(
              iconType: item.iconType,
              isSelected: isSelected,
            ),
            const SizedBox(width: 14),

            // Tiêu đề mục tiêu
            Expanded(
              child: Text(
                item.title,
                style: TextStyle(
                  color: isSelected
                      ? (colors.isDark ? Colors.white : colors.primaryDark)
                      : colors.textPrimary,
                  fontSize: 15.5,
                  fontWeight: FontWeight.w600,
                  height: 1.25,
                  letterSpacing: 0.1,
                ),
              ),
            ),

            // Chỉ báo Radio / Checkmark bên phải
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
                  size: 15,
                ),
              )
            else
              Container(
                width: 20,
                height: 20,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: colors.isDark
                        ? const Color(0xFF525252)
                        : colors.border,
                    width: 1.5,
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}
