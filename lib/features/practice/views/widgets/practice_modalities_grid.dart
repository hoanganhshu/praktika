// lib/features/practice/views/widgets/practice_modalities_grid.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/practice_model.dart';

/// Lưới 4 hình thức luyện tập cốt lõi (Thảo luận, Nhập vai, Tranh luận, Phỏng vấn)
class PracticeModalitiesGrid extends StatelessWidget {
  final List<PracticeModality> modalities;
  final void Function(PracticeModality modality)? onSelect;

  const PracticeModalitiesGrid({
    super.key,
    required this.modalities,
    this.onSelect,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: modalities.map((modality) {
          // Màu nền và viền thích ứng theo theme
          Color bgColor;
          Color borderColor;

          if (colors.isDark) {
            bgColor = modality.backgroundColor;
            borderColor = modality.borderColor;
          } else {
            // Theme Light: pastel tints trang nhã, tương phản cao, sạch và sáng
            switch (modality.id) {
              case 'discussion':
                bgColor = const Color(0xFFF6F0FE);
                borderColor = const Color(0xFFE9D8FD);
                break;
              case 'roleplay':
                bgColor = const Color(0xFFFFF7ED);
                borderColor = const Color(0xFFFED7AA);
                break;
              case 'debate':
                bgColor = const Color(0xFFFEF2F2);
                borderColor = const Color(0xFFFECACA);
                break;
              case 'interview':
                bgColor = const Color(0xFFF0F9FF);
                borderColor = const Color(0xFFBAE6FD);
                break;
              default:
                bgColor = colors.secondaryBackground;
                borderColor = colors.border;
            }
          }

          return Expanded(
            child: GestureDetector(
              onTap: () => onSelect?.call(modality),
              behavior: HitTestBehavior.opaque,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  // Khối Icon bo góc 22px
                  Container(
                    width: 64,
                    height: 64,
                    decoration: BoxDecoration(
                      color: bgColor,
                      borderRadius: BorderRadius.circular(22),
                      border: Border.all(
                        color: borderColor,
                        width: 1.0,
                      ),
                      boxShadow: colors.cardShadow,
                    ),
                    child: Center(
                      child: modality.iconWidget,
                    ),
                  ),
                  const SizedBox(height: 8),
                  // Nhãn tên hình thức
                  Text(
                    modality.title,
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: const ['Roboto', 'sans-serif'],
                      fontSize: 12,
                      fontWeight: FontWeight.w600,
                      color: colors.textPrimary,
                      letterSpacing: -0.2,
                    ),
                  ),
                ],
              ),
            ),
          );
        }).toList(),
      ),
    );
  }
}
