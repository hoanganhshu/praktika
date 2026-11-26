import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'day_streak_view_model.dart';

export 'day_streak_view_model.dart';

Future<void> showDayStreakSheet(BuildContext context) {
  return showModalBottomSheet<void>(
    context: context,
    isScrollControlled: true,
    backgroundColor: Colors.transparent,
    builder: (_) => const DayStreakSheet(),
  );
}

class DayStreakSheet extends StatefulWidget {
  const DayStreakSheet({super.key});

  @override
  State<DayStreakSheet> createState() => _DayStreakSheetState();
}

class _DayStreakSheetState extends State<DayStreakSheet> {
  final DayStreakViewModel _viewModel = DayStreakViewModel();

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
        return Container(
          decoration: const BoxDecoration(
            color: MeliyaColors.surfaceSheet,
            borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
          ),
          child: SafeArea(
            top: false,
            child: SingleChildScrollView(
              padding: const EdgeInsets.fromLTRB(20, 10, 20, 20),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  // Top grab handle
                  Container(
                    width: 44,
                    height: 4,
                    decoration: BoxDecoration(
                      color: Colors.white.withValues(alpha: 0.22),
                      borderRadius: BorderRadius.circular(2),
                    ),
                  ),
                  const SizedBox(height: 14),
                  // Top bar: Close X + Blue Freeze Gem pill
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      MeliyaCircleIconButton(
                        icon: Icons.close_rounded,
                        size: 40,
                        iconSize: 20,
                        backgroundColor: const Color(0xFF222228),
                        onTap: () => Navigator.of(context).pop(),
                      ),
                      GestureDetector(
                        onTap: () => showDialog<void>(
                          context: context,
                          builder: (ctx) => AlertDialog(
                            backgroundColor: const Color(0xFF18181D),
                            title: const Text('Đá đóng băng chuỗi'),
                            content: Text(
                              'Bạn hiện có ${state.freezesAvailable} viên Đá đóng băng. Khi bạn lỡ quên học 1 ngày, đá sẽ tự động bảo vệ chuỗi ngày học của bạn.',
                            ),
                            actions: [
                              TextButton(
                                onPressed: () => Navigator.of(ctx).pop(),
                                child: const Text('Đã hiểu'),
                              ),
                            ],
                          ),
                        ),
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 14,
                            vertical: 8,
                          ),
                          decoration: BoxDecoration(
                            color: const Color(0xFF15293D),
                            borderRadius: BorderRadius.circular(22),
                            border: Border.all(
                              color: const Color(0xFF28557A),
                              width: 1,
                            ),
                          ),
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              const Icon(
                                Icons.diamond_rounded,
                                size: 18,
                                color: Color(0xFF38BDF8),
                              ),
                              const SizedBox(width: 6),
                              Text(
                                '${state.freezesAvailable}',
                                style: const TextStyle(
                                  fontSize: 15,
                                  fontWeight: FontWeight.w700,
                                  color: Colors.white,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 18),
                  // Giant Streak Flame Emblem with count inside
                  _BigStreakFlame(
                    count: state.streakDays,
                    active: state.streakDays > 0,
                  ),
                  const SizedBox(height: 14),
                  const Text(
                    'Chuỗi ngày học',
                    style: TextStyle(
                      fontSize: 30,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      letterSpacing: -0.6,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Text(
                    state.streakDays > 0
                        ? 'Tuyệt vời! Bạn đang giữ chuỗi ${state.streakDays} ngày liên tiếp'
                        : 'Luyện tập hôm nay để bắt đầu chuỗi của bạn',
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      fontSize: 15,
                      color: MeliyaColors.textSecondary,
                    ),
                  ),
                  const SizedBox(height: 24),
                  // Add streak widget promo card
                  if (state.showWidgetBanner) ...[
                    GestureDetector(
                      onTap: () => showDialog<void>(
                        context: context,
                        builder: (ctx) => AlertDialog(
                          backgroundColor: const Color(0xFF18181D),
                          title: const Text('Thêm Widget Sumi'),
                          content: const Text(
                            'Nhấn giữ màn hình chính điện thoại -> chọn Widget -> tìm Sumi để ghim bộ đếm chuỗi ngày học.',
                          ),
                          actions: [
                            TextButton(
                              onPressed: () => Navigator.of(ctx).pop(),
                              child: const Text('Đóng'),
                            ),
                          ],
                        ),
                      ),
                      child: Container(
                        padding: const EdgeInsets.all(14),
                        decoration: BoxDecoration(
                          color: const Color(0xFF17171D),
                          borderRadius: BorderRadius.circular(18),
                          border: Border.all(
                            color: const Color(0xFF272730),
                            width: 1,
                          ),
                        ),
                        child: Row(
                          children: [
                            Container(
                              width: 48,
                              height: 48,
                              decoration: BoxDecoration(
                                gradient: const LinearGradient(
                                  begin: Alignment.topLeft,
                                  end: Alignment.bottomRight,
                                  colors: [Color(0xFF60A5FA), Color(0xFF818CF8)],
                                ),
                                borderRadius: BorderRadius.circular(12),
                              ),
                              child: const CustomPaint(
                                painter: _WidgetCloudMascotPainter(),
                              ),
                            ),
                            const SizedBox(width: 14),
                            const Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    'Thêm widget chuỗi ngày',
                                    style: TextStyle(
                                      fontSize: 15.5,
                                      fontWeight: FontWeight.w700,
                                      color: Colors.white,
                                    ),
                                  ),
                                  SizedBox(height: 2),
                                  Text(
                                    'lên màn hình chính của bạn',
                                    style: TextStyle(
                                      fontSize: 13.5,
                                      color: MeliyaColors.textSecondary,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                            IconButton(
                              onPressed: _viewModel.dismissWidgetBanner,
                              icon: const Icon(
                                Icons.close_rounded,
                                size: 18,
                                color: MeliyaColors.textSecondary,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 24),
                  ],
                  // Month Navigation Row
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      IconButton(
                        onPressed: _viewModel.previousMonth,
                        icon: const Icon(
                          Icons.chevron_left_rounded,
                          color: MeliyaColors.textSecondary,
                        ),
                      ),
                      Text(
                        state.monthLabel,
                        style: const TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.w700,
                          color: Colors.white,
                        ),
                      ),
                      IconButton(
                        onPressed: _viewModel.nextMonth,
                        icon: const Icon(
                          Icons.chevron_right_rounded,
                          color: MeliyaColors.textSecondary,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  // Weekday Headers
                  const Row(
                    mainAxisAlignment: MainAxisAlignment.spaceAround,
                    children: [
                      _DayHeader('CN'),
                      _DayHeader('T2'),
                      _DayHeader('T3'),
                      _DayHeader('T4'),
                      _DayHeader('T5'),
                      _DayHeader('T6'),
                      _DayHeader('T7'),
                    ],
                  ),
                  const SizedBox(height: 12),
                  // Calendar Grid
                  _CalendarGrid(
                    state: state,
                    onDayTap: _viewModel.toggleDayPractice,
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

class _BigStreakFlame extends StatelessWidget {
  const _BigStreakFlame({required this.count, required this.active});
  final int count;
  final bool active;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 112,
      height: 122,
      child: Stack(
        alignment: Alignment.center,
        children: [
          CustomPaint(
            size: const Size(112, 122),
            painter: _OrganicFlamePainter(active: active),
          ),
          Positioned(
            bottom: 24,
            child: Text(
              '$count',
              style: TextStyle(
                fontSize: 32,
                fontWeight: FontWeight.w800,
                color: active ? Colors.white : const Color(0xFF7C7C88),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _OrganicFlamePainter extends CustomPainter {
  const _OrganicFlamePainter({required this.active});
  final bool active;

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;

    final outer = Path()
      ..moveTo(w * 0.54, h * 0.04)
      ..cubicTo(w * 0.58, h * 0.24, w * 0.88, h * 0.36, w * 0.90, h * 0.62)
      ..cubicTo(w * 0.92, h * 0.86, w * 0.72, h * 0.98, w * 0.50, h * 0.98)
      ..cubicTo(w * 0.26, h * 0.98, w * 0.10, h * 0.83, w * 0.10, h * 0.60)
      ..cubicTo(w * 0.10, h * 0.44, w * 0.18, h * 0.32, w * 0.27, h * 0.25)
      ..cubicTo(w * 0.26, h * 0.36, w * 0.30, h * 0.43, w * 0.35, h * 0.44)
      ..cubicTo(w * 0.33, h * 0.26, w * 0.42, h * 0.12, w * 0.54, h * 0.04)
      ..close();

    canvas.drawPath(
      outer,
      Paint()
        ..color = active ? MeliyaColors.orange : const Color(0xFF393942)
        ..style = PaintingStyle.fill,
    );

    // Subtle integrated inner flame cutout
    final inner = Path()
      ..moveTo(w * 0.50, h * 0.44)
      ..cubicTo(w * 0.64, h * 0.54, w * 0.69, h * 0.66, w * 0.66, h * 0.78)
      ..cubicTo(w * 0.63, h * 0.87, w * 0.57, h * 0.90, w * 0.50, h * 0.90)
      ..cubicTo(w * 0.42, h * 0.90, w * 0.36, h * 0.84, w * 0.34, h * 0.76)
      ..cubicTo(w * 0.32, h * 0.64, w * 0.38, h * 0.52, w * 0.50, h * 0.44)
      ..close();

    canvas.drawPath(
      inner,
      Paint()
        ..color = active
            ? const Color(0xFF9A3412)
            : MeliyaColors.surfaceSheet.withValues(alpha: 0.72)
        ..style = PaintingStyle.fill,
    );
  }

  @override
  bool shouldRepaint(covariant _OrganicFlamePainter old) =>
      old.active != active;
}

class _WidgetCloudMascotPainter extends CustomPainter {
  const _WidgetCloudMascotPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final white = Paint()..color = Colors.white;
    final orange = Paint()..color = const Color(0xFFF97316);
    final purple = Paint()..color = const Color(0xFF7C3AED);

    // White cloud base
    canvas.drawCircle(Offset(size.width * 0.34, size.height * 0.66), 10, white);
    canvas.drawCircle(Offset(size.width * 0.54, size.height * 0.60), 12, white);
    canvas.drawCircle(Offset(size.width * 0.70, size.height * 0.68), 9, white);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromLTWH(
          size.width * 0.24,
          size.height * 0.62,
          size.width * 0.54,
          size.height * 0.17,
        ),
        const Radius.circular(8),
      ),
      white,
    );

    // Cute orange head + purple body resting on cloud
    canvas.drawCircle(Offset(size.width * 0.40, size.height * 0.42), 8, orange);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(size.width * 0.48, size.height * 0.58),
          width: 14,
          height: 9,
        ),
        const Radius.circular(4),
      ),
      purple,
    );
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _DayHeader extends StatelessWidget {
  const _DayHeader(this.label);
  final String label;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 40,
      child: Center(
        child: Text(
          label,
          style: const TextStyle(
            fontSize: 13,
            fontWeight: FontWeight.w500,
            color: MeliyaColors.textSecondary,
          ),
        ),
      ),
    );
  }
}

class _CalendarGrid extends StatelessWidget {
  const _CalendarGrid({required this.state, required this.onDayTap});
  final DayStreakUiState state;
  final ValueChanged<int> onDayTap;

  @override
  Widget build(BuildContext context) {
    final offset = state.firstWeekdayOffset;
    final total = state.daysInMonth;
    final totalCells = offset + total;
    final rows = (totalCells / 7).ceil();

    return Column(
      children: List.generate(rows, (rowIdx) {
        return Padding(
          padding: const EdgeInsets.only(bottom: 10),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceAround,
            children: List.generate(7, (colIdx) {
              final cellIndex = rowIdx * 7 + colIdx;
              final day = cellIndex - offset + 1;
              if (day < 1 || day > total) {
                return const SizedBox(width: 40, height: 40);
              }
              final isToday = state.isToday(day);
              final isCompleted = state.isCompletedDay(day);
              return GestureDetector(
                onTap: () => onDayTap(day),
                child: Container(
                  width: 40,
                  height: 40,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: isCompleted
                        ? MeliyaColors.orange.withValues(alpha: 0.25)
                        : const Color(0xFF1E1E24),
                    border: isToday || isCompleted
                        ? Border.all(color: MeliyaColors.orange, width: 2)
                        : null,
                  ),
                  alignment: Alignment.center,
                  child: Text(
                    '$day',
                    style: TextStyle(
                      fontSize: 14,
                      fontWeight: isToday || isCompleted
                          ? FontWeight.w700
                          : FontWeight.w500,
                      color: isToday || isCompleted
                          ? Colors.white
                          : const Color(0xFFD1D5DB),
                    ),
                  ),
                ),
              );
            }),
          ),
        );
      }),
    );
  }
}
