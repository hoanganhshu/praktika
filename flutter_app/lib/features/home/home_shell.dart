import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../lesson/lesson_roadmap_screen.dart';
import '../practice/practice_screen.dart';
import '../premium/premium_screen.dart';
import '../profile/profile_screen.dart';
import '../vocabulary/vocabulary_screen.dart';

class HomeShell extends StatefulWidget {
  const HomeShell({
    required this.selectedTutor,
    required this.onChangeTutor,
    this.onSignOut,
    super.key,
  });

  final String selectedTutor;
  final VoidCallback onChangeTutor;
  final VoidCallback? onSignOut;

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _selectedIndex = 0;

  void _showUpgradeSheet() {
    Navigator.of(context)
        .push(MaterialPageRoute<void>(builder: (_) => const PremiumScreen()));
  }

  @override
  Widget build(BuildContext context) {
    final pages = [
      LessonRoadmapScreen(
        selectedTutor: widget.selectedTutor,
        onOpenUpgrade: _showUpgradeSheet,
        onOpenVocabulary: () => setState(() => _selectedIndex = 2),
      ),
      PracticeScreen(selectedTutor: widget.selectedTutor),
      const VocabularyScreen(),
      ProfileScreen(
        tutorId: widget.selectedTutor,
        onChangeTutor: widget.onChangeTutor,
        onSignOut: widget.onSignOut,
      ),
    ];

    return Scaffold(
      backgroundColor: MeliyaColors.pureBlack,
      body: IndexedStack(index: _selectedIndex, children: pages),
      bottomNavigationBar: Container(
        color: MeliyaColors.pureBlack,
        child: SafeArea(
          top: false,
          child: SizedBox(
            height: 64,
            child: Row(
              children: [
                _NavBarItem(
                  icon: Icons.school_outlined,
                  activeIcon: Icons.school_rounded,
                  label: 'Bài học',
                  selected: _selectedIndex == 0,
                  onTap: () => setState(() => _selectedIndex = 0),
                ),
                _NavBarItem(
                  icon: Icons.chat_bubble_outline_rounded,
                  activeIcon: Icons.chat_bubble_rounded,
                  label: 'Luyện tập',
                  selected: _selectedIndex == 1,
                  onTap: () => setState(() => _selectedIndex = 1),
                ),
                _NavBarItem(
                  icon: Icons.book_outlined,
                  activeIcon: Icons.book_rounded,
                  label: 'Từ điển',
                  selected: _selectedIndex == 2,
                  onTap: () => setState(() => _selectedIndex = 2),
                ),
                _NavBarItem(
                  icon: Icons.person_outline_rounded,
                  activeIcon: Icons.person_rounded,
                  label: 'Hồ sơ',
                  selected: _selectedIndex == 3,
                  onTap: () => setState(() => _selectedIndex = 3),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _NavBarItem extends StatelessWidget {
  const _NavBarItem({
    required this.icon,
    required this.activeIcon,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final IconData icon;
  final IconData activeIcon;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final color = selected ? MeliyaColors.lavender : const Color(0xFF7D7D88);
    return Expanded(
      child: InkWell(
        onTap: onTap,
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(selected ? activeIcon : icon, size: 24, color: color),
            const SizedBox(height: 4),
            Text(
              label,
              style: TextStyle(
                fontSize: 11.5,
                fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
                color: color,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
