import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/subscription_plan_model.dart';

/// Thẻ tùy chọn gói đăng ký với kiểu dáng chuẩn Stitch
class PlanCardWidget extends StatelessWidget {
  final SubscriptionPlan plan;
  final bool isSelected;
  final VoidCallback onTap;

  const PlanCardWidget({
    super.key,
    required this.plan,
    required this.isSelected,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    final hasPopularBadge = plan.popularBadgeText != null;

    final cardContent = Container(
      decoration: BoxDecoration(
        color: isSelected ? colors.cardSelected : colors.card,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: isSelected ? colors.primaryDark : colors.border,
          width: isSelected ? 2.0 : 1.0,
        ),
        boxShadow: isSelected ? colors.glowShadow : colors.cardShadow,
      ),
      padding: EdgeInsets.fromLTRB(14, hasPopularBadge ? 16 : 14, 14, 14),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          // Bên trái: Radio Indicator + Chi tiết gói
          Expanded(
            child: Row(
              children: [
                // Radio Circle Indicator
                _buildRadioIndicator(colors),

                const SizedBox(width: 14),

                // Tên gói & Giá tổng & Tiết kiệm %
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            plan.title,
                            style: TextStyle(
                              fontFamily: 'Segoe UI',
                              fontFamilyFallback: const ['Roboto', 'sans-serif'],
                              fontSize: 15,
                              fontWeight: FontWeight.w700,
                              color: colors.textPrimary,
                            ),
                          ),
                          const SizedBox(width: 8),
                          // Badge Tiết kiệm %
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 6,
                              vertical: 2,
                            ),
                            decoration: BoxDecoration(
                              color: colors.isDark ? const Color(0xFF2C1C45) : const Color(0xFFF1E8FF),
                              borderRadius: BorderRadius.circular(4),
                              border: Border.all(
                                color: colors.primaryLight,
                                width: 1,
                              ),
                            ),
                            child: Text(
                              plan.discountBadge,
                              style: TextStyle(
                                fontFamily: 'Segoe UI',
                                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                                fontSize: 10,
                                fontWeight: FontWeight.w700,
                                color: colors.primaryDark,
                                letterSpacing: 0.5,
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 4),
                      Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            plan.originalTotal,
                            style: TextStyle(
                              fontFamily: 'Segoe UI',
                              fontFamilyFallback: const ['Roboto', 'sans-serif'],
                              fontSize: 11,
                              fontWeight: FontWeight.w500,
                              color: colors.textSecondary,
                              decoration: TextDecoration.lineThrough,
                              decorationColor: colors.textSecondary,
                            ),
                          ),
                          const SizedBox(width: 5),
                          Text(
                            plan.discountedTotal,
                            style: TextStyle(
                              fontFamily: 'Segoe UI',
                              fontFamilyFallback: const ['Roboto', 'sans-serif'],
                              fontSize: 12,
                              fontWeight: isSelected
                                  ? FontWeight.w600
                                  : FontWeight.w500,
                              color: isSelected ? colors.primaryDark : colors.textPrimary,
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),

          // Bên phải: Giá mỗi ngày
          Column(
            crossAxisAlignment: CrossAxisAlignment.end,
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                plan.originalPerDay,
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: 11,
                  fontWeight: FontWeight.normal,
                  color: colors.textSecondary,
                  decoration: TextDecoration.lineThrough,
                  decorationColor: colors.textSecondary,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                plan.discountedPerDay,
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: isSelected ? 26 : 24,
                  fontWeight: FontWeight.w900,
                  color: colors.textPrimary,
                  letterSpacing: -0.5,
                  height: 1.0,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                'mỗi ngày',
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: 10,
                  fontWeight: FontWeight.w500,
                  color: colors.textSecondary,
                ),
              ),
            ],
          ),
        ],
      ),
    );

    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: hasPopularBadge
          ? Stack(
              clipBehavior: Clip.none,
              alignment: Alignment.topCenter,
              children: [
                Padding(
                  padding: const EdgeInsets.only(top: 10),
                  child: cardContent,
                ),
                Positioned(
                  top: 0,
                  child: Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 16,
                      vertical: 3,
                    ),
                    decoration: BoxDecoration(
                      gradient: colors.ctaGradient,
                      borderRadius: const BorderRadius.only(
                        topLeft: Radius.circular(10),
                        topRight: Radius.circular(10),
                      ),
                    ),
                    child: Text(
                      plan.popularBadgeText!,
                      style: const TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: ['Roboto', 'sans-serif'],
                        fontSize: 11,
                        fontWeight: FontWeight.w700,
                        color: Colors.white,
                        letterSpacing: 0.6,
                      ),
                    ),
                  ),
                ),
              ],
            )
          : cardContent,
    );
  }

  Widget _buildRadioIndicator(AppPalette colors) {
    if (isSelected) {
      return Container(
        width: 20,
        height: 20,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          color: colors.primaryDark,
          border: Border.all(color: colors.primaryDark, width: 2),
        ),
        child: const Center(
          child: Icon(
            Icons.check,
            size: 13,
            color: Colors.white,
          ),
        ),
      );
    }

    return Container(
      width: 20,
      height: 20,
      decoration: BoxDecoration(
        shape: BoxShape.circle,
        color: Colors.transparent,
        border: Border.all(
          color: colors.border,
          width: 2,
        ),
      ),
    );
  }
}
