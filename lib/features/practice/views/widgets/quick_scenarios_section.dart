// lib/features/practice/views/widgets/quick_scenarios_section.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/practice_model.dart';

/// Mục Tình huống nhanh gồm tiêu đề và 2 hàng nút dạng pill
class QuickScenariosSection extends StatelessWidget {
  final List<List<QuickScenario>> scenarioRows;
  final void Function(QuickScenario scenario)? onSelect;

  const QuickScenariosSection({
    super.key,
    required this.scenarioRows,
    this.onSelect,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 28, 20, 0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Tiêu đề phần
          Text(
            'Tình huống nhanh',
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 20,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              letterSpacing: -0.4,
            ),
          ),
          const SizedBox(height: 14),

          // Các hàng tình huống cuộn ngang
          for (int rowIndex = 0; rowIndex < scenarioRows.length; rowIndex++) ...[
            if (rowIndex > 0) const SizedBox(height: 8),
            SingleChildScrollView(
              scrollDirection: Axis.horizontal,
              physics: const BouncingScrollPhysics(),
              child: Row(
                children: [
                  for (final scenario in scenarioRows[rowIndex]) ...[
                    GestureDetector(
                      onTap: () => onSelect?.call(scenario),
                      child: Container(
                        margin: const EdgeInsets.only(right: 10),
                        padding: const EdgeInsets.symmetric(
                          horizontal: 16,
                          vertical: 10,
                        ),
                        decoration: BoxDecoration(
                          color: colors.secondaryBackground,
                          borderRadius: BorderRadius.circular(999),
                          border: Border.all(
                            color: colors.border,
                            width: 1,
                          ),
                          boxShadow: colors.cardShadow,
                        ),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            scenario.iconWidget,
                            const SizedBox(width: 8),
                            Text(
                              scenario.title,
                              style: TextStyle(
                                fontFamily: 'Segoe UI',
                                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                                fontSize: 14,
                                fontWeight: FontWeight.w600,
                                color: colors.textPrimary,
                                letterSpacing: -0.1,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ],
        ],
      ),
    );
  }
}
