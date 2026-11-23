import 'dart:math' as math;

import 'package:flutter/material.dart';

export 'staggered_entrance.dart';

class MeliyaCircleIconButton extends StatelessWidget {
  const MeliyaCircleIconButton({
    required this.icon,
    required this.onTap,
    this.size = 40,
    this.iconSize = 20,
    this.backgroundColor = const Color(0xFF1D1D23),
    this.iconColor = Colors.white,
    this.borderColor,
    super.key,
  });

  final IconData icon;
  final VoidCallback onTap;
  final double size;
  final double iconSize;
  final Color backgroundColor;
  final Color iconColor;
  final Color? borderColor;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: backgroundColor,
      shape: CircleBorder(
        side: borderColor != null
            ? BorderSide(color: borderColor!, width: 1)
            : BorderSide.none,
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: SizedBox(
          width: size,
          height: size,
          child: Icon(icon, size: iconSize, color: iconColor),
        ),
      ),
    );
  }
}

class UkFlagWidget extends StatelessWidget {
  const UkFlagWidget({
    this.width = 24,
    this.height = 24,
    this.circular = true,
    this.borderRadius = 10,
    super.key,
  });

  final double width;
  final double height;
  final bool circular;
  final double borderRadius;

  @override
  Widget build(BuildContext context) {
    final size = math.min(width, height);
    final child = CustomPaint(
      size: Size(size, size),
      painter: _UkFlagPainter(),
    );
    return ClipOval(child: child);
  }
}

class _UkFlagPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    canvas.drawRect(
      Rect.fromLTWH(0, 0, w, h),
      Paint()..color = const Color(0xFF012169),
    );

    final whiteDiag = Paint()
      ..color = Colors.white
      ..strokeWidth = h * 0.22
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(w, h), whiteDiag);
    canvas.drawLine(Offset(w, 0), Offset(0, h), whiteDiag);

    final redDiag = Paint()
      ..color = const Color(0xFFC8102E)
      ..strokeWidth = h * 0.1
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(w, h), redDiag);
    canvas.drawLine(Offset(w, 0), Offset(0, h), redDiag);

    final whiteCross = Paint()..color = Colors.white;
    canvas.drawRect(Rect.fromLTWH(w * 0.36, 0, w * 0.28, h), whiteCross);
    canvas.drawRect(Rect.fromLTWH(0, h * 0.34, w, h * 0.32), whiteCross);

    final redCross = Paint()..color = const Color(0xFFC8102E);
    canvas.drawRect(Rect.fromLTWH(w * 0.42, 0, w * 0.16, h), redCross);
    canvas.drawRect(Rect.fromLTWH(0, h * 0.41, w, h * 0.18), redCross);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class VietnamFlagWidget extends StatelessWidget {
  const VietnamFlagWidget({this.size = 20, super.key});
  final double size;

  @override
  Widget build(BuildContext context) {
    return ClipOval(
      child: CustomPaint(
        size: Size.square(size),
        painter: _VietnamFlagPainter(),
      ),
    );
  }
}

