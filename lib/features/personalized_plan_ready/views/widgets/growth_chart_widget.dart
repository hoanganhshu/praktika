// lib/features/personalized_plan_ready/views/widgets/growth_chart_widget.dart
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import '../../../../../core/theme/app_theme.dart';

/// Biểu đồ so sánh lộ trình phát triển (Growth Comparison Chart) chuẩn Stitch 100%
class GrowthChartWidget extends StatelessWidget {
  const GrowthChartWidget({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    return LayoutBuilder(
      builder: (context, constraints) {
        final w = constraints.maxWidth;
        // Tỉ lệ theo HTML aspect-[1/0.92] (w / h = 1 / 0.92 => h = w * 0.92)
        final h = w * 0.92;

        return SizedBox(
          width: w,
          height: h,
          child: Stack(
            clipBehavior: Clip.none,
            children: [
              // Canvas vẽ lưới tọa độ và 2 đường cong lộ trình (viewBox 350 x 260 căn giữa dọc)
              Positioned.fill(
                child: CustomPaint(
                  painter: _GrowthChartPainter(colors: colors),
                ),
              ),

              // Nhãn chú thích: "Trình độ của bạn"
              // HTML: absolute left-0 bottom-[36%] -translate-y-1
              Positioned(
                left: 0,
                bottom: h * 0.36 + 4.0,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      'Trình độ của',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 13,
                        fontWeight: FontWeight.w600,
                        color: colors.primaryDark,
                        height: 1.15,
                      ),
                    ),
                    Text(
                      'bạn',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 13,
                        fontWeight: FontWeight.w600,
                        color: colors.primaryDark,
                        height: 1.15,
                      ),
                    ),
                  ],
                ),
              ),

              // Badge: "Praktika" Tooltip Pill ở đỉnh lộ trình
              // HTML: absolute right-3 top-[10px]
              Positioned(
                right: 12,
                top: 10,
                child: Container(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
                  decoration: BoxDecoration(
                    color: colors.primaryDark,
                    borderRadius: BorderRadius.circular(999),
                    border: Border.all(
                      color: colors.primaryLight,
                      width: 1,
                    ),
                    boxShadow: colors.glowShadow,
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      CustomPaint(
                        size: const Size(14, 14),
                        painter: _ChatBubbleIconPainter(),
                      ),
                      const SizedBox(width: 6),
                      const Text(
                        'Praktika',
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: ['Roboto', 'sans-serif'],
                          fontSize: 13,
                          fontWeight: FontWeight.w700,
                          color: Colors.white,
                          letterSpacing: -0.2,
                        ),
                      ),
                    ],
                  ),
                ),
              ),

