import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/last_study_time_model.dart';
import 'last_study_time_icon_widget.dart';

/// The lua chon thoi gian hoc gan nhat (Last Study Time Card)
/// Ho tro ca 2 trang thai: Duoc chon (Vien tim, glow, checkmark) va Chua chon (Vien xam, radio circle)
class LastStudyTimeCardWidget extends StatelessWidget {
  final LastStudyTimeItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const LastStudyTimeCardWidget({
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
            // Bieu tuong icon
            LastStudyTimeIconWidget(iconType: item.iconType),
            const SizedBox(width: 14),

            // Tieu de lua chon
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
                  fontWeight: isSelected ? FontWeight.w700 : FontWeight.w500,
                  letterSpacing: -0.2,
                ),
              ),
            ),
            const SizedBox(width: 8),

            // Chi bao ben phai (Checkmark hoac Radio ring)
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
