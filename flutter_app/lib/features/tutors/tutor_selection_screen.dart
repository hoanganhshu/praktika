import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';

class TutorData {
  const TutorData(this.id, this.name, this.accent, this.image);
  final String id;
  final String name;
  final String accent;
  final String image;
}

abstract final class Tutors {
  static const leo = TutorData(
    'leo',
    'Leo',
    'American English',
    'assets/images/tutor_leo.png',
  );
  static const stella = TutorData(
    'stella',
    'Stella',
    'British English',
    'assets/images/tutor_stella.webp',
  );
  static const all = [leo, stella];
}

class TutorSelectionScreen extends StatefulWidget {
  const TutorSelectionScreen({
    required this.initialTutor,
    required this.onContinue,
    super.key,
  });
  final String initialTutor;
  final ValueChanged<String> onContinue;

  @override
  State<TutorSelectionScreen> createState() => _TutorSelectionScreenState();
}

class _TutorSelectionScreenState extends State<TutorSelectionScreen> {
  late String selected = widget.initialTutor;

  @override
  Widget build(BuildContext context) => Scaffold(
    backgroundColor: Colors.black,
    body: SafeArea(
      child: Column(
        children: [
          const SizedBox(
            height: 56,
            child: Center(
              child: Text(
                'Pick your AI tutor',
                style: TextStyle(fontSize: 17, fontWeight: FontWeight.w600),
              ),
            ),
          ),
          Expanded(
            child: GridView.builder(
              padding: const EdgeInsets.fromLTRB(16, 8, 16, 112),
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 2,
                childAspectRatio: .75,
                crossAxisSpacing: 14,
                mainAxisSpacing: 14,
              ),
              itemCount: Tutors.all.length,
              itemBuilder: (_, index) {
                final tutor = Tutors.all[index];
                return _TutorCard(
                  tutor: tutor,
                  selected: selected == tutor.id,
                  onTap: () => setState(() => selected = tutor.id),
                );
              },
            ),
          ),
        ],
      ),
    ),
    bottomNavigationBar: SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(16, 10, 16, 12),
        child: Container(
          height: 54,
          decoration: BoxDecoration(
            gradient: const LinearGradient(
              colors: [
                Color(0xFF8B5CF6),
                MeliyaColors.lavender,
                Color(0xFFC084FC),
              ],
            ),
            borderRadius: BorderRadius.circular(18),
          ),
          child: TextButton(
            onPressed: () => widget.onContinue(selected),
            style: TextButton.styleFrom(foregroundColor: Colors.white),
            child: const Text(
              'Continue',
              style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
            ),
          ),
        ),
      ),
    ),
  );
}

class _TutorCard extends StatelessWidget {
  const _TutorCard({
    required this.tutor,
    required this.selected,
    required this.onTap,
  });
  final TutorData tutor;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => GestureDetector(
    onTap: onTap,
    child: Container(
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(24),
        border: Border.all(
          color: selected ? const Color(0xFF7048E8) : Colors.white10,
          width: selected ? 2 : 1,
        ),
      ),
      clipBehavior: Clip.antiAlias,
      child: Stack(
        fit: StackFit.expand,
        children: [
          Image.asset(
            tutor.image,
            fit: BoxFit.cover,
            alignment: Alignment.topCenter,
          ),
          const DecoratedBox(
            decoration: BoxDecoration(
              gradient: LinearGradient(
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
                colors: [
                  Colors.transparent,
                  Colors.transparent,
                  Color(0xE6000000),
                ],
              ),
            ),
          ),
          Positioned(
            top: 10,
            right: 10,
            child: CircleAvatar(
              radius: 14,
              backgroundColor: selected
                  ? const Color(0xFF7048E8)
                  : Colors.black45,
              child: Icon(
                selected ? Icons.check : Icons.lock,
                size: 15,
                color: Colors.white,
              ),
            ),
          ),
          Positioned(
            left: 14,
            bottom: 12,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  tutor.name,
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 3),
                Row(
                  children: [
                    const Icon(
                      Icons.volume_up,
                      size: 14,
                      color: Colors.white70,
                    ),
                    const SizedBox(width: 5),
                    Text(
                      tutor.accent,
                      style: const TextStyle(
                        fontSize: 12,
                        color: Colors.white70,
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ],
      ),
    ),
  );
}
