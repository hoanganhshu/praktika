// lib/features/user_profile/views/widgets/share_praktika_card_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thẻ Chia sẻ Praktika (Mời bạn bè)
class SharePraktikaCardWidget extends StatelessWidget {
  final VoidCallback? onInviteFriends;

  const SharePraktikaCardWidget({
    super.key,
    this.onInviteFriends,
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
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          // Bên trái: Avatar tím mặt cười + Tim đỏ + Văn bản
          Row(
            children: [
              // Avatar tím lavender #A875F5 kèm tim đỏ và glow nhẹ
              Stack(
                clipBehavior: Clip.none,
                children: [
                  Container(
                    width: 44,
                    height: 44,
                    decoration: BoxDecoration(
                      color: colors.primary,
                      shape: BoxShape.circle,
                      boxShadow: colors.glowShadow,
                    ),
                    child: Center(
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          const Row(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              _EyeDot(),
                              SizedBox(width: 6),
                              _EyeDot(),
                            ],
                          ),
                          const SizedBox(height: 3),
                          Container(
                            width: 10,
                            height: 4,
                            decoration: const BoxDecoration(
                              border: Border(
                                bottom: BorderSide(
                                  color: Color(0xFF301659),
                                  width: 2,
                                ),
                              ),
                              borderRadius:
                                  BorderRadius.all(Radius.circular(4)),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                  const Positioned(
                    bottom: -2,
                    right: -2,
                    child: Text(
                      '❤️',
                      style: TextStyle(fontSize: 12),
                    ),
                  ),
                ],
              ),
              const SizedBox(width: 14),

              // Tiêu đề & mô tả
              Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    'Chia sẻ Praktika',
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: const ['Roboto', 'sans-serif'],
                      fontSize: 15,
                      fontWeight: FontWeight.w700,
                      color: colors.textPrimary,
                      letterSpacing: -0.2,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    'Học cùng nhau',
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: const ['Roboto', 'sans-serif'],
                      fontSize: 12,
                      fontWeight: FontWeight.normal,
                      color: colors.textSecondary,
                    ),
                  ),
                ],
              ),
            ],
          ),

          // Nút bấm Mời bạn bè với gradient 135 độ và glow nhẹ
          Container(
            decoration: BoxDecoration(
              gradient: colors.ctaGradient,
              borderRadius: BorderRadius.circular(999),
              boxShadow: colors.glowShadow,
            ),
            child: Material(
              color: Colors.transparent,
              borderRadius: BorderRadius.circular(999),
              child: InkWell(
                borderRadius: BorderRadius.circular(999),
                onTap: onInviteFriends,
                child: const Padding(
                  padding: EdgeInsets.symmetric(horizontal: 16, vertical: 10),
                  child: Text(
                    'Mời bạn bè',
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: ['Roboto', 'sans-serif'],
                      color: Colors.white,
                      fontSize: 12,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _EyeDot extends StatelessWidget {
  const _EyeDot();

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 4,
      height: 4,
      decoration: const BoxDecoration(
        color: Color(0xFF301659),
        shape: BoxShape.circle,
      ),
    );
  }
}
