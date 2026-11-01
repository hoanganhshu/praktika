// lib/features/practice/views/widgets/topic_card_widget.dart
import 'dart:io';
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/practice_model.dart';

/// Thẻ chủ đề lớn (Lifestyle với ảnh Restaurant & Teaser Art)
class TopicCardWidget extends StatelessWidget {
  final TopicCardItem topic;
  final VoidCallback? onSeeAll;
  final VoidCallback? onTap;

  const TopicCardWidget({
    super.key,
    required this.topic,
    this.onSeeAll,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 28, 20, 0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Tiêu đề thể loại + liên kết 'Tất cả >'
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                topic.category,
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: const ['Roboto', 'sans-serif'],
                  fontSize: 20,
                  fontWeight: FontWeight.w700,
                  color: colors.textPrimary,
                  letterSpacing: -0.4,
                ),
              ),
              GestureDetector(
                onTap: onSeeAll,
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      'Tất cả',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 12,
                        fontWeight: FontWeight.w600,
                        color: colors.primary,
                      ),
                    ),
                    const SizedBox(width: 4),
                    Icon(
                      Icons.arrow_forward_ios_rounded,
                      size: 11,
                      color: colors.primary,
                    ),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),

          // Nội dung Card
          if (topic.isTeaserOnly)
            _buildTeaserCard(colors)
          else
            _buildHeroCard(colors),
        ],
      ),
    );
  }

  /// Thẻ Hero lớn với ảnh nền và lớp phủ bóng mờ
  Widget _buildHeroCard(AppPalette colors) {
    Widget imageWidget;
    if (topic.imageBytes != null) {
      imageWidget = Image.memory(
        topic.imageBytes!,
        width: double.infinity,
        height: double.infinity,
        fit: BoxFit.cover,
      );
    } else if (topic.imageAsset != null) {
      if (File(topic.imageAsset!).existsSync()) {
        imageWidget = Image.file(
          File(topic.imageAsset!),
          width: double.infinity,
          height: double.infinity,
          fit: BoxFit.cover,
        );
      } else {
        imageWidget = Image.asset(
          topic.imageAsset!,
          width: double.infinity,
          height: double.infinity,
          fit: BoxFit.cover,
          errorBuilder: (context, error, stackTrace) =>
              _buildFallbackCardBackground(colors),
        );
      }
    } else {
      imageWidget = _buildFallbackCardBackground(colors);
    }

    return GestureDetector(
      onTap: onTap,
      child: Container(
        width: double.infinity,
        height: 224, // h-56
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(24),
          border: Border.all(
            color: colors.border,
            width: 1,
          ),
          boxShadow: colors.cardShadow,
        ),
        clipBehavior: Clip.antiAlias,
        child: Stack(
          fit: StackFit.expand,
          children: [
            // Ảnh nền
            imageWidget,

            // Gradient Overlay đen mờ ở dưới
            Container(
              decoration: const BoxDecoration(
                gradient: LinearGradient(
                  begin: Alignment.topCenter,
                  end: Alignment.bottomCenter,
                  colors: [
                    Colors.transparent,
                    Color(0xB3000000),
                    Color(0xE60A0B0E),
                  ],
                  stops: [0.35, 0.80, 1.0],
                ),
              ),
            ),

            // Thông tin hoạt động & Tiêu đề
            Positioned(
              left: 20,
              bottom: 20,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    '${topic.activityCount} hoạt động',
                    style: const TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: ['Roboto', 'sans-serif'],
                      fontSize: 12,
                      fontWeight: FontWeight.w500,
                      color: Color(0xFFD4D4D4),
                      letterSpacing: 0.3,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    topic.title,
                    style: const TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: ['Roboto', 'sans-serif'],
                      fontSize: 24,
                      fontWeight: FontWeight.w900,
                      color: Colors.white,
                      letterSpacing: 0.4,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// Thẻ xem trước mờ ảo cho chủ đề Art tiếp theo
  Widget _buildTeaserCard(AppPalette colors) {
    return Container(
      width: double.infinity,
      height: 64, // h-16
      decoration: BoxDecoration(
        color: colors.secondaryBackground,
        borderRadius: BorderRadius.circular(24),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
        boxShadow: colors.cardShadow,
      ),
      clipBehavior: Clip.antiAlias,
      child: Container(
        decoration: BoxDecoration(
          gradient: LinearGradient(
            colors: colors.isDark
                ? const [
                    Color(0x66581C87),
                    Color(0x66312E81),
                  ]
                : const [
                    Color(0x28A875F5),
                    Color(0x18C9A7FF),
                  ],
          ),
        ),
      ),
    );
  }

  Widget _buildFallbackCardBackground(AppPalette colors) {
    return Container(
      color: colors.secondaryBackground,
      child: Center(
        child: Icon(
          Icons.restaurant_rounded,
          size: 48,
          color: colors.primary,
        ),
      ),
    );
  }
}
