// lib/features/few_more_questions/views/widgets/milestone_progress_bar.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thanh tiến trình phân đoạn 6 bước chuẩn thiết kế Stitch
class MilestoneProgressBar extends StatelessWidget {
  final int totalSteps;
  final int completedSteps;

  const MilestoneProgressBar({
    super.key,
    this.totalSteps = 6,
    this.completedSteps = 5,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Row(
      children: List.generate(totalSteps, (index) {
        final isCompleted = index < completedSteps;
        final isCurrent = index == completedSteps;

        final Color segmentColor;
        if (isCompleted) {
          segmentColor = const Color(0xFF10B981); // Green completed
        } else if (isCurrent) {
          segmentColor = colors.primaryDark; // Purple active step
        } else {
          segmentColor = colors.isDark ? const Color(0xFF262626) : const Color(0xFFE9E4F2); // Inactive step
        }

        return Expanded(
          child: Container(
            margin: EdgeInsets.only(
              right: index < totalSteps - 1 ? 6.0 : 0.0,
            ),
            height: 4.5,
            decoration: BoxDecoration(
              color: segmentColor,
              borderRadius: BorderRadius.circular(999),
              boxShadow: isCurrent
                  ? [
                      BoxShadow(
                        color: colors.glowColor,
                        blurRadius: 8,
                      ),
                    ]
                  : null,
            ),
          ),
        );
      }),
    );
  }
}

