import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:flutter_tts/flutter_tts.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'pronunciation_view_model.dart';

export 'pronunciation_view_model.dart';

class PronunciationScreen extends StatefulWidget {
  const PronunciationScreen({super.key});

  @override
  State<PronunciationScreen> createState() => _PronunciationScreenState();
}

class _PronunciationScreenState extends State<PronunciationScreen>
    with SingleTickerProviderStateMixin {
  final PronunciationViewModel _viewModel = PronunciationViewModel();
  final FlutterTts _tts = FlutterTts();
  late final AnimationController _pulseController;

  @override
  void initState() {
    super.initState();
    _tts.setLanguage('zh-CN');
    _pulseController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1100),
    )..repeat(reverse: true);
  }

  Future<void> _speakWord({required bool slow}) async {
    if (slow) {
      _viewModel.playSlowAudio();
    } else {
      _viewModel.playNormalAudio();
    }
    try {
      await _tts.stop();
      await _tts.setSpeechRate(slow ? 0.24 : 0.48);
      await _tts.speak(_viewModel.state.currentWord.word);
    } catch (_) {
      // Safe fallback in headless tests
    }
  }

  @override
  void dispose() {
    _tts.stop();
    _pulseController.dispose();
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        final word = state.currentWord;

        return Scaffold(
          backgroundColor: MeliyaColors.surfaceDark,
          body: SafeArea(
            child: Column(
              children: [
                // Top Bar matching screen_b58d
                Padding(
                  padding: const EdgeInsets.fromLTRB(12, 8, 12, 6),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      IconButton(
                        onPressed: () => Navigator.of(context).pop(),
                        icon: const Icon(
                          Icons.arrow_back_ios_new_rounded,
                          color: Colors.white,
                          size: 20,
                        ),
                      ),
                      const Text(
                        'Phát âm',
                        style: TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.w700,
                          color: Colors.white,
                        ),
                      ),
                      IconButton(
                        onPressed: () => showModalBottomSheet<void>(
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
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                const Text(
                                  'Lịch sử luyện phát âm',
                                  style: TextStyle(
                                    fontSize: 17,
                                    fontWeight: FontWeight.w700,
                                    color: Colors.white,
                                  ),
                                ),
                                const SizedBox(height: 10),
                                Text(
                                  state.lastScore != null
                                      ? '${word.word} (${word.pinyin}): ${state.lastScore!.toStringAsFixed(0)} / 100 điểm'
                                      : 'Bạn chưa có bản thu âm nào trong phiên này.',
                                  style: const TextStyle(
                                    fontSize: 14,
                                    color: MeliyaColors.textSecondary,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        icon: const Icon(
                          Icons.history_rounded,
                          color: Colors.white,
                          size: 24,
                        ),
                      ),
                    ],
                  ),
                ),
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.fromLTRB(16, 4, 16, 16),
                    child: Column(
                      children: [
                        // Mascot Motivational Quote Card
                        Container(
                          width: double.infinity,
                          padding: const EdgeInsets.fromLTRB(16, 14, 16, 18),
                          decoration: BoxDecoration(
                            color: const Color(0xFF1A1A1F),
                            borderRadius: BorderRadius.circular(20),
                          ),
                          child: Stack(
                            alignment: Alignment.center,
                            children: [
                              // Watermark quotes
                              Positioned(
                                left: 6,
                                top: 24,
                                child: Text(
                                  '“',
                                  style: TextStyle(
                                    fontSize: 72,
                                    height: 0.8,
                                    fontWeight: FontWeight.w900,
                                    color: Colors.white.withValues(alpha: 0.06),
                                  ),
                                ),
                              ),
                              Positioned(
                                right: 6,
                                bottom: -6,
                                child: Text(
                                  '”',
                                  style: TextStyle(
                                    fontSize: 72,
                                    height: 0.8,
                                    fontWeight: FontWeight.w900,
                                    color: Colors.white.withValues(alpha: 0.06),
                                  ),
                                ),
                              ),
                              Column(
                                children: [
                                  ConstrainedBox(
                                    constraints: const BoxConstraints(
                                      maxWidth: 228,
                                    ),
                                    child: Container(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 16,
                                        vertical: 8,
                                      ),
                                      decoration: BoxDecoration(
                                        color: const Color(0xFF24242A),
                                        borderRadius: BorderRadius.circular(20),
                                      ),
                                      child: Text(
                                        state.motto,
                                        textAlign: TextAlign.center,
                                        style: const TextStyle(
                                          fontSize: 12.5,
                                          height: 1.3,
                                          fontWeight: FontWeight.w600,
                                          color: Color(0xFFE5E7EB),
                                        ),
                                      ),
                                    ),
                                  ),
                                  const SizedBox(height: 14),
                                  // Singing Panda Mascot Illustration
                                  const SizedBox(
                                    width: 110,
                                    height: 92,
                                    child: CustomPaint(
                                      painter: _SingingPandaPainter(),
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 14),
                        // Main Word Flashcard
                        Container(
                          width: double.infinity,
                          padding: const EdgeInsets.fromLTRB(16, 18, 16, 22),
                          decoration: BoxDecoration(
                            color: const Color(0xFF1A1A1F),
                            borderRadius: BorderRadius.circular(20),
                          ),
                          child: Column(
                            children: [
                              Row(
                                children: [
                                  MeliyaCircleIconButton(
                                    icon: Icons.chevron_left_rounded,
                                    size: 36,
                                    iconSize: 22,
                                    backgroundColor: const Color(0xFF282830),
                                    iconColor: const Color(0xFFD1D5DB),
                                    onTap: _viewModel.previousWord,
                                  ),
                                  Expanded(
                                    child: Padding(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 8,
                                      ),
                                      child: FittedBox(
                                        fit: BoxFit.scaleDown,
                                        child: Text(
                                          word.word,
                                          maxLines: 1,
                                          textAlign: TextAlign.center,
                                          style: const TextStyle(
                                            fontSize: 54,
                                            fontWeight: FontWeight.w700,
                                            color: Colors.white,
                                            height: 1.15,
                                          ),
                                        ),
                                      ),
                                    ),
                                  ),
                                  MeliyaCircleIconButton(
                                    icon: Icons.chevron_right_rounded,
                                    size: 36,
                                    iconSize: 22,
                                    backgroundColor: const Color(0xFF282830),
                                    iconColor: const Color(0xFFD1D5DB),
                                    onTap: _viewModel.nextWord,
                                  ),
                                ],
                              ),
                              const SizedBox(height: 6),
                              Text(
                                word.pinyin,
                                style: const TextStyle(
                                  fontSize: 18,
                                  fontWeight: FontWeight.w500,
                                  color: Color(0xFFE5E7EB),
                                ),
                              ),
                              const SizedBox(height: 6),
                              Text(
                                word.meaning,
                                textAlign: TextAlign.center,
                                style: const TextStyle(
                                  fontSize: 14,
                                  color: MeliyaColors.textSecondary,
                                ),
                              ),
                              const SizedBox(height: 22),
                              // Audio Buttons: Normal (1.0x) & Slow Turtle (0.75x)
                              Row(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  _AudioCircleBtn(
                                    active: state.isPlayingNormal,
                                    onTap: () => _speakWord(slow: false),
                                    child: Icon(
                                      Icons.volume_up_rounded,
                                      size: 22,
                                      color: state.isPlayingNormal
                                          ? Colors.white
                                          : const Color(0xFFE5E7EB),
                                    ),
                                  ),
                                  const SizedBox(width: 20),
                                  _AudioCircleBtn(
                                    active: state.isPlayingSlow,
                                    onTap: () => _speakWord(slow: true),
                                    child: SizedBox(
                                      width: 22,
                                      height: 22,
                                      child: CustomPaint(
                                        painter: _TurtleIconPainter(
                                          color: state.isPlayingSlow
                                              ? Colors.white
                                              : const Color(0xFFE5E7EB),
                                        ),
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 14),
                        // Community button
                        GestureDetector(
                          onTap: () => _speakWord(slow: false),
                          child: Container(
                            width: double.infinity,
                            height: 48,
                            decoration: BoxDecoration(
                              color: const Color(0xFF1A1A1F),
                              borderRadius: BorderRadius.circular(14),
                            ),
                            child: const Row(
                              mainAxisAlignment: MainAxisAlignment.center,
                              children: [
                                Icon(
                                  Icons.chat_rounded,
                                  size: 18,
                                  color: Color(0xFFD1D5DB),
                                ),
                                SizedBox(width: 8),
                                Text(
                                  'Xem người khác phát âm',
                                  style: TextStyle(
                                    fontSize: 14,
                                    fontWeight: FontWeight.w600,
                                    color: Colors.white,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        const SizedBox(height: 12),
                        // Horizontal Community Learners Feed
                        SizedBox(
                          height: 66,
                          child: ListView.separated(
                            scrollDirection: Axis.horizontal,
                            itemCount: state.learners.length,
                            separatorBuilder: (_, _) =>
                                const SizedBox(width: 10),
                            itemBuilder: (_, index) {
                              final learner = state.learners[index];
                              return _CommunityLearnerCard(
                                learner: learner,
                                isTopRank: index == 0,
                                onTap: () {
                                  _speakWord(slow: false);
                                  ScaffoldMessenger.of(context)
                                      .hideCurrentSnackBar();
                                  ScaffoldMessenger.of(context).showSnackBar(
                                    SnackBar(
                                      content: Text(
                                        'Đang nghe mẫu phát âm của ${learner.name} (${learner.score})',
                                      ),
                                      duration: const Duration(seconds: 2),
                                    ),
                                  );
                                },
                              );
                            },
                          ),
                        ),
                        if (state.lastScore != null) ...[
                          const SizedBox(height: 14),
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 16,
                              vertical: 8,
                            ),
                            decoration: BoxDecoration(
                              color: MeliyaColors.greenScore.withValues(
                                alpha: 0.16,
                              ),
                              borderRadius: BorderRadius.circular(20),
                              border: Border.all(
                                color: MeliyaColors.greenScore.withValues(
                                  alpha: 0.45,
                                ),
                              ),
                            ),
                            child: Text(
                              'Phát âm xuất sắc! ${state.lastScore!.toStringAsFixed(1)} / 100.0',
                              style: const TextStyle(
                                fontSize: 13.5,
                                fontWeight: FontWeight.w700,
                                color: MeliyaColors.greenScore,
                              ),
                            ),
                          ),
                        ],
                      ],
                    ),
                  ),
                ),
                // Bottom Recording Mic Button
                Padding(
                  padding: const EdgeInsets.only(top: 6, bottom: 8),
                  child: AnimatedBuilder(
                    animation: _pulseController,
                    builder: (context, _) {
                      final pulse = state.isRecording
                          ? 1.0 + _pulseController.value * 0.18
                          : 1.0;
                      final btnColor = state.isRecording
                          ? MeliyaColors.red
                          : MeliyaColors.purpleVivid;
                      return GestureDetector(
                        onTap: _viewModel.toggleRecording,
                        child: Stack(
                          alignment: Alignment.center,
                          children: [
                            if (state.isRecording)
                              Transform.scale(
                                scale: pulse,
                                child: Container(
                                  width: 78,
                                  height: 78,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: MeliyaColors.red.withValues(
                                      alpha: 0.25,
                                    ),
                                  ),
                                ),
                              ),
                            Container(
                              width: 66,
                              height: 66,
                              decoration: BoxDecoration(
                                shape: BoxShape.circle,
                                color: btnColor,
                                boxShadow: [
                                  BoxShadow(
                                    color: btnColor.withValues(alpha: 0.62),
                                    blurRadius: 34,
                                    spreadRadius: 6,
                                  ),
                                ],
                              ),
                              child: Icon(
                                state.isRecording
                                    ? Icons.stop_rounded
                                    : Icons.mic_rounded,
                                color: Colors.white,
                                size: 30,
                              ),
                            ),
                          ],
                        ),
                      );
                    },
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

class _AudioCircleBtn extends StatelessWidget {
  const _AudioCircleBtn({
    required this.active,
    required this.onTap,
    required this.child,
  });

  final bool active;
  final VoidCallback onTap;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: active ? MeliyaColors.purpleVivid : const Color(0xFF282830),
      shape: const CircleBorder(),
      child: InkWell(
        customBorder: const CircleBorder(),
        onTap: onTap,
        child: SizedBox(width: 50, height: 50, child: Center(child: child)),
      ),
    );
  }
}

class _CommunityLearnerCard extends StatelessWidget {
  const _CommunityLearnerCard({
    required this.learner,
    required this.isTopRank,
    required this.onTap,
  });

  final CommunityLearner learner;
  final bool isTopRank;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        width: 168,
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
        decoration: BoxDecoration(
          color: const Color(0xFF1A1A1F),
          borderRadius: BorderRadius.circular(16),
        ),
        child: Row(
          children: [
            Stack(
              clipBehavior: Clip.none,
              children: [
                CircleAvatar(
                  radius: 20,
                  backgroundColor: learner.isGoldAvatar
                      ? const Color(0xFFFDE047)
                      : const Color(0xFF1F2430),
                  child: learner.isGoldAvatar
                      ? const Icon(
                          Icons.person,
                          color: Color(0xFFD97706),
                          size: 22,
                        )
                      : const SizedBox(
                          width: 28,
                          height: 28,
                          child: CustomPaint(painter: _MiniPandaAvatarPainter()),
                        ),
                ),
                if (isTopRank)
                  const Positioned(
                    left: -4,
                    top: -5,
                    child: Text('👑', style: TextStyle(fontSize: 12)),
                  ),
              ],
            ),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  learner.name,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(
                    fontSize: 13,
                    fontWeight: FontWeight.w600,
                    color: learner.isGoldAvatar
                        ? const Color(0xFFFCA5A5)
                        : Colors.white,
                  ),
                ),
                const SizedBox(height: 2),
                Text(
                  learner.score,
                  style: const TextStyle(
                    fontSize: 13.5,
                    fontWeight: FontWeight.w700,
                    color: MeliyaColors.greenScore,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    ),
    );
  }
}

class _SingingPandaPainter extends CustomPainter {
  const _SingingPandaPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final dark = Paint()..color = const Color(0xFF1E293B);
    final white = Paint()..color = Colors.white;
    final pink = Paint()..color = const Color(0xFFF472B6);
    final green = Paint()..color = const Color(0xFF10B981);

    // Ears
    canvas.drawCircle(Offset(cx - 21, 20), 9, dark);
    canvas.drawCircle(Offset(cx + 21, 20), 9, dark);

    // Suit body
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx, 68), width: 44, height: 32),
        const Radius.circular(14),
      ),
      dark,
    );
    // White shirt stripe + green button
    canvas.drawRect(
      Rect.fromCenter(center: Offset(cx, 68), width: 8, height: 28),
      white,
    );
    canvas.drawCircle(Offset(cx, 66), 3, green);

    // Feet
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx - 12, 85), width: 12, height: 7),
      white,
    );
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx + 12, 85), width: 12, height: 7),
      white,
    );

    // Head
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx, 38), width: 54, height: 42),
      white,
    );

    // Eye patches
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx - 11, 37), width: 14, height: 11),
      dark,
    );
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx + 11, 37), width: 14, height: 11),
      dark,
    );

    // Happy curved eyes
    final eyeLine = Paint()
      ..color = Colors.white
      ..strokeWidth = 2
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round;
    canvas.drawArc(
      Rect.fromCenter(center: Offset(cx - 11, 38), width: 8, height: 6),
      math.pi,
      math.pi,
      false,
      eyeLine,
    );
    canvas.drawArc(
      Rect.fromCenter(center: Offset(cx + 11, 38), width: 8, height: 6),
      math.pi,
      math.pi,
      false,
      eyeLine,
    );

    // Rosy cheeks & mouth
    canvas.drawCircle(
      Offset(cx - 18, 43),
      3.2,
      pink..color = const Color(0x88F472B6),
    );
    canvas.drawCircle(
      Offset(cx + 18, 43),
      3.2,
      pink..color = const Color(0x88F472B6),
    );
    canvas.drawArc(
      Rect.fromCenter(center: Offset(cx, 44), width: 8, height: 6),
      0,
      math.pi,
      false,
      Paint()
        ..color = const Color(0xFF1E293B)
        ..strokeWidth = 2
        ..style = PaintingStyle.stroke,
    );

    // Microphone on left hand
    final mic = Paint()..color = const Color(0xFF94A3B8);
    canvas.drawCircle(Offset(cx - 25, 62), 5, mic);
    canvas.drawLine(
      Offset(cx - 23, 66),
      Offset(cx - 20, 74),
      Paint()
        ..color = const Color(0xFFCBD5E1)
        ..strokeWidth = 3
        ..strokeCap = StrokeCap.round,
    );

    // Vector music notes ♪
    void drawNote(double nx, double ny) {
      final notePaint = Paint()
        ..color = Colors.white
        ..style = PaintingStyle.fill;
      final stemPaint = Paint()
        ..color = Colors.white
        ..strokeWidth = 2.0
        ..strokeCap = StrokeCap.round
        ..style = PaintingStyle.stroke;
      canvas.drawOval(
        Rect.fromCenter(center: Offset(nx, ny + 10), width: 6.5, height: 4.5),
        notePaint,
      );
      canvas.drawLine(
        Offset(nx + 2.5, ny + 9),
        Offset(nx + 2.5, ny - 2),
        stemPaint,
      );
      final flag = Path()
        ..moveTo(nx + 2.5, ny - 2)
        ..quadraticBezierTo(nx + 9, ny, nx + 7.5, ny + 5);
      canvas.drawPath(flag, stemPaint);
    }

    drawNote(cx - 38, 2);
    drawNote(cx + 34, 10);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _TurtleIconPainter extends CustomPainter {
  const _TurtleIconPainter({required this.color});
  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final p = Paint()
      ..color = color
      ..strokeWidth = 1.8
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round;

    final cx = size.width / 2;
    final cy = size.height / 2;
    // Shell oval
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx, cy), width: 13, height: 9),
      p,
    );
    // Head
    canvas.drawCircle(Offset(cx + 8.5, cy), 2.3, p);
    // Legs
    canvas.drawLine(Offset(cx - 4, cy - 4), Offset(cx - 6.5, cy - 6.5), p);
    canvas.drawLine(Offset(cx + 3, cy - 4), Offset(cx + 5.5, cy - 6.5), p);
    canvas.drawLine(Offset(cx - 4, cy + 4), Offset(cx - 6.5, cy + 6.5), p);
    canvas.drawLine(Offset(cx + 3, cy + 4), Offset(cx + 5.5, cy + 6.5), p);
    // Shell pattern
    canvas.drawLine(Offset(cx - 3, cy), Offset(cx + 3, cy), p);
  }

  @override
  bool shouldRepaint(covariant _TurtleIconPainter old) => old.color != color;
}

class _MiniPandaAvatarPainter extends CustomPainter {
  const _MiniPandaAvatarPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height / 2;
    final dark = Paint()..color = const Color(0xFF0F172A);
    final white = Paint()..color = Colors.white;
    final blue = Paint()..color = const Color(0xFF3B82F6);

    // Ears
    canvas.drawCircle(Offset(cx - 8, cy - 8), 4.2, dark);
    canvas.drawCircle(Offset(cx + 8, cy - 8), 4.2, dark);
    // Head
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx, cy), width: 22, height: 18),
      white,
    );
    // Eye patches
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx - 5, cy - 1), width: 6, height: 5),
      dark,
    );
    canvas.drawOval(
      Rect.fromCenter(center: Offset(cx + 5, cy - 1), width: 6, height: 5),
      dark,
    );
    // Eyes
    canvas.drawCircle(Offset(cx - 5, cy - 1), 1.3, white);
    canvas.drawCircle(Offset(cx + 5, cy - 1), 1.3, white);
    // Nose + blue bow/collar
    canvas.drawCircle(Offset(cx, cy + 3), 1.5, dark);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx, cy + 9), width: 14, height: 5),
        const Radius.circular(3),
      ),
      blue,
    );
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
