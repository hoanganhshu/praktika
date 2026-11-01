// lib/features/social_proof/views/widgets/store_badge_widget.dart
import 'package:flutter/material.dart';
import '../../models/review_model.dart';

/// Huy hiệu nguồn cửa hàng (Google Play hoặc App Store) dạng viên nang bo tròn
/// Sử dụng nền mờ trong suốt (semi-transparent) khớp chuẩn thiết kế Stitch
class StoreBadgeWidget extends StatelessWidget {
  final StorePlatform platform;

  const StoreBadgeWidget({
    super.key,
    required this.platform,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3.5),
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.05),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: Colors.white.withValues(alpha: 0.06),
          width: 1.0,
        ),
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Text(
            platform.line1,
            style: TextStyle(
              color: Colors.white.withValues(alpha: 0.48),
              fontSize: 9.5,
              fontWeight: FontWeight.w600,
              height: 1.15,
            ),
          ),
          Text(
            platform.line2,
            style: TextStyle(
              color: Colors.white.withValues(alpha: 0.48),
              fontSize: 9.5,
              fontWeight: FontWeight.w600,
              height: 1.15,
            ),
          ),
        ],
      ),
    );
  }
}
