// lib/features/practice/views/widgets/practice_bottom_nav.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thanh điều hướng dưới cùng 4 tab chuẩn Stitch
class PracticeBottomNav extends StatelessWidget {
  final int selectedIndex;
  final ValueChanged<int>? onTabSelected;

  const PracticeBottomNav({
    super.key,
    this.selectedIndex = 1,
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
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: [
          _buildNavItem(
            context: context,
            index: 0,
            icon: Icons.tv_rounded,
            label: 'Bài học',
            colors: colors,
          ),
          _buildNavItem(
            context: context,
            index: 1,
            icon: Icons.chat_bubble_rounded,
            label: 'Luyện tập',
            colors: colors,
          ),
          _buildNavItem(
            context: context,
            index: 2,
            icon: Icons.menu_book_rounded,
            label: 'Từ điển',
            colors: colors,
          ),
          _buildNavItem(
            context: context,
            index: 3,
            icon: Icons.person_rounded,
            label: 'Hồ sơ',
            colors: colors,
          ),
        ],
      ),
    );
  }

  Widget _buildNavItem({
    required BuildContext context,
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
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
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
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 11,
                fontWeight: isSelected ? FontWeight.w700 : FontWeight.w500,
                color: color,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
