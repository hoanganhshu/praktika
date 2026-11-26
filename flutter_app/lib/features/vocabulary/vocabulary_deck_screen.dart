import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'single_flashcard_screen.dart';
import 'vocabulary_deck_view_model.dart';

export 'vocabulary_deck_view_model.dart';

class VocabularyDeckScreen extends StatefulWidget {
  const VocabularyDeckScreen({this.deckId = 'topic_fitness', super.key});
  final String deckId;

  @override
  State<VocabularyDeckScreen> createState() => _VocabularyDeckScreenState();
}

class _VocabularyDeckScreenState extends State<VocabularyDeckScreen> {
  late final VocabularyDeckViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = VocabularyDeckViewModel(deckId: widget.deckId);
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            bottom: false,
            child: Stack(
              children: [
                // Layer 1: Scrollable content with full-bleed cards grid
                Column(
                  children: [
                    // Top Bar matching screen_80c4
                    Padding(
                      padding: const EdgeInsets.fromLTRB(16, 10, 16, 14),
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          MeliyaCircleIconButton(
                            icon: Icons.chevron_left_rounded,
                            size: 42,
                            iconSize: 24,
                            backgroundColor: const Color(0xFF1A1A20),
                            onTap: () => Navigator.of(context).pop(),
                          ),
                          Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Text(
                                state.title,
                                style: const TextStyle(
                                  fontSize: 21,
                                  fontWeight: FontWeight.w800,
                                  color: Colors.white,
                                ),
                              ),
                              const SizedBox(width: 8),
                              Text(
                                state.emoji,
                                style: const TextStyle(fontSize: 20),
                              ),
                            ],
                          ),
                          MeliyaCircleIconButton(
                            icon: Icons.more_horiz_rounded,
                            size: 42,
                            iconSize: 22,
                            backgroundColor: const Color(0xFF1A1A20),
                            onTap: () => showModalBottomSheet<void>(
                              context: context,
                              backgroundColor: const Color(0xFF18181D),
                              shape: const RoundedRectangleBorder(
                                borderRadius: BorderRadius.vertical(
                                  top: Radius.circular(20),
                                ),
                              ),
                              builder: (ctx) => Padding(
                                padding: const EdgeInsets.fromLTRB(
                                  20,
                                  16,
                                  20,
                                  28,
                                ),
                                child: ListTile(
                                  contentPadding: EdgeInsets.zero,
                                  leading: Icon(
                                    state.isAddedToCollections
                                        ? Icons.bookmark_remove_rounded
                                        : Icons.bookmark_add_rounded,
                                    color: Colors.white,
                                  ),
                                  title: Text(
                                    state.isAddedToCollections
                                        ? 'Xóa khỏi bộ sưu tập'
                                        : 'Thêm vào bộ sưu tập',
                                    style: const TextStyle(color: Colors.white),
                                  ),
                                  onTap: () {
                                    _viewModel.toggleCollection();
                                    Navigator.of(ctx).pop();
                                  },
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                    // Stats Card (30 Not studied | 0 Learning | 0 Mastered)
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 16),
                      child: Container(
                        padding: const EdgeInsets.symmetric(vertical: 16),
                        decoration: BoxDecoration(
                          color: const Color(0xFF151516),
                          borderRadius: BorderRadius.circular(24),
                        ),
                        child: IntrinsicHeight(
                          child: Row(
                            children: [
                              Expanded(
                                child: _DeckStatCol(
                                  icon: Icons.filter_none_rounded,
                                  iconColor: const Color(0xFF9CA3AF),
                                  count: '${state.notStudied}',
                                  label: 'Chưa học',
                                ),
                              ),
                              const VerticalDivider(
                                width: 1,
                                color: Color(0xFF25252E),
                                indent: 4,
                                endIndent: 4,
                              ),
                              Expanded(
                                child: _DeckStatCol(
                                  icon: Icons.access_time_filled_rounded,
                                  iconColor: MeliyaColors.amber,
                                  count: '${state.learning}',
                                  label: 'Đang học',
                                ),
                              ),
                              const VerticalDivider(
                                width: 1,
                                color: Color(0xFF25252E),
                                indent: 4,
                                endIndent: 4,
                              ),
                              Expanded(
                                child: _DeckStatCol(
                                  icon: Icons.school_rounded,
                                  iconColor: MeliyaColors.green,
                                  count: '${state.mastered}',
                                  label: 'Đã nhớ',
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    // 2-Column Word Cards Grid scrolling under floating button
                    Expanded(
                      child: GridView.builder(
                        padding: const EdgeInsets.fromLTRB(16, 0, 16, 100),
                        gridDelegate:
                            const SliverGridDelegateWithFixedCrossAxisCount(
                              crossAxisCount: 2,
                              crossAxisSpacing: 14,
                              mainAxisSpacing: 14,
                              childAspectRatio: 0.95,
                            ),
                        itemCount: state.cards.length,
                        itemBuilder: (_, index) {
                          final card = state.cards[index];
                          return _DeckWordTile(
                            card: card,
                            onTap: () => Navigator.of(context).push(
                              MaterialPageRoute<void>(
                                builder: (_) => SingleFlashcardScreen(
                                  cards: state.cards,
                                  initialIndex: index,
                                  deckTitle: state.title,
                                ),
                              ),
                            ),
                            onToggleBookmark: () =>
                                _viewModel.toggleBookmark(card.id),
                          );
                        },
                      ),
                    ),
                  ],
                ),
                // Layer 2: Floating Button with NO background outside the button (cards visible beneath)
                Positioned(
                  left: 20,
                  right: 20,
                  bottom: 24,
                  child: SizedBox(
                    height: 54,
                    child: Material(
                      color: state.isAddedToCollections
                          ? MeliyaColors.purple
                          : const Color(0xFF211736),
                      borderRadius: BorderRadius.circular(28),
                      elevation: 10,
                      shadowColor: Colors.black.withValues(alpha: 0.7),
                      child: InkWell(
                        borderRadius: BorderRadius.circular(28),
                        onTap: _viewModel.toggleCollection,
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(
                              state.isAddedToCollections
                                  ? Icons.check_rounded
                                  : Icons.add_rounded,
                              size: 22,
                              color: state.isAddedToCollections
                                  ? Colors.white
                                  : const Color(0xFFC4B5FD),
                            ),
                            const SizedBox(width: 8),
                            Flexible(
                              child: Text(
                                state.isAddedToCollections
                                    ? 'Đã thêm vào bộ sưu tập'
                                    : 'Thêm vào bộ sưu tập',
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.w700,
                                  color: state.isAddedToCollections
                                      ? Colors.white
                                      : const Color(0xFFC4B5FD),
                                ),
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
        );
      },
    );
  }
}

class _DeckStatCol extends StatelessWidget {
  const _DeckStatCol({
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
        const SizedBox(height: 5),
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

class _DeckWordTile extends StatelessWidget {
  const _DeckWordTile({
    required this.card,
    required this.onTap,
    required this.onToggleBookmark,
  });
  final DeckWordCard card;
  final VoidCallback onTap;
  final VoidCallback onToggleBookmark;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Stack(
        clipBehavior: Clip.none,
        children: [
          // Subtle card deck layer behind
          Positioned(
            top: -2,
            left: 2,
            right: -2,
            bottom: 2,
            child: Container(
              decoration: BoxDecoration(
                color: const Color(0xFF131316),
                borderRadius: BorderRadius.circular(22),
              ),
            ),
          ),
          Container(
            decoration: BoxDecoration(
              color: const Color(0xFF1C1C20),
              borderRadius: BorderRadius.circular(22),
              boxShadow: [
                BoxShadow(
                  color: Colors.black.withValues(alpha: 0.35),
                  blurRadius: 8,
                  offset: const Offset(0, 3),
                ),
              ],
            ),
            child: Stack(
              children: [
                Positioned(
                  top: 10,
                  right: 10,
                  child: GestureDetector(
                    onTap: onToggleBookmark,
                    child: Container(
                      width: 32,
                      height: 32,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: card.isBookmarked
                            ? MeliyaColors.purple
                            : const Color(0xFF282830),
                      ),
                      child: Icon(
                        card.isBookmarked
                            ? Icons.bookmark_rounded
                            : Icons.bookmark_border_rounded,
                        size: 16,
                        color: Colors.white,
                      ),
                    ),
                  ),
                ),
                Center(
                  child: Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 14),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          card.word,
                          style: const TextStyle(
                            fontSize: 26,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                            letterSpacing: 0.5,
                          ),
                        ),
                        if (card.pinyin.isNotEmpty) ...[
                          const SizedBox(height: 4),
                          Text(
                            card.pinyin,
                            style: const TextStyle(
                              fontSize: 13,
                              fontWeight: FontWeight.w500,
                              color: Color(0xFFA78BFA),
                            ),
                          ),
                        ],
                        const SizedBox(height: 6),
                        Text(
                          card.meaning,
                          textAlign: TextAlign.center,
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(
                            fontSize: 13.5,
                            color: Color(0xFF9CA3AF),
                            fontWeight: FontWeight.w400,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
