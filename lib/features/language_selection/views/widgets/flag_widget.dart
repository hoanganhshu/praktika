import 'dart:math' as math;
import 'package:flutter/material.dart';
import '../../../../core/theme/app_colors.dart';
import '../../models/language_model.dart';

class FlagWidget extends StatelessWidget {
  final FlagType flagType;
  final double width;
  final double height;
  final double borderRadius;

  const FlagWidget({
    super.key,
    required this.flagType,
    this.width = 64,
    this.height = 48,
    this.borderRadius = 12,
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
            color: Colors.black.withValues(alpha: 0.35),
            blurRadius: 6,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(borderRadius),
        child: _buildFlagContent(),
      ),
    );
  }

  Widget _buildFlagContent() {
    switch (flagType) {
      case FlagType.uk:
        return const _UkFlag();
      case FlagType.spain:
        return const _SpainFlag();
      case FlagType.japan:
        return const _JapanFlag();
      case FlagType.france:
        return const _FranceFlag();
      case FlagType.germany:
        return const _GermanyFlag();
      case FlagType.southKorea:
        return const _KoreaFlag();
      case FlagType.italy:
        return const _ItalyFlag();
      case FlagType.portugal:
        return const _PortugalFlag();
      case FlagType.brazil:
        return const _BrazilFlag();
      case FlagType.china:
        return const _ChinaFlag();
      case FlagType.russia:
        return const _RussiaFlag();
      case FlagType.thailand:
        return const _ThailandFlag();
    }
  }
}

// 1. UK Flag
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
    final bgPaint = Paint()..color = AppColors.navyUk;
    canvas.drawRect(Offset.zero & size, bgPaint);

    final whiteDiag = Paint()
      ..color = Colors.white
      ..strokeWidth = size.height * 0.22
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(size.width, size.height), whiteDiag);
    canvas.drawLine(Offset(size.width, 0), Offset(0, size.height), whiteDiag);

    final redDiag = Paint()
      ..color = AppColors.redUk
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
      ..color = AppColors.redUk
      ..strokeWidth = size.height * 0.22
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset(size.width / 2, 0), Offset(size.width / 2, size.height), redCross);
    canvas.drawLine(Offset(0, size.height / 2), Offset(size.width, size.height / 2), redCross);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

// 2. Spain Flag
class _SpainFlag extends StatelessWidget {
  const _SpainFlag();

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Expanded(flex: 1, child: Container(color: AppColors.redSpain)),
        Expanded(
          flex: 2,
          child: Container(
            color: AppColors.yellowSpain,
            child: Align(
              alignment: const Alignment(-0.5, 0.0),
              child: Container(
                width: 10,
                height: 14,
                decoration: BoxDecoration(
                  color: AppColors.redSpain.withValues(alpha: 0.85),
                  borderRadius: BorderRadius.circular(2),
                ),
              ),
            ),
          ),
        ),
        Expanded(flex: 1, child: Container(color: AppColors.redSpain)),
      ],
    );
  }
}

// 3. Japan Flag
class _JapanFlag extends StatelessWidget {
  const _JapanFlag();

  @override
  Widget build(BuildContext context) {
    return Container(
      color: Colors.white,
      child: Center(
        child: Container(
          width: 24,
          height: 24,
          decoration: const BoxDecoration(
            color: AppColors.redJapan,
            shape: BoxShape.circle,
          ),
        ),
      ),
    );
  }
}

// 4. France Flag
class _FranceFlag extends StatelessWidget {
  const _FranceFlag();

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(child: Container(color: AppColors.blueFrance)),
        Expanded(child: Container(color: Colors.white)),
        Expanded(child: Container(color: AppColors.redFrance)),
      ],
    );
  }
}

// 5. Germany Flag
class _GermanyFlag extends StatelessWidget {
  const _GermanyFlag();

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Expanded(child: Container(color: Colors.black)),
        Expanded(child: Container(color: AppColors.redGermany)),
        Expanded(child: Container(color: AppColors.yellowGermany)),
      ],
    );
  }
}

// 6. South Korea Flag
class _KoreaFlag extends StatelessWidget {
  const _KoreaFlag();

