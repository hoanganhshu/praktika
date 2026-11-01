// lib/features/few_more_questions/views/widgets/target_milestone_illustration.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Minh họa vector "Cán đích mục tiêu / Chỉ còn vài câu hỏi nữa thôi"
/// Tự động thích ứng màu sắc và ánh sáng theo Theme Light & Dark
class TargetMilestoneIllustration extends StatelessWidget {
  final double height;

  const TargetMilestoneIllustration({
    super.key,
    this.height = 200,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return SizedBox(
      height: height,
      width: double.infinity,
      child: Center(
        child: CustomPaint(
          size: Size(260, height),
          painter: _MilestoneVectorPainter(
            primaryColor: colors.primary,
            darkAccent: colors.primaryDark,
            lightAccent: colors.primaryLight,
            isDark: colors.isDark,
          ),
        ),
      ),
    );
  }
}

class _MilestoneVectorPainter extends CustomPainter {
  final Color primaryColor;
  final Color darkAccent;
  final Color lightAccent;
  final bool isDark;

  _MilestoneVectorPainter({
    required this.primaryColor,
    required this.darkAccent,
    required this.lightAccent,
    required this.isDark,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height / 2;

    // 1. Vòng hào quang phát sáng mềm mại ở hậu cảnh
    final haloPaint = Paint()
      ..color = primaryColor.withValues(alpha: isDark ? 0.15 : 0.10)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy - 10), 68, haloPaint);

    final innerHalo = Paint()
      ..color = lightAccent.withValues(alpha: isDark ? 0.22 : 0.18)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy - 10), 44, innerHalo);

    // 2. Đường cong quỹ đạo bay tới mục tiêu (Dashed/Smooth Orbit path)
    final orbitPaint = Paint()
      ..color = primaryColor.withValues(alpha: 0.35)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0;

    final path = Path()
      ..moveTo(cx - 90, cy + 50)
      ..cubicTo(cx - 50, cy + 40, cx - 30, cy + 10, cx + 10, cy - 20)
      ..cubicTo(cx + 40, cy - 40, cx + 70, cy - 50, cx + 80, cy - 55);
    canvas.drawPath(path, orbitPaint);

    // 3. Tên lửa tăng tốc hướng tới vạch đích (Rocket Body)
    canvas.save();
    canvas.translate(cx - 5, cy - 15);
    canvas.rotate(0.65); // 37 degrees tilt upward

    // Rocket flames
    final flamePaint = Paint()
      ..color = const Color(0xFFF59E0B)
      ..style = PaintingStyle.fill;
    final flamePath = Path()
      ..moveTo(-6, 24)
      ..lineTo(0, 36)
      ..lineTo(6, 24)
      ..close();
    canvas.drawPath(flamePath, flamePaint);

    final innerFlame = Paint()
      ..color = const Color(0xFFFDE047)
      ..style = PaintingStyle.fill;
    final innerFlamePath = Path()
      ..moveTo(-3, 24)
      ..lineTo(0, 31)
      ..lineTo(3, 24)
      ..close();
    canvas.drawPath(innerFlamePath, innerFlame);

    // Rocket body
    final bodyPaint = Paint()
      ..color = isDark ? Colors.white : const Color(0xFFFFFFFF)
      ..style = PaintingStyle.fill;
    final bodyStroke = Paint()
      ..color = darkAccent
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0;

    final rocketPath = Path()
      ..moveTo(0, -28)
      ..cubicTo(12, -10, 12, 16, 10, 24)
      ..lineTo(-10, 24)
      ..cubicTo(-12, 16, -12, -10, 0, -28)
      ..close();
    canvas.drawPath(rocketPath, bodyPaint);
    canvas.drawPath(rocketPath, bodyStroke);

    // Rocket nose cone
    final nosePaint = Paint()
      ..color = darkAccent
      ..style = PaintingStyle.fill;
    final nosePath = Path()
      ..moveTo(0, -28)
      ..cubicTo(7, -18, 7, -12, 6, -10)
      ..lineTo(-6, -10)
      ..cubicTo(-7, -12, -7, -18, 0, -28)
      ..close();
    canvas.drawPath(nosePath, nosePaint);

    // Rocket window (Circular porthole)
    final windowPaint = Paint()
      ..color = const Color(0xFF38BDF8)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(const Offset(0, 2), 6, windowPaint);

    final windowBorder = Paint()
      ..color = darkAccent
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.8;
    canvas.drawCircle(const Offset(0, 2), 6, windowBorder);

    // Left & Right rocket fins
    final finPaint = Paint()
      ..color = primaryColor
      ..style = PaintingStyle.fill;
    final leftFin = Path()
      ..moveTo(-10, 12)
      ..lineTo(-18, 26)
      ..lineTo(-10, 22)
      ..close();
    canvas.drawPath(leftFin, finPaint);

    final rightFin = Path()
      ..moveTo(10, 12)
      ..lineTo(18, 26)
      ..lineTo(10, 22)
      ..close();
    canvas.drawPath(rightFin, finPaint);

    canvas.restore();

    // 4. Cột cờ vạch đích (Finish Flag at summit)
    final flagPole = Paint()
      ..color = darkAccent
      ..strokeWidth = 2.5
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(Offset(cx + 70, cy - 35), Offset(cx + 70, cy - 70), flagPole);

    final flagPaint = Paint()
      ..color = const Color(0xFFEC4899)
      ..style = PaintingStyle.fill;
    final flagPath = Path()
      ..moveTo(cx + 70, cy - 70)
      ..lineTo(cx + 92, cy - 60)
      ..lineTo(cx + 70, cy - 50)
      ..close();
    canvas.drawPath(flagPath, flagPaint);

    // 5. Các hạt sao lấp lánh (Sparkle stars)
    _drawSparkle(canvas, cx - 65, cy - 30, 6, const Color(0xFFFBBF24));
    _drawSparkle(canvas, cx + 45, cy + 15, 4.5, lightAccent);
    _drawSparkle(canvas, cx - 35, cy + 45, 5, const Color(0xFF38BDF8));
    _drawSparkle(canvas, cx + 80, cy - 10, 5, primaryColor);
  }

  void _drawSparkle(Canvas canvas, double x, double y, double radius, Color color) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.fill;
    final path = Path()
      ..moveTo(x, y - radius)
      ..quadraticBezierTo(x, y, x + radius, y)
      ..quadraticBezierTo(x, y, x, y + radius)
      ..quadraticBezierTo(x, y, x - radius, y)
      ..quadraticBezierTo(x, y, x, y - radius)
      ..close();
    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(covariant _MilestoneVectorPainter oldDelegate) {
    return oldDelegate.primaryColor != primaryColor ||
        oldDelegate.darkAccent != darkAccent ||
        oldDelegate.isDark != isDark;
  }
}
