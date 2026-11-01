// lib/features/upcoming_event/views/widgets/event_option_card.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/event_option.dart';
import 'event_vector_icon_widget.dart';

/// Thẻ lựa chọn sự kiện sắp tới chuẩn thiết kế Stitch
class EventOptionCard extends StatelessWidget {
  final EventOption option;
  final bool isSelected;
  final VoidCallback onTap;

  const EventOptionCard({
    super.key,
    required this.option,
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
          height: 58,
          padding: const EdgeInsets.symmetric(horizontal: 16),
          decoration: BoxDecoration(
            color: isSelected ? colors.cardSelected : colors.card,
            borderRadius: BorderRadius.circular(16),
            border: Border.all(
              color: isSelected ? colors.primaryDark : colors.border,
              width: isSelected ? 2 : 1,
            ),
            boxShadow: isSelected
                ? [
                    BoxShadow(
                      color: colors.glowColor,
                      blurRadius: 15,
                    ),
                  ]
                : colors.cardShadow,
          ),
          child: Row(
            children: [
              // Icon vector đại diện sự kiện
              EventVectorIconWidget(
                id: option.id,
                isSelected: isSelected,
              ),
              const SizedBox(width: 14),

              // Tiêu đề sự kiện
              Expanded(
                child: Text(
                  option.title,
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: const ['Roboto', 'sans-serif'],
                    fontSize: 15,
                    fontWeight: isSelected ? FontWeight.w700 : FontWeight.w500,
                    color: isSelected
                        ? (colors.isDark ? Colors.white : colors.primaryDark)
                        : colors.textPrimary,
                  ),
                ),
              ),

              // Vòng tròn checkmark khi được chọn
              if (isSelected)
                Container(
                  width: 20,
                  height: 20,
                  decoration: BoxDecoration(
                    color: colors.primaryDark,
                    shape: BoxShape.circle,
                  ),
                  child: const Center(
                    child: Icon(
                      Icons.check,
                      size: 13,
                      color: Colors.white,
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

