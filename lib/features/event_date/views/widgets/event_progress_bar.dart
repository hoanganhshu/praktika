// lib/features/event_date/views/widgets/event_progress_bar.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thanh tiến trình phân đoạn 6 bước với hiệu ứng glow ở bước active
class EventProgressBar extends StatelessWidget {
  final int totalSteps;
  final int completedSteps;
  final int currentStep;

  const EventProgressBar({
    super.key,
    this.totalSteps = 6,
    this.completedSteps = 4,
    this.currentStep = 4, // 0-indexed: index 4 là bước 5
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Row(
      children: List.generate(totalSteps, (index) {
        final isCompleted = index < currentStep;
        final isCurrent = index == currentStep;

        final Color segmentColor;
        List<BoxShadow>? shadows;

        if (isCompleted) {
          segmentColor = const Color(0xFF10B981); // Emerald green
        } else if (isCurrent) {
          segmentColor = colors.primaryDark; // Purple active
          shadows = [
            BoxShadow(
              color: colors.glowColor,
              blurRadius: 8,
              spreadRadius: 0,
            ),
          ];
        } else {
          segmentColor = colors.isDark ? const Color(0xFF262626) : const Color(0xFFE9E4F2); // Inactive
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
              boxShadow: shadows,
            ),
          ),
        );
      }),
    );
  }
}

