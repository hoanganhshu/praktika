// lib/features/personal_interests/views/widgets/interest_card.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/interest_item.dart';

/// Thẻ hiển thị một sở thích cá nhân có thể tương tác chọn/bỏ chọn
class InterestCard extends StatelessWidget {
  final InterestItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const InterestCard({
    super.key,
    required this.item,
    required this.isSelected,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(16),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 180),
          curve: const Cubic(0.4, 0.0, 0.2, 1.0),
          height: 52,
          padding: const EdgeInsets.symmetric(horizontal: 16),
          decoration: BoxDecoration(
            color: isSelected ? colors.cardSelected : colors.card,
            borderRadius: BorderRadius.circular(16),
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
          child: Row(
            children: [
              // Icon Badge đại diện sở thích
              Container(
                width: 34,
                height: 34,
                decoration: BoxDecoration(
                  color: isSelected
                      ? (colors.isDark ? const Color(0xFF2E2445) : const Color(0xFFF1E8FF))
                      : (colors.isDark ? const Color(0xFF1E1A2C) : const Color(0xFFFAF7FF)),
                  borderRadius: BorderRadius.circular(10),
                  border: Border.all(
                    color: isSelected ? colors.primaryDark.withValues(alpha: 0.6) : colors.border,
                    width: 1.0,
                  ),
                ),
                child: Center(
                  child: Text(
                    item.emoji,
                    style: const TextStyle(
                      fontFamily: 'Segoe UI Emoji',
                      fontFamilyFallback: [
                        'Segoe UI Emoji',
                        'Apple Color Emoji',
                        'Noto Color Emoji',
                        'sans-serif',
                      ],
                      fontSize: 17,
                    ),
                  ),
                ),
              ),
              const SizedBox(width: 12),

              // Tên sở thích
              Expanded(
                child: Text(
                  item.name,
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: const ['Roboto', 'sans-serif'],
                    fontSize: 14,
                    fontWeight: isSelected ? FontWeight.w700 : FontWeight.w500,
                    color: isSelected
                        ? (colors.isDark ? Colors.white : colors.primaryDark)
                        : colors.textPrimary,
                  ),
                ),
              ),

              // Dấu checkmark khi được chọn
              if (isSelected)
                Icon(
                  Icons.check,
                  size: 16,
                  color: colors.primaryDark,
                ),
            ],
          ),
        ),
      ),
    );
  }
}

