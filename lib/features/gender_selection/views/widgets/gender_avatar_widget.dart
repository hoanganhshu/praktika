// lib/features/gender_selection/views/widgets/gender_avatar_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/gender_model.dart';

class GenderAvatarWidget extends StatelessWidget {
  final GenderType type;
  final double size;

  const GenderAvatarWidget({
    super.key,
    required this.type,
    this.size = 52,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    Color bgColor;
    Color borderColor;

    switch (type) {
      case GenderType.male:
        bgColor = colors.isDark
            ? const Color(0xFF1E2638)
            : const Color(0xFFEFF6FF);
        borderColor = colors.isDark
            ? const Color(0xFF3B82F6).withValues(alpha: 0.3)
            : const Color(0xFF93C5FD);
        break;
      case GenderType.female:
        bgColor = colors.isDark
            ? const Color(0xFF2E1C32)
            : const Color(0xFFFDF2F8);
        borderColor = colors.isDark
            ? const Color(0xFFEC4899).withValues(alpha: 0.3)
            : const Color(0xFFFBCFE8);
        break;
      case GenderType.other:
        bgColor = colors.isDark
            ? const Color(0xFF281E38)
            : const Color(0xFFFAF5FF);
        borderColor = colors.isDark
            ? colors.primaryDark.withValues(alpha: 0.3)
            : colors.primaryLight;
        break;
    }

    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        color: bgColor,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: borderColor, width: 1.2),
        boxShadow: colors.cardShadow,
      ),
      child: Center(
        child: CustomPaint(
          size: Size(size * 0.65, size * 0.65),
          painter: _GenderVectorPainter(
            type: type,
            colors: colors,
          ),
        ),
      ),
    );
  }
}

class _GenderVectorPainter extends CustomPainter {
  final GenderType type;
  final AppPalette colors;

  _GenderVectorPainter({
    required this.type,
    required this.colors,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height / 2;

    switch (type) {
      case GenderType.male:
        _paintMale(canvas, size, cx, cy);
        break;
      case GenderType.female:
        _paintFemale(canvas, size, cx, cy);
        break;
      case GenderType.other:
        _paintOther(canvas, size, cx, cy);
        break;
    }
  }

  /// Nam: Avatar tối giản với tóc ngắn vuốt & áo sơ mi cổ V
  void _paintMale(Canvas canvas, Size size, double cx, double cy) {
    const skinColor = Color(0xFFFFD1A9);
    const hairColor = Color(0xFF3B82F6);
    const shirtColor = Color(0xFF60A5FA);

    // Hair
    final hairPaint = Paint()
      ..color = hairColor
      ..style = PaintingStyle.fill;
    final hairPath = Path()
      ..moveTo(cx - 9, cy - 3)
      ..cubicTo(cx - 10, cy - 14, cx + 10, cy - 14, cx + 9, cy - 3)
      ..close();
    canvas.drawPath(hairPath, hairPaint);

    // Head
    final headPaint = Paint()
      ..color = skinColor
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy - 3), 7.5, headPaint);

    // Shirt & Shoulders
    final shirtPaint = Paint()
      ..color = shirtColor
      ..style = PaintingStyle.fill;
    final bodyPath = Path()
      ..moveTo(cx - 12, cy + 13)
      ..lineTo(cx - 12, cy + 10)
      ..cubicTo(cx - 10, cy + 5, cx - 4, cy + 4, cx, cy + 7)
      ..cubicTo(cx + 4, cy + 4, cx + 10, cy + 5, cx + 12, cy + 10)
      ..lineTo(cx + 12, cy + 13)
      ..close();
    canvas.drawPath(bodyPath, shirtPaint);
  }

  /// Nữ: Avatar phong cách với tóc bồng bềnh & áo cổ tròn
  void _paintFemale(Canvas canvas, Size size, double cx, double cy) {
    const skinColor = Color(0xFFFFD1A9);
    const hairColor = Color(0xFFEC4899);
    const shirtColor = Color(0xFFF472B6);

    // Flowing hair behind head
    final hairPaint = Paint()
      ..color = hairColor
      ..style = PaintingStyle.fill;
    final hairBackPath = Path()
      ..moveTo(cx - 11, cy + 7)
      ..cubicTo(cx - 13, cy - 12, cx + 13, cy - 12, cx + 11, cy + 7)
      ..cubicTo(cx + 8, cy + 3, cx + 6, cy - 4, cx, cy - 4)
      ..cubicTo(cx - 6, cy - 4, cx - 8, cy + 3, cx - 11, cy + 7)
      ..close();
    canvas.drawPath(hairBackPath, hairPaint);

    // Head
    final headPaint = Paint()
      ..color = skinColor
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx, cy - 2), 7.5, headPaint);

    // Front hair bangs
    final bangsPath = Path()
      ..moveTo(cx - 8, cy - 3)
      ..cubicTo(cx - 6, cy - 10, cx + 6, cy - 10, cx + 8, cy - 3)
      ..cubicTo(cx + 3, cy - 7, cx - 3, cy - 7, cx - 8, cy - 3)
      ..close();
    canvas.drawPath(bangsPath, hairPaint);

    // Shirt & Shoulders
    final shirtPaint = Paint()
      ..color = shirtColor
      ..style = PaintingStyle.fill;
    final bodyPath = Path()
      ..moveTo(cx - 11, cy + 13)
      ..lineTo(cx - 11, cy + 10)
      ..cubicTo(cx - 8, cy + 6, cx - 4, cy + 5, cx, cy + 8)
      ..cubicTo(cx + 4, cy + 5, cx + 8, cy + 6, cx + 11, cy + 10)
      ..lineTo(cx + 11, cy + 13)
      ..close();
    canvas.drawPath(bodyPath, shirtPaint);
  }

  /// Khác / Non-binary: Biểu tượng Tinh tú tỏa sáng đa sắc gradient tím
  void _paintOther(Canvas canvas, Size size, double cx, double cy) {
    final starPaint = Paint()
      ..shader = const LinearGradient(
        colors: [Color(0xFF8B5CF6), Color(0xFFC084FC), Color(0xFFF472B6)],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(Rect.fromCircle(center: Offset(cx, cy), radius: 12))
      ..style = PaintingStyle.fill;

    // 4-point star
    final starPath = Path()
      ..moveTo(cx, cy - 12)
      ..quadraticBezierTo(cx, cy, cx + 12, cy)
      ..quadraticBezierTo(cx, cy, cx, cy + 12)
      ..quadraticBezierTo(cx, cy, cx - 12, cy)
      ..quadraticBezierTo(cx, cy, cx, cy - 12)
      ..close();
    canvas.drawPath(starPath, starPaint);

    // Small sparkles
    final sparkPaint = Paint()
      ..color = const Color(0xFFFBBF24)
      ..style = PaintingStyle.fill;
    canvas.drawCircle(Offset(cx + 9, cy - 9), 2.2, sparkPaint);
    canvas.drawCircle(Offset(cx - 9, cy + 9), 1.8, sparkPaint);
  }

  @override
  bool shouldRepaint(covariant _GenderVectorPainter oldDelegate) {
    return oldDelegate.type != type || oldDelegate.colors.isDark != colors.isDark;
  }
}
