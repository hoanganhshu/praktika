// lib/features/vocabulary_test_result/views/widgets/all_green_progress_bar.dart
import 'package:flutter/material.dart';

/// Thanh tiến trình 6 đoạn xanh ngọc toàn bộ biểu thị đã hoàn thành bài test
class AllGreenProgressBar extends StatelessWidget {
  final int totalSteps;

  const AllGreenProgressBar({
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
              right: index < totalSteps - 1 ? 6.0 : 0.0,
            ),
            height: 4.0,
            decoration: BoxDecoration(
              color: const Color(0xFF22C55E),
              borderRadius: BorderRadius.circular(999),
              boxShadow: const [
                BoxShadow(
                  color: Color(0x6622C55E),
                  blurRadius: 6,
                  spreadRadius: 0,
                ),
              ],
            ),
          ),
        );
      }),
    );
  }
}
