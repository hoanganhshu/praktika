import 'package:flutter/material.dart';
import 'package:flutter_tts/flutter_tts.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'flashcard_quiz_view_model.dart';

export 'flashcard_quiz_view_model.dart';

class FlashcardQuizScreen extends StatefulWidget {
  const FlashcardQuizScreen({super.key});

  @override
  State<FlashcardQuizScreen> createState() => _FlashcardQuizScreenState();
}

class _FlashcardQuizScreenState extends State<FlashcardQuizScreen> {
  final FlashcardQuizViewModel _viewModel = FlashcardQuizViewModel();
  final FlutterTts _tts = FlutterTts();

  @override
  void initState() {
    super.initState();
    _tts.setLanguage('zh-CN');
    _tts.setSpeechRate(0.45);
  }

  Future<void> _speakWord(String word) async {
    try {
      await _tts.stop();
      await _tts.speak(word);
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
        final options = state.question.options;

        return Scaffold(
          backgroundColor: const Color(0xFF0F0F12),
          body: SafeArea(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: Column(
                children: [
                  // Header: Close X + Progress Bar + More Menu
                  Padding(
                    padding: const EdgeInsets.symmetric(vertical: 8),
                    child: Row(
                      children: [
                        IconButton(
                          onPressed: () => Navigator.of(context).pop(),
                          padding: EdgeInsets.zero,
                          constraints: const BoxConstraints(
                            minWidth: 36,
                            minHeight: 36,
                          ),
                          icon: const Icon(
                            Icons.close_rounded,
                            color: MeliyaColors.textSecondary,
                            size: 24,
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Container(
                            height: 8,
                            decoration: BoxDecoration(
                              color: const Color(0xFF252529),
                              borderRadius: BorderRadius.circular(4),
                            ),
                            clipBehavior: Clip.antiAlias,
                            child: Align(
                              alignment: Alignment.centerLeft,
                              child: AnimatedFractionallySizedBox(
                                duration: const Duration(milliseconds: 300),
                                widthFactor: state.progress.clamp(0.0, 1.0),
                                child: Container(
                                  decoration: BoxDecoration(
                                    color: const Color(0xFF635BFF),
                                    borderRadius: BorderRadius.circular(4),
                                  ),
                                ),
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        PopupMenuButton<String>(
                          padding: EdgeInsets.zero,
                          color: const Color(0xFF1F1F26),
                          onSelected: (value) {
                            if (value == 'restart') {
                              _viewModel.restart();
                            }
                          },
                          itemBuilder: (_) => const [
                            PopupMenuItem(
                              value: 'restart',
                              child: Text('Làm lại từ đầu'),
                            ),
                          ],
                          child: const SizedBox(
                            width: 36,
                            height: 36,
                            child: Icon(
                              Icons.more_vert_rounded,
                              color: MeliyaColors.textSecondary,
                              size: 22,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                  if (state.isCompleted)
                    Expanded(
                      child: Center(
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Container(
                              width: 84,
                              height: 84,
                              decoration: BoxDecoration(
                                shape: BoxShape.circle,
                                color: MeliyaColors.purple.withValues(alpha: 0.2),
                              ),
                              child: const Icon(
                                Icons.emoji_events_rounded,
                                size: 46,
                                color: Color(0xFFFBBF24),
                              ),
                            ),
                            const SizedBox(height: 18),
                            const Text(
                              'Hoàn thành bài kiểm tra!',
                              style: TextStyle(
                                fontSize: 22,
                                fontWeight: FontWeight.w800,
                                color: Colors.white,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Text(
                              'Bạn trả lời đúng ${state.correctCount} / ${FlashcardQuizUiState.allQuestions.length} câu',
                              style: const TextStyle(
                                fontSize: 15,
                                color: MeliyaColors.textSecondary,
                              ),
                            ),
                            const SizedBox(height: 28),
                            SizedBox(
                              width: 220,
                              height: 50,
                              child: ElevatedButton(
                                onPressed: _viewModel.restart,
                                style: ElevatedButton.styleFrom(
                                  backgroundColor: MeliyaColors.purpleButton,
                                  foregroundColor: Colors.white,
                                  shape: RoundedRectangleBorder(
                                    borderRadius: BorderRadius.circular(16),
                                  ),
                                ),
                                child: const Text(
                                  'Làm lại',
                                  style: TextStyle(
                                    fontSize: 15.5,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ),
                            ),
                            const SizedBox(height: 10),
                            TextButton(
                              onPressed: () => Navigator.of(context).pop(),
                              child: const Text(
                                'Quay về',
                                style: TextStyle(
                                  color: MeliyaColors.textSecondary,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),
                    )
                  else ...[
                  const SizedBox(height: 8),
                  // Question Title Card matching screen_db8c
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 16,
                      vertical: 14,
                    ),
                    decoration: BoxDecoration(
                      color: const Color(0xFF1E1E22),
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: Wrap(
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 8,
                      runSpacing: 6,
                      children: [
                        if (state.question.isNew)
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 10,
                              vertical: 3,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFF635BFF)
                                  .withValues(alpha: 0.22),
                              borderRadius: BorderRadius.circular(12),
                            ),
                            child: const Text(
                              'Mới',
                              style: TextStyle(
                                fontSize: 12,
                                fontWeight: FontWeight.w700,
                                color: Color(0xFF9B8CFF),
                              ),
                            ),
                          ),
                        const Text(
                          'Từ nào có nghĩa là: "',
                          style: TextStyle(
                            fontSize: 16.5,
                            fontWeight: FontWeight.w600,
                            color: Colors.white,
                          ),
                        ),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 10,
                            vertical: 3,
                          ),
                          decoration: BoxDecoration(
                            color: const Color(0xFF2A2A30),
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: InkWell(
                            onTap: () => _speakWord(state.question.targetWord),
                            borderRadius: BorderRadius.circular(12),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Text(
                                  state.question.targetWord,
                                  style: const TextStyle(
                                    fontSize: 14,
                                    fontWeight: FontWeight.w700,
                                    color: Color(0xFFE0E0E6),
                                  ),
                                ),
                                const SizedBox(width: 4),
                                const Icon(
                                  Icons.volume_up_rounded,
                                  size: 15,
                                  color: Color(0xFF9B8CFF),
                                ),
                              ],
                            ),
                          ),
                        ),
                        const Text(
                          '"',
                          style: TextStyle(
                            fontSize: 16.5,
                            fontWeight: FontWeight.w600,
                            color: Colors.white,
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 14),
                  // 2x2 Picture Choice Grid
                  Expanded(
                    child: SingleChildScrollView(
                      child: Column(
                        children: [
                          Row(
                            children: [
                              Expanded(
                                child: _QuizPhotoCard(
                                  option: options[0],
                                  selected:
                                      state.selectedOptionId == options[0].id,
                                  isChecked: state.isChecked,
                                  isCorrectTarget:
                                      options[0].id ==
                                      state.question.correctOptionId,
                                  onTap: () =>
                                      _viewModel.selectOption(options[0].id),
                                ),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: _QuizPhotoCard(
                                  option: options[1],
                                  selected:
                                      state.selectedOptionId == options[1].id,
                                  isChecked: state.isChecked,
                                  isCorrectTarget:
                                      options[1].id ==
                                      state.question.correctOptionId,
                                  onTap: () =>
                                      _viewModel.selectOption(options[1].id),
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 12),
                          Row(
                            children: [
                              Expanded(
                                child: _QuizPhotoCard(
                                  option: options[2],
                                  selected:
                                      state.selectedOptionId == options[2].id,
                                  isChecked: state.isChecked,
                                  isCorrectTarget:
                                      options[2].id ==
                                      state.question.correctOptionId,
                                  onTap: () =>
                                      _viewModel.selectOption(options[2].id),
                                ),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: _QuizPhotoCard(
                                  option: options[3],
                                  selected:
                                      state.selectedOptionId == options[3].id,
                                  isChecked: state.isChecked,
                                  isCorrectTarget:
                                      options[3].id ==
                                      state.question.correctOptionId,
                                  onTap: () =>
                                      _viewModel.selectOption(options[3].id),
                                ),
                              ),
                            ],
                          ),
                          if (state.isChecked &&
                              state.feedbackMessage != null) ...[
                            const SizedBox(height: 16),
                            Container(
                              width: double.infinity,
                              padding: const EdgeInsets.symmetric(
                                horizontal: 16,
                                vertical: 12,
                              ),
                              decoration: BoxDecoration(
                                color:
                                    (state.isCorrect == true
                                            ? MeliyaColors.greenScore
                                            : MeliyaColors.red)
                                        .withValues(alpha: 0.16),
                                borderRadius: BorderRadius.circular(14),
                                border: Border.all(
                                  color:
                                      (state.isCorrect == true
                                              ? MeliyaColors.greenScore
                                              : MeliyaColors.red)
                                          .withValues(alpha: 0.45),
                                ),
                              ),
                              child: Text(
                                state.feedbackMessage!,
                                style: TextStyle(
                                  fontSize: 14,
                                  fontWeight: FontWeight.w600,
                                  color: state.isCorrect == true
                                      ? MeliyaColors.greenScore
                                      : MeliyaColors.red,
                                ),
                              ),
                            ),
                          ],
                        ],
                      ),
                    ),
                  ),
                  // Bottom Primary Action Button ("Kiểm tra" / "Tiếp tục")
                  Padding(
                    padding: const EdgeInsets.only(top: 10, bottom: 6),
                    child: SizedBox(
                      width: double.infinity,
                      height: 54,
                      child: ElevatedButton(
                        onPressed: state.isChecked
                            ? _viewModel.nextQuestion
                            : (state.selectedOptionId != null
                                  ? _viewModel.checkAnswer
                                  : null),
                        style: ElevatedButton.styleFrom(
                          backgroundColor: MeliyaColors.purpleButton,
                          disabledBackgroundColor: const Color(0xFF282633),
                          foregroundColor: Colors.white,
                          disabledForegroundColor: Colors.white.withValues(
                            alpha: 0.45,
                          ),
                          elevation: 0,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(16),
                          ),
                        ),
                        child: Text(
                          state.isChecked ? 'Tiếp tục' : 'Kiểm tra',
                          style: const TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ),
                  ),
                  ],
                  const MeliyaHomeIndicator(),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}

class _QuizPhotoCard extends StatelessWidget {
  const _QuizPhotoCard({
    required this.option,
    required this.selected,
    required this.isChecked,
    required this.isCorrectTarget,
    required this.onTap,
  });

  final QuizOption option;
  final bool selected;
  final bool isChecked;
  final bool isCorrectTarget;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    Color borderColor = Colors.transparent;
    double borderWidth = 0;
    if (isChecked && isCorrectTarget) {
      borderColor = MeliyaColors.greenScore;
      borderWidth = 2.5;
    } else if (isChecked && selected && !isCorrectTarget) {
      borderColor = MeliyaColors.red;
      borderWidth = 2.5;
    } else if (selected) {
      borderColor = MeliyaColors.purpleButton;
      borderWidth = 2.5;
    }

    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 160),
        decoration: BoxDecoration(
          color: const Color(0xFF1E1E22),
          borderRadius: BorderRadius.circular(16),
          border: borderWidth > 0
              ? Border.all(color: borderColor, width: borderWidth)
              : null,
        ),
        clipBehavior: Clip.antiAlias,
        child: Column(
          children: [
            AspectRatio(
              aspectRatio: 4 / 3,
              child: Image.asset(option.imageAsset, fit: BoxFit.cover),
            ),
            Container(
              height: 58,
              padding: const EdgeInsets.symmetric(horizontal: 8),
              alignment: Alignment.center,
              child: Text(
                option.meaning,
                textAlign: TextAlign.center,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: FontWeight.w500,
                  height: 1.25,
                  color: selected ? Colors.white : const Color(0xFFD1D5DB),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
