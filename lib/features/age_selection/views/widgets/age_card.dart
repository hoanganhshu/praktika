import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/age_group_model.dart';
import 'age_illustration_widget.dart';

class AgeCard extends StatelessWidget {
  final AgeGroup ageGroup;
  final bool isSelected;
  final VoidCallback onTap;

  const AgeCard({
    super.key,
    required this.ageGroup,
    required this.isSelected,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(20),
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        padding: const EdgeInsets.all(5),
        decoration: BoxDecoration(
          color: isSelected ? colors.cardSelected : colors.card.withValues(alpha: 0.5),
          borderRadius: BorderRadius.circular(20),
          border: Border.all(
            color: isSelected ? colors.primaryDark : colors.border,
            width: isSelected ? 1.5 : 1,
          ),
          boxShadow: isSelected
              ? [
                  BoxShadow(
                    color: colors.glowColor,
                    blurRadius: 14,
                    offset: const Offset(0, 2),
                  ),
                ]
              : colors.cardShadow,
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            // Image / Illustration Box
            Expanded(
              child: AgeIllustrationWidget(
                ageId: ageGroup.id,
                isSelected: isSelected,
              ),
            ),
            const SizedBox(height: 8),

            // Age Label (single line standard Stitch design)
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 4),
              child: Text(
                ageGroup.title,
                textAlign: TextAlign.center,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  color: colors.textPrimary,
                  fontSize: 15,
                  fontWeight: FontWeight.w600,
                  letterSpacing: 0.2,
                  height: 1.2,
                ),
              ),
            ),
            const SizedBox(height: 6),
          ],
        ),
      ),
    );
  }
}
