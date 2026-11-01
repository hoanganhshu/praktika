// lib/features/user_profile/views/widgets/profile_bottom_nav.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thanh điều hướng dưới cùng 4 tab cho màn hình Hồ sơ (với Tab Hồ sơ đang kích hoạt)
class ProfileBottomNav extends StatelessWidget {
  final int selectedIndex;
  final ValueChanged<int>? onTabSelected;

  const ProfileBottomNav({
    super.key,
    this.selectedIndex = 3, // Mặc định tab 3 (Hồ sơ)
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
      padding: const EdgeInsets.fromLTRB(16, 10, 16, 8),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceAround,
            children: [
              _buildNavItem(
                index: 0,
                icon: Icons.tv_rounded,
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
                icon: Icons.menu_book_rounded,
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
          const SizedBox(height: 12),
          // iOS / Android Home Indicator
          Center(
            child: Container(
              width: 112,
              height: 4,
              decoration: BoxDecoration(
                color: colors.homeIndicator,
                borderRadius: BorderRadius.circular(2),
              ),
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

    return GestureDetector(
      onTap: () => onTabSelected?.call(index),
      behavior: HitTestBehavior.opaque,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 2),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              icon,
              size: 22,
              color: color,
            ),
            const SizedBox(height: 4),
            Text(
              label,
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 11,
                fontWeight: isSelected ? FontWeight.w700 : FontWeight.w500,
                color: color,
                letterSpacing: -0.1,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
