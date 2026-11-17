import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../lesson/lesson_roadmap_screen.dart';
import '../tutors/tutor_selection_screen.dart';

class HomeShell extends StatefulWidget {
  const HomeShell({
    required this.selectedTutor,
    required this.onChangeTutor,
    super.key,
  });
  final String selectedTutor;
  final VoidCallback onChangeTutor;

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int index = 0;

  @override
  Widget build(BuildContext context) {
    final pages = [
      const LessonRoadmapScreen(),
      const _Placeholder(Icons.chat_bubble, 'Practice'),
      const _Placeholder(Icons.menu_book, 'Vocabulary'),
      _Profile(
        tutorId: widget.selectedTutor,
        onChangeTutor: widget.onChangeTutor,
      ),
    ];
    return Scaffold(
      body: IndexedStack(index: index, children: pages),
      bottomNavigationBar: Container(
        decoration: const BoxDecoration(
          color: Colors.black,
          border: Border(
            top: BorderSide(color: MeliyaColors.border, width: .5),
          ),
        ),
        child: SafeArea(
          top: false,
          child: NavigationBar(
            height: 66,
            backgroundColor: Colors.black,
            indicatorColor: Colors.transparent,
            selectedIndex: index,
            onDestinationSelected: (value) => setState(() => index = value),
            destinations: const [
              NavigationDestination(
                icon: Icon(Icons.school_outlined),
                selectedIcon: Icon(Icons.school),
                label: 'Lessons',
              ),
              NavigationDestination(
                icon: Icon(Icons.chat_bubble_outline),
                selectedIcon: Icon(Icons.chat_bubble),
                label: 'Practice',
              ),
              NavigationDestination(
                icon: Icon(Icons.menu_book_outlined),
                selectedIcon: Icon(Icons.menu_book),
                label: 'Vocabulary',
              ),
              NavigationDestination(
                icon: Icon(Icons.person_outline),
                selectedIcon: Icon(Icons.person),
                label: 'Profile',
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _Placeholder extends StatelessWidget {
  const _Placeholder(this.icon, this.title);
  final IconData icon;
  final String title;
  @override
  Widget build(BuildContext context) => Center(
    child: Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, size: 44, color: MeliyaColors.lavender),
        const SizedBox(height: 12),
        Text(title, style: Theme.of(context).textTheme.titleLarge),
      ],
    ),
  );
}

class _Profile extends StatelessWidget {
  const _Profile({required this.tutorId, required this.onChangeTutor});
  final String tutorId;
  final VoidCallback onChangeTutor;
  @override
  Widget build(BuildContext context) => SafeArea(
    child: Padding(
      padding: const EdgeInsets.all(20),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('Profile', style: Theme.of(context).textTheme.titleLarge),
          const SizedBox(height: 24),
          ListTile(
            contentPadding: const EdgeInsets.all(12),
            tileColor: MeliyaColors.card,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(18),
            ),
            leading: ClipOval(
              child: Image.asset(
                tutorId == 'stella' ? Tutors.stella.image : Tutors.leo.image,
                width: 52,
                height: 52,
                fit: BoxFit.cover,
              ),
            ),
            title: Text(tutorId == 'stella' ? 'Stella' : 'Leo'),
            subtitle: const Text('Your AI tutor'),
            trailing: const Icon(Icons.chevron_right),
            onTap: onChangeTutor,
          ),
        ],
      ),
    ),
  );
}
