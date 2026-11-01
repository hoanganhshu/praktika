// lib/features/personalized_plan_ready/views/widgets/plan_progress_bar.dart
import 'package:flutter/material.dart';

/// Thanh tiến trình 6 đoạn màu xanh ngọc biểu thị các giai đoạn khảo sát đã hoàn tất
class PlanProgressBar extends StatelessWidget {
  final int totalSteps;

  const PlanProgressBar({
    super.key,
    this.totalSteps = 6,
  });

  @override
  Widget build(BuildContext context) {
    return Row(
      children: List.generate(totalSteps, (index) {
        return Expanded(
          child: Container(
            margin: EdgeInsets.only(
              right: index < totalSteps - 1 ? 8.0 : 0.0,
            ),
            height: 3.5,
            decoration: BoxDecoration(
              color: const Color(0xFF22C55E),
              borderRadius: BorderRadius.circular(999),
            ),
          ),
        );
      }),
    );
  }
}
