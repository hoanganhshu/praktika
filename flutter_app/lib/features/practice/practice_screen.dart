import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../avatar/avatar_tutor_screen.dart';
import '../handwriting/handwriting_screen.dart';
import '../pronunciation/pronunciation_screen.dart';
import '../quiz/flashcard_quiz_screen.dart';
import 'practice_collections_screen.dart';
import 'practice_view_model.dart';

export 'practice_view_model.dart';

class PracticeScreen extends StatefulWidget {
  const PracticeScreen({this.selectedTutor = 'leo', super.key});

  final String selectedTutor;

  @override
  State<PracticeScreen> createState() => _PracticeScreenState();
}

class _PracticeScreenState extends State<PracticeScreen> {
  final PracticeViewModel _viewModel = PracticeViewModel();

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  void _openActivity(String id) {
    Widget page;
    switch (id) {
      case 'handwriting':
        page = const HandwritingScreen();
      case 'quiz':
        page = const FlashcardQuizScreen();
      case 'avatar':
      case 'interview':
      case 'documents':
        page = AvatarTutorScreen(tutorId: widget.selectedTutor);
      default:
        page = const PronunciationScreen();
    }
    Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => page));
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        return ColoredBox(
          color: MeliyaColors.pureBlack,
          child: SafeArea(
            bottom: false,
            child: Stack(
              children: [
                SingleChildScrollView(
                  padding: const EdgeInsets.fromLTRB(16, 12, 16, 96),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      // Header: "Thực hành" + Waterdrop Energy pill
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          const Text(
                            'Thực hành',
                            style: TextStyle(
                              fontSize: 30,
                              fontWeight: FontWeight.w800,
                              color: Colors.white,
                              letterSpacing: -0.6,
                            ),
                          ),
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 8,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFF191A20),
                              borderRadius: BorderRadius.circular(22),
                              border: Border.all(
                                color: const Color(0xFF282A34),
                                width: 1,
                              ),
                            ),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                const Icon(
                                  Icons.water_drop_rounded,
                                  size: 18,
                                  color: Color(0xFF60A5FA),
                                ),
                                const SizedBox(width: 6),
                                Text(
                                  '${state.energyDrops}',
                                  style: const TextStyle(
                                    fontSize: 15,
                                    fontWeight: FontWeight.w700,
                                    color: Colors.white,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 22),
                      // 4 Quick Mode Tiles row
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: state.modes.map((tile) {
                          return Expanded(
                            child: Padding(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 5,
                              ),
                              child: GestureDetector(
                                onTap: () => _openActivity(tile.id),
                                child: Column(
                                  children: [
                                    Container(
                                      height: 70,
                                      width: 70,
                                      decoration: BoxDecoration(
                                        color: tile.bgColor,
                                        borderRadius: BorderRadius.circular(22),
                                        border: Border.all(
                                          color: tile.borderColor,
                                          width: 1,
                                        ),
                                      ),
                                      child: Icon(
                                        tile.icon,
                                        color: tile.iconColor,
                                        size: 30,
                                      ),
                                    ),
                                    const SizedBox(height: 8),
                                    Text(
                                      tile.label,
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                      style: const TextStyle(
                                        fontSize: 12.5,
                                        fontWeight: FontWeight.w500,
                                        color: Color(0xFFD1D5DB),
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          );
                        }).toList(),
                      ),
                      const SizedBox(height: 26),
                      // Quick Scenarios section
                      const Text(
                        'Tình huống nhanh',
                        style: TextStyle(
                          fontSize: 20,
                          fontWeight: FontWeight.w800,
                          color: Colors.white,
                          letterSpacing: -0.3,
                        ),
                      ),
                      const SizedBox(height: 14),
                      SingleChildScrollView(
                        scrollDirection: Axis.horizontal,
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Row(
                              children: state.row1Scenarios
                                  .map(
                                    (s) => Padding(
                                      padding: const EdgeInsets.only(right: 10),
                                      child: _ScenarioPill(
                                        chip: s,
                                        onTap: () => _openActivity(s.id),
                                      ),
                                    ),
                                  )
                                  .toList(),
                            ),
                            const SizedBox(height: 10),
                            Row(
                              children: state.row2Scenarios
                                  .map(
                                    (s) => Padding(
                                      padding: const EdgeInsets.only(right: 10),
                                      child: _ScenarioPill(
                                        chip: s,
                                        onTap: () => _openActivity(s.id),
                                      ),
                                    ),
                                  )
                                  .toList(),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(height: 28),
                      // Topic Sections (Lifestyle / Art / Travel)
                      ...state.topicCards.map(
                        (topic) => Padding(
                          padding: const EdgeInsets.only(bottom: 26),
                          child: Column(
                            children: [
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Expanded(
                                    child: Text(
                                      topic.sectionTitle,
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                      style: const TextStyle(
                                        fontSize: 20,
                                        fontWeight: FontWeight.w800,
                                        color: Colors.white,
                                        letterSpacing: -0.3,
                                      ),
                                    ),
                                  ),
                                  const SizedBox(width: 8),
                                  GestureDetector(
                                    onTap: () => Navigator.of(context).push(
                                      MaterialPageRoute<void>(
                                        builder: (_) =>
                                            PracticeCollectionsScreen(
                                              sectionTitle: topic.sectionTitle,
                                              selectedTutor:
                                                  widget.selectedTutor,
                                            ),
                                      ),
                                    ),
                                    child: const Row(
                                      children: [
                                        Text(
                                          'Tất cả',
                                          style: TextStyle(
                                            fontSize: 13.5,
                                            color: MeliyaColors.textSecondary,
                                          ),
                                        ),
                                        SizedBox(width: 2),
                                        Icon(
                                          Icons.chevron_right_rounded,
                                          size: 18,
                                          color: MeliyaColors.textSecondary,
                                        ),
                                      ],
                                    ),
                                  ),
                                ],
                              ),
                              const SizedBox(height: 12),
                              GestureDetector(
                                onTap: () => Navigator.of(context).push(
                                  MaterialPageRoute<void>(
                                    builder: (_) => PracticeCollectionsScreen(
                                      sectionTitle: topic.sectionTitle,
                                      selectedTutor: widget.selectedTutor,
                                    ),
                                  ),
                                ),
                                child: Container(
                                  height: 224,
                                  width: double.infinity,
                                  decoration: BoxDecoration(
                                    borderRadius: BorderRadius.circular(22),
                                    border: Border.all(
                                      color: const Color(0xFF24242C),
                                      width: 1,
                                    ),
                                  ),
                                  clipBehavior: Clip.antiAlias,
                                  child: Stack(
                                    fit: StackFit.expand,
                                    children: [
                                      Image.asset(
                                        topic.imageAsset,
                                        fit: BoxFit.cover,
                                      ),
                                      const DecoratedBox(
                                        decoration: BoxDecoration(
                                          gradient: LinearGradient(
                                            begin: Alignment.topCenter,
                                            end: Alignment.bottomCenter,
                                            stops: [0.0, 0.45, 1.0],
                                            colors: [
                                              Color(0x1A000000),
                                              Color(0x4D000000),
                                              Color(0xE6000000),
                                            ],
                                          ),
                                        ),
                                      ),
                                      Positioned(
                                        left: 20,
                                        right: 20,
                                        bottom: 20,
                                        child: Column(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Text(
                                              topic.activityCountLabel,
                                              maxLines: 1,
                                              overflow: TextOverflow.ellipsis,
                                              style: const TextStyle(
                                                fontSize: 13,
                                                fontWeight: FontWeight.w500,
                                                color: Color(0xFFD1D5DB),
                                              ),
                                            ),
                                            const SizedBox(height: 4),
                                            Text(
                                              topic.title,
                                              maxLines: 2,
                                              overflow: TextOverflow.ellipsis,
                                              style: const TextStyle(
                                                fontSize: 25,
                                                fontWeight: FontWeight.w800,
                                                color: Colors.white,
                                                letterSpacing: -0.4,
                                              ),
                                            ),
                                          ],
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                // Floating Purple CTA: "🎤 Bắt đầu trò chuyện tự do"
                Positioned(
                  left: 20,
                  right: 20,
                  bottom: 14,
                  child: GestureDetector(
                    onTap: () => _openActivity('avatar'),
                    child: Container(
                      height: 52,
                      padding: const EdgeInsets.symmetric(horizontal: 18),
                      decoration: BoxDecoration(
                        gradient: const LinearGradient(
                          colors: [Color(0xFF7C4DFF), Color(0xFF8B5CF6)],
                        ),
                        borderRadius: BorderRadius.circular(28),
                        boxShadow: [
                          BoxShadow(
                            color: MeliyaColors.purple.withValues(alpha: 0.45),
                            blurRadius: 20,
                            offset: const Offset(0, 8),
                          ),
                        ],
                      ),
                      child: const Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Icon(
                            Icons.mic_rounded,
                            color: Color(0xFFE9D5FF),
                            size: 20,
                          ),
                          SizedBox(width: 8),
                          Flexible(
                            child: Text(
                              'Bắt đầu trò chuyện tự do',
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: TextStyle(
                                fontSize: 15,
                                fontWeight: FontWeight.w700,
                                color: Colors.white,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _ScenarioPill extends StatelessWidget {
  const _ScenarioPill({required this.chip, required this.onTap});
  final QuickScenarioChip chip;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: const Color(0xFF18191E),
      borderRadius: BorderRadius.circular(26),
      child: InkWell(
        borderRadius: BorderRadius.circular(26),
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.fromLTRB(12, 10, 18, 10),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(26),
            border: Border.all(color: const Color(0xFF262730), width: 1),
          ),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Container(
                width: 28,
                height: 28,
                decoration: BoxDecoration(
                  color: chip.iconBg,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Icon(chip.icon, size: 16, color: chip.iconColor),
              ),
              const SizedBox(width: 10),
              Text(
                chip.title,
                style: const TextStyle(
                  fontSize: 14,
                  fontWeight: FontWeight.w600,
                  color: Colors.white,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
