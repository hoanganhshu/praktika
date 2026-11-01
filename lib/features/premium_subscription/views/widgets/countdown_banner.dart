import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Dải đếm ngược thời gian ưu đãi trên đầu trang kèm nút đóng
class CountdownBanner extends StatelessWidget {
  final String countdownText;
  final VoidCallback? onClose;

  const CountdownBanner({
    super.key,
    required this.countdownText,
    this.onClose,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      decoration: BoxDecoration(
        color: colors.isDark ? const Color(0xFF191526) : const Color(0xFFFAF8FF),
        border: Border(
          bottom: BorderSide(
            color: colors.border,
            width: 1,
          ),
        ),
      ),
      child: Stack(
        alignment: Alignment.center,
        children: [
          // Nút Đóng (X) căn trái
          Positioned(
            left: 0,
            child: GestureDetector(
              onTap: onClose,
              behavior: HitTestBehavior.opaque,
              child: Padding(
                padding: const EdgeInsets.all(2.0),
                child: Icon(
                  Icons.close,
                  size: 16,
                  color: colors.textSecondary,
                ),
              ),
            ),
          ),

          // Nội dung đếm ngược căn giữa
          Row(
            mainAxisSize: MainAxisSize.min,
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Text(
                '50% ưu đãi dành riêng trong: ',
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: 13,
                  fontWeight: FontWeight.w500,
                  color: colors.textSecondary,
                ),
              ),
              Text(
                countdownText,
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: 13,
                  fontWeight: FontWeight.w700,
                  color: colors.primaryDark,
                  letterSpacing: 0.5,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
