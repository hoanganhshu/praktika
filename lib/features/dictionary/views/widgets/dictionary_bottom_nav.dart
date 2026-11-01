// lib/features/dictionary/views/widgets/dictionary_bottom_nav.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thanh điều hướng đáy 4 tab cho màn hình Từ điển (Tab Từ điển đang active)
/// kèm thanh phím điều hướng hệ thống (Android System Bar)
class DictionaryBottomNav extends StatelessWidget {
  final int selectedIndex;
  final ValueChanged<int>? onTabSelected;

  const DictionaryBottomNav({
    super.key,
    this.selectedIndex = 2, // Mặc định tab 2 (Từ điển)
    this.onTabSelected,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      decoration: BoxDecoration(
        color: colors.navBackground,
        border: Border(
          top: BorderSide(
            color: colors.navBorder,
            width: 1,
          ),
        ),
      ),
      padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          // 4 Tab điều hướng
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceAround,
            children: [
              _buildNavItem(
                index: 0,
                icon: Icons.school_rounded,
                label: 'Bài học',
                colors: colors,
              ),
              _buildNavItem(
                index: 1,
                icon: Icons.chat_bubble_rounded,
                label: 'Luyện tập',
                colors: colors,
              ),
              _buildNavItem(
                index: 2,
                icon: Icons.bookmark_rounded,
                label: 'Từ điển',
                colors: colors,
              ),
              _buildNavItem(
                index: 3,
                icon: Icons.person_rounded,
                label: 'Hồ sơ',
                colors: colors,
              ),
            ],
          ),
          const SizedBox(height: 10),

          // Android System Navigation Bar (Back, Home, Recents)
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 4),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                // Nút hình vuông (Back)
                Container(
                  width: 14,
                  height: 14,
                  decoration: BoxDecoration(
                    border: Border.all(
                      color: colors.homeIndicator,
                      width: 2,
                    ),
                    borderRadius: BorderRadius.circular(2),
                  ),
                ),
                const SizedBox(width: 48),
                // Nút hình tròn (Home)
                Container(
                  width: 16,
                  height: 16,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    border: Border.all(
                      color: colors.homeIndicator,
                      width: 2,
                    ),
                  ),
                ),
                const SizedBox(width: 48),
                // Nút hình tam giác quay trái (Recents)
                CustomPaint(
                  size: const Size(12, 12),
                  painter: _TrianglePainter(color: colors.homeIndicator),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildNavItem({
    required int index,
    required IconData icon,
    required String label,
    required AppPalette colors,
  }) {
    final isSelected = selectedIndex == index;
    final color = isSelected ? colors.primary : colors.navUnselected;

    return Expanded(
      child: GestureDetector(
        onTap: () => onTabSelected?.call(index),
        behavior: HitTestBehavior.opaque,
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 4),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(
                icon,
                size: 24,
                color: color,
              ),
              const SizedBox(height: 4),
              Text(
                label,
                style: TextStyle(
                  fontFamily: 'Inter',
                  fontFamilyFallback: const ['Segoe UI', 'Roboto', 'sans-serif'],
                  fontSize: 11,
                  fontWeight: isSelected ? FontWeight.w600 : FontWeight.w500,
                  color: color,
                  letterSpacing: -0.1,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// CustomPainter vẽ biểu tượng tam giác quay sang trái cho nút điều hướng Android
class _TrianglePainter extends CustomPainter {
  final Color color;

  const _TrianglePainter({this.color = const Color(0x99FFFFFF)});

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.fill;

    final path = Path()
      ..moveTo(size.width, 0)
      ..lineTo(0, size.height / 2)
      ..lineTo(size.width, size.height)
      ..close();

    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(covariant _TrianglePainter oldDelegate) =>
      oldDelegate.color != color;
}