  @override
  Widget build(BuildContext context) {
    return Container(
      color: Colors.white,
      child: Stack(
        alignment: Alignment.center,
        children: [
          // Taegeuk circle
          Container(
            width: 22,
            height: 22,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              gradient: const LinearGradient(
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
                colors: [AppColors.redKorea, AppColors.blueKorea],
              ),
              boxShadow: [
                BoxShadow(
                  color: Colors.black.withValues(alpha: 0.1),
                  blurRadius: 2,
                )
              ],
            ),
          ),
          // Simplified trigram marks
          Positioned(
            top: 5,
            left: 8,
            child: Transform.rotate(
              angle: math.pi / 4,
              child: Container(width: 8, height: 2, color: Colors.black),
            ),
          ),
          Positioned(
            top: 5,
            right: 8,
            child: Transform.rotate(
              angle: -math.pi / 4,
              child: Container(width: 8, height: 2, color: Colors.black),
            ),
          ),
          Positioned(
            bottom: 5,
            left: 8,
            child: Transform.rotate(
              angle: -math.pi / 4,
              child: Container(width: 8, height: 2, color: Colors.black),
            ),
          ),
          Positioned(
            bottom: 5,
            right: 8,
            child: Transform.rotate(
              angle: math.pi / 4,
              child: Container(width: 8, height: 2, color: Colors.black),
            ),
          ),
        ],
      ),
    );
  }
}

// 7. Italy Flag
class _ItalyFlag extends StatelessWidget {
  const _ItalyFlag();

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(child: Container(color: AppColors.greenItaly)),
        Expanded(child: Container(color: Colors.white)),
        Expanded(child: Container(color: AppColors.redItaly)),
      ],
    );
  }
}

// 8. Portugal Flag
class _PortugalFlag extends StatelessWidget {
  const _PortugalFlag();

  @override
  Widget build(BuildContext context) {
    return Stack(
      alignment: Alignment.center,
      children: [
        Row(
          children: [
            Expanded(flex: 2, child: Container(color: AppColors.greenPortugal)),
            Expanded(flex: 3, child: Container(color: AppColors.redPortugal)),
          ],
        ),
        Positioned(
          left: 20,
          child: Container(
            width: 14,
            height: 14,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              color: Colors.white.withValues(alpha: 0.2),
              border: Border.all(color: Colors.amber, width: 1.5),
            ),
          ),
        ),
      ],
    );
  }
}

// 9. Brazil Flag
class _BrazilFlag extends StatelessWidget {
  const _BrazilFlag();

  @override
  Widget build(BuildContext context) {
    return Container(
      color: AppColors.greenBrazil,
      child: Center(
        child: Stack(
          alignment: Alignment.center,
          children: [
            Transform.rotate(
              angle: math.pi / 4,
              child: Container(
                width: 26,
                height: 26,
                color: AppColors.yellowBrazil,
              ),
            ),
            Container(
              width: 14,
              height: 14,
              decoration: const BoxDecoration(
                color: AppColors.blueBrazil,
                shape: BoxShape.circle,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

// 10. China Flag
class _ChinaFlag extends StatelessWidget {
  const _ChinaFlag();

  @override
  Widget build(BuildContext context) {
    return CustomPaint(
      painter: _ChinaFlagPainter(),
      child: const SizedBox.expand(),
    );
  }
}

class _ChinaFlagPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final bgPaint = Paint()..color = AppColors.redChina;
    canvas.drawRect(Offset.zero & size, bgPaint);

    final starPaint = Paint()
      ..color = AppColors.yellowChina
      ..style = PaintingStyle.fill;

    // Draw centered star matching Stitch reference design
    final center = Offset(size.width * 0.5, size.height * 0.5);
    final path = _drawStar(center, 7.5, 3.2);
    canvas.drawPath(path, starPaint);
  }

  Path _drawStar(Offset center, double outerR, double innerR) {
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
    return path;
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

// 11. Russia Flag
class _RussiaFlag extends StatelessWidget {
  const _RussiaFlag();

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Expanded(child: Container(color: Colors.white)),
        Expanded(child: Container(color: AppColors.blueRussia)),
        Expanded(child: Container(color: AppColors.redRussia)),
      ],
    );
  }
}

// 12. Thailand Flag
class _ThailandFlag extends StatelessWidget {
  const _ThailandFlag();

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Expanded(flex: 1, child: Container(color: AppColors.redThailand)),
        Expanded(flex: 1, child: Container(color: Colors.white)),
        Expanded(flex: 2, child: Container(color: AppColors.blueThailand)),
        Expanded(flex: 1, child: Container(color: Colors.white)),
        Expanded(flex: 1, child: Container(color: AppColors.redThailand)),
      ],
    );
  }
}
