import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import 'hsk_deck_catalog_screen.dart';
import 'single_flashcard_screen.dart';
import 'today_flashcard_screen.dart';
import 'vocabulary_view_model.dart';

export 'vocabulary_view_model.dart';

class VocabularyScreen extends StatefulWidget {
  const VocabularyScreen({super.key});

  @override
  State<VocabularyScreen> createState() => _VocabularyScreenState();
}

class _VocabularyScreenState extends State<VocabularyScreen> {
  final VocabularyViewModel _viewModel = VocabularyViewModel();

  @override
  void initState() {
    super.initState();
    _viewModel.load();
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  void _showWordOfDayModal(VocabularyUiState state) {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => SingleFlashcardScreen(
          word: state.wordOfDay,
          pinyin: state.wordOfDayPinyin,
          meaning: state.wordOfDayMeaning,
          deckTitle: 'Từ hôm nay',
        ),
      ),
    );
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
            child: SingleChildScrollView(
              padding: const EdgeInsets.fromLTRB(16, 14, 16, 32),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Title "Dictionary" matching screen_722b
                  const Text(
                    'Từ điển',
                    style: TextStyle(
                      fontSize: 31,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      letterSpacing: -0.6,
                    ),
                  ),
                  if (state.error != null) ...[
                    const SizedBox(height: 12),
                    Container(
                      width: double.infinity,
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: const Color(0xFF351B22),
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: Column(
                        children: [
                          Text(
                            'Không tải được dữ liệu từ điển.\n${state.error}',
                            textAlign: TextAlign.center,
                            style: const TextStyle(color: Color(0xFFFFB4AB)),
                          ),
                          TextButton(
                            onPressed: _viewModel.load,
                            child: const Text('Thử tải lại'),
                          ),
                        ],
                      ),
                    ),
                  ],
                  const SizedBox(height: 18),
                  // Word of the day Purple Gradient Banner
                  GestureDetector(
                    onTap: () => _showWordOfDayModal(state),
                    child: Container(
                      height: 108,
                      width: double.infinity,
                      decoration: BoxDecoration(
                        gradient: const LinearGradient(
                          begin: Alignment.centerLeft,
                          end: Alignment.centerRight,
                          colors: [Color(0xFF7B4DFF), Color(0xFFA975FF)],
                        ),
                        borderRadius: BorderRadius.circular(22),
                        boxShadow: [
                          BoxShadow(
                            color: MeliyaColors.purple.withValues(alpha: 0.35),
                            blurRadius: 24,
                            offset: const Offset(0, 8),
                          ),
                        ],
                      ),
                      clipBehavior: Clip.antiAlias,
                      child: Stack(
                        children: [
                          // Subtle large 文 watermark
                          Positioned(
                            right: 36,
                            top: -18,
                            child: Text(
                              '文',
                              style: TextStyle(
                                fontSize: 120,
                                fontWeight: FontWeight.w900,
                                color: Colors.white.withValues(alpha: 0.16),
                              ),
                            ),
                          ),
                          Padding(
                            padding: const EdgeInsets.symmetric(horizontal: 20),
                            child: Row(
                              children: [
                                Expanded(
                                  child: Column(
                                    mainAxisAlignment: MainAxisAlignment.center,
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        'Từ hôm nay',
                                        style: TextStyle(
                                          fontSize: 13.5,
                                          fontWeight: FontWeight.w500,
                                          color: Colors.white.withValues(
                                            alpha: 0.88,
                                          ),
                                        ),
                                      ),
                                      const SizedBox(height: 6),
                                      Text(
                                        state.wordOfDay,
                                        style: const TextStyle(
                                          fontSize: 30,
                                          fontWeight: FontWeight.w800,
                                          color: Colors.white,
                                          height: 1.1,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                                Container(
                                  width: 38,
                                  height: 38,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: Colors.white.withValues(alpha: 0.2),
                                    border: Border.all(
                                      color: Colors.white.withValues(
                                        alpha: 0.32,
                                      ),
                                    ),
                                  ),
                                  child: const Icon(
                                    Icons.chevron_right_rounded,
                                    color: Colors.white,
                                    size: 22,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 24),
                  // Stacked "Cards for today" Hero Card
                  Stack(
                    clipBehavior: Clip.none,
                    alignment: Alignment.topCenter,
                    children: [
                      // Outer stacked card rim
                      Positioned(
                        top: -15,
                        left: 34,
                        right: 34,
                        child: Container(
                          height: 28,
                          decoration: BoxDecoration(
                            color: const Color(0xFF141419),
                            borderRadius: BorderRadius.circular(20),
                            border: Border.all(
                              color: const Color(0xFF202028),
                              width: 1,
                            ),
                          ),
                        ),
                      ),
                      // Middle stacked card rim
                      Positioned(
                        top: -8,
                        left: 16,
                        right: 16,
                        child: Container(
                          height: 28,
                          decoration: BoxDecoration(
                            color: const Color(0xFF18181E),
                            borderRadius: BorderRadius.circular(24),
                            border: Border.all(
                              color: const Color(0xFF252530),
                              width: 1,
                            ),
                          ),
                        ),
                      ),
                      Container(
                        width: double.infinity,
                        padding: const EdgeInsets.fromLTRB(20, 28, 20, 22),
                        decoration: BoxDecoration(
                          color: const Color(0xFF1B1B21),
                          borderRadius: BorderRadius.circular(28),
                          border: Border.all(
                            color: const Color(0xFF282832),
                            width: 1,
                          ),
                        ),
                        child: Column(
                          children: [
                            Text(
                              '${state.cardsForToday}',
                              style: const TextStyle(
                                fontSize: 52,
                                fontWeight: FontWeight.w800,
                                color: Colors.white,
                                height: 1.0,
                              ),
                            ),
                            const SizedBox(height: 8),
                            const Text(
                              'Thẻ ôn hôm nay',
                              style: TextStyle(
                                fontSize: 15.5,
                                color: MeliyaColors.textSecondary,
                              ),
                            ),
                            const SizedBox(height: 24),
                            // 3 Stats Row
                            IntrinsicHeight(
                              child: Row(
                                children: [
                                  Expanded(
                                    child: _VocabStatItem(
                                      icon: Icons.folder_rounded,
                                      iconColor: const Color(0xFFFBBF24),
                                      count: '${state.notStudied}',
                                      label: 'Chưa học',
                                    ),
                                  ),
                                  const VerticalDivider(
                                    width: 1,
                                    color: Color(0xFF2B2B35),
                                  ),
                                  Expanded(
                                    child: _VocabStatItem(
                                      icon: Icons.access_time_filled_rounded,
                                      iconColor: const Color(0xFFE5E7EB),
                                      count: '${state.learning}',
                                      label: 'Đang học',
                                    ),
                                  ),
                                  const VerticalDivider(
                                    width: 1,
                                    color: Color(0xFF2B2B35),
                                  ),
                                  Expanded(
                                    child: _VocabStatItem(
                                      icon: Icons.school_rounded,
                                      iconColor: MeliyaColors.lavender,
                                      count: '${state.mastered}',
                                      label: 'Đã nhớ',
                                    ),
                                  ),
                                ],
                              ),
                            ),
                            const SizedBox(height: 26),
                            // Study Purple Pill CTA -> TodayFlashcardScreen
                            SizedBox(
                              width: double.infinity,
                              height: 54,
                              child: DecoratedBox(
                                decoration: BoxDecoration(
                                  gradient: const LinearGradient(
                                    colors: [
                                      Color(0xFF7C4DFF),
                                      Color(0xFF8B5CF6),
                                    ],
                                  ),
                                  borderRadius: BorderRadius.circular(28),
                                  boxShadow: [
                                    BoxShadow(
                                      color: MeliyaColors.purple.withValues(
                                        alpha: 0.62,
                                      ),
                                      blurRadius: 30,
                                      spreadRadius: 2,
                                      offset: const Offset(0, 6),
                                    ),
                                  ],
                                ),
                                child: Material(
                                  color: Colors.transparent,
                                  child: InkWell(
                                    borderRadius: BorderRadius.circular(28),
                                    onTap: () => Navigator.of(context).push(
                                      MaterialPageRoute<void>(
                                        builder: (_) =>
                                            const TodayFlashcardScreen(),
                                      ),
                                    ),
                                    child: const Row(
                                      mainAxisAlignment:
                                          MainAxisAlignment.center,
                                      children: [
                                        Icon(
                                          Icons.menu_book_rounded,
                                          size: 20,
                                          color: Colors.white,
                                        ),
                                        SizedBox(width: 10),
                                        Text(
                                          'Ôn tập',
                                          style: TextStyle(
                                            fontSize: 16.5,
                                            fontWeight: FontWeight.w700,
                                            color: Colors.white,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 28),
                  // Explore Section Header
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      const Text(
                        'Khám phá',
                        style: TextStyle(
                          fontSize: 21,
                          fontWeight: FontWeight.w800,
                          color: Colors.white,
                          letterSpacing: -0.3,
                        ),
                      ),
                      GestureDetector(
                        onTap: () => Navigator.of(context).push(
                          MaterialPageRoute<void>(
                            builder: (_) =>
                                HskDeckCatalogScreen(decks: state.exploreDecks),
                          ),
                        ),
                        child: const Row(
                          children: [
                            Text(
                              'All',
                              style: TextStyle(
                                fontSize: 14,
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
                  const SizedBox(height: 14),
                  // Five compact HSK parent decks. Only HSK 1 has content for now.
                  GridView.builder(
                    shrinkWrap: true,
                    physics: const NeverScrollableScrollPhysics(),
                    gridDelegate:
                        const SliverGridDelegateWithFixedCrossAxisCount(
                          crossAxisCount: 2,
                          crossAxisSpacing: 12,
                          mainAxisSpacing: 12,
                          // Reference cards are close to square, not the tall
                          // tile used by the previous Material-icon version.
                          childAspectRatio: 0.98,
                        ),
                    itemCount: 5,
                    itemBuilder: (_, index) {
                      final level = index + 1;
                      final available = level == 1;
                      const titles = <String>[
                        'Nền tảng\nHSK 1',
                        'Giao tiếp\nHSK 2',
                        'Trung cấp\nHSK 3',
                        'Nâng cao\nHSK 4',
                        'Thành thạo\nHSK 5',
                      ];
                      const badges = <String>['A1', 'A2', 'B1', 'B2', 'C1'];
                      final deck = ExploreDeckSummary(
                        id: 'hsk-$level',
                        emoji: '',
                        title: titles[index],
                        cardCount: available ? 150 : 0,
                        levelBadge: badges[index],
                        isAdded: available,
                      );
                      return _ExploreDeckCard(
                        deck: deck,
                        onTap: () {
                          if (!available) {
                            ScaffoldMessenger.of(context).showSnackBar(
                              SnackBar(content: Text('HSK $level sắp có')),
                            );
                            return;
                          }
                          Navigator.of(context).push(
                            MaterialPageRoute<void>(
                              builder: (_) => HskDeckCatalogScreen(
                                decks: state.exploreDecks,
                              ),
                            ),
                          );
                        },
                      );
                    },
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}

class _VocabStatItem extends StatelessWidget {
  const _VocabStatItem({
    required this.icon,
    required this.iconColor,
    required this.count,
    required this.label,
  });

  final IconData icon;
  final Color iconColor;
  final String count;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, size: 17, color: iconColor),
            const SizedBox(width: 6),
            Text(
              count,
              style: const TextStyle(
                fontSize: 16.5,
                fontWeight: FontWeight.w800,
                color: Colors.white,
              ),
            ),
          ],
        ),
        const SizedBox(height: 6),
        Text(
          label,
          style: const TextStyle(
            fontSize: 12.5,
            color: MeliyaColors.textSecondary,
          ),
        ),
      ],
    );
  }
}

class _ExploreDeckCard extends StatelessWidget {
  const _ExploreDeckCard({required this.deck, required this.onTap});

  final ExploreDeckSummary deck;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Stack(
        children: [
          // Background using "Hai thẻ than chồng nhau.png"
          Positioned.fill(
            child: Image.asset(
              'assets/images/stacked_cards_bg.png',
              fit: BoxFit.fill,
            ),
          ),
          // Compact collection card matching the supplied Dictionary reference.
          Padding(
            padding: const EdgeInsets.fromLTRB(14, 14, 14, 13),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _HskCollectionIcon(level: int.parse(deck.id.substring(4))),
                    if (deck.id == 'hsk-1')
                      Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 7,
                          vertical: 3,
                        ),
                        decoration: BoxDecoration(
                          color: const Color(0xFFFF4D52),
                          borderRadius: BorderRadius.circular(7),
                        ),
                        child: const Text(
                          'NEW',
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 9.5,
                            fontWeight: FontWeight.w800,
                            letterSpacing: 0.3,
                          ),
                        ),
                      ),
                  ],
                ),
                const Spacer(),
                Text(
                  deck.title,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    fontSize: 16,
                    height: 1.12,
                    fontWeight: FontWeight.w700,
                    color: Colors.white,
                  ),
                ),
                const SizedBox(height: 9),
                // Bottom Row: Cards Count + Level Badge
                Row(
                  children: [
                    Flexible(
                      child: Text(
                        '${deck.cardCount} từ',
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(
                          fontSize: 13,
                          color: Color(0xFF8E8E93),
                          fontWeight: FontWeight.w400,
                        ),
                      ),
                    ),
                    const SizedBox(width: 8),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 7,
                        vertical: 2.5,
                      ),
                      decoration: BoxDecoration(
                        color: const Color(0xFF1A3B5C),
                        borderRadius: BorderRadius.circular(6),
                      ),
                      child: Text(
                        deck.levelBadge,
                        style: const TextStyle(
                          fontSize: 11,
                          fontWeight: FontWeight.w700,
                          color: Color(0xFF55BCFF),
                          letterSpacing: 0.5,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _HskCollectionIcon extends StatelessWidget {
  const _HskCollectionIcon({required this.level});

  final int level;

  @override
  Widget build(BuildContext context) {
    final safeLevel = level.clamp(1, 5);
    return SizedBox(
      width: 60,
      height: 60,
      child: Image.asset(
        'assets/images/hsk_icons/hsk_$safeLevel.png',
        fit: BoxFit.contain,
        filterQuality: FilterQuality.high,
      ),
    );
  }
}
