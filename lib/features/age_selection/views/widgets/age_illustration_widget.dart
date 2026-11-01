// lib/features/age_selection/views/widgets/age_illustration_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Widget minh họa vector cho từng nhóm tuổi (Age Group Illustration)
/// Render sắc nét chuẩn vector, tự động thích ứng với Lavender White & Dark Theme
class AgeIllustrationWidget extends StatelessWidget {
  final String ageId;
  final bool isSelected;

  const AgeIllustrationWidget({
    super.key,
    required this.ageId,
    this.isSelected = false,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      decoration: BoxDecoration(
        color: isSelected
            ? (colors.isDark ? const Color(0xFF2C2442) : const Color(0xFFF3EBFF))
            : (colors.isDark ? const Color(0xFF201B31) : const Color(0xFFFAF7FF)),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: isSelected
              ? colors.primaryDark.withValues(alpha: 0.5)
              : colors.border.withValues(alpha: 0.6),
          width: 1.0,
        ),
      ),
      child: Center(
        child: CustomPaint(
          size: const Size(64, 64),
          painter: _AgeVectorPainter(
            ageId: ageId,
            accentColor: isSelected ? colors.primaryDark : colors.primary,
            highlightColor: colors.primaryLight,
            isDark: colors.isDark,
          ),
        ),
      ),
    );
  }
}

class _AgeVectorPainter extends CustomPainter {
  final String ageId;
  final Color accentColor;
  final Color highlightColor;
  final bool isDark;

  _AgeVectorPainter({
    required this.ageId,
    required this.accentColor,
    required this.highlightColor,
    required this.isDark,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height / 2;

    switch (ageId) {
      case '18-24':
        _paintGenZ(canvas, size, cx, cy);
        break;
      case '25-34':
        _paintCareer(canvas, size, cx, cy);
        break;
      case '35-44':
        _paintLeader(canvas, size, cx, cy);
        break;
      case '45+':
        _paintMentor(canvas, size, cx, cy);
        break;
      default:
        _paintGenZ(canvas, size, cx, cy);
    }
  }

  /// 18-24: Sinh viên trẻ trung - Tai nghe chụp tai phong cách + Mũ tốt nghiệp / Ngôi sao
  void _paintGenZ(Canvas canvas, Size size, double cx, double cy) {
    final bgPaint = Paint()
      ..color = highlightColor.withValues(alpha: 0.2)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy), 26, bgPaint);

    final linePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3.0
      ..strokeCap = StrokeCap.round;

    // Headphone band
    final bandRect = Rect.fromCircle(center: Offset(cx, cy - 2), radius: 16);
    canvas.drawArc(bandRect, 3.14, 3.14, false, linePaint);

    // Left earcup
    final fillPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx - 16, cy + 2), width: 8, height: 16),
        const Radius.circular(4),
      ),
      fillPaint,
    );
    // Right earcup
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx + 16, cy + 2), width: 8, height: 16),
        const Radius.circular(4),
      ),
      fillPaint,
    );

    // Graduation / sparkle star
    final starPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy + 4), 5, starPaint);
  }

  /// 25-34: Công sở / Khởi nghiệp - Laptop hiện đại & Tia lửa sáng tạo
  void _paintCareer(Canvas canvas, Size size, double cx, double cy) {
    final bgPaint = Paint()
      ..color = highlightColor.withValues(alpha: 0.2)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy), 26, bgPaint);

    final screenPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.5
      ..strokeCap = StrokeCap.round;

    // Laptop screen
    final screenRRect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx, cy - 4), width: 30, height: 20),
      const Radius.circular(4),
    );
    canvas.drawRRect(screenRRect, screenPaint);

    // Screen content glow
    final codeLinePaint = Paint()
      ..color = highlightColor
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(Offset(cx - 8, cy - 6), Offset(cx + 6, cy - 6), codeLinePaint);
    canvas.drawLine(Offset(cx - 8, cy - 2), Offset(cx + 2, cy - 2), codeLinePaint);

    // Laptop base
    final basePaint = Paint()
      ..color = accentColor
      ..strokeWidth = 3.5
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(Offset(cx - 19, cy + 9), Offset(cx + 19, cy + 9), basePaint);

    // Sparkle star at top right
    final sparkPaint = Paint()
      ..color = const Color(0xFF38BDF8)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx + 16, cy - 14), 4, sparkPaint);
  }

  /// 35-44: Quản lý / Chuyên gia - Cặp tài liệu Briefcase & Biểu đồ tăng trưởng
  void _paintLeader(Canvas canvas, Size size, double cx, double cy) {
    final bgPaint = Paint()
      ..color = highlightColor.withValues(alpha: 0.2)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy), 26, bgPaint);

    final casePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.fill;

    // Briefcase body
    final caseRRect = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx, cy + 2), width: 34, height: 22),
      const Radius.circular(6),
    );
    canvas.drawRRect(caseRRect, casePaint);

    // Briefcase handle
    final handlePaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.5
      ..strokeCap = StrokeCap.round;
    final handleRect = Rect.fromCenter(center: Offset(cx, cy - 10), width: 14, height: 8);
    canvas.drawRRect(RRect.fromRectAndRadius(handleRect, const Radius.circular(3)), handlePaint);

    // Buckle / Accent stripe
    final stripePaint = Paint()
      ..color = isDark ? const Color(0xFF1C182B) : Colors.white
      ..strokeWidth = 2.0;
    canvas.drawLine(Offset(cx - 17, cy), Offset(cx + 17, cy), stripePaint);

    final lockPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(center: Offset(cx, cy), width: 6, height: 6),
        const Radius.circular(2),
      ),
      lockPaint,
    );
  }

  /// 45+: Điềm đạm / Trưởng thành - Cuốn sách mở & Cặp kính tri thức
  void _paintMentor(Canvas canvas, Size size, double cx, double cy) {
    final bgPaint = Paint()
      ..color = highlightColor.withValues(alpha: 0.2)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy), 26, bgPaint);

    final bookPaint = Paint()
      ..color = accentColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.5
      ..strokeCap = StrokeCap.round;

    // Open book pages
    final path = Path()
      ..moveTo(cx - 16, cy + 8)
      ..quadraticBezierTo(cx - 8, cy + 3, cx, cy + 6)
      ..quadraticBezierTo(cx + 8, cy + 3, cx + 16, cy + 8)
      ..lineTo(cx + 16, cy - 6)
      ..quadraticBezierTo(cx + 8, cy - 11, cx, cy - 8)
      ..quadraticBezierTo(cx - 8, cy - 11, cx - 16, cy - 6)
      ..close();
    canvas.drawPath(path, bookPaint);

    // Spine line
    canvas.drawLine(Offset(cx, cy - 7), Offset(cx, cy + 6), bookPaint);

    // Glasses
    final glassesPaint = Paint()
      ..color = const Color(0xFFC084FC)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0;
    canvas.drawCircle(Offset(cx - 7, cy - 13), 5, glassesPaint);
    canvas.drawCircle(Offset(cx + 7, cy - 13), 5, glassesPaint);
    canvas.drawLine(Offset(cx - 2, cy - 13), Offset(cx + 2, cy - 13), glassesPaint);
  }

  @override
  bool shouldRepaint(covariant _AgeVectorPainter oldDelegate) {
    return oldDelegate.ageId != ageId ||
        oldDelegate.accentColor != accentColor ||
        oldDelegate.isDark != isDark;
  }
}
