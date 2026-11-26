import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'vocabulary_deck_screen.dart';
import 'vocabulary_view_model.dart';

class HskDeckCatalogScreen extends StatefulWidget {
  const HskDeckCatalogScreen({required this.decks, super.key});

  final List<ExploreDeckSummary> decks;

  @override
  State<HskDeckCatalogScreen> createState() => _HskDeckCatalogScreenState();
}

class _HskDeckCatalogScreenState extends State<HskDeckCatalogScreen> {
  bool _addedToCollection = false;

  @override
  Widget build(BuildContext context) {
    final decks = widget.decks;
    return Scaffold(
      backgroundColor: MeliyaColors.pureBlack,
      body: SafeArea(
        bottom: false,
        child: Stack(
          children: [
            // Layer 1: Scrollable content with full-bleed cards grid
            Column(
              children: [
                // Top Navigation Bar matching screen_80c4
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 10, 16, 12),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      MeliyaCircleIconButton(
                        icon: Icons.chevron_left_rounded,
                        size: 40,
                        iconSize: 24,
                        backgroundColor: const Color(0xFF1C1C1E),
                        onTap: () => Navigator.of(context).pop(),
                      ),
                      const Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            'HSK 1 · 15 chủ đề',
                            style: TextStyle(
                              color: Colors.white,
                              fontSize: 19,
                              fontWeight: FontWeight.w800,
                              letterSpacing: -0.3,
                            ),
                          ),
                          SizedBox(width: 6),
                          Text('🀄', style: TextStyle(fontSize: 19)),
                        ],
                      ),
                      MeliyaCircleIconButton(
                        icon: Icons.more_horiz_rounded,
                        size: 40,
                        iconSize: 22,
                        backgroundColor: const Color(0xFF1C1C1E),
                        onTap: () => showModalBottomSheet<void>(
                          context: context,
                          backgroundColor: const Color(0xFF18181D),
                          shape: const RoundedRectangleBorder(
                            borderRadius: BorderRadius.vertical(
                              top: Radius.circular(20),
                            ),
                          ),
                          builder: (ctx) => Padding(
                            padding: const EdgeInsets.fromLTRB(20, 16, 20, 28),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                ListTile(
                                  contentPadding: EdgeInsets.zero,
                                  leading: Icon(
                                    _addedToCollection
                                        ? Icons.bookmark_remove_rounded
                                        : Icons.bookmark_add_rounded,
                                    color: Colors.white,
                                  ),
                                  title: Text(
                                    _addedToCollection
                                        ? 'Xóa khỏi bộ sưu tập'
                                        : 'Thêm HSK 1 vào bộ sưu tập',
                                    style: const TextStyle(color: Colors.white),
                                  ),
                                  onTap: () {
                                    setState(
                                      () => _addedToCollection =
                                          !_addedToCollection,
                                    );
                                    Navigator.of(ctx).pop();
                                  },
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                // Top Stats Summary Card matching screen_80c4
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  child: Container(
                    padding: const EdgeInsets.symmetric(vertical: 16),
                    decoration: BoxDecoration(
                      color: const Color(0xFF151516),
                      borderRadius: BorderRadius.circular(24),
                    ),
                    child: const IntrinsicHeight(
                      child: Row(
                        children: [
                          Expanded(
                            child: _StatColumn(
                              icon: Icons.filter_none_rounded,
                              iconColor: Color(0xFF9CA3AF),
                              count: '150',
                              label: 'Chưa học',
                            ),
                          ),
                          VerticalDivider(
                            width: 1,
                            color: Color(0xFF27272A),
                            indent: 4,
                            endIndent: 4,
                          ),
                          Expanded(
                            child: _StatColumn(
                              icon: Icons.access_time_filled_rounded,
                              iconColor: Color(0xFFEAB308),
                              count: '0',
                              label: 'Đang học',
                            ),
                          ),
                          VerticalDivider(
                            width: 1,
                            color: Color(0xFF27272A),
                            indent: 4,
                            endIndent: 4,
                          ),
                          Expanded(
                            child: _StatColumn(
                              icon: Icons.school_rounded,
                              iconColor: Color(0xFF22C55E),
                              count: '0',
                              label: 'Đã nhớ',
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 12),
                // Sub-decks 2-column cards grid that scrolls all the way down
                Expanded(
                  child: GridView.builder(
                    padding: const EdgeInsets.fromLTRB(16, 2, 16, 100),
                    gridDelegate:
                        const SliverGridDelegateWithFixedCrossAxisCount(
                          crossAxisCount: 2,
                          crossAxisSpacing: 14,
                          mainAxisSpacing: 14,
                          childAspectRatio: 0.98,
                        ),
                    itemCount: decks.length,
                    itemBuilder: (_, index) {
                      final deck = decks[index];
                      return GestureDetector(
                        onTap: () => Navigator.of(context).push(
                          MaterialPageRoute<void>(
                            builder: (_) =>
                                VocabularyDeckScreen(deckId: deck.id),
                          ),
                        ),
                        child: Stack(
                          children: [
                            Positioned.fill(
                              child: Image.asset(
                                'assets/images/stacked_cards_bg.png',
                                fit: BoxFit.fill,
                              ),
                            ),
                            Padding(
                              padding: const EdgeInsets.fromLTRB(
                                14,
                                14,
                                14,
                                13,
                              ),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  _TopicCollectionIcon(topicKey: deck.id),
                                  const Spacer(),
                                  Text(
                                    deck.title,
                                    maxLines: 2,
                                    overflow: TextOverflow.ellipsis,
                                    style: const TextStyle(
                                      fontSize: 16,
                                      fontWeight: FontWeight.w700,
                                      color: Colors.white,
                                      letterSpacing: -0.2,
                                      height: 1.16,
                                    ),
                                  ),
                                  const SizedBox(height: 9),
                                  Row(
                                    mainAxisAlignment:
                                        MainAxisAlignment.spaceBetween,
                                    children: [
                                      Text(
                                        '${deck.cardCount} từ',
                                        style: const TextStyle(
                                          fontSize: 12.5,
                                          color: Color(0xFF8E8E93),
                                          fontWeight: FontWeight.w400,
                                        ),
                                      ),
                                      Container(
                                        width: 24,
                                        height: 24,
                                        decoration: const BoxDecoration(
                                          color: Color(0xFF2A2A31),
                                          shape: BoxShape.circle,
                                        ),
                                        child: const Icon(
                                          Icons.arrow_forward_rounded,
                                          size: 14,
                                          color: Color(0xFFB4B4BD),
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
                  color: _addedToCollection
                      ? MeliyaColors.purple
                      : const Color(0xFF211736),
                  borderRadius: BorderRadius.circular(28),
                  elevation: 10,
                  shadowColor: Colors.black.withValues(alpha: 0.7),
                  child: InkWell(
                    borderRadius: BorderRadius.circular(28),
                    onTap: () {
                      setState(() => _addedToCollection = !_addedToCollection);
                      ScaffoldMessenger.of(context).hideCurrentSnackBar();
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            _addedToCollection
                                ? 'Đã thêm HSK 1 vào bộ sưu tập'
                                : 'Đã xóa HSK 1 khỏi bộ sưu tập',
                          ),
                        ),
                      );
                    },
                    child: Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(
                          _addedToCollection
                              ? Icons.check_rounded
                              : Icons.add_rounded,
                          size: 22,
                          color: _addedToCollection
                              ? Colors.white
                              : const Color(0xFFC4B5FD),
                        ),
                        const SizedBox(width: 8),
                        Text(
                          _addedToCollection
                              ? 'Đã thêm vào bộ sưu tập'
                              : 'Thêm vào bộ sưu tập',
                          style: TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.w700,
                            color: _addedToCollection
                                ? Colors.white
                                : const Color(0xFFC4B5FD),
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
  }
}

class _StatColumn extends StatelessWidget {
  const _StatColumn({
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
            Icon(icon, size: 16, color: iconColor),
            const SizedBox(width: 6),
            Text(
              count,
              style: const TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.w800,
                color: Colors.white,
              ),
            ),
          ],
        ),
        const SizedBox(height: 4),
        Text(
          label,
          style: const TextStyle(
            fontSize: 12,
            color: Color(0xFF8E8E93),
            fontWeight: FontWeight.w500,
          ),
        ),
      ],
    );
  }
}

class _TopicCollectionIcon extends StatelessWidget {
  const _TopicCollectionIcon({required this.topicKey});

  final String topicKey;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 62,
      height: 62,
      child: Image.asset(
        'assets/images/hsk_icons/topic_$topicKey.png',
        fit: BoxFit.contain,
        filterQuality: FilterQuality.high,
      ),
    );
  }
}
