// lib/features/social_proof/views/widgets/laurel_branch_widget.dart
import 'package:flutter/material.dart';

/// Widget vẽ cành nguyệt quế / nhánh lá trang trí hai bên tiêu đề đánh giá
class LaurelBranchWidget extends StatelessWidget {
  final bool isMirrored;
  final double size;
  final Color color;

  const LaurelBranchWidget({
    super.key,
    this.isMirrored = false,
    this.size = 20.0,
    this.color = const Color(0xFFC4B5FD),
  });

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: size,
      height: size,
      child: CustomPaint(
        painter: LaurelBranchPainter(
          color: color,
          isMirrored: isMirrored,
        ),
      ),
    );
  }
}

class LaurelBranchPainter extends CustomPainter {
  final Color color;
  final bool isMirrored;

  const LaurelBranchPainter({
    required this.color,
    required this.isMirrored,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;

    canvas.save();
    if (isMirrored) {
      canvas.translate(size.width, 0);
      canvas.scale(-1, 1);
    }

    final scaleX = size.width / 24.0;
    final scaleY = size.height / 24.0;
    canvas.scale(scaleX, scaleY);

    final path = Path();
    // Vòng cung nhánh trên
    path.moveTo(8.25, 4.5);
    path.arcToPoint(
      const Offset(4.5, 8.25),
      radius: const Radius.circular(3.75),
      clockwise: false,
    );
    path.lineTo(4.5, 9.0);
    path.arcToPoint(
      const Offset(8.25, 12.75),
      radius: const Radius.circular(3.75),
      clockwise: false,
    );

    // Cuống giữa
    path.moveTo(4.5, 9.0);
    path.lineTo(13.5, 9.0);

    // Vòng cung nhánh dưới
    path.moveTo(4.5, 15.0);
    path.arcToPoint(
      const Offset(8.25, 18.75),
      radius: const Radius.circular(3.75),
      clockwise: false,
    );
    path.lineTo(8.25, 19.5);
    path.arcToPoint(
      const Offset(4.5, 15.75),
      radius: const Radius.circular(3.75),
      clockwise: false,
    );

    // Cuống dưới
    path.moveTo(4.5, 15.0);
    path.lineTo(13.5, 15.0);

    canvas.drawPath(path, paint);
    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant LaurelBranchPainter oldDelegate) =>
      color != oldDelegate.color || isMirrored != oldDelegate.isMirrored;
}
