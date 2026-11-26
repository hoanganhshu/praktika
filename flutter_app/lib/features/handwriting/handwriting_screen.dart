import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:flutter_tts/flutter_tts.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'handwriting_view_model.dart';

export 'handwriting_view_model.dart';

class HandwritingScreen extends StatefulWidget {
  const HandwritingScreen({super.key});

  @override
  State<HandwritingScreen> createState() => _HandwritingScreenState();
}

class _HandwritingScreenState extends State<HandwritingScreen> {
  final HandwritingViewModel _viewModel = HandwritingViewModel();
  final FlutterTts _tts = FlutterTts();
  List<Offset> _activeStroke = const [];

  @override
  void initState() {
    super.initState();
    _tts.setLanguage('zh-CN');
    _tts.setSpeechRate(0.45);
  }

  Future<void> _speakCurrentChar() async {
    _viewModel.playAudio();
    try {
      await _tts.stop();
      await _tts.speak(_viewModel.state.selected.char);
    } catch (_) {
      // Fallback safely on headless test runners without native TTS
    }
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
        return Scaffold(
          backgroundColor: const Color(0xFF111113),
          body: SafeArea(
            child: Column(
              children: [
                // Top Navigation Bar
                Padding(
                  padding: const EdgeInsets.fromLTRB(8, 4, 8, 2),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      IconButton(
                        onPressed: () => Navigator.of(context).pop(),
                        icon: const Icon(
                          Icons.arrow_back_ios_new_rounded,
                          size: 20,
                          color: Color(0xFFD1D5DB),
                        ),
                      ),
                      const Text(
                        'Tập viết',
                        style: TextStyle(
                          fontSize: 17,
                          fontWeight: FontWeight.w600,
                          color: Color(0xFFF3F4F6),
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
                                Text(
                                  'Chữ: ${state.selected.char} (${state.selected.pinyin})',
                                  style: const TextStyle(
                                    fontSize: 17,
                                    fontWeight: FontWeight.w700,
                                    color: Colors.white,
                                  ),
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  'Nghĩa: ${state.selected.meaning}',
                                  style: const TextStyle(
                                    fontSize: 14,
                                    color: MeliyaColors.textSecondary,
                                  ),
                                ),
                                const SizedBox(height: 14),
                                ListTile(
                                  contentPadding: EdgeInsets.zero,
                                  leading: const Icon(
                                    Icons.undo_rounded,
                                    color: Colors.white,
                                  ),
                                  title: const Text(
                                    'Hoàn tác nét vừa vẽ',
                                    style: TextStyle(color: Colors.white),
                                  ),
                                  onTap: () {
                                    _viewModel.undoLastStroke();
                                    Navigator.of(ctx).pop();
                                  },
                                ),
                                ListTile(
                                  contentPadding: EdgeInsets.zero,
                                  leading: const Icon(
                                    Icons.delete_outline_rounded,
                                    color: Colors.redAccent,
                                  ),
                                  title: const Text(
                                    'Xóa toàn bộ bảng viết',
                                    style: TextStyle(color: Colors.redAccent),
                                  ),
                                  onTap: () {
                                    setState(() => _activeStroke = const []);
                                    _viewModel.clearCanvas();
                                    Navigator.of(ctx).pop();
                                  },
                                ),
                              ],
                            ),
                          ),
                        ),
                        icon: const Icon(
                          Icons.tune_rounded,
                          size: 22,
                          color: Color(0xFFD1D5DB),
                        ),
                      ),
                    ],
                  ),
                ),
                // Content Controls Row (进 [jìn] speaker | Viết tự do switch)
                Padding(
                  padding: const EdgeInsets.fromLTRB(20, 8, 20, 10),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Expanded(
                        child: Row(
                          children: [
                            Text(
                              state.selected.char,
                              style: const TextStyle(
                                fontSize: 22,
                                fontWeight: FontWeight.w600,
                                color: Colors.white,
                              ),
                            ),
                            const SizedBox(width: 6),
                            Flexible(
                              child: Text(
                                '[${state.selected.pinyin}] · ${state.selected.meaning}',
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: const TextStyle(
                                  fontSize: 14.5,
                                  color: MeliyaColors.textSecondary,
                                ),
                              ),
                            ),
                            const SizedBox(width: 2),
                            IconButton(
                              onPressed: _speakCurrentChar,
                              constraints: const BoxConstraints(
                                minWidth: 32,
                                minHeight: 32,
                              ),
                              padding: EdgeInsets.zero,
                              icon: Icon(
                                Icons.volume_up_rounded,
                                size: 20,
                                color: state.isPlayingAudio
                                    ? MeliyaColors.purpleVivid
                                    : const Color(0xFFD1D5DB),
                              ),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(width: 8),
                      Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const SizedBox(
                            width: 54,
                            child: Text(
                              'Viết tự do',
                              textAlign: TextAlign.left,
                              style: TextStyle(
                                fontSize: 13,
                                height: 1.25,
                                color: Color(0xFFD1D5DB),
                              ),
                            ),
                          ),
                          const SizedBox(width: 8),
                          GestureDetector(
                            onTap: _viewModel.toggleFreeWrite,
                            child: AnimatedContainer(
                              duration: const Duration(milliseconds: 180),
                              width: 46,
                              height: 25,
                              padding: const EdgeInsets.all(2.5),
                              decoration: BoxDecoration(
                                color: state.isFreeWriteEnabled
                                    ? MeliyaColors.purpleVivid
                                    : const Color(0xFF374151),
                                borderRadius: BorderRadius.circular(20),
                              ),
                              alignment: state.isFreeWriteEnabled
                                  ? Alignment.centerRight
                                  : Alignment.centerLeft,
                              child: Container(
                                width: 20,
                                height: 20,
                                decoration: const BoxDecoration(
                                  shape: BoxShape.circle,
                                  color: Colors.white,
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
                // Mi Zi Ge Rice-Grid Writing Canvas + 3 Action Buttons
                Expanded(
                  child: Center(
                    child: SingleChildScrollView(
                      padding: const EdgeInsets.symmetric(horizontal: 18),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          ConstrainedBox(
                            constraints: const BoxConstraints(maxWidth: 344),
                            child: AspectRatio(
                              aspectRatio: 1,
                              child: ClipRRect(
                                borderRadius: BorderRadius.circular(20),
                                child: GestureDetector(
                                  onPanStart: (details) {
                                    setState(() {
                                      _activeStroke = [details.localPosition];
                                    });
                                  },
                                  onPanUpdate: (details) {
                                    setState(() {
                                      _activeStroke = [
                                        ..._activeStroke,
                                        details.localPosition,
                                      ];
                                    });
                                  },
                                  onPanEnd: (_) {
                                    if (_activeStroke.isNotEmpty) {
                                      _viewModel.addStroke(_activeStroke);
                                      setState(() => _activeStroke = const []);
                                    }
                                  },
                                  child: Container(
                                    color: const Color(0xFF1C1C20),
                                    child: Stack(
                                      fit: StackFit.expand,
                                      children: [
                                        // Rice-grid lines (米字格)
                                        const CustomPaint(
                                          painter: _MiZiGeGridPainter(),
                                        ),
                                        // Watermark Hanzi Guide
                                        if (state.showStrokeGuide &&
                                            !state.isFreeWriteEnabled)
                                          Center(
                                            child: Text(
                                              state.selected.char,
                                              style: TextStyle(
                                                fontSize: 216,
                                                height: 1.0,
                                                fontFamily: 'serif',
                                                fontWeight: FontWeight.w700,
                                                color: Colors.white.withValues(
                                                  alpha: state.showStrokeOrder
                                                      ? 0.55
                                                      : 0.36,
                                                ),
                                              ),
                                            ),
                                          ),
                                        // User Drawn Strokes
                                        CustomPaint(
                                          painter: _HandwritingStrokePainter(
                                            strokes: state.strokes,
                                            activeStroke: _activeStroke,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                ),
                              ),
                            ),
                          ),
                          const SizedBox(height: 22),
                          // 3 Action Buttons: 人 / Eraser (64dp purple) / Eye
                          Row(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              Material(
                                color: const Color(0xFF242429),
                                shape: const CircleBorder(),
                                child: InkWell(
                                  customBorder: const CircleBorder(),
                                  onTap: _viewModel.toggleStrokeOrder,
                                  child: SizedBox(
                                    width: 46,
                                    height: 46,
                                    child: Center(
                                      child: Text(
                                        '人',
                                        style: TextStyle(
                                          fontSize: 16,
                                          fontWeight: FontWeight.w700,
                                          color: state.showStrokeOrder
                                              ? MeliyaColors.purpleVivid
                                              : const Color(0xFFE5E7EB),
                                        ),
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                              const SizedBox(width: 26),
                              GestureDetector(
                                onTap: () {
                                  setState(() => _activeStroke = const []);
                                  _viewModel.clearCanvas();
                                },
                                child: Container(
                                  width: 64,
                                  height: 64,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: MeliyaColors.purpleVivid,
                                    boxShadow: [
                                      BoxShadow(
                                        color: MeliyaColors.purpleVivid
                                            .withValues(alpha: 0.58),
                                        blurRadius: 30,
                                        spreadRadius: 5,
                                      ),
                                    ],
                                  ),
                                  child: const Center(
                                    child: SizedBox(
                                      width: 26,
                                      height: 26,
                                      child: CustomPaint(
                                        painter: _EraserIconPainter(),
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                              const SizedBox(width: 26),
                              MeliyaCircleIconButton(
                                icon: Icons.undo_rounded,
                                size: 46,
                                iconSize: 21,
                                backgroundColor: const Color(0xFF242429),
                                iconColor: state.strokes.isNotEmpty
                                    ? const Color(0xFFE5E7EB)
                                    : MeliyaColors.textMuted,
                                onTap: _viewModel.undoLastStroke,
                              ),
                              const SizedBox(width: 18),
                              MeliyaCircleIconButton(
                                icon: state.showStrokeGuide
                                    ? Icons.visibility_rounded
                                    : Icons.visibility_off_rounded,
                                size: 46,
                                iconSize: 21,
                                backgroundColor: const Color(0xFF242429),
                                iconColor: state.showStrokeGuide
                                    ? const Color(0xFFD1D5DB)
                                    : MeliyaColors.textMuted,
                                onTap: _viewModel.toggleStrokeGuide,
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
                // Bottom Character Selector Strip + Search Bar
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 6, 16, 4),
                  child: Column(
                    children: [
                      SizedBox(
                        height: 46,
                        child: state.filteredCharacters.isEmpty
                            ? const Center(
                                child: Text(
                                  'Không tìm thấy chữ phù hợp',
                                  style: TextStyle(
                                    fontSize: 13.5,
                                    color: MeliyaColors.textSecondary,
                                  ),
                                ),
                              )
                            : ListView.separated(
                          scrollDirection: Axis.horizontal,
                          itemCount: state.filteredCharacters.length,
                          separatorBuilder: (_, _) => const SizedBox(width: 10),
                          itemBuilder: (_, index) {
                            final item = state.filteredCharacters[index];
                            final selected = item.char == state.selected.char;
                            return GestureDetector(
                              onTap: () {
                                setState(() => _activeStroke = const []);
                                _viewModel.selectCharacter(item.char);
                              },
                              child: AnimatedContainer(
                                duration: const Duration(milliseconds: 160),
                                width: 46,
                                height: 46,
                                decoration: BoxDecoration(
                                  color: selected
                                      ? MeliyaColors.purpleVivid
                                      : const Color(0xFF202024),
                                  borderRadius: BorderRadius.circular(10),
                                ),
                                alignment: Alignment.center,
                                child: Text(
                                  item.char,
                                  style: TextStyle(
                                    fontSize: 19,
                                    fontWeight: selected
                                        ? FontWeight.w600
                                        : FontWeight.w400,
                                    color: selected
                                        ? Colors.white
                                        : const Color(0xFFD1D5DB),
                                  ),
                                ),
                              ),
                            );
                          },
                        ),
                      ),
                      const SizedBox(height: 12),
                      Container(
                        height: 48,
                        padding: const EdgeInsets.symmetric(horizontal: 16),
                        decoration: BoxDecoration(
                          color: const Color(0xFF1E1E22),
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: Row(
                          children: [
                            Expanded(
                              child: TextField(
                                onChanged: _viewModel.updateSearchQuery,
                                style: const TextStyle(
                                  fontSize: 14.5,
                                  color: Colors.white,
                                ),
                                decoration: const InputDecoration(
                                  hintText: 'Tìm kiếm',
                                  hintStyle: TextStyle(
                                    color: MeliyaColors.textSecondary,
                                    fontSize: 14.5,
                                  ),
                                  border: InputBorder.none,
                                  isDense: true,
                                ),
                              ),
                            ),
                            const Icon(
                              Icons.search_rounded,
                              size: 21,
                              color: MeliyaColors.textSecondary,
                            ),
                          ],
                        ),
                      ),
                    ],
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

class _MiZiGeGridPainter extends CustomPainter {
  const _MiZiGeGridPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final solidPaint = Paint()
      ..color = const Color(0xFF333338)
      ..strokeWidth = 1;

    // Solid center cross
    canvas.drawLine(
      Offset(0, size.height / 2),
      Offset(size.width, size.height / 2),
      solidPaint,
    );
    canvas.drawLine(
      Offset(size.width / 2, 0),
      Offset(size.width / 2, size.height),
      solidPaint,
    );

    // Dashed diagonals
    _drawDashedLine(
      canvas,
      Offset.zero,
      Offset(size.width, size.height),
      solidPaint,
    );
    _drawDashedLine(
      canvas,
      Offset(size.width, 0),
      Offset(0, size.height),
      solidPaint,
    );
  }

  void _drawDashedLine(Canvas canvas, Offset a, Offset b, Paint paint) {
    final dx = b.dx - a.dx;
    final dy = b.dy - a.dy;
    final dist = math.sqrt(dx * dx + dy * dy);
    const dash = 6.0;
    const gap = 6.0;
    var t = 0.0;
    while (t < dist) {
      final t2 = (t + dash).clamp(0.0, dist);
      canvas.drawLine(
        Offset(a.dx + dx * (t / dist), a.dy + dy * (t / dist)),
        Offset(a.dx + dx * (t2 / dist), a.dy + dy * (t2 / dist)),
        paint,
      );
      t += dash + gap;
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _HandwritingStrokePainter extends CustomPainter {
  const _HandwritingStrokePainter({
    required this.strokes,
    required this.activeStroke,
  });

  final List<List<Offset>> strokes;
  final List<Offset> activeStroke;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = Colors.white
      ..strokeWidth = 15
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round
      ..style = PaintingStyle.stroke;

    void drawPoints(List<Offset> pts) {
      if (pts.isEmpty) return;
      if (pts.length == 1) {
        canvas.drawCircle(pts.first, 7.5, Paint()..color = Colors.white);
        return;
      }
      final path = Path()..moveTo(pts.first.dx, pts.first.dy);
      for (var i = 1; i < pts.length; i++) {
        path.lineTo(pts[i].dx, pts[i].dy);
      }
      canvas.drawPath(path, paint);
    }

    for (final s in strokes) {
      drawPoints(s);
    }
    drawPoints(activeStroke);
  }

  @override
  bool shouldRepaint(covariant _HandwritingStrokePainter old) =>
      old.strokes != strokes || old.activeStroke != activeStroke;
}

class _EraserIconPainter extends CustomPainter {
  const _EraserIconPainter();

  @override
  void paint(Canvas canvas, Size size) {
    canvas.save();
    canvas.translate(size.width / 2, size.height / 2);
    canvas.rotate(-math.pi / 5);
    final rect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset.zero, width: 14, height: 22),
      const Radius.circular(3.5),
    );
    canvas.drawRRect(
      rect,
      Paint()
        ..color = Colors.white
        ..strokeWidth = 2.2
        ..style = PaintingStyle.stroke,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(-7, -11, 14, 7),
        const Radius.circular(2.5),
      ),
      Paint()..color = Colors.white,
    );
    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
