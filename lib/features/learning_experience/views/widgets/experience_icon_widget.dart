// lib/features/learning_experience/views/widgets/experience_icon_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Icon vector tùy biến cho các thẻ trải nghiệm học trước đây
/// Tự động đồng bộ theo Theme Light (Lavender White) & Dark (Lavender Dark)
class ExperienceIconWidget extends StatelessWidget {
  final String id;
  final bool isSelected;

  const ExperienceIconWidget({
    super.key,
    required this.id,
    this.isSelected = false,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      width: 42,
      height: 42,
      decoration: BoxDecoration(
        color: isSelected
            ? (colors.isDark ? const Color(0xFF2C2442) : const Color(0xFFF1E8FF))
            : (colors.isDark ? const Color(0xFF1E1A2C) : const Color(0xFFFAF7FF)),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(
          color: isSelected ? colors.primaryDark : colors.border,
          width: 1.0,
        ),
      ),
      child: Center(
        child: CustomPaint(
          size: const Size(26, 26),
          painter: _ExperienceVectorPainter(
            id: id,
            accentColor: isSelected ? colors.primaryDark : colors.primary,
            highlightColor: colors.primaryLight,
            isDark: colors.isDark,
          ),
        ),
      ),
    );
  }
}

class _ExperienceVectorPainter extends CustomPainter {
  final String id;
  final Color accentColor;
  final Color highlightColor;
  final bool isDark;