class _VietnamFlagPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawRect(
      Rect.fromLTWH(0, 0, size.width, size.height),
      Paint()..color = const Color(0xFFDA251D),
    );
    final cx = size.width / 2;
    final cy = size.height / 2;
    final outerR = size.width * 0.32;
    final innerR = outerR * 0.4;
    final path = Path();
    for (var i = 0; i < 10; i++) {
      final r = i.isEven ? outerR : innerR;
      final angle = -math.pi / 2 + i * math.pi / 5;
      final x = cx + r * math.cos(angle);
      final y = cy + r * math.sin(angle);
      if (i == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    path.close();
    canvas.drawPath(path, Paint()..color = const Color(0xFFFFCD00));
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class QuarterProgressRing extends StatelessWidget {
  const QuarterProgressRing({
    required this.active,
    this.size = 22,
    this.progress = 0.25,
    super.key,
  });

  final bool active;
  final double size;
  final double progress;

  @override
  Widget build(BuildContext context) {
    return CustomPaint(
      size: Size.square(size),
      painter: _QuarterProgressRingPainter(active: active, progress: progress),
    );
  }
}

class _QuarterProgressRingPainter extends CustomPainter {
  _QuarterProgressRingPainter({required this.active, required this.progress});
  final bool active;
  final double progress;

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = size.width / 2 - 1.5;

    final borderPaint = Paint()
      ..color = active ? const Color(0xFFA855F7) : const Color(0xFF4B4B55)
      ..strokeWidth = 2
      ..style = PaintingStyle.stroke;
    canvas.drawCircle(center, radius, borderPaint);

    if (active) {
      final fillPaint = Paint()
        ..color = const Color(0xFFA855F7)
        ..style = PaintingStyle.fill;
      canvas.drawArc(
        Rect.fromCircle(center: center, radius: radius - 2.2),
        -math.pi / 2,
        math.pi * 2 * progress,
        true,
        fillPaint,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _QuarterProgressRingPainter old) =>
      old.active != active || old.progress != progress;
}

class MeliyaAvatarFace extends StatelessWidget {
  const MeliyaAvatarFace({this.size = 54, this.showHeart = false, super.key});

  final double size;
  final bool showHeart;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: size,
      height: size,
      child: Stack(
        clipBehavior: Clip.none,
        children: [
          Container(
            width: size,
            height: size,
            decoration: const BoxDecoration(
              shape: BoxShape.circle,
              color: Color(0xFF9E7BFF),
            ),
            child: CustomPaint(painter: _SmileyFacePainter()),
          ),
          if (showHeart)
            Positioned(
              right: -2,
              bottom: -2,
              child: Icon(
                Icons.favorite,
                color: const Color(0xFFEC4899),
                size: size * 0.34,
              ),
            ),
        ],
      ),
    );
  }
}

class _SmileyFacePainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final p = Paint()
      ..color = const Color(0xFF1E1B4B)
      ..style = PaintingStyle.fill;
    final eyeR = size.width * 0.06;
    canvas.drawCircle(Offset(size.width * 0.35, size.height * 0.42), eyeR, p);
    canvas.drawCircle(Offset(size.width * 0.65, size.height * 0.42), eyeR, p);

    final mouth = Paint()
      ..color = const Color(0xFF1E1B4B)
      ..strokeWidth = size.width * 0.055
      ..strokeCap = StrokeCap.round
      ..style = PaintingStyle.stroke;
    final path = Path()
      ..moveTo(size.width * 0.37, size.height * 0.62)
      ..quadraticBezierTo(
        size.width * 0.50,
        size.height * 0.70,
        size.width * 0.63,
        size.height * 0.62,
      );
    canvas.drawPath(path, mouth);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class MeliyaHomeIndicator extends StatelessWidget {
  const MeliyaHomeIndicator({super.key});

  @override
  Widget build(BuildContext context) => const SizedBox.shrink();
}

class CountryFlagWidget extends StatelessWidget {
  const CountryFlagWidget({
    required this.code,
    this.width = 40,
    this.height = 28,
    this.borderRadius = 6,
    super.key,
  });

  final String code;
  final double width;
  final double height;
  final double borderRadius;

  @override
  Widget build(BuildContext context) {
    final size = math.min(width, height);
    if (code == 'en' || code == 'uk') {
      return UkFlagWidget(
        width: size,
        height: size,
        circular: true,
      );
    }
    return ClipOval(
      child: SizedBox(
        width: size,
        height: size,
        child: CustomPaint(
          size: Size(size, size),
          painter: _CountryFlagPainter(code),
        ),
      ),
    );
  }
}

class _CountryFlagPainter extends CustomPainter {
  const _CountryFlagPainter(this.code);
  final String code;

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    void rect(double x, double y, double rw, double rh, Color c) =>
        canvas.drawRect(Rect.fromLTWH(x, y, rw, rh), Paint()..color = c);

    switch (code) {
      case 'vi':
      case 'zh':
        rect(0, 0, w, h, const Color(0xFFDA251D));
        _drawStar(
          canvas,
          Offset(
            code == 'zh' ? w * 0.26 : w / 2,
            code == 'zh' ? h * 0.34 : h / 2,
          ),
          h * (code == 'zh' ? 0.22 : 0.3),
          const Color(0xFFFFCD00),
        );
      case 'ja':
        rect(0, 0, w, h, Colors.white);
        canvas.drawCircle(
          Offset(w / 2, h / 2),
          h * 0.3,
          Paint()..color = const Color(0xFFBC002D),
        );
      case 'it':
        rect(0, 0, w / 3, h, const Color(0xFF009246));
        rect(w / 3, 0, w / 3, h, Colors.white);
        rect(2 * w / 3, 0, w / 3, h, const Color(0xFFCE2B37));
      case 'fr':
        rect(0, 0, w / 3, h, const Color(0xFF002395));
        rect(w / 3, 0, w / 3, h, Colors.white);
        rect(2 * w / 3, 0, w / 3, h, const Color(0xFFED2939));
      case 'de':
        rect(0, 0, w, h / 3, const Color(0xFF111111));
        rect(0, h / 3, w, h / 3, const Color(0xFFDD0000));
        rect(0, 2 * h / 3, w, h / 3, const Color(0xFFFFCE00));
      case 'pl':
        rect(0, 0, w, h / 2, Colors.white);
        rect(0, h / 2, w, h / 2, const Color(0xFFDC143C));
      case 'es':
        rect(0, 0, w, h * 0.25, const Color(0xFFAA151B));
        rect(0, h * 0.25, w, h * 0.5, const Color(0xFFF1BF00));
        rect(0, h * 0.75, w, h * 0.25, const Color(0xFFAA151B));
        rect(w * 0.22, h * 0.36, w * 0.14, h * 0.28, const Color(0xFFAA151B));
      case 'pt':
        rect(0, 0, w * 0.4, h, const Color(0xFF006600));
        rect(w * 0.4, 0, w * 0.6, h, const Color(0xFFFF0000));
        canvas.drawCircle(
          Offset(w * 0.4, h / 2),
          h * 0.22,
          Paint()..color = const Color(0xFFFFCC00),
        );
      case 'br':
        rect(0, 0, w, h, const Color(0xFF009C3B));
        final diamond = Path()
          ..moveTo(w / 2, h * 0.14)
          ..lineTo(w * 0.86, h / 2)
          ..lineTo(w / 2, h * 0.86)
          ..lineTo(w * 0.14, h / 2)
          ..close();
        canvas.drawPath(diamond, Paint()..color = const Color(0xFFFFDF00));
        canvas.drawCircle(
          Offset(w / 2, h / 2),
          h * 0.2,
          Paint()..color = const Color(0xFF002776),
        );
      case 'ko':
        rect(0, 0, w, h, Colors.white);
        canvas.drawArc(
          Rect.fromCircle(center: Offset(w / 2, h / 2), radius: h * 0.26),
          math.pi,
          math.pi,
          true,
          Paint()..color = const Color(0xFFCD2E3A),
        );
        canvas.drawArc(
          Rect.fromCircle(center: Offset(w / 2, h / 2), radius: h * 0.26),
          0,
          math.pi,
          true,
          Paint()..color = const Color(0xFF0047A0),
        );
      case 'tr':
        rect(0, 0, w, h, const Color(0xFFE30A17));
        canvas.drawCircle(
          Offset(w * 0.42, h / 2),
          h * 0.26,
          Paint()..color = Colors.white,
        );
        canvas.drawCircle(
          Offset(w * 0.47, h / 2),
          h * 0.21,
          Paint()..color = const Color(0xFFE30A17),
        );
        _drawStar(canvas, Offset(w * 0.65, h / 2), h * 0.12, Colors.white);
      case 'th':
        rect(0, 0, w, h, const Color(0xFFA51931));
        rect(0, h * 0.18, w, h * 0.64, Colors.white);
        rect(0, h * 0.34, w, h * 0.32, const Color(0xFF2D2A4A));
      default:
        rect(0, 0, w, h, const Color(0xFF334155));
    }
  }

  void _drawStar(Canvas canvas, Offset c, double r, Color color) {
    final path = Path();
    for (var i = 0; i < 10; i++) {
      final rad = i.isEven ? r : r * 0.4;
      final a = -math.pi / 2 + i * math.pi / 5;
      final x = c.dx + rad * math.cos(a);
      final y = c.dy + rad * math.sin(a);
      if (i == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    path.close();
    canvas.drawPath(path, Paint()..color = color);
  }

  @override
  bool shouldRepaint(covariant _CountryFlagPainter old) => old.code != code;
}
