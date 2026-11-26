import 'package:flutter/material.dart';
import 'package:flutter_tts/flutter_tts.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'vocabulary_deck_view_model.dart';

class SingleFlashcardScreen extends StatefulWidget {
  const SingleFlashcardScreen({
    this.cards = const [],
    this.card,
    this.initialIndex = 0,
    this.word = '汽车',
    this.pinyin = 'qì chē',
    this.ipa = '/tɕʰi˥˩ ʈʂʰɤ˥/',
    this.meaning = 'Xe ô tô',
    this.example = '这是一辆非常漂亮的汽车。',
    this.exampleTranslation = 'Đây là một chiếc xe ô tô rất đẹp.',
    this.isBookmarked = false,
    this.deckTitle = 'Thẻ từ vựng',
    super.key,
  });

  final List<DeckWordCard> cards;
  final DeckWordCard? card;
  final int initialIndex;
  final String word;
  final String pinyin;
  final String ipa;
  final String meaning;
  final String example;
  final String exampleTranslation;
  final bool isBookmarked;
  final String deckTitle;

  @override
  State<SingleFlashcardScreen> createState() => _SingleFlashcardScreenState();
}

class _SingleFlashcardScreenState extends State<SingleFlashcardScreen>
    with SingleTickerProviderStateMixin {
  late List<DeckWordCard> _cards;
  late int _currentIndex;
  final Set<String> _bookmarkedIds = {};

  bool _isFlipped = false;
  bool _isPlayingAudio = false;
  late final FlutterTts _tts;

  // 2D Drag & Fling physics
  Offset _dragOffset = Offset.zero;
  double _totalDragDistance = 0.0;
  late final AnimationController _animController;
  Animation<Offset>? _offsetAnimation;

  @override
  void initState() {
    super.initState();
    if (widget.cards.isNotEmpty) {
      _cards = List.of(widget.cards);
    } else if (widget.card != null) {
      _cards = [widget.card!];
    } else {
      _cards = [
        DeckWordCard(
          id: 'default_1',
          word: widget.word,
          pinyin: widget.pinyin,
          meaning: widget.meaning,
          isBookmarked: widget.isBookmarked,
        ),
      ];
    }
    _currentIndex = widget.initialIndex.clamp(0, _cards.length - 1);
    for (final c in _cards) {
      if (c.isBookmarked) _bookmarkedIds.add(c.id);
    }

    _animController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 240),
    );
    _animController.addListener(() {
      if (_offsetAnimation != null) {
        setState(() => _dragOffset = _offsetAnimation!.value);
      }
    });

    _tts = FlutterTts();
    _tts.setLanguage('zh-CN');
    _tts.setSpeechRate(0.45);
  }

  @override
  void dispose() {
    _animController.dispose();
    _tts.stop();
    super.dispose();
  }

  DeckWordCard get _currentCard => _cards[_currentIndex];
  bool get _isCurrentBookmarked => _bookmarkedIds.contains(_currentCard.id);

  DeckWordCard get _prevCard {
    final idx = (_currentIndex - 1 + _cards.length) % _cards.length;
    return _cards[idx];
  }

  DeckWordCard get _nextCard {
    final idx = (_currentIndex + 1) % _cards.length;
    return _cards[idx];
  }

  // Under-card to show dynamically based on user's drag direction
  DeckWordCard get _underCard {
    if (_dragOffset.dx.abs() >= _dragOffset.dy.abs()) {
      return _dragOffset.dx < 0 ? _prevCard : _nextCard;
    }
    return _dragOffset.dy <= 0 ? _nextCard : _prevCard;
  }

  Future<void> _playAudio(String word) async {
    setState(() => _isPlayingAudio = true);
    try {
      await _tts.speak(word);
    } catch (_) {}
    if (mounted) {
      Future.delayed(const Duration(milliseconds: 600), () {
        if (mounted) setState(() => _isPlayingAudio = false);
      });
    }
  }

  void _toggleBookmark(String id) {
    setState(() {
      if (_bookmarkedIds.contains(id)) {
        _bookmarkedIds.remove(id);
      } else {
        _bookmarkedIds.add(id);
      }
    });
  }

  void _onPanStart(DragStartDetails details) {
    _totalDragDistance = 0.0;
    if (_animController.isAnimating) {
      _animController.stop();
    }
  }

  void _onPanUpdate(DragUpdateDetails details) {
    _totalDragDistance += details.delta.distance;
    setState(() {
      _dragOffset += details.delta;
    });
  }

  void _onPanEnd(DragEndDetails details) {
    // If it was just a tap without significant movement, flip card!
    if (_totalDragDistance < 8.0) {
      setState(() => _isFlipped = !_isFlipped);
      return;
    }

    final size = MediaQuery.of(context).size;
    final dx = _dragOffset.dx;
    final dy = _dragOffset.dy;
    final vx = details.velocity.pixelsPerSecond.dx;
    final vy = details.velocity.pixelsPerSecond.dy;

    final isFlingX = dx.abs() > 60 || vx.abs() > 350;
    final isFlingY = dy.abs() > 80 || vy.abs() > 400;

    if (isFlingX || isFlingY) {
      final Offset target;
      final bool toPrevious;

      if (dx.abs() >= dy.abs()) {
        if (dx < 0 || vx < -250) {
          // Dragged left -> show PREVIOUS word
          target = Offset(-size.width * 1.5, dy * 1.2);
          toPrevious = true;
        } else {
          // Dragged right -> show NEXT word
          target = Offset(size.width * 1.5, dy * 1.2);
          toPrevious = false;
        }
      } else {
        // Mostly vertical drag
        if (dy < 0 || vy < -250) {
          target = Offset(dx * 1.2, -size.height * 1.5);
          toPrevious = false; // swipe up -> next
        } else {
          target = Offset(dx * 1.2, size.height * 1.5);
          toPrevious = true; // swipe down -> previous
        }
      }

      _offsetAnimation = Tween<Offset>(
        begin: _dragOffset,
        end: target,
      ).animate(CurvedAnimation(parent: _animController, curve: Curves.easeOutCubic));

      _animController.forward(from: 0.0).then((_) {
        setState(() {
          if (toPrevious) {
            _currentIndex = (_currentIndex - 1 + _cards.length) % _cards.length;
          } else {
            _currentIndex = (_currentIndex + 1) % _cards.length;
          }
          _dragOffset = Offset.zero;
          _isFlipped = false;
        });
      });
    } else {
      // Spring back to center
      _offsetAnimation = Tween<Offset>(
        begin: _dragOffset,
        end: Offset.zero,
      ).animate(CurvedAnimation(parent: _animController, curve: Curves.easeOutBack));
      _animController.forward(from: 0.0);
    }
  }

  @override
  Widget build(BuildContext context) {
    final size = MediaQuery.of(context).size;
    final progress = (_dragOffset.distance / 160).clamp(0.0, 1.0);
    final rotationAngle = (_dragOffset.dx / size.width) * 0.38;

    return Scaffold(
      backgroundColor: MeliyaColors.pureBlack,
      body: SafeArea(
        child: Column(
          children: [
            // Top Bar matching screen_55e4
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 12, 16, 12),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  MeliyaCircleIconButton(
                    icon: Icons.close_rounded,
                    size: 42,
                    iconSize: 20,
                    backgroundColor: const Color(0xFF1E1E24),
                    onTap: () => Navigator.of(context).pop(),
                  ),
                  Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        widget.deckTitle,
                        style: const TextStyle(
                          fontSize: 17,
                          fontWeight: FontWeight.w700,
                          color: Colors.white,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        '${_currentIndex + 1} / ${_cards.length} thẻ',
                        style: const TextStyle(
                          fontSize: 12.5,
                          color: MeliyaColors.textSecondary,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ],
                  ),
                  MeliyaCircleIconButton(
                    icon: _isCurrentBookmarked
                        ? Icons.bookmark_rounded
                        : Icons.bookmark_border_rounded,
                    size: 42,
                    iconSize: 20,
                    backgroundColor: _isCurrentBookmarked
                        ? MeliyaColors.purple
                        : const Color(0xFF1E1E24),
                    iconColor: Colors.white,
                    onTap: () => _toggleBookmark(_currentCard.id),
                  ),
                ],
              ),
            ),
            // Central Stacked Flashcard Deck Container
            Expanded(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(20, 16, 20, 24),
                child: Stack(
                  clipBehavior: Clip.none,
                  alignment: Alignment.center,
                  children: [
                    // Stack Layer 0 (Physical deck illusion bottom layer)
                    Positioned(
                      bottom: -16,
                      left: 24,
                      right: 24,
                      height: 50,
                      child: Container(
                        decoration: BoxDecoration(
                          color: const Color(0xFF141416),
                          borderRadius: BorderRadius.circular(44),
                        ),
                      ),
                    ),
                    // Stack Layer 1 (Under-card that is revealed when top card is dragged away)
                    Positioned.fill(
                      child: Transform.scale(
                        scale: 0.94 + 0.06 * progress,
                        child: Opacity(
                          opacity: 0.65 + 0.35 * progress,
                          child: _buildCardContent(
                            card: _underCard,
                            isFlipped: false,
                            isUnderCard: true,
                          ),
                        ),
                      ),
                    ),
                    // Stack Layer 2 (Top-most card with 2D Drag & Fling gesture)
                    Positioned.fill(
                      child: GestureDetector(
                        onPanStart: _onPanStart,
                        onPanUpdate: _onPanUpdate,
                        onPanEnd: _onPanEnd,
                        child: Transform.translate(
                          offset: _dragOffset,
                          child: Transform.rotate(
                            angle: rotationAngle,
                            child: _buildCardContent(
                              card: _currentCard,
                              isFlipped: _isFlipped,
                              isUnderCard: false,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
            // Bottom swipe guidance
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 8),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: const [
                  Icon(
                    Icons.arrow_back_rounded,
                    size: 14,
                    color: Color(0xFF8E8E93),
                  ),
                  SizedBox(width: 4),
                  Text(
                    'Kéo trái: Từ trước',
                    style: TextStyle(
                      fontSize: 12,
                      color: Color(0xFF8E8E93),
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                  SizedBox(width: 14),
                  Text('•', style: TextStyle(color: Color(0xFF4B4B54))),
                  SizedBox(width: 14),
                  Text(
                    'Kéo phải: Từ sau',
                    style: TextStyle(
                      fontSize: 12,
                      color: Color(0xFF8E8E93),
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                  SizedBox(width: 4),
                  Icon(
                    Icons.arrow_forward_rounded,
                    size: 14,
                    color: Color(0xFF8E8E93),
                  ),
                ],
              ),
            ),
            const MeliyaHomeIndicator(),
          ],
        ),
      ),
    );
  }

  Widget _buildCardContent({
    required DeckWordCard card,
    required bool isFlipped,
    required bool isUnderCard,
  }) {
    final bookmarked = _bookmarkedIds.contains(card.id);

    return Container(
      width: double.infinity,
      height: double.infinity,
      decoration: BoxDecoration(
        color: const Color(0xFF232326),
        borderRadius: BorderRadius.circular(44),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: isUnderCard ? 0.3 : 0.65),
            blurRadius: isUnderCard ? 14 : 26,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Stack(
        children: [
          // Header action buttons inside card
          Positioned(
            top: 20,
            left: 20,
            child: MeliyaCircleIconButton(
              icon: bookmarked
                  ? Icons.bookmark_rounded
                  : Icons.bookmark_border_rounded,
              size: 44,
              iconSize: 20,
              backgroundColor: bookmarked
                  ? MeliyaColors.purple
                  : Colors.white.withValues(alpha: 0.08),
              onTap: () => _toggleBookmark(card.id),
            ),
          ),
          Positioned(
            top: 20,
            right: 20,
            child: MeliyaCircleIconButton(
              icon: Icons.volume_up_rounded,
              size: 44,
              iconSize: 22,
              backgroundColor: _isPlayingAudio
                  ? MeliyaColors.purple
                  : Colors.white.withValues(alpha: 0.08),
              onTap: () => _playAudio(card.word),
            ),
          ),
          // Center Content: Front (Word + Pinyin) or Back (Meaning)
          Center(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 28),
              child: isFlipped
                  ? Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          card.word,
                          style: const TextStyle(
                            fontSize: 34,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                        const SizedBox(height: 6),
                        Text(
                          card.pinyin,
                          style: const TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.w500,
                            color: Color(0xFFA78BFA),
                          ),
                        ),
                        const SizedBox(height: 18),
                        Text(
                          card.meaning,
                          textAlign: TextAlign.center,
                          style: const TextStyle(
                            fontSize: 24,
                            fontWeight: FontWeight.w700,
                            color: Colors.white,
                          ),
                        ),
                        if (card.word == widget.word &&
                            widget.example.isNotEmpty) ...[
                          const SizedBox(height: 16),
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 10,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFF1F1F26),
                              borderRadius: BorderRadius.circular(14),
                            ),
                            child: Column(
                              children: [
                                Text(
                                  widget.example,
                                  textAlign: TextAlign.center,
                                  style: const TextStyle(
                                    fontSize: 15,
                                    fontWeight: FontWeight.w600,
                                    color: Colors.white,
                                  ),
                                ),
                                if (widget.exampleTranslation.isNotEmpty) ...[
                                  const SizedBox(height: 4),
                                  Text(
                                    widget.exampleTranslation,
                                    textAlign: TextAlign.center,
                                    style: const TextStyle(
                                      fontSize: 13,
                                      color: Color(0xFF9CA3AF),
                                    ),
                                  ),
                                ],
                              ],
                            ),
                          ),
                        ],
                        const SizedBox(height: 20),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: const [
                            Icon(
                              Icons.touch_app_rounded,
                              size: 16,
                              color: Color(0xFF7B7B80),
                            ),
                            SizedBox(width: 6),
                            Text(
                              'Chạm để quay lại mặt trước',
                              style: TextStyle(
                                fontSize: 12.5,
                                color: Color(0xFF7B7B80),
                              ),
                            ),
                          ],
                        ),
                      ],
                    )
                  : Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          card.word,
                          style: const TextStyle(
                            fontSize: 52,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                            letterSpacing: 1,
                          ),
                        ),
                        const SizedBox(height: 10),
                        Text(
                          card.pinyin,
                          style: const TextStyle(
                            fontSize: 20,
                            fontWeight: FontWeight.w500,
                            color: Color(0xFF8F9096),
                          ),
                        ),
                        const SizedBox(height: 36),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: const [
                            Icon(
                              Icons.flip_to_back_rounded,
                              size: 18,
                              color: Color(0xFF7B7B80),
                            ),
                            SizedBox(width: 8),
                            Text(
                              'Chạm thẻ để xem nghĩa',
                              style: TextStyle(
                                fontSize: 13.5,
                                color: Color(0xFF7B7B80),
                                fontWeight: FontWeight.w500,
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
            ),
          ),
        ],
      ),
    );
  }
}