  _ExperienceVectorPainter({
    required this.id,
    required this.accentColor,
    required this.highlightColor,
    required this.isDark,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height / 2;

    switch (id) {
      case 'high-cost':
        _paintWallet(canvas, size, cx, cy);
        break;
      case 'need-speaking':
        _paintMic(canvas, size, cx, cy);
        break;
      case 'hard-schedule':
        _paintClock(canvas, size, cx, cy);
        break;
      case 'uncomfortable':
        _paintShield(canvas, size, cx, cy);
        break;
      case 'no-suitable-program':
        _paintPuzzle(canvas, size, cx, cy);
        break;
      case 'tutor-schedule':
        _paintCalendarShift(canvas, size, cx, cy);
        break;
      default:
        _paintMic(canvas, size, cx, cy);
    }
  }

  /// 1. high-cost: Ví tiền / Thẻ tín dụng & Đồng xu tiết kiệm
  void _paintWallet(Canvas canvas, Size size, double cx, double cy) {
    final walletPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;

    final rrect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx, cy + 1), width: 22, height: 16),
      const Radius.circular(4),
    );
    canvas.drawRRect(rrect, walletPaint);

    // Flap
    final flapPaint = Paint()
      ..color = highlightColor
      ..style = PaintingStyle.fill;
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx + 6, cy + 1), width: 6, height: 6),
        const Radius.circular(2),
      ),
      flapPaint,
    );

    // Currency spark
    final sparkPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx - 3, cy - 6), 3.5, sparkPaint);
  }

  /// 2. need-speaking: Micro đàm thoại & Sóng âm thoại
  void _paintMic(Canvas canvas, Size size, double cx, double cy) {
    final micPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    // Mic capsule
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx, cy - 3), width: 8, height: 14),
        const Radius.circular(4),
      ),
      micPaint,
    );

    final linePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;

    // Mic cradle
    final cradleRect = Rect.fromCircle(center: Offset(cx, cy - 2), radius: 8);
    canvas.drawArc(cradleRect, 0, 3.14, false, linePaint);

    // Stand
    canvas.drawLine(Offset(cx, cy + 6), Offset(cx, cy + 10), linePaint);
    canvas.drawLine(Offset(cx - 5, cy + 10), Offset(cx + 5, cy + 10), linePaint);

    // Soundwaves
    final wavePaint = Paint()
      ..color = highlightColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.6
      ..strokeCap = StrokeCap.round;
    canvas.drawArc(Rect.fromCircle(center: Offset(cx, cy - 3), radius: 12), -0.7, 1.4, false, wavePaint);
  }

  /// 3. hard-schedule: Đồng hồ bấm giờ & Vạch giờ bận rộn
  void _paintClock(Canvas canvas, Size size, double cx, double cy) {
    final clockPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0;

    canvas.drawCircle(Offset(cx, cy), 10, clockPaint);

    // Clock hands (showing 3:00)
    final handPaint = Paint()
      ..color = accentColor
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(Offset(cx, cy), Offset(cx, cy - 6), handPaint);
    canvas.drawLine(Offset(cx, cy), Offset(cx + 5, cy), handPaint);

    // Top button
    canvas.drawLine(Offset(cx, cy - 10), Offset(cx, cy - 12), handPaint);
  }

  /// 4. uncomfortable: Chiếc khiên bảo vệ sự riêng tư
  void _paintShield(Canvas canvas, Size size, double cx, double cy) {
    final shieldPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;

    final path = Path()
      ..moveTo(cx, cy - 11)
      ..lineTo(cx + 9, cy - 6)
      ..quadraticBezierTo(cx + 9, cy + 5, cx, cy + 11)
      ..quadraticBezierTo(cx - 9, cy + 5, cx - 9, cy - 6)
      ..close();
    canvas.drawPath(path, shieldPaint);

    // Center lock or check
    final checkPaint = Paint()
      ..color = highlightColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;
    final checkPath = Path()
      ..moveTo(cx - 4, cy)
      ..lineTo(cx - 1, cy + 3)
      ..lineTo(cx + 4, cy - 2);
    canvas.drawPath(checkPath, checkPaint);
  }

  /// 5. no-suitable-program: Cuốn sách mở & La bàn lộ trình
  void _paintPuzzle(Canvas canvas, Size size, double cx, double cy) {
    final bookPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;

    final path = Path()
      ..moveTo(cx - 10, cy + 6)
      ..quadraticBezierTo(cx - 5, cy + 3, cx, cy + 5)
      ..quadraticBezierTo(cx + 5, cy + 3, cx + 10, cy + 6)
      ..lineTo(cx + 10, cy - 6)
      ..quadraticBezierTo(cx + 5, cy - 9, cx, cy - 7)
      ..quadraticBezierTo(cx - 5, cy - 9, cx - 10, cy - 6)
      ..close();
    canvas.drawPath(path, bookPaint);
    canvas.drawLine(Offset(cx, cy - 7), Offset(cx, cy + 5), bookPaint);

    // Compass spark
    final starPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy - 1), 2.5, starPaint);
  }

  /// 6. tutor-schedule: Hai mũi tên lịch lệch giờ
  void _paintCalendarShift(Canvas canvas, Size size, double cx, double cy) {
    final calPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;

    final rrect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx, cy), width: 20, height: 18),
      const Radius.circular(4),
    );
    canvas.drawRRect(rrect, calPaint);

    // Top rings
    canvas.drawLine(Offset(cx - 5, cy - 9), Offset(cx - 5, cy - 12), calPaint);
    canvas.drawLine(Offset(cx + 5, cy - 9), Offset(cx + 5, cy - 12), calPaint);

    // Header divider line
    final linePaint = Paint()
      ..color = highlightColor
      ..strokeWidth = 1.5;
    canvas.drawLine(Offset(cx - 9, cy - 4), Offset(cx + 9, cy - 4), linePaint);

    // Two dots (shifts)
    final dotPaint = Paint()
      ..color = const Color(0xFF38BDF8)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx - 4, cy + 3), 2.0, dotPaint);
    canvas.drawCircle(Offset(cx + 4, cy + 3), 2.0, dotPaint);
  }

  @override
  bool shouldRepaint(covariant _ExperienceVectorPainter oldDelegate) {
    return oldDelegate.id != id ||
        oldDelegate.accentColor != accentColor ||
        oldDelegate.isDark != isDark;
  }
}