              // Badge: "App khác" Tooltip Pill
              // HTML: absolute right-5 top-[39%]
              Positioned(
                right: 20,
                top: h * 0.39,
                child: Container(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
                  decoration: BoxDecoration(
                    color: const Color(0xFFEA395B),
                    borderRadius: BorderRadius.circular(999),
                    border: Border.all(
                      color: const Color(0x33FB7185),
                      width: 1,
                    ),
                    boxShadow: const [
                      BoxShadow(
                        color: Color(0x59EA395B),
                        blurRadius: 10,
                        offset: Offset(0, 3),
                      ),
                    ],
                  ),
                  child: const Text(
                    'App khác',
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: ['Roboto', 'sans-serif'],
                      fontSize: 13,
                      fontWeight: FontWeight.w700,
                      color: Colors.white,
                      letterSpacing: -0.2,
                    ),
                  ),
                ),
              ),

              // Nhãn trục thời gian X: "Hôm nay" & "Tuần 4"
              // HTML: absolute bottom-1 inset-x-0 flex justify-between px-3
              Positioned(
                left: 12,
                bottom: 4,
                child: Text(
                  'Hôm nay',
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: const ['Roboto', 'sans-serif'],
                    fontSize: 13,
                    fontWeight: FontWeight.w500,
                    color: colors.textSecondary,
                  ),
                ),
              ),
              Positioned(
                right: 12,
                bottom: 4,
                child: Text(
                  'Tuần 4',
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: const ['Roboto', 'sans-serif'],
                    fontSize: 13,
                    fontWeight: FontWeight.w500,
                    color: colors.textSecondary,
                  ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}

class _GrowthChartPainter extends CustomPainter {
  final AppPalette colors;

  _GrowthChartPainter({required this.colors});

  @override
  void paint(Canvas canvas, Size size) {
    // viewBox: 350 x 260
    final scale = size.width / 350.0;
    final svgHeight = 260.0 * scale;
    // Căn giữa theo chiều dọc tương ứng preserveAspectRatio="xMidYMid meet" trong SVG
    final offsetY = (size.height - svgHeight) / 2.0;

    Offset pt(double x, double y) => Offset(x * scale, offsetY + y * scale);

    // 1. Vẽ 4 đường đứt đoạn ngang
    final dashPaint = Paint()
      ..color = colors.isDark ? const Color(0xFF5D5776) : const Color(0xFFE9E4F2)
      ..strokeWidth = 1.6 * scale
      ..style = PaintingStyle.stroke;

    final yLines = [84.0, 126.0, 168.0, 210.0];
    for (final y in yLines) {
      _drawDashedLine(
        canvas,
        dashPaint,
        pt(15, y),
        pt(335, y),
        3.5 * scale,
        5.0 * scale,
      );
    }

    // 2. Đường cong 2: App khác (Màu san hô / Đỏ)
    final coralPaint = Paint()
      ..shader = ui.Gradient.linear(
        pt(25, 215),
        pt(315, 175),
        const [
          Color(0xCC732BEE),
          Color(0xFFEA395B),
          Color(0xFFFF3B5C),
        ],
        const [0.0, 0.4, 1.0],
      )
      ..strokeWidth = 5.0 * scale
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round;

    final coralPath = Path()
      ..moveTo(pt(35, 210).dx, pt(35, 210).dy)
      ..cubicTo(
        pt(60, 205).dx,
        pt(60, 205).dy,
        pt(120, 185).dx,
        pt(120, 185).dy,
        pt(185, 180).dx,
        pt(185, 180).dy,
      )
      ..cubicTo(
        pt(235, 176).dx,
        pt(235, 176).dy,
        pt(280, 172).dx,
        pt(280, 172).dy,
        pt(320, 170).dx,
        pt(320, 170).dy,
      );

    // Glow effect cho coral
    final coralGlowPaint = Paint()
      ..color = const Color(0x4DF43F5E)
      ..strokeWidth = 10.0 * scale
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round
      ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 6);

    canvas.drawPath(coralPath, coralGlowPaint);
    canvas.drawPath(coralPath, coralPaint);

    // 3. Đường cong 1: Praktika (Màu tím neon tăng trưởng vượt trội)
    final purplePaint = Paint()
      ..shader = ui.Gradient.linear(
        pt(25, 215),
        pt(320, 92),
        [
          colors.primaryDark,
          colors.primary,
          colors.primaryLight,
        ],
        const [0.0, 0.6, 1.0],
      )
      ..strokeWidth = 5.5 * scale
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round;

    final purplePath = Path()
      ..moveTo(pt(35, 210).dx, pt(35, 210).dy)
      ..cubicTo(
        pt(100, 198).dx,
        pt(100, 198).dy,
        pt(160, 185).dx,
        pt(160, 185).dy,
        pt(205, 140).dx,
        pt(205, 140).dy,
      )
      ..cubicTo(
        pt(235, 110).dx,
        pt(235, 110).dy,
        pt(265, 92).dx,
        pt(265, 92).dy,
        pt(320, 90).dx,
        pt(320, 90).dy,
      );

    // Glow effect cho purple
    final purpleGlowPaint = Paint()
      ..color = colors.primary.withValues(alpha: 0.35)
      ..strokeWidth = 12.0 * scale
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round
      ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 8);

    canvas.drawPath(purplePath, purpleGlowPaint);
    canvas.drawPath(purplePath, purplePaint);

    // 4. Các điểm nút mốc (Nodes)
    // Nút bắt đầu (Hôm nay): (35, 210)
    final startCenter = pt(35, 210);
    canvas.drawCircle(
      startCenter,
      10 * scale,
      Paint()
        ..color = colors.primary
        ..style = PaintingStyle.fill,
    );
    canvas.drawCircle(
      startCenter,
      10 * scale,
      Paint()
        ..color = colors.card
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.5 * scale,
    );
    canvas.drawCircle(
      startCenter,
      4.5 * scale,
      Paint()
        ..color = const Color(0xE6FFFFFF)
        ..style = PaintingStyle.fill,
    );

    // Nút mốc "App khác" ở Tuần 4: (295, 172)
    final coralNode = pt(295, 172);
    canvas.drawCircle(
      coralNode,
      10.5 * scale,
      Paint()
        ..color = const Color(0xFFF43F5E)
        ..style = PaintingStyle.fill,
    );
    canvas.drawCircle(
      coralNode,
      10.5 * scale,
      Paint()
        ..color = Colors.white
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3.0 * scale,
    );

    // Nút mốc "Praktika" ở Tuần 4: (295, 94)
    final praktikaNode = pt(295, 94);
    canvas.drawCircle(
      praktikaNode,
      10.5 * scale,
      Paint()
        ..color = colors.primaryDark
        ..style = PaintingStyle.fill,
    );
    canvas.drawCircle(
      praktikaNode,
      10.5 * scale,
      Paint()
        ..color = colors.primaryLight
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3.2 * scale,
    );
  }

  void _drawDashedLine(Canvas canvas, Paint paint, Offset p1, Offset p2,
      double dashWidth, double dashSpace) {
    var currentX = p1.dx;

    while (currentX < p2.dx) {
      final nextX = (currentX + dashWidth).clamp(p1.dx, p2.dx);
      canvas.drawLine(
        Offset(currentX, p1.dy),
        Offset(nextX, p1.dy),
        paint,
      );
      currentX += dashWidth + dashSpace;
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

/// Icon bong bóng chat cho badge Praktika (vector chuẩn theo SVG)
class _ChatBubbleIconPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final scale = size.width / 24.0;
    canvas.scale(scale, scale);
    final paint = Paint()
      ..color = Colors.white
      ..style = PaintingStyle.fill;
    final path = Path()
      ..moveTo(12, 2)
      ..cubicTo(6.48, 2, 2, 6.03, 2, 11)
      ..cubicTo(2, 13.87, 3.5, 16.43, 5.86, 18.02)
      ..cubicTo(5.68, 18.91, 5.12, 20.47, 4.32, 21.5)
      ..cubicTo(4.17, 21.7, 4.3, 21.98, 4.54, 21.98)
      ..cubicTo(6.75, 21.94, 8.88, 21.07, 10.3, 20.05)
      ..cubicTo(10.86, 20.14, 11.43, 20.19, 12, 20.19)
      ..cubicTo(17.52, 20.19, 22, 16.16, 22, 11)
      ..cubicTo(22, 6.03, 17.52, 2, 12, 2)
      ..close();
    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
