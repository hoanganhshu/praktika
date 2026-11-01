import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Huy hiệu bảo mật màu xanh lá "Thanh toán an toàn và bảo mật"
class SecurityBadgeWidget extends StatelessWidget {
  const SecurityBadgeWidget({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      decoration: BoxDecoration(
        color: colors.isDark ? const Color(0xFF09261B) : const Color(0xFFF0FDF4),
        borderRadius: BorderRadius.circular(999),
        border: Border.all(
          color: const Color(0x4D10B981),
          width: 1,
        ),
      ),
      child: const Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(
            Icons.verified_user_rounded,
            size: 14,
            color: Color(0xFF10B981),
          ),
          SizedBox(width: 6),
          Text(
            'Thanh toán an toàn và bảo mật',
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: ['Roboto', 'sans-serif'],
              fontSize: 12,
              fontWeight: FontWeight.w600,
              color: Color(0xFF10B981),
            ),
          ),
        ],
      ),
    );
  }
}
