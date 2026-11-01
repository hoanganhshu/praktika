// lib/features/tutor_selection/views/widgets/tutor_card.dart
import 'dart:io';
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/tutor_item.dart';

/// Thẻ hiển thị thông tin gia sư AI theo chuẩn thiết kế Stitch
class TutorCard extends StatelessWidget {
  final TutorItem item;
  final bool isSelected;
  final VoidCallback onTap;

  const TutorCard({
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
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: isSelected ? colors.cardSelected : colors.card,
            borderRadius: BorderRadius.circular(16),
            border: Border.all(
              color: isSelected ? colors.primaryDark : colors.border,
              width: isSelected ? 2 : 1,
            ),
            boxShadow: isSelected ? colors.glowShadow : colors.cardShadow,
          ),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Avatar gia sư 80x80 bo tròn góc 16
              Container(
                width: 80,
                height: 80,
                decoration: BoxDecoration(
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(
                    color: colors.border,
                    width: 1,
                  ),
                ),
                child: ClipRRect(
                  borderRadius: BorderRadius.circular(15),
                  child: _buildAvatarImage(),
                ),
              ),
              const SizedBox(width: 14),

              // Thông tin gia sư
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    // Hàng Tên gia sư & Badge 'Mới'
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      crossAxisAlignment: CrossAxisAlignment.center,
                      children: [
                        Text(
                          item.name,
                          style: TextStyle(
                            fontFamily: 'Segoe UI',
                            fontFamilyFallback: const ['Roboto', 'sans-serif'],
                            fontSize: 16,
                            fontWeight: FontWeight.w700,
                            color: colors.textPrimary,
                            letterSpacing: 0.2,
                          ),
                        ),
                        if (item.badge != null)
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 8,
                              vertical: 2,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFFEF4444),
                              borderRadius: BorderRadius.circular(999),
                            ),
                            child: Text(
                              item.badge!,
                              style: const TextStyle(
                                fontFamily: 'Segoe UI',
                                fontFamilyFallback: ['Roboto', 'sans-serif'],
                                fontSize: 10,
                                fontWeight: FontWeight.w700,
                                color: Colors.white,
                              ),
                            ),
                          ),
                      ],
                    ),
                    const SizedBox(height: 3),

                    // Hàng Giọng nói / Accent
                    Row(
                      children: [
                        Icon(
                          Icons.volume_up_rounded,
                          size: 14,
                          color: colors.textSecondary,
                        ),
                        const SizedBox(width: 4),
                        Text(
                          item.accent,
                          style: TextStyle(
                            fontFamily: 'Segoe UI',
                            fontFamilyFallback: const ['Roboto', 'sans-serif'],
                            fontSize: 12,
                            fontWeight: FontWeight.w500,
                            color: colors.textSecondary,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),

                    // Danh sách Personality Tags
                    Wrap(
                      spacing: 6,
                      runSpacing: 4,
                      children: item.tags.map((tag) {
                        return Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 8,
                            vertical: 2,
                          ),
                          decoration: BoxDecoration(
                            color: colors.isDark ? const Color(0xFF252830) : const Color(0xFFF1E8FF),
                            borderRadius: BorderRadius.circular(6),
                          ),
                          child: Text(
                            tag,
                            style: TextStyle(
                              fontFamily: 'Segoe UI',
                              fontFamilyFallback: const ['Roboto', 'sans-serif'],
                              fontSize: 11,
                              fontWeight: FontWeight.w500,
                              color: colors.isDark ? const Color(0xFFD4D4D4) : colors.primaryDark,
                            ),
                          ),
                        );
                      }).toList(),
                    ),
                    const SizedBox(height: 7),

                    // Badge tính năng "Teaches in your native language"
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 10,
                        vertical: 2.5,
                      ),
                      decoration: BoxDecoration(
                        color: colors.isDark ? const Color(0xFF23262F) : colors.cardSelected,
                        borderRadius: BorderRadius.circular(999),
                        border: Border.all(
                          color: colors.border,
                          width: 0.8,
                        ),
                      ),
                      child: Text(
                        item.featureBadge,
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 10,
                          fontWeight: FontWeight.w400,
                          color: colors.textSecondary,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildAvatarImage() {
    if (item.avatarBytes != null) {
      return Image.memory(
        item.avatarBytes!,
        width: 80,
        height: 80,
        fit: BoxFit.cover,
      );
    }
    final file = File(item.avatarAsset);
    if (file.existsSync()) {
      return Image.file(
        file,
        width: 80,
        height: 80,
        fit: BoxFit.cover,
      );
    }
    return Image.asset(
      item.avatarAsset,
      width: 80,
      height: 80,
      fit: BoxFit.cover,
      errorBuilder: (context, error, stackTrace) =>
          Container(color: const Color(0xFF262626)),
    );
  }
}
