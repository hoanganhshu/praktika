import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';

class LessonRoadmapScreen extends StatelessWidget {
  const LessonRoadmapScreen({super.key});

  @override
  Widget build(BuildContext context) => SafeArea(
    child: Column(
      children: [
        const _TopBar(),
        Expanded(
          child: ListView(
            padding: const EdgeInsets.fromLTRB(16, 6, 16, 28),
            children: const [
              _UnitCard(),
              SizedBox(height: 26),
              _LessonNode(
                'Ranking',
                'Current lesson',
                Icons.emoji_events,
                true,
                0,
              ),
              _LessonNode(
                'Skimming',
                'Reading application forms',
                Icons.menu_book,
                false,
                44,
              ),
              _LessonNode(
                'Inferring meaning',
                'Locked',
                Icons.auto_stories,
                false,
                0,
              ),
              _LessonNode(
                'Paraphrase',
                'Locked',
                Icons.track_changes,
                false,
                -44,
              ),
              _LessonNode(
                'Summarizing',
                'Locked',
                Icons.emoji_events,
                false,
                0,
              ),
            ],
          ),
        ),
      ],
    ),
  );
}

class _TopBar extends StatelessWidget {
  const _TopBar();
  @override
  Widget build(BuildContext context) => Container(
    height: 62,
    padding: const EdgeInsets.symmetric(horizontal: 16),
    color: const Color(0xF208080A),
    child: const Row(
      children: [
        Text('🇨🇳', style: TextStyle(fontSize: 22)),
        SizedBox(width: 9),
        Text('Chinese', style: TextStyle(fontWeight: FontWeight.w700)),
        Icon(Icons.keyboard_arrow_down, size: 18),
        Spacer(),
        Icon(Icons.local_fire_department, color: Color(0xFFF59E0B)),
        SizedBox(width: 5),
        Text('5', style: TextStyle(fontWeight: FontWeight.w700)),
      ],
    ),
  );
}

class _UnitCard extends StatelessWidget {
  const _UnitCard();
  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.all(18),
    decoration: BoxDecoration(
      color: MeliyaColors.card,
      borderRadius: BorderRadius.circular(20),
      border: Border.all(color: MeliyaColors.border),
    ),
    child: const Row(
      children: [
        CircleAvatar(
          radius: 24,
          backgroundColor: Color(0xFF2A223E),
          child: Text(
            'A2',
            style: TextStyle(
              color: MeliyaColors.lavender,
              fontWeight: FontWeight.bold,
            ),
          ),
        ),
        SizedBox(width: 14),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                'Personal information',
                style: TextStyle(color: MeliyaColors.secondary, fontSize: 12),
              ),
              SizedBox(height: 4),
              Text(
                'Present Simple: Be & Have',
                style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
              ),
            ],
          ),
        ),
        Icon(Icons.chevron_right, color: MeliyaColors.muted),
      ],
    ),
  );
}

class _LessonNode extends StatelessWidget {
  const _LessonNode(
    this.title,
    this.subtitle,
    this.icon,
    this.active,
    this.offset,
  );
  final String title;
  final String subtitle;
  final IconData icon;
  final bool active;
  final double offset;

  @override
  Widget build(BuildContext context) => SizedBox(
    height: 132,
    child: Center(
      child: Transform.translate(
        offset: Offset(offset, 0),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: 74,
              height: 74,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: active ? MeliyaColors.purple : const Color(0xFF1E1B30),
                border: Border.all(
                  color: active
                      ? const Color(0xFF9A7BFF)
                      : const Color(0xFF12111D),
                  width: 5,
                ),
                boxShadow: active
                    ? const [
                        BoxShadow(color: Color(0x737C4DFF), blurRadius: 24),
                      ]
                    : null,
              ),
              child: Icon(
                active ? icon : Icons.lock,
                color: active ? Colors.white : MeliyaColors.muted,
                size: 30,
              ),
            ),
            const SizedBox(height: 7),
            Text(
              title,
              style: TextStyle(
                fontWeight: FontWeight.w700,
                color: active ? Colors.white : MeliyaColors.secondary,
              ),
            ),
            Text(
              subtitle,
              style: const TextStyle(fontSize: 11, color: MeliyaColors.muted),
            ),
          ],
        ),
      ),
    ),
  );
}
