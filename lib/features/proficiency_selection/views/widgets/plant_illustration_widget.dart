import 'package:flutter/material.dart';
import '../../models/proficiency_level_model.dart';

class PlantIllustrationWidget extends StatelessWidget {
  final ProficiencyStage stage;
  final bool isSelected;

  const PlantIllustrationWidget({
    super.key,
    required this.stage,
    required this.isSelected,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(14),
        gradient: RadialGradient(
          center: const Alignment(0.0, 0.2),
          radius: 0.8,
          colors: isSelected
              ? const [Color(0xFFFFFFFF), Color(0xFFEDE9FE)]
              : const [Color(0xFFF8FAFC), Color(0xFFF1F5F9)],
        ),
      ),
      child: Center(
        child: SizedBox(
          width: 72,
          height: 72,
          child: CustomPaint(
            painter: _PlantPainter(stage: stage),
          ),
        ),
      ),
    );
  }
}

class _PlantPainter extends CustomPainter {
  final ProficiencyStage stage;

  _PlantPainter({required this.stage});

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;

    // Helper draw soil mound
    void drawSoil({double cyFactor = 0.85, double rxFactor = 0.35, double ryFactor = 0.12}) {
      final soil1 = Paint()..color = const Color(0xFF8B5A2B);
      final soil2 = Paint()..color = const Color(0xFFA0693B);
      canvas.drawOval(
        Rect.fromCenter(
          center: Offset(w * 0.5, h * cyFactor),
          width: w * (rxFactor * 2),
          height: h * (ryFactor * 2),
        ),
        soil1,
      );
      canvas.drawOval(
        Rect.fromCenter(
          center: Offset(w * 0.5, h * (cyFactor - 0.02)),
          width: w * (rxFactor * 1.8),
          height: h * (ryFactor * 1.5),
        ),
        soil2,
      );
    }

    switch (stage) {
      case ProficiencyStage.sprout1:
        drawSoil();
        // Tiny stem & single leaf
        final stemPaint = Paint()
          ..color = const Color(0xFF4D7C0F)
          ..strokeWidth = 3.5
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke;

        final stem = Path();
        stem.moveTo(w * 0.5, h * 0.82);
        stem.quadraticBezierTo(w * 0.51, h * 0.68, w * 0.53, h * 0.58);
        canvas.drawPath(stem, stemPaint);

        // Single leaf
        final leafPaint = Paint()..color = const Color(0xFF65A30D);
        final leaf = Path();
        leaf.moveTo(w * 0.53, h * 0.58);
        leaf.cubicTo(w * 0.53, h * 0.58, w * 0.64, h * 0.54, w * 0.62, h * 0.44);
        leaf.cubicTo(w * 0.53, h * 0.43, w * 0.51, h * 0.53, w * 0.53, h * 0.58);
        leaf.close();
        canvas.drawPath(leaf, leafPaint);
        break;

      case ProficiencyStage.sprout2:
        drawSoil();
        final stemPaint = Paint()
          ..color = const Color(0xFF4D7C0F)
          ..strokeWidth = 4
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke;
        canvas.drawLine(Offset(w * 0.5, h * 0.82), Offset(w * 0.5, h * 0.54), stemPaint);

        // Left leaf
        final leftLeaf = Path();
        leftLeaf.moveTo(w * 0.5, h * 0.58);
        leftLeaf.cubicTo(w * 0.42, h * 0.46, w * 0.32, h * 0.46, w * 0.36, h * 0.36);
        leftLeaf.cubicTo(w * 0.46, h * 0.37, w * 0.49, h * 0.50, w * 0.5, h * 0.58);
        leftLeaf.close();
        canvas.drawPath(leftLeaf, Paint()..color = const Color(0xFF65A30D));

        // Right leaf
        final rightLeaf = Path();
        rightLeaf.moveTo(w * 0.5, h * 0.58);
        rightLeaf.cubicTo(w * 0.58, h * 0.46, w * 0.68, h * 0.46, w * 0.64, h * 0.36);
        rightLeaf.cubicTo(w * 0.54, h * 0.37, w * 0.51, h * 0.50, w * 0.5, h * 0.58);
        rightLeaf.close();
        canvas.drawPath(rightLeaf, Paint()..color = const Color(0xFF84CC16));
        break;

      case ProficiencyStage.sapling:
        drawSoil();
        final stemPaint = Paint()
          ..color = const Color(0xFF3F6212)
          ..strokeWidth = 4.5
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke;
        canvas.drawLine(Offset(w * 0.5, h * 0.83), Offset(w * 0.5, h * 0.48), stemPaint);

        // Left bigger leaf
        final leftLeaf = Path();
        leftLeaf.moveTo(w * 0.5, h * 0.56);
        leftLeaf.cubicTo(w * 0.38, h * 0.43, w * 0.25, h * 0.46, w * 0.32, h * 0.32);
        leftLeaf.cubicTo(w * 0.45, h * 0.35, w * 0.48, h * 0.50, w * 0.5, h * 0.56);
        leftLeaf.close();
        canvas.drawPath(leftLeaf, Paint()..color = const Color(0xFF65A30D));

        // Right bigger leaf
        final rightLeaf = Path();
        rightLeaf.moveTo(w * 0.5, h * 0.56);
        rightLeaf.cubicTo(w * 0.62, h * 0.43, w * 0.75, h * 0.46, w * 0.68, h * 0.32);
        rightLeaf.cubicTo(w * 0.55, h * 0.35, w * 0.52, h * 0.50, w * 0.5, h * 0.56);
        rightLeaf.close();
        canvas.drawPath(rightLeaf, Paint()..color = const Color(0xFF84CC16));

        // Top bud
        canvas.drawCircle(Offset(w * 0.5, h * 0.46), 3.5, Paint()..color = const Color(0xFFA3E635));
        break;

      case ProficiencyStage.youngTree:
        drawSoil();
        final trunkPaint = Paint()
          ..color = const Color(0xFF854D0E)
          ..strokeWidth = 5
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke;
        canvas.drawLine(Offset(w * 0.5, h * 0.84), Offset(w * 0.5, h * 0.48), trunkPaint);

        final branchPaint = Paint()
          ..color = const Color(0xFF854D0E)
          ..strokeWidth = 2.5
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke;
        canvas.drawLine(Offset(w * 0.5, h * 0.62), Offset(w * 0.40, h * 0.50), branchPaint);
        canvas.drawLine(Offset(w * 0.5, h * 0.58), Offset(w * 0.60, h * 0.48), branchPaint);

        // Leaf clusters
        canvas.drawCircle(Offset(w * 0.50, h * 0.42), 8.5, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.36, h * 0.48), 7.0, Paint()..color = const Color(0xFF4D7C0F));
        canvas.drawCircle(Offset(w * 0.64, h * 0.46), 7.0, Paint()..color = const Color(0xFF84CC16));
        canvas.drawCircle(Offset(w * 0.50, h * 0.35), 7.5, Paint()..color = const Color(0xFF84CC16));
        break;

