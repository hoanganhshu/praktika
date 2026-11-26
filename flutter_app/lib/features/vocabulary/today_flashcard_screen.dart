import 'package:flutter/material.dart';
import 'package:flutter_tts/flutter_tts.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'today_flashcard_view_model.dart';

export 'today_flashcard_view_model.dart';

class TodayFlashcardScreen extends StatefulWidget {
  const TodayFlashcardScreen({super.key});

  @override
  State<TodayFlashcardScreen> createState() => _TodayFlashcardScreenState();
}

class _TodayFlashcardScreenState extends State<TodayFlashcardScreen> {
  final TodayFlashcardViewModel _viewModel = TodayFlashcardViewModel();
  final FlutterTts _tts = FlutterTts();

  @override
  void initState() {
    super.initState();
    _tts.setLanguage('zh-CN');
    _tts.setSpeechRate(0.45);
  }

  Future<void> _speakCurrent() async {
    _viewModel.playAudio();
    try {
      await _tts.stop();
      await _tts.speak(_viewModel.state.currentCard.word);
    } catch (_) {}
  }

  @override
  void dispose() {
    _tts.stop();
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        final card = state.currentCard;

        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Column(
              children: [
                // Top Bar matching screen_55e4
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 14, 16, 14),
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
                        children: [
                          const Text(
                            'Thẻ ôn tập hôm nay',
                            style: TextStyle(
                              fontSize: 17.5,
                              fontWeight: FontWeight.w700,
                              color: Colors.white,
                            ),
                          ),
                          const SizedBox(height: 3),
                          Text(
                            'Còn ${state.cardsLeft} thẻ',
                            style: const TextStyle(
                              fontSize: 13.5,
                              color: MeliyaColors.textSecondary,
                            ),
                          ),
                        ],
                      ),
                      MeliyaCircleIconButton(
                        icon: Icons.undo_rounded,
                        size: 42,
                        iconSize: 20,
                        backgroundColor: const Color(0xFF1E1E24),
                        iconColor: state.canUndo
                            ? Colors.white
                            : const Color(0xFF9CA3AF),
                        onTap: _viewModel.undo,
                      ),
                    ],
                  ),
                ),
                // Main Stacked Flashcard Container
                Expanded(
                  child: Padding(
                    padding: const EdgeInsets.fromLTRB(20, 28, 20, 34),
                    child: Stack(
                      clipBehavior: Clip.none,
                      alignment: Alignment.center,
                      children: [
                        // Subtle stacked card underneath
                        Positioned(
                          left: 16,
                          right: 16,
                          top: 22,
                          bottom: -10,
                          child: Container(
                            decoration: BoxDecoration(
                              color: const Color(0xFF16161B),
                              borderRadius: BorderRadius.circular(32),
                            ),
                          ),
                        ),
                        // Main interactive card
                        GestureDetector(
                          onTap: _viewModel.flipCard,
                          onHorizontalDragEnd: (details) {
                            if ((details.primaryVelocity ?? 0).abs() > 150) {
                              _viewModel.nextCard();
                            }
                          },
                          child: AnimatedContainer(
                            duration: const Duration(milliseconds: 220),
                            width: double.infinity,
                            height: double.infinity,
                            decoration: BoxDecoration(
                              color: const Color(0xFF26262C),
                              borderRadius: BorderRadius.circular(32),
                            ),
                            child: Stack(
                              children: [
                                // Top-left Bookmark button
                                Positioned(
                                  top: 22,
                                  left: 22,
                                  child: MeliyaCircleIconButton(
                                    icon: card.isBookmarked
                                        ? Icons.bookmark_rounded
                                        : Icons.bookmark_border_rounded,
                                    size: 46,
                                    iconSize: 22,
                                    backgroundColor: card.isBookmarked
                                        ? MeliyaColors.purple
                                        : const Color(0xFF34343C),
                                    onTap: _viewModel.toggleBookmark,
                                  ),
                                ),
                                // Top-right Speaker button
                                Positioned(
                                  top: 22,
                                  right: 22,
                                  child: MeliyaCircleIconButton(
                                    icon: Icons.volume_up_rounded,
                                    size: 46,
                                    iconSize: 22,
                                    backgroundColor: state.isPlayingAudio
                                        ? MeliyaColors.purple
                                        : const Color(0xFF34343C),
                                    onTap: _speakCurrent,
                                  ),
                                ),
                                // Center Front / Back Content
                                Center(
                                  child: Padding(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 28,
                                    ),
                                    child: state.isFlipped
                                        ? Column(
                                            mainAxisSize: MainAxisSize.min,
                                            children: [
                                              Text(
                                                card.word,
                                                style: const TextStyle(
                                                  fontSize: 38,
                                                  fontWeight: FontWeight.w800,
                                                  color: Colors.white,
                                                ),
                                              ),
                                              const SizedBox(height: 6),
                                              Text(
                                                '${card.pinyin}  ·  ${card.ipa}',
                                                style: const TextStyle(
                                                  fontSize: 15,
                                                  color: MeliyaColors.lavender,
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
                                              const SizedBox(height: 16),
                                              Container(
                                                padding:
                                                    const EdgeInsets.symmetric(
                                                      horizontal: 16,
                                                      vertical: 12,
                                                    ),
                                                decoration: BoxDecoration(
                                                  color: const Color(
                                                    0xFF1C1C22,
                                                  ),
                                                  borderRadius:
                                                      BorderRadius.circular(14),
                                                ),
                                                child: Text(
                                                  card.example,
                                                  textAlign: TextAlign.center,
                                                  style: const TextStyle(
                                                    fontSize: 15,
                                                    color: Color(0xFFD1D5DB),
                                                  ),
                                                ),
                                              ),
                                              const SizedBox(height: 26),
                                              ElevatedButton(
                                                onPressed: _viewModel.nextCard,
                                                style: ElevatedButton.styleFrom(
                                                  backgroundColor:
                                                      MeliyaColors.purple,
                                                  foregroundColor: Colors.white,
                                                  padding:
                                                      const EdgeInsets.symmetric(
                                                        horizontal: 32,
                                                        vertical: 14,
                                                      ),
                                                  shape: RoundedRectangleBorder(
                                                    borderRadius:
                                                        BorderRadius.circular(
                                                          24,
                                                        ),
                                                  ),
                                                ),
                                                child: const Text(
                                                  'Thẻ tiếp theo',
                                                  style: TextStyle(
                                                    fontWeight: FontWeight.w700,
                                                  ),
                                                ),
                                              ),
                                            ],
                                          )
                                        : Column(
                                            mainAxisSize: MainAxisSize.min,
                                            children: [
                                              Text(
                                                card.word,
                                                style: const TextStyle(
                                                  fontSize: 54,
                                                  fontWeight: FontWeight.w800,
                                                  color: Colors.white,
                                                  letterSpacing: 1,
                                                ),
                                              ),
                                              const SizedBox(height: 10),
                                              Text(
                                                card.ipa,
                                                style: const TextStyle(
                                                  fontSize: 19,
                                                  color: MeliyaColors
                                                      .textSecondary,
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
                ),
                const MeliyaHomeIndicator(),
              ],
            ),
          ),
        );
      },
    );
  }
}
