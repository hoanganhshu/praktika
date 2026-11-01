// lib/features/social_proof/views/widgets/stacked_avatars_widget.dart
import 'package:flutter/material.dart';

/// Widget hiển thị cụm avatar người dùng xếp chồng (Stacked Avatars)
class StackedAvatarsWidget extends StatelessWidget {
  final double avatarSize;
  final double overlapOffset;
  final Color? borderColor;

  const StackedAvatarsWidget({
    super.key,
    this.avatarSize = 34.0,
    this.overlapOffset = 8.5,
    this.borderColor,
  });

  @override
  Widget build(BuildContext context) {
    final step = avatarSize - overlapOffset;
    final totalWidth = 3 * step + avatarSize;

    return SizedBox(
      width: totalWidth,
      height: avatarSize,
      child: Stack(
        children: [
          // Avatar 1: Nhân viên công sở / Slate
          Positioned(
            left: 0,
            child: _buildAvatarItem(
              backgroundColor: const Color(0xFF374151),
              child: CustomPaint(
                size: Size(avatarSize, avatarSize),
                painter: const CleanAvatarPainter(0),
              ),
            ),
          ),
          // Avatar 2: Râu quai nón / Emerald
          Positioned(
            left: step,
            child: _buildAvatarItem(
              backgroundColor: const Color(0xFF059669),
              child: CustomPaint(
                size: Size(avatarSize, avatarSize),
                painter: const CleanAvatarPainter(1),
              ),
            ),
          ),
          // Avatar 3: Ký tự JS / Hổ phách
          Positioned(
            left: step * 2,
            child: _buildAvatarItem(
              backgroundColor: const Color(0xFFFFAE1A),
              child: const Center(
                child: Text(
                  'JS',
                  style: TextStyle(
                    color: Colors.white,
                    fontWeight: FontWeight.w900,
                    fontSize: 12.5,
                    letterSpacing: -0.5,
                  ),
                ),
              ),
            ),
          ),
          // Avatar 4: Sinh viên cử nhân / Indigo
          Positioned(
            left: step * 3,
            child: _buildAvatarItem(
              backgroundColor: const Color(0xFF4338CA),
              child: CustomPaint(
                size: Size(avatarSize, avatarSize),
                painter: const CleanAvatarPainter(3),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildAvatarItem({
    required Widget child,
    required Color backgroundColor,
  }) {
    return Container(
      width: avatarSize,
      height: avatarSize,
      decoration: BoxDecoration(
        color: backgroundColor,
        shape: BoxShape.circle,
        border: Border.all(
          color: borderColor ?? const Color(0xFF12101F),
          width: 2.0,
        ),
      ),
      child: ClipOval(child: child),
    );
  }
}

/// Painter vẽ các avatar sắc nét, đồng bộ và hiển thị tức thì trên mọi nền tảng
class CleanAvatarPainter extends CustomPainter {
  final int avatarIndex;

  const CleanAvatarPainter(this.avatarIndex);

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final scale = size.width / 34.0;

    if (avatarIndex == 0) {
      // 1. Man in suit (👨‍💼)
      final suitPaint = Paint()..color = const Color(0xFF1E3A8A);
      final suitPath = Path()
        ..moveTo(cx - 12 * scale, size.height)
        ..cubicTo(cx - 10 * scale, 21 * scale, cx + 10 * scale, 21 * scale, cx + 12 * scale, size.height)
        ..close();
      canvas.drawPath(suitPath, suitPaint);

      final tiePaint = Paint()..color = const Color(0xFF8B5CF6);
      final tiePath = Path()
        ..moveTo(cx - 1.5 * scale, 21 * scale)
        ..lineTo(cx + 1.5 * scale, 21 * scale)
        ..lineTo(cx, 29 * scale)
        ..close();
      canvas.drawPath(tiePath, tiePaint);

      final facePaint = Paint()..color = const Color(0xFFFBBF24);
      canvas.drawCircle(Offset(cx, 13 * scale), 6.5 * scale, facePaint);

      final hairPaint = Paint()..color = const Color(0xFF451A03);
      final hairPath = Path()
        ..addArc(Rect.fromCircle(center: Offset(cx, 13 * scale), radius: 6.5 * scale), 3.14, 3.14);
      canvas.drawPath(hairPath, hairPaint);
    } else if (avatarIndex == 1) {
      // 2. Bearded man (🧔)
      final shirtPaint = Paint()..color = const Color(0xFF064E3B);
      final shirtPath = Path()
        ..moveTo(cx - 12 * scale, size.height)
        ..cubicTo(cx - 10 * scale, 21 * scale, cx + 10 * scale, 21 * scale, cx + 12 * scale, size.height)
        ..close();
      canvas.drawPath(shirtPath, shirtPaint);

      final facePaint = Paint()..color = const Color(0xFFFBBF24);
      canvas.drawCircle(Offset(cx, 13 * scale), 6.5 * scale, facePaint);

      final beardPaint = Paint()
        ..color = const Color(0xFFD97706)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3.0 * scale
        ..strokeCap = StrokeCap.round;
      final beardPath = Path()
        ..addArc(Rect.fromCircle(center: Offset(cx, 13 * scale), radius: 6.5 * scale), 0.2, 2.74);
      canvas.drawPath(beardPath, beardPaint);

      final hairPaint = Paint()..color = const Color(0xFFD97706);
      final hairPath = Path()
        ..addArc(Rect.fromCircle(center: Offset(cx, 13 * scale), radius: 6.5 * scale), 3.14, 3.14);
      canvas.drawPath(hairPath, hairPaint);
    } else if (avatarIndex == 3) {
      // 4. Student (🧑‍🎓)
      final gownPaint = Paint()..color = const Color(0xFF312E81);
      final gownPath = Path()
        ..moveTo(cx - 12 * scale, size.height)
        ..cubicTo(cx - 10 * scale, 22 * scale, cx + 10 * scale, 22 * scale, cx + 12 * scale, size.height)
        ..close();
      canvas.drawPath(gownPath, gownPaint);

      final facePaint = Paint()..color = const Color(0xFFFBBF24);
      canvas.drawCircle(Offset(cx, 14 * scale), 6.0 * scale, facePaint);

      final capPaint = Paint()..color = const Color(0xFF1E1B4B);
      final capPath = Path()
        ..moveTo(cx - 8 * scale, 9 * scale)
        ..lineTo(cx, 5 * scale)
        ..lineTo(cx + 8 * scale, 9 * scale)
        ..lineTo(cx, 12 * scale)
        ..close();
      canvas.drawPath(capPath, capPaint);
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
