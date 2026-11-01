// lib/features/social_proof/views/widgets/review_card_widget.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../../models/review_model.dart';
import 'store_badge_widget.dart';

/// Thẻ hiển thị một bình luận/đánh giá của học viên
class ReviewCardWidget extends StatelessWidget {
  final ReviewItem review;

  const ReviewCardWidget({
    super.key,
    required this.review,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: colors.border,
          width: 1.0,
        ),
        boxShadow: colors.cardShadow,
      ),
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    review.authorName,
                    style: TextStyle(
                      color: colors.textPrimary,
                      fontSize: 14.5,
                      fontWeight: FontWeight.w700,
                      letterSpacing: 0.1,
                    ),
                  ),
                  const SizedBox(height: 3),
                  Row(
                    children: List.generate(
                      review.rating,
                      (index) => const Padding(
                        padding: EdgeInsets.only(right: 2.0),
                        child: Icon(
                          Icons.star,
                          color: Color(0xFFFFAE1A),
                          size: 13.5,
                        ),
                      ),
                    ),
                  ),
                ],
              ),
              StoreBadgeWidget(platform: review.platform),
            ],
          ),
          const SizedBox(height: 11),
          Text(
            review.content,
            style: TextStyle(
              color: colors.textSecondary,
              fontSize: 11.8,
              height: 1.45,
              fontWeight: FontWeight.w400,
            ),
          ),
        ],
      ),
    );
  }
}

