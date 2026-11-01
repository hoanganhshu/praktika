// lib/features/user_profile/views/widgets/user_header_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Khối Header đầu trang Hồ sơ người dùng gồm avatar ngộ nghĩnh, tên, email và nút Cài đặt
class UserHeaderWidget extends StatelessWidget {
  final String userName;
  final String email;
  final VoidCallback? onSettingsTap;

  const UserHeaderWidget({
    super.key,
    required this.userName,
    required this.email,
    this.onSettingsTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          // Bên trái: Avatar + Tên + Email
          Row(
            children: [
              // Avatar tròn màu tím lavender #A875F5 với glow nhẹ rgba(168,117,245,0.22)
              Container(
                width: 48,
                height: 48,
                decoration: BoxDecoration(
                  color: colors.primary,
                  shape: BoxShape.circle,
                  boxShadow: colors.glowShadow,
                ),
                child: Center(
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      // Hai mắt chấm tròn
                      const Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          _EyeDot(),
                          SizedBox(width: 8),
                          _EyeDot(),
                        ],
                      ),
                      const SizedBox(height: 4),
                      // Miệng cười cung tròn
                      Container(
                        width: 14,
                        height: 6,
                        decoration: const BoxDecoration(
                          border: Border(
                            bottom: BorderSide(
                              color: Color(0xFF36195E),
                              width: 2.2,
                            ),
                          ),
                          borderRadius: BorderRadius.all(Radius.circular(6)),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(width: 14),

              // Thông tin tên & email
              Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    userName,
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: const ['Roboto', 'sans-serif'],
                      fontSize: 18,
                      fontWeight: FontWeight.w700,
                      color: colors.textPrimary,
                      letterSpacing: -0.3,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    email,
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

          // Bên phải: Nút tròn Cài đặt (Gear icon)
          GestureDetector(
            onTap: onSettingsTap,
            child: Container(
              width: 40,
              height: 40,
              decoration: BoxDecoration(
                color: colors.card,
                shape: BoxShape.circle,
                border: Border.all(
                  color: colors.border,
                  width: 1,
                ),
                boxShadow: colors.cardShadow,
              ),
              child: Center(
                child: Icon(
                  Icons.settings_rounded,
                  size: 20,
                  color: colors.textPrimary,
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
      width: 5,
      height: 5,
      decoration: const BoxDecoration(
        color: Color(0xFF36195E),
        shape: BoxShape.circle,
      ),
    );
  }
}