      case ProficiencyStage.fullTree:
        drawSoil();
        // Solid trunk
        final trunk = Path();
        trunk.moveTo(w * 0.47, h * 0.84);
        trunk.lineTo(w * 0.48, h * 0.55);
        trunk.lineTo(w * 0.53, h * 0.55);
        trunk.lineTo(w * 0.54, h * 0.84);
        trunk.close();
        canvas.drawPath(trunk, Paint()..color = const Color(0xFF78350F));

        // Dense rounded crown
        canvas.drawCircle(Offset(w * 0.50, h * 0.40), 13.0, Paint()..color = const Color(0xFF3F6212));
        canvas.drawCircle(Offset(w * 0.38, h * 0.44), 10.5, Paint()..color = const Color(0xFF4D7C0F));
        canvas.drawCircle(Offset(w * 0.62, h * 0.44), 10.5, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.43, h * 0.34), 9.5, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.56, h * 0.32), 9.0, Paint()..color = const Color(0xFF84CC16));
        canvas.drawCircle(Offset(w * 0.50, h * 0.38), 8.0, Paint()..color = const Color(0xFF84CC16));
        break;

      case ProficiencyStage.matureTree:
        drawSoil(ryFactor: 0.1);
        final trunk = Path();
        trunk.moveTo(w * 0.45, h * 0.84);
        trunk.lineTo(w * 0.48, h * 0.48);
        trunk.lineTo(w * 0.53, h * 0.48);
        trunk.lineTo(w * 0.56, h * 0.84);
        trunk.close();
        canvas.drawPath(trunk, Paint()..color = const Color(0xFF92400E));

        // Lush full crown
        canvas.drawCircle(Offset(w * 0.34, h * 0.46), 11.5, Paint()..color = const Color(0xFF3F6212));
        canvas.drawCircle(Offset(w * 0.66, h * 0.46), 11.5, Paint()..color = const Color(0xFF4D7C0F));
        canvas.drawCircle(Offset(w * 0.50, h * 0.32), 13.0, Paint()..color = const Color(0xFF4D7C0F));
        canvas.drawCircle(Offset(w * 0.40, h * 0.38), 10.5, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.60, h * 0.38), 10.5, Paint()..color = const Color(0xFF84CC16));
        canvas.drawCircle(Offset(w * 0.50, h * 0.42), 11.5, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.50, h * 0.28), 8.0, Paint()..color = const Color(0xFF84CC16));
        break;

      case ProficiencyStage.appleTree:
        drawSoil(ryFactor: 0.1);
        final trunk = Path();
        trunk.moveTo(w * 0.45, h * 0.86);
        trunk.lineTo(w * 0.48, h * 0.48);
        trunk.lineTo(w * 0.53, h * 0.48);
        trunk.lineTo(w * 0.56, h * 0.86);
        trunk.close();
        canvas.drawPath(trunk, Paint()..color = const Color(0xFF92400E));

        // Foliage
        canvas.drawCircle(Offset(w * 0.35, h * 0.46), 11.5, Paint()..color = const Color(0xFF3F6212));
        canvas.drawCircle(Offset(w * 0.65, h * 0.46), 11.5, Paint()..color = const Color(0xFF4D7C0F));
        canvas.drawCircle(Offset(w * 0.50, h * 0.34), 13.0, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.42, h * 0.40), 10.5, Paint()..color = const Color(0xFF65A30D));
        canvas.drawCircle(Offset(w * 0.58, h * 0.40), 10.5, Paint()..color = const Color(0xFF84CC16));

        // Glossy red apples with highlight dots 🍎
        // Left apple
        canvas.drawCircle(Offset(w * 0.42, h * 0.47), 4.5, Paint()..color = const Color(0xFFDC2626));
        canvas.drawCircle(Offset(w * 0.41, h * 0.45), 1.2, Paint()..color = const Color(0xFFFCA5A5));

        // Right apple
        canvas.drawCircle(Offset(w * 0.58, h * 0.45), 4.8, Paint()..color = const Color(0xFFEF4444));
        canvas.drawCircle(Offset(w * 0.57, h * 0.43), 1.3, Paint()..color = const Color(0xFFFCA5A5));
        break;
    }
  }

  @override
  bool shouldRepaint(covariant _PlantPainter oldDelegate) =>
      oldDelegate.stage != stage;
}
