// lib/features/social_proof/views/social_proof_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/social_proof_viewmodel.dart';
import 'widgets/laurel_branch_widget.dart';
import 'widgets/review_card_widget.dart';
import 'widgets/stacked_avatars_widget.dart';

/// Màn hình Đánh giá ứng dụng - Bằng chứng xã hội (Social Proof Screen)
/// Thiết kế theo kiến trúc MVVM, hỗ trợ Lavender White & Dark
class SocialProofScreen extends StatefulWidget {
  final SocialProofViewModel? viewModel;
  final VoidCallback? onContinue;

  const SocialProofScreen({
    super.key,
    this.viewModel,
    this.onContinue,
  });

  @override
  State<SocialProofScreen> createState() => _SocialProofScreenState();
}

class _SocialProofScreenState extends State<SocialProofScreen> {
  late final SocialProofViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? SocialProofViewModel();
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    final header = _viewModel.headerData;

    return Scaffold(
      backgroundColor: colors.background,
      body: SafeArea(
        bottom: false,
        child: Stack(
          children: [
            // Nội dung cuộn chính
            ListenableBuilder(
              listenable: _viewModel,
              builder: (context, _) {
                return SingleChildScrollView(
                  physics: const ClampingScrollPhysics(),
                  padding: const EdgeInsets.fromLTRB(16, 10, 16, 20),
                  child: Column(
                    children: [
                      // 1. Tiêu đề chính
                      Text(
                        header.mainTitle,
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          color: colors.textPrimary,
                          fontSize: 26,
                          fontWeight: FontWeight.w900,
                          letterSpacing: -0.4,
                          height: 1.15,
                        ),
                      ),
                      const SizedBox(height: 2),

                      // 2. Tiêu đề phụ
                      Text(
                        header.subtitle,
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          color: colors.textSecondary,
                          fontSize: 14,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                      const SizedBox(height: 10),

                      // 3. Khung nhãn đánh giá ứng dụng kèm cành nguyệt quế
                      Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          LaurelBranchWidget(isMirrored: false, size: 20, color: colors.primaryDark),
                          const SizedBox(width: 8),
                          Text(
                            header.ratingLabel,
                            style: TextStyle(
                              color: colors.textPrimary,
                              fontSize: 14.5,
                              fontWeight: FontWeight.w700,
                              letterSpacing: 0.1,
                            ),
                          ),
                          const SizedBox(width: 8),
                          LaurelBranchWidget(isMirrored: true, size: 20, color: colors.primaryDark),
                        ],
                      ),
                      const SizedBox(height: 2),

                      // 4. Điểm số đánh giá
                      Text(
                        header.ratingScore,
                        style: TextStyle(
                          color: colors.textPrimary,
                          fontSize: 15,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
                      const SizedBox(height: 4),

                      // 5. Cụm 5 sao vàng hổ phách
                      Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: List.generate(
                          header.starCount,
                          (index) => const Padding(
                            padding: EdgeInsets.symmetric(horizontal: 2.0),
                            child: Icon(
                              Icons.star,
                              color: Color(0xFFFFAE1A),
                              size: 16.0,
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(height: 10),

                      // 6. Cụm avatar người dùng xếp chồng
                      StackedAvatarsWidget(
                        avatarSize: 32,
                        overlapOffset: 8,
                        borderColor: colors.background,
                      ),
                      const SizedBox(height: 14),

                      // 7. Danh sách thẻ đánh giá
                      ..._viewModel.reviews.map(
                        (review) => Padding(
                          padding: const EdgeInsets.only(bottom: 11.0),
                          child: ReviewCardWidget(review: review),
                        ),
                      ),
                    ],
                  ),
                );
              },
            ),

            // Nút CTA cố định ở đáy màn hình
            Positioned(
              left: 0,
              right: 0,
              bottom: 0,
              child: _buildBottomActionBar(context, colors),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildBottomActionBar(BuildContext context, AppPalette colors) {
    return Container(
      decoration: BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [
            colors.background.withValues(alpha: 0.0),
            colors.background.withValues(alpha: 0.9),
            colors.background,
          ],
          stops: const [0.0, 0.35, 0.7],
        ),
      ),
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 12),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          SizedBox(
            width: double.infinity,
            height: 52,
            child: DecoratedBox(
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(26),
                gradient: colors.ctaGradient,
                boxShadow: colors.glowShadow,
              ),
              child: ElevatedButton(
                onPressed: () {
                  _viewModel.onContinue(onNavigate: widget.onContinue);
                },
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.transparent,
                  shadowColor: Colors.transparent,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(26),
                  ),
                ),
                child: const Text(
                  'Tiếp tục',
                  style: TextStyle(
                    color: Colors.white,
                    fontSize: 16.5,
                    fontWeight: FontWeight.w700,
                    letterSpacing: 0.3,
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(height: 12),
          // Home indicator
          Container(
            width: 120,
            height: 4,
            decoration: BoxDecoration(
              color: colors.homeIndicator,
              borderRadius: BorderRadius.circular(2),
            ),
          ),
        ],
      ),
    );
  }
}

