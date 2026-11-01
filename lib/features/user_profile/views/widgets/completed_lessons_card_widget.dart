// lib/features/user_profile/views/widgets/completed_lessons_card_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/user_profile_model.dart';

/// Thẻ Buổi học đã hoàn thành (Completed Lessons Card)
class CompletedLessonsCardWidget extends StatelessWidget {
  final int completedCount;
  final List<CompletedLessonItem> lessons;
  final VoidCallback? onHeaderTap;
  final void Function(CompletedLessonItem lesson)? onLessonTap;

  const CompletedLessonsCardWidget({
    super.key,
    required this.completedCount,
    required this.lessons,
    this.onHeaderTap,
    this.onLessonTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(24),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
        boxShadow: colors.cardShadow,
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Tiêu đề: Buổi học đã hoàn thành + số lượng + mũi tên
          GestureDetector(
            onTap: onHeaderTap,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      'Buổi học đã hoàn thành',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 16,
                        fontWeight: FontWeight.w700,
                        color: colors.textPrimary,
                        letterSpacing: -0.3,
                      ),
                    ),
                    const SizedBox(width: 6),
                    Text(
                      '$completedCount',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 16,
                        fontWeight: FontWeight.w700,
                        color: colors.textSecondary,
                      ),
                    ),
                    const SizedBox(width: 4),
                    Icon(
                      Icons.chevron_right_rounded,
                      size: 20,
                      color: colors.primary,
                    ),
                  ],
                ),
              ],
            ),
          ),
          const SizedBox(height: 14),

          // Danh sách các buổi học hoàn thành
          for (final lesson in lessons) ...[
            GestureDetector(
              onTap: () => onLessonTap?.call(lesson),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  // Thumbnail + Tiêu đề + Phân loại
                  Row(
                    children: [
                      // Thumbnail bài học kèm icon #A875F5 và cờ UK
                      Stack(
                        clipBehavior: Clip.none,
                        children: [
                          Container(
                            width: 48,
                            height: 48,
                            decoration: BoxDecoration(
                              color: colors.secondaryBackground,
                              borderRadius: BorderRadius.circular(16),
                              border: Border.all(
                                color: colors.border,
                                width: 1,
                              ),
                            ),
                            child: Center(
                              child: Container(
                                width: 26,
                                height: 26,
                                decoration: BoxDecoration(
                                  color: colors.primary,
                                  borderRadius: BorderRadius.circular(8),
                                  boxShadow: colors.glowShadow,
                                ),
                                child: Center(
                                  child: Container(
                                    width: 12,
                                    height: 12,
                                    decoration: BoxDecoration(
                                      color: Colors.white,
                                      borderRadius: BorderRadius.circular(2),
                                    ),
                                  ),
                                ),
                              ),
                            ),
                          ),
                          // Badge cờ Vương quốc Anh (UK Flag)
                          Positioned(
                            bottom: -4,
                            right: -4,
                            child: Container(
                              width: 20,
                              height: 20,
                              decoration: BoxDecoration(
                                shape: BoxShape.circle,
                                border: Border.all(
                                  color: colors.card,
                                  width: 1.5,
                                ),
                                boxShadow: const [
                                  BoxShadow(
                                    color: Color(0x26000000),
                                    blurRadius: 2,
                                    offset: Offset(0, 1),
                                  ),
                                ],
                              ),
                              clipBehavior: Clip.antiAlias,
                              child: CustomPaint(
                                painter: _UkFlagPainter(),
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(width: 14),

                      // Thông tin bài học
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            lesson.title,
                            style: TextStyle(
                              fontFamily: 'Segoe UI',
                              fontFamilyFallback: const ['Roboto', 'sans-serif'],
                              fontSize: 14,
                              fontWeight: FontWeight.w600,
                              color: colors.textPrimary,
                              letterSpacing: -0.2,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            lesson.category,
                            style: TextStyle(
                              fontFamily: 'Segoe UI',
                              fontFamilyFallback: const ['Roboto', 'sans-serif'],
                              fontSize: 12,
                              fontWeight: FontWeight.normal,
                              color: colors.textSecondary,
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),

                  // Ngày hoàn thành
                  Text(
                    lesson.date,
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: const ['Roboto', 'sans-serif'],
                      fontSize: 12,
                      fontWeight: FontWeight.w500,
                      color: colors.textSecondary,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ],
      ),
    );
  }
}

/// CustomPainter vẽ cờ Union Jack (Vương quốc Anh)
class _UkFlagPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    // Nền xanh Navy
    final bgPaint = Paint()..color = const Color(0xFF012169);
    canvas.drawRect(Rect.fromLTWH(0, 0, size.width, size.height), bgPaint);

    // Đường chéo trắng
    final whiteDiagonal = Paint()
      ..color = Colors.white
      ..strokeWidth = 3.5
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(size.width, size.height), whiteDiagonal);
    canvas.drawLine(Offset(0, size.height), Offset(size.width, 0), whiteDiagonal);

    // Đường chéo đỏ
    final redDiagonal = Paint()
      ..color = const Color(0xFFC8102E)
      ..strokeWidth = 1.8
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset.zero, Offset(size.width, size.height), redDiagonal);
    canvas.drawLine(Offset(0, size.height), Offset(size.width, 0), redDiagonal);

    // Chữ thập trắng
    final whiteCross = Paint()
      ..color = Colors.white
      ..strokeWidth = 4.5
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset(size.width / 2, 0), Offset(size.width / 2, size.height), whiteCross);
    canvas.drawLine(Offset(0, size.height / 2), Offset(size.width, size.height / 2), whiteCross);

    // Chữ thập đỏ
    final redCross = Paint()
      ..color = const Color(0xFFC8102E)
      ..strokeWidth = 2.5
      ..style = PaintingStyle.stroke;
    canvas.drawLine(Offset(size.width / 2, 0), Offset(size.width / 2, size.height), redCross);
    canvas.drawLine(Offset(0, size.height / 2), Offset(size.width, size.height / 2), redCross);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
