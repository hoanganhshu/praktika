// lib/features/user_profile/views/widgets/streak_card_widget.dart
import 'dart:math' as math;
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/user_profile_model.dart';

/// Thẻ Đường nét (Streak Card) theo dõi chuỗi ngày học trong tuần
class StreakCardWidget extends StatelessWidget {
  final List<DayStreakItem> weekDays;
  final int currentStreak;
  final int bestStreak;

  const StreakCardWidget({
    super.key,
    required this.weekDays,
    required this.currentStreak,
    required this.bestStreak,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(24),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
        boxShadow: colors.cardShadow,
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Tiêu đề: Đường nét + icon cây bút
          Row(
            children: [
              Text(
                'Đường nét',
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: 16,
                  fontWeight: FontWeight.w700,
                  color: colors.textPrimary,
                  letterSpacing: -0.3,
                ),
              ),
              const SizedBox(width: 6),
              Transform.rotate(
                angle: -12 * math.pi / 180,
                child: Icon(
                  Icons.edit_rounded,
                  size: 14,
                  color: colors.textSecondary,
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),

          // 7 Nút tròn tương ứng các ngày trong tuần
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: weekDays.map((day) {
              final isActive = day.isCurrentDay;

              return Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Container(
                    width: 32,
                    height: 32,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: isActive
                          ? const Color(0x33FF9900)
                          : colors.secondaryBackground,
                      border: Border.all(
                        color: isActive
                            ? const Color(0xFFFF9900)
                            : colors.border,
                        width: 1,
                      ),
                    ),
                    child: Center(
                      child: isActive
                          ? const Icon(
                              Icons.local_fire_department_rounded,
                              color: Color(0xFFFF9900),
                              size: 18,
                            )
                          : const SizedBox.shrink(),
                    ),
                  ),
                  const SizedBox(height: 6),
                  Text(
                    day.dayLabel,
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: const ['Roboto', 'sans-serif'],
                      fontSize: 12,
                      fontWeight:
                          isActive ? FontWeight.w700 : FontWeight.w600,
                      color: isActive
                          ? const Color(0xFFFF9900)
                          : colors.textSecondary,
                    ),
                  ),
                ],
              );
            }).toList(),
          ),
          const SizedBox(height: 16),

          // Đường kẻ mờ ngang ngăn cách
          Divider(
            color: colors.border,
            height: 1,
            thickness: 1,
          ),
          const SizedBox(height: 12),

          // Thống kê chuỗi ngày: Chuỗi hiện tại vs Kỷ lục tốt nhất
          Row(
            children: [
              // Chuỗi hiện tại
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'CHUỖI HIỆN TẠI',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 11,
                        fontWeight: FontWeight.w700,
                        color: colors.textSecondary,
                        letterSpacing: 0.8,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        const Icon(
                          Icons.local_fire_department_rounded,
                          color: Color(0xFFFF9900),
                          size: 18,
                        ),
                        const SizedBox(width: 4),
                        Text(
                          '$currentStreak ngày',
                          style: TextStyle(
                            fontFamily: 'Segoe UI',
                            fontFamilyFallback: const ['Roboto', 'sans-serif'],
                            fontSize: 16,
                            fontWeight: FontWeight.w700,
                            color: colors.textPrimary,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),

              // Kỷ lục tốt nhất
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'KỶ LỤC TỐT NHẤT',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 11,
                        fontWeight: FontWeight.w700,
                        color: colors.textSecondary,
                        letterSpacing: 0.8,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        const Icon(
                          Icons.local_fire_department_rounded,
                          color: Color(0xFFFF9900),
                          size: 18,
                        ),
                        const SizedBox(width: 4),
                        Text(
                          '$bestStreak ngày',
                          style: TextStyle(
                            fontFamily: 'Segoe UI',
                            fontFamilyFallback: const ['Roboto', 'sans-serif'],
                            fontSize: 16,
                            fontWeight: FontWeight.w700,
                            color: colors.textPrimary,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
