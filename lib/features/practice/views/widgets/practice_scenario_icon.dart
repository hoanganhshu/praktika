// lib/features/practice/views/widgets/practice_scenario_icon.dart
import 'package:flutter/material.dart';

/// Icon vector chuẩn cho các tình huống nhanh trên màn hình Thực hành
class PracticeScenarioIcon extends StatelessWidget {
  final String type;
  final Color baseColor;

  const PracticeScenarioIcon({
    super.key,
    required this.type,
    this.baseColor = const Color(0xFF8B5CF6),
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 26,
      height: 26,
      decoration: BoxDecoration(
        color: baseColor.withValues(alpha: 0.15),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(
          color: baseColor.withValues(alpha: 0.35),
          width: 1.0,
        ),
      ),
      child: Center(
        child: _buildIconContent(),
      ),
    );
  }

  Widget _buildIconContent() {
    switch (type) {
      case 'visa':
        return Icon(
          Icons.badge_rounded,
          size: 15,
          color: baseColor,
        );
      case 'document':
        return Icon(
          Icons.description_rounded,
          size: 15,
          color: baseColor,
        );
      case 'booking_test':
        return Icon(
          Icons.assignment_turned_in_rounded,
          size: 15,
          color: baseColor,
        );
      case 'job_interview':
        return Icon(
          Icons.work_rounded,
          size: 15,
          color: baseColor,
        );
      case 'roleplay_masks':
        return Icon(
          Icons.theater_comedy_rounded,
          size: 28,
          color: const Color(0xFFF59E0B),
        );
      default:
        return Icon(
          Icons.auto_awesome_rounded,
          size: 15,
          color: baseColor,
        );
    }
  }
}
