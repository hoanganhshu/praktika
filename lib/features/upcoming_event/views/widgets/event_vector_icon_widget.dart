// lib/features/upcoming_event/views/widgets/event_vector_icon_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Icon vector tùy biến cho các thẻ sự kiện quan trọng sắp tới
/// Thay thế emoji thô bằng đồ họa vector sắc nét chuẩn theme Lavender
class EventVectorIconWidget extends StatelessWidget {
  final String id;
  final bool isSelected;

  const EventVectorIconWidget({
    super.key,
    required this.id,
    this.isSelected = false,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      width: 40,
      height: 40,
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
          size: const Size(24, 24),
          painter: _EventVectorPainter(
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

class _EventVectorPainter extends CustomPainter {
  final String id;
  final Color accentColor;
  final Color highlightColor;
  final bool isDark;

  _EventVectorPainter({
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
      case 'new_job':
        _paintBriefcase(canvas, size, cx, cy);
        break;
      case 'relocation':
        _paintGlobeFlight(canvas, size, cx, cy);
        break;
      case 'job_interview':
        _paintInterview(canvas, size, cx, cy);
        break;
      case 'upcoming_exam':
        _paintExam(canvas, size, cx, cy);
        break;
      case 'travel_abroad':
        _paintLuggage(canvas, size, cx, cy);
        break;
      case 'no_event':
        _paintCalmSpark(canvas, size, cx, cy);
        break;
      default:
        _paintBriefcase(canvas, size, cx, cy);
    }
  }

  /// 1. new_job: Cặp tài liệu Briefcase & Tia sáng thành công
  void _paintBriefcase(Canvas canvas, Size size, double cx, double cy) {
    final casePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    final rrect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx, cy + 2), width: 18, height: 13),
      const Radius.circular(3),
    );
    canvas.drawRRect(rrect, casePaint);

    // Handle
    final handlePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.8
      ..strokeCap = StrokeCap.round;
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx, cy - 6), width: 8, height: 5),
        const Radius.circular(2),
      ),
      handlePaint,
    );

    // Buckle
    final bucklePaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawRect(Rect.fromCenter(center: Offset(cx, cy + 2), width: 4, height: 4), bucklePaint);
  }

  /// 2. relocation: Máy bay & Đường bay vòng quanh
  void _paintGlobeFlight(Canvas canvas, Size size, double cx, double cy) {
    final orbitPaint = Paint()
      ..color = highlightColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.5;
    canvas.drawArc(Rect.fromCircle(center: Offset(cx, cy), radius: 9), 0.5, 4.5, false, orbitPaint);

    // Plane shape
    final planePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    canvas.save();
    canvas.translate(cx + 2, cy - 2);
    canvas.rotate(-0.5);

    final path = Path()
      ..moveTo(0, -9)
      ..lineTo(3, -2)
      ..lineTo(9, 1)
      ..lineTo(2, 2)
      ..lineTo(2, 6)
      ..lineTo(5, 8)
      ..lineTo(0, 7)
      ..lineTo(-5, 8)
      ..lineTo(-2, 6)
      ..lineTo(-2, 2)
      ..lineTo(-9, 1)
      ..lineTo(-3, -2)
      ..close();
    canvas.drawPath(path, planePaint);
    canvas.restore();
  }

  /// 3. job_interview: Micro đàm thoại / Tai nghe chuyên nghiệp
  void _paintInterview(Canvas canvas, Size size, double cx, double cy) {
    final headsetPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;

    // Headband
    canvas.drawArc(Rect.fromCircle(center: Offset(cx, cy - 2), radius: 8), 3.14, 3.14, false, headsetPaint);

    // Earcups
    final fillPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx - 8, cy), 3, fillPaint);
    canvas.drawCircle(Offset(cx + 8, cy), 3, fillPaint);

    // Boom mic
    final micPaint = Paint()
      ..color = const Color(0xFF38BDF8)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.8
      ..strokeCap = StrokeCap.round;
    final micPath = Path()
      ..moveTo(cx + 8, cy)
      ..quadraticBezierTo(cx + 6, cy + 8, cx, cy + 7);
    canvas.drawPath(micPath, micPaint);
    canvas.drawCircle(Offset(cx, cy + 7), 2, Paint()..color = const Color(0xFF38BDF8));
  }

  /// 4. upcoming_exam: Mũ cử nhân Graduation Cap & Bằng tốt nghiệp
  void _paintExam(Canvas canvas, Size size, double cx, double cy) {
    final capPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    // Cap diamond
    final diamond = Path()
      ..moveTo(cx, cy - 8)
      ..lineTo(cx + 10, cy - 3)
      ..lineTo(cx, cy + 2)
      ..lineTo(cx - 10, cy - 3)
      ..close();
    canvas.drawPath(diamond, capPaint);

    // Cap skull
    final skull = Path()
      ..moveTo(cx - 6, cy - 1)
      ..lineTo(cx - 6, cy + 4)
      ..quadraticBezierTo(cx, cy + 8, cx + 6, cy + 4)
      ..lineTo(cx + 6, cy - 1)
      ..close();
    canvas.drawPath(skull, Paint()..color = highlightColor);

    // Tassel
    final tasselPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.5;
    canvas.drawLine(Offset(cx, cy - 3), Offset(cx + 8, cy + 3), tasselPaint);
  }

  /// 5. travel_abroad: Vali du lịch kéo (Luggage) & Mặt trời
  void _paintLuggage(Canvas canvas, Size size, double cx, double cy) {
    final bagPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    final rrect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx - 2, cy + 2), width: 14, height: 18),
      const Radius.circular(3),
    );
    canvas.drawRRect(rrect, bagPaint);

    // Pull handle
    final handlePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.5;
    canvas.drawLine(Offset(cx - 5, cy - 7), Offset(cx - 5, cy - 11), handlePaint);
    canvas.drawLine(Offset(cx + 1, cy - 7), Offset(cx + 1, cy - 11), handlePaint);
    canvas.drawLine(Offset(cx - 5, cy - 11), Offset(cx + 1, cy - 11), handlePaint);

    // Wheels
    final wheelPaint = Paint()
      ..color = highlightColor
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx - 6, cy + 11), 1.5, wheelPaint);
    canvas.drawCircle(Offset(cx + 2, cy + 11), 1.5, wheelPaint);

    // Tropical sun
    final sunPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx + 8, cy - 6), 3.5, sunPaint);
  }

  /// 6. no_event: Ngôi sao thư thái / Cây thông thả
  void _paintCalmSpark(Canvas canvas, Size size, double cx, double cy) {
    final starPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    // Peaceful 4-point star
    final path = Path()
      ..moveTo(cx, cy - 9)
      ..quadraticBezierTo(cx, cy, cx + 9, cy)
      ..quadraticBezierTo(cx, cy, cx, cy + 9)
      ..quadraticBezierTo(cx, cy, cx - 9, cy)
      ..quadraticBezierTo(cx, cy, cx, cy - 9)
      ..close();
    canvas.drawPath(path, starPaint);

    // Glow aura
    final auraPaint = Paint()
      ..color = highlightColor.withValues(alpha: 0.3)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy), 11, auraPaint);
  }

  @override
  bool shouldRepaint(covariant _EventVectorPainter oldDelegate) {
    return oldDelegate.id != id ||
        oldDelegate.accentColor != accentColor ||
        oldDelegate.isDark != isDark;
  }
}
