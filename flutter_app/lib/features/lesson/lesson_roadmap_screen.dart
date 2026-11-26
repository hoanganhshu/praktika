import 'dart:ui' as ui;

import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import '../avatar/avatar_tutor_screen.dart';
import 'adjust_plan_screen.dart';
import 'day_streak_sheet.dart';
import 'lesson_roadmap_view_model.dart';

export 'lesson_roadmap_view_model.dart';

class LessonRoadmapScreen extends StatefulWidget {
  const LessonRoadmapScreen({
    this.selectedTutor = 'leo',
    this.onOpenUpgrade,
    this.onOpenVocabulary,
    super.key,
  });

  final String selectedTutor;
  final VoidCallback? onOpenUpgrade;
  final VoidCallback? onOpenVocabulary;

  @override
  State<LessonRoadmapScreen> createState() => _LessonRoadmapScreenState();
}

class _LessonRoadmapScreenState extends State<LessonRoadmapScreen> {
  final LessonRoadmapViewModel _viewModel = LessonRoadmapViewModel();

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

  void _openNodeActivity(RoadmapNode node) {
    _viewModel.selectNode(node.id);
    if (node.state == LessonNodeState.locked) {
      ScaffoldMessenger.of(context).hideCurrentSnackBar();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            'Chặng "${node.title}" đang khóa. Hãy hoàn thành chặng trước để mở khóa!',
          ),
          duration: const Duration(seconds: 2),
          behavior: SnackBarBehavior.floating,
        ),
      );
      return;
    }
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => AvatarTutorScreen(
          tutorId: widget.selectedTutor,
          roadmapNodeId: node.id,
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
            child: Column(
              children: [
                // Top Bar with 3 Stitch floating pills
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 10, 16, 12),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      // Left: UK Flag + English pill
                      Flexible(
                        child: _TopPill(
                          onTap: () => Navigator.of(context).push(
                            MaterialPageRoute<void>(
                              builder: (_) => const AdjustPlanScreen(),
                            ),
                          ),
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              const CountryFlagWidget(
                                code: 'zh',
                                width: 20,
                                height: 14,
                              ),
                              const SizedBox(width: 6),
                              Flexible(
                                child: Text(
                                  state.language,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: const TextStyle(
                                    fontSize: 13.5,
                                    fontWeight: FontWeight.w600,
                                    color: Colors.white,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(width: 8),
                      // Center: Purple ★ Upgrade pill
                      Flexible(
                        child: Material(
                          color: const Color(0xFF281B47),
                          borderRadius: BorderRadius.circular(24),
                          child: InkWell(
                            borderRadius: BorderRadius.circular(24),
                            onTap: widget.onOpenUpgrade,
                            child: Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 14,
                                vertical: 8,
                              ),
                              decoration: BoxDecoration(
                                borderRadius: BorderRadius.circular(24),
                                border: Border.all(
                                  color: const Color(0xFF6D42FF),
                                  width: 1.2,
                                ),
                              ),
                              child: const Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Icon(
                                    Icons.star_rounded,
                                    size: 15,
                                    color: Color(0xFFC4B5FD),
                                  ),
                                  SizedBox(width: 5),
                                  Flexible(
                                    child: Text(
                                      'Upgrade',
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                      style: TextStyle(
                                        fontSize: 13.5,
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
                      ),
                      const SizedBox(width: 8),
                      // Right: Streak pill (taps open DayStreakSheet)
                      _TopPill(
                        onTap: () => showDayStreakSheet(context),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Icon(
                              Icons.local_fire_department_rounded,
                              size: 17,
                              color: state.streakCount > 0
                                  ? MeliyaColors.orange
                                  : const Color(0xFF9CA3AF),
                            ),
                            const SizedBox(width: 4),
                            Text(
                              '${state.streakCount}',
                              style: const TextStyle(
                                fontSize: 13.5,
                                fontWeight: FontWeight.w700,
                                color: Colors.white,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
                // Scrollable Body
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.fromLTRB(16, 4, 16, 36),
                    child: Column(
                      children: [
                        // Unit Banner Card (opens AdjustPlanScreen)
                        Material(
                          color: const Color(0xFF141419),
                          borderRadius: BorderRadius.circular(20),
                          child: InkWell(
                            borderRadius: BorderRadius.circular(20),
                            onTap: () => Navigator.of(context).push(
                              MaterialPageRoute<void>(
                                builder: (_) => const AdjustPlanScreen(),
                              ),
                            ),
                            child: Container(
                              padding: const EdgeInsets.fromLTRB(
                                18,
                                16,
                                16,
                                16,
                              ),
                              decoration: BoxDecoration(
                                borderRadius: BorderRadius.circular(20),
                              ),
                              child: Row(
                                children: [
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Text(
                                          state.unitSubtitle,
                                          style: const TextStyle(
                                            fontSize: 13,
                                            color: MeliyaColors.textSecondary,
                                          ),
                                        ),
                                        const SizedBox(height: 6),
                                        Text(
                                          state.unitTitle,
                                          style: const TextStyle(
                                            fontSize: 17,
                                            fontWeight: FontWeight.w800,
                                            color: Colors.white,
                                            letterSpacing: -0.2,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                  const Icon(
                                    Icons.chevron_right_rounded,
                                    color: MeliyaColors.textSecondary,
                                    size: 22,
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(height: 28),
                        // Centered Section Title + Pill
                        Text(
                          state.sectionHeading,
                          textAlign: TextAlign.center,
                          style: const TextStyle(
                            fontSize: 19,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                            letterSpacing: -0.3,
                          ),
                        ),
                        const SizedBox(height: 12),
                        GestureDetector(
                          onTap: () => Navigator.of(context).push(
                            MaterialPageRoute<void>(
                              builder: (_) => const AdjustPlanScreen(),
                            ),
                          ),
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 18,
                              vertical: 8,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFF1D1D23),
                              borderRadius: BorderRadius.circular(20),
                            ),
                            child: Text(
                              state.sectionPill,
                              style: const TextStyle(
                                fontSize: 13.5,
                                fontWeight: FontWeight.w500,
                                color: Color(0xFFB4B4BE),
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(height: 28),
                        // Winding Path + Nodes
                        if (state.isLoading)
                          const Padding(
                            padding: EdgeInsets.all(48),
                            child: CircularProgressIndicator(),
                          )
                        else if (state.error != null)
                          Padding(
                            padding: const EdgeInsets.all(32),
                            child: Column(
                              children: [
                                Text(
                                  state.error!,
                                  textAlign: TextAlign.center,
                                  style: const TextStyle(
                                    color: Color(0xFFFFB4AB),
                                  ),
                                ),
                                const SizedBox(height: 10),
                                TextButton(
                                  onPressed: _viewModel.load,
                                  child: const Text('Thử tải lại'),
                                ),
                              ],
                            ),
                          )
                        else
                          _WindingRoadmapCanvas(
                            nodes: state.nodes,
                            onNodeTap: _openNodeActivity,
                          ),
                      ],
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

class _TopPill extends StatelessWidget {
  const _TopPill({required this.child, required this.onTap});
  final Widget child;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: const Color(0xFF16161B),
      borderRadius: BorderRadius.circular(24),
      child: InkWell(
        borderRadius: BorderRadius.circular(24),
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(24),
            border: Border.all(color: const Color(0xFF282832), width: 1),
          ),
          child: child,
        ),
      ),
    );
  }
}

/// Course landing follows the HSK catalogue pattern: short, titled learning
/// stages, not a visually noisy list of every activity inside those stages.
// Kept as a fallback presentation while the original winding path is active.
// ignore: unused_element
class _CurriculumNodeList extends StatelessWidget {
  const _CurriculumNodeList({required this.nodes, required this.onNodeTap});
  final List<RoadmapNode> nodes;
  final ValueChanged<RoadmapNode> onNodeTap;

  @override
  Widget build(BuildContext context) {
    return ListView.separated(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: nodes.length,
      separatorBuilder: (_, _) => const SizedBox(height: 12),
      itemBuilder: (context, index) {
        final node = nodes[index];
        final available = node.state != LessonNodeState.locked;
        return Material(
          color: available ? const Color(0xFF20183B) : const Color(0xFF15151A),
          borderRadius: BorderRadius.circular(20),
          child: InkWell(
            borderRadius: BorderRadius.circular(20),
            onTap: available ? () => onNodeTap(node) : null,
            child: Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(20),
                border: Border.all(
                  color: available
                      ? const Color(0xFF8B5CF6)
                      : const Color(0xFF292932),
                ),
              ),
              child: Row(
                children: [
                  Container(
                    width: 46,
                    height: 46,
                    decoration: BoxDecoration(
                      color: available
                          ? const Color(0xFF7C4DFF)
                          : const Color(0xFF24242C),
                      borderRadius: BorderRadius.circular(14),
                    ),
                    child: Icon(
                      available ? Icons.play_arrow_rounded : Icons.lock_rounded,
                      color: available ? Colors.white : const Color(0xFF81818D),
                    ),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          'Chặng ${index + 1}',
                          style: const TextStyle(
                            color: Color(0xFFA78BFA),
                            fontSize: 12,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                        const SizedBox(height: 3),
                        Text(
                          node.title,
                          style: TextStyle(
                            color: available
                                ? Colors.white
                                : const Color(0xFF9A9AA5),
                            fontSize: 16,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                        if (node.description.isNotEmpty) ...[
                          const SizedBox(height: 4),
                          Text(
                            node.description,
                            maxLines: 2,
                            overflow: TextOverflow.ellipsis,
                            style: const TextStyle(
                              color: MeliyaColors.textSecondary,
                              fontSize: 12.5,
                              height: 1.3,
                            ),
                          ),
                        ],
                        const SizedBox(height: 9),
                        Text(
                          '${node.lessonCount} bài nhỏ · ~${node.estimatedMinutes} phút',
                          style: const TextStyle(
                            color: Color(0xFFB6B6C2),
                            fontSize: 12.5,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ],
                    ),
                  ),
                  Icon(
                    available
                        ? Icons.chevron_right_rounded
                        : Icons.lock_outline_rounded,
                    color: available ? Colors.white : const Color(0xFF686874),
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

class _WindingRoadmapCanvas extends StatelessWidget {
  const _WindingRoadmapCanvas({required this.nodes, required this.onNodeTap});
  final List<RoadmapNode> nodes;
  final ValueChanged<RoadmapNode> onNodeTap;

  static const double _rowHeight = 156;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final width = constraints.maxWidth;
        final totalHeight = nodes.length * _rowHeight + 16;
        final centers = <Offset>[];
        for (var i = 0; i < nodes.length; i++) {
          final cx = width / 2 + nodes[i].xOffsetFactor * (width * 0.44);
          final cy = i * _rowHeight + 54;
          centers.add(Offset(cx, cy));
        }

        return SizedBox(
          width: width,
          height: totalHeight,
          child: Stack(
            clipBehavior: Clip.none,
            children: [
              // Dashed curved connector path matching screen_b7a2
              Positioned.fill(
                child: CustomPaint(painter: _DashedPathPainter(centers)),
              ),
              // Nodes + Titles
              for (var i = 0; i < nodes.length; i++)
                Positioned(
                  left: (centers[i].dx - 70).clamp(4.0, width - 144.0),
                  top: centers[i].dy - 48,
                  width: 140,
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      _RoadmapNodeButton(
                        node: nodes[i],
                        onTap: () => onNodeTap(nodes[i]),
                      ),
                      const SizedBox(height: 6),
                      Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 8,
                          vertical: 3,
                        ),
                        decoration: BoxDecoration(
                          color: Colors.black.withValues(alpha: 0.72),
                          borderRadius: BorderRadius.circular(8),
                        ),
                        child: Text(
                          nodes[i].title,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 11.5,
                            fontWeight: nodes[i].state == LessonNodeState.active
                                ? FontWeight.w700
                                : FontWeight.w500,
                            color: nodes[i].state == LessonNodeState.locked
                                ? MeliyaColors.textMuted
                                : Colors.white,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
            ],
          ),
        );
      },
    );
  }
}

class _DashedPathPainter extends CustomPainter {
  _DashedPathPainter(this.points);
  final List<Offset> points;

  @override
  void paint(Canvas canvas, Size size) {
    if (points.length < 2) return;
    final paint = Paint()
      ..color = const Color(0xFF3E3E4A)
      ..strokeWidth = 4
      ..strokeCap = StrokeCap.round
      ..style = PaintingStyle.stroke;

    final path = ui.Path()..moveTo(points.first.dx, points.first.dy);
    for (var i = 0; i < points.length - 1; i++) {
      final p0 = points[i];
      final p1 = points[i + 1];
      final midY = (p0.dy + p1.dy) / 2;
      path.cubicTo(p0.dx, midY, p1.dx, midY, p1.dx, p1.dy);
    }

    const dashLength = 9.0;
    const gapLength = 9.0;
    for (final metric in path.computeMetrics()) {
      var distance = 0.0;
      while (distance < metric.length) {
        final end = (distance + dashLength).clamp(0.0, metric.length);
        canvas.drawPath(metric.extractPath(distance, end), paint);
        distance += dashLength + gapLength;
      }
    }
  }

  @override
  bool shouldRepaint(covariant _DashedPathPainter old) => old.points != points;
}

class _RoadmapNodeButton extends StatelessWidget {
  const _RoadmapNodeButton({required this.node, required this.onTap});
  final RoadmapNode node;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final isActive = node.state == LessonNodeState.active;
    final isCompleted = node.state == LessonNodeState.completed;

    return GestureDetector(
      onTap: onTap,
      child: SizedBox(
        width: 96,
        height: 96,
        child: Stack(
          alignment: Alignment.center,
          clipBehavior: Clip.none,
          children: [
            // Node circle
            Container(
              width: isActive ? 92 : 82,
              height: isActive ? 92 : 82,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                gradient: isActive
                    ? const LinearGradient(
                        begin: Alignment.topLeft,
                        end: Alignment.bottomRight,
                        colors: [Color(0xFF9368FF), Color(0xFF6D28D9)],
                      )
                    : null,
                color: isActive
                    ? null
                    : isCompleted
                    ? const Color(0xFF1F1A33)
                    : const Color(0xFF141418),
                border: Border.all(
                  color: isActive
                      ? const Color(0xFFA78BFA)
                      : isCompleted
                      ? const Color(0xFF2D254A)
                      : const Color(0xFF1F1F26),
                  width: isActive ? 4 : 3,
                ),
                boxShadow: isActive
                    ? [
                        BoxShadow(
                          color: const Color(0xFF7C4DFF)
                              .withValues(alpha: 0.72),
                          blurRadius: 42,
                          spreadRadius: 8,
                        ),
                      ]
                    : null,
              ),
              child: Center(child: _buildNodeIcon(node)),
            ),
            // Glowing green checkmark badge for completed nodes
            if (isCompleted)
              Positioned(
                right: 6,
                bottom: 6,
                child: Container(
                  width: 28,
                  height: 28,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: MeliyaColors.green,
                    border: Border.all(color: Colors.black, width: 2.5),
                    boxShadow: [
                      BoxShadow(
                        color: MeliyaColors.green.withValues(alpha: 0.72),
                        blurRadius: 16,
                        spreadRadius: 2,
                      ),
                    ],
                  ),
                  child: const Icon(
                    Icons.check_rounded,
                    size: 16,
                    color: Colors.black,
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }

  Widget _buildNodeIcon(RoadmapNode node) {
    switch (node.kind) {
      case LessonNodeKind.vocabularyDumbbell:
        final icon = switch (node.iconKey) {
          'handshake' => Icons.waving_hand_outlined,
          'family' => Icons.family_restroom_outlined,
          'calendar' => Icons.calendar_month_outlined,
          'restaurant' => Icons.restaurant_outlined,
          'map' => Icons.map_outlined,
          'directions' => Icons.directions_bus_outlined,
          'shopping_bag' => Icons.shopping_bag_outlined,
          'school' => Icons.school_outlined,
          'health' => Icons.health_and_safety_outlined,
          'favorite' => Icons.favorite_border_rounded,
          'phone' => Icons.phone_outlined,
          'numbers' => Icons.pin_outlined,
          'chat' => Icons.chat_bubble_outline_rounded,
          'repeat' => Icons.replay_rounded,
          _ => Icons.menu_book_outlined,
        };
        return Icon(
          icon,
          color: node.state == LessonNodeState.locked
              ? const Color(0xFF565660)
              : Colors.white,
          // Keep the node itself at its current size; only the artwork grows
          // by roughly 1.2x (31 × 1.2 = 37.2).
          size: 37,
        );
      case LessonNodeKind.presentationBoard:
        return const SizedBox(
          width: 32,
          height: 30,
          child: CustomPaint(painter: _EaselBoardPainter()),
        );
      case LessonNodeKind.azFlashcard:
        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(9),
              ),
              child: const Text(
                'A-Z',
                style: TextStyle(
                  fontSize: 14.5,
                  fontWeight: FontWeight.w900,
                  color: Color(0xFF6D28D9),
                  letterSpacing: -0.3,
                ),
              ),
            ),
            const SizedBox(height: 2),
            const SizedBox(
              width: 26,
              height: 8,
              child: CustomPaint(painter: _AzBoardLegsPainter()),
            ),
          ],
        );
      case LessonNodeKind.trophy:
        return const Icon(
          Icons.emoji_events_rounded,
          color: Color(0xFF4B4B57),
          size: 30,
        );
    }
  }
}

// Retained for the legacy activity icon variant.
// ignore: unused_element
class _HorizontalBarbellPainter extends CustomPainter {
  const _HorizontalBarbellPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final p = Paint()..color = const Color(0xFF8B5CF6);
    final cy = size.height / 2;
    // Center bar
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(size.width / 2, cy),
          width: size.width,
          height: 4,
        ),
        const Radius.circular(2),
      ),
      p,
    );
    // Inner plates
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(size.width * 0.28, cy),
          width: 6,
          height: 20,
        ),
        const Radius.circular(3),
      ),
      p,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(size.width * 0.72, cy),
          width: 6,
          height: 20,
        ),
        const Radius.circular(3),
      ),
      p,
    );
    // Outer plates
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(size.width * 0.12, cy),
          width: 4,
          height: 12,
        ),
        const Radius.circular(2),
      ),
      p,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(size.width * 0.88, cy),
          width: 4,
          height: 12,
        ),
        const Radius.circular(2),
      ),
      p,
    );
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _EaselBoardPainter extends CustomPainter {
  const _EaselBoardPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final stroke = Paint()
      ..color = const Color(0xFF8B5CF6)
      ..strokeWidth = 2.6
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;

    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromLTWH(2, 2, size.width - 4, size.height * 0.62),
        const Radius.circular(4),
      ),
      stroke,
    );
    final cx = size.width / 2;
    final bottomY = size.height * 0.64;
    canvas.drawLine(
      Offset(cx, bottomY),
      Offset(cx - 7, size.height - 2),
      stroke,
    );
    canvas.drawLine(
      Offset(cx, bottomY),
      Offset(cx + 7, size.height - 2),
      stroke,
    );
    canvas.drawLine(Offset(cx, bottomY), Offset(cx, size.height - 4), stroke);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _AzBoardLegsPainter extends CustomPainter {
  const _AzBoardLegsPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final p = Paint()
      ..color = Colors.white
      ..strokeWidth = 3.2
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(const Offset(6, 0), const Offset(4, 7), p);
    canvas.drawLine(Offset(size.width - 6, 0), Offset(size.width - 4, 7), p);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
