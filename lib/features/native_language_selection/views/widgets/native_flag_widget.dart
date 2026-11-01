import 'dart:math' as math;
import 'package:flutter/material.dart';
import '../../models/native_language_model.dart';

class NativeFlagWidget extends StatelessWidget {
  final NativeFlagType flagType;
  final double width;
  final double height;
  final double borderRadius;

  const NativeFlagWidget({
    super.key,
    required this.flagType,
    this.width = 48,
    this.height = 36,
    this.borderRadius = 10,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      width: width,
      height: height,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(borderRadius),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.3),
            blurRadius: 4,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(borderRadius),
        child: _buildFlag(),
      ),
    );
  }

  Widget _buildFlag() {
    switch (flagType) {
      case NativeFlagType.vietnam:
        return const _VietnamFlag();
      case NativeFlagType.uk:
        return const _UkFlag();
      case NativeFlagType.italy:
        return const _ItalyFlag();
      case NativeFlagType.brazil:
        return const _BrazilFlag();
      case NativeFlagType.portugal:
        return const _PortugalFlag();
      case NativeFlagType.spain:
        return const _SpainFlag();
      case NativeFlagType.france:
        return const _FranceFlag();
      case NativeFlagType.japan:
        return const _JapanFlag();
    }
  }
}

// 1. Vietnam Flag
class _VietnamFlag extends StatelessWidget {
  const _VietnamFlag();

  @override
  Widget build(BuildContext context) {
    return CustomPaint(
      painter: _VietnamFlagPainter(),
      child: const SizedBox.expand(),
    );
  }
}

class _VietnamFlagPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final bg = Paint()..color = const Color(0xFFDA251D);
    canvas.drawRect(Offset.zero & size, bg);

    final starPaint = Paint()
      ..color = const Color(0xFFFFDD00)
      ..style = PaintingStyle.fill;

    final center = Offset(size.width * 0.5, size.height * 0.5);
    final outerR = size.height * 0.38;
    final innerR = outerR * 0.38;

    final path = Path();
    for (int i = 0; i < 10; i++) {
      final r = i.isEven ? outerR : innerR;
      final angle = -math.pi / 2 + i * (math.pi / 5);
      final x = center.dx + r * math.cos(angle);
      final y = center.dy + r * math.sin(angle);
      if (i == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    path.close();
    canvas.drawPath(path, starPaint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

// 2. UK Flag
class _UkFlag extends StatelessWidget {
  const _UkFlag();

  @override
  Widget build(BuildContext context) {
    return CustomPaint(
      painter: _UkFlagPainter(),
      child: const SizedBox.expand(),
    );
  }
}

class _UkFlagPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final bgPaint = Paint()..color = const Color(0xFF012169);
    canvas.drawRect(Offset.zero & size, bgPaint);

    final whiteDiag = Paint()
      ..color = Colors.white
      ..strokeWidth = size.height * 0.22
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(size.width, size.height), whiteDiag);
    canvas.drawLine(Offset(size.width, 0), Offset(0, size.height), whiteDiag);

    final redDiag = Paint()
      ..color = const Color(0xFFC8102E)
      ..strokeWidth = size.height * 0.09
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(size.width, size.height), redDiag);
    canvas.drawLine(Offset(size.width, 0), Offset(0, size.height), redDiag);

    final whiteCross = Paint()
      ..color = Colors.white
      ..strokeWidth = size.height * 0.35
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset(size.width / 2, 0), Offset(size.width / 2, size.height), whiteCross);
    canvas.drawLine(Offset(0, size.height / 2), Offset(size.width, size.height / 2), whiteCross);

    final redCross = Paint()
      ..color = const Color(0xFFC8102E)
      ..strokeWidth = size.height * 0.22
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset(size.width / 2, 0), Offset(size.width / 2, size.height), redCross);
    canvas.drawLine(Offset(0, size.height / 2), Offset(size.width, size.height / 2), redCross);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

// 3. Italy Flag
class _ItalyFlag extends StatelessWidget {
  const _ItalyFlag();

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(child: Container(color: const Color(0xFF009246))),
        Expanded(child: Container(color: Colors.white)),
        Expanded(child: Container(color: const Color(0xFFCE2B37))),
      ],
    );
  }
}

// 4. Brazil Flag
class _BrazilFlag extends StatelessWidget {
  const _BrazilFlag();

  @override
  Widget build(BuildContext context) {
    return Container(
      color: const Color(0xFF009C3B),
      child: Center(
        child: Stack(
          alignment: Alignment.center,
          children: [
            Transform.rotate(
              angle: math.pi / 4,
              child: Container(
                width: 22,
                height: 22,
                color: const Color(0xFFFFDF00),
              ),
            ),
            Container(
              width: 12,
              height: 12,
              decoration: const BoxDecoration(
                color: Color(0xFF002776),
                shape: BoxShape.circle,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

// 5. Portugal Flag
class _PortugalFlag extends StatelessWidget {
  const _PortugalFlag();

  @override
  Widget build(BuildContext context) {
    return Stack(
      alignment: Alignment.center,
      children: [
        Row(
          children: [
            Expanded(flex: 2, child: Container(color: const Color(0xFF046A38))),
            Expanded(flex: 3, child: Container(color: const Color(0xFFDA291C))),
          ],
        ),
        Positioned(
          left: 14,
          child: Container(
            width: 11,
            height: 11,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              color: const Color(0xFFDA291C),
              border: Border.all(color: const Color(0xFFFFDF00), width: 1.5),
            ),
          ),
        ),
      ],
    );
  }
}

// 6. Spain Flag
class _SpainFlag extends StatelessWidget {
  const _SpainFlag();

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Expanded(flex: 1, child: Container(color: const Color(0xFFAA151B))),
        Expanded(
          flex: 2,
          child: Container(
            color: const Color(0xFFF1BF00),
            child: Align(
              alignment: const Alignment(-0.5, 0.0),
              child: Container(
                width: 6,
                height: 10,
                decoration: BoxDecoration(
                  color: const Color(0xFFAA151B).withValues(alpha: 0.85),
                  borderRadius: BorderRadius.circular(1.5),
                ),
              ),
            ),
          ),
        ),
        Expanded(flex: 1, child: Container(color: const Color(0xFFAA151B))),
      ],
    );
  }
}

// 7. France Flag
class _FranceFlag extends StatelessWidget {
  const _FranceFlag();

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(child: Container(color: const Color(0xFF002654))),
        Expanded(child: Container(color: Colors.white)),
        Expanded(child: Container(color: const Color(0xFFCE1126))),
      ],
    );
  }
}

// 8. Japan Flag
class _JapanFlag extends StatelessWidget {
  const _JapanFlag();

  @override
  Widget build(BuildContext context) {
    return Container(
      color: Colors.white,
      child: Center(
        child: Container(
          width: 18,
          height: 18,
          decoration: const BoxDecoration(
            color: Color(0xFFBC002D),
            shape: BoxShape.circle,
          ),
        ),
      ),
    );
  }
}
