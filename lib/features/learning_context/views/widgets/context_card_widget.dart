import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/learning_context_model.dart';
import 'context_icon_widget.dart';

/// The lua chon ngu canh su dung ngon ngu (Context Card)
/// Ho tro ca 2 trang thai: Duoc chon (Vien tim + glow + checkbox tich) va Chua chon (Vien toi + vong tron)
class ContextCardWidget extends StatelessWidget {
  final LearningContextItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const ContextCardWidget({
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
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 11),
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
          children: [
            // Bieu tuong ngu canh
            ContextIconWidget(iconType: item.iconType),
            const SizedBox(width: 14),

            // Tieu de ngu canh
            Expanded(
              child: Text(
                item.title,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  color: isSelected
                      ? (colors.isDark ? Colors.white : colors.primaryDark)
                      : colors.textPrimary,
                  fontSize: 14.5,
                  fontWeight: FontWeight.w700,
                  letterSpacing: 0.1,
                ),
              ),
            ),
            const SizedBox(width: 8),

            // Chi bao Checkbox ben phai
            if (isSelected)
              Container(
                width: 20,
                height: 20,
                decoration: BoxDecoration(
                  color: colors.primaryDark,
                  shape: BoxShape.circle,
                ),
                child: const Icon(
                  Icons.check,
                  color: Colors.white,
                  size: 13,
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
                        ? const Color(0xFF475569)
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
