// lib/features/personal_interests/views/personal_interests_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/personal_interests_viewmodel.dart';
import 'widgets/interest_card.dart';

/// Màn hình Khảo sát Sở thích cá nhân (Personal Interests Survey)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class PersonalInterestsScreen extends StatefulWidget {
  final PersonalInterestsViewModel? viewModel;
  final VoidCallback? onBack;
  final void Function(List<String> selectedIds)? onContinue;
  final bool showStatusBar;

  const PersonalInterestsScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<PersonalInterestsScreen> createState() =>
      _PersonalInterestsScreenState();
}

class _PersonalInterestsScreenState extends State<PersonalInterestsScreen> {
  late final PersonalInterestsViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? PersonalInterestsViewModel();
    _viewModel.addListener(_onViewModelUpdate);
  }

  @override
  void dispose() {
    if (widget.viewModel == null) {
      _viewModel.dispose();
    } else {
      _viewModel.removeListener(_onViewModelUpdate);
    }
    super.dispose();
  }

  void _onViewModelUpdate() {
    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Scaffold(
      backgroundColor: colors.background,
      body: SafeArea(
        bottom: false,
        child: Stack(
          children: [
            // Toàn bộ nội dung cuộn (Status bar, Navigation & Progress, Tiêu đề & Danh mục sở thích)
            Positioned.fill(
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.only(bottom: 110),
                child: Column(
                  children: [
                    // Mock Status Bar iOS
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Thanh điều hướng quay lại & Tiến trình khảo sát 6 đoạn
                    _buildNavigationAndProgress(colors),

                    // Khu vực Tiêu đề và Mô tả
                    _buildHeaderTitles(colors),

                    // Danh sách 5 danh mục sở thích
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 20),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: _viewModel.categories.map((category) {
                          return Padding(
                            padding: const EdgeInsets.only(bottom: 24),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                // Tiêu đề danh mục
                                Padding(
                                  padding: const EdgeInsets.only(
                                    left: 4,
                                    bottom: 10,
                                  ),
                                  child: Text(
                                    category.title,
                                    style: TextStyle(
                                      fontFamily: 'Segoe UI',
                                      fontFamilyFallback: const [
                                        'Roboto',
                                        'sans-serif'
                                      ],
                                      fontSize: 12,
                                      fontWeight: FontWeight.w700,
                                      color: colors.primaryDark,
                                      letterSpacing: 0.8,
                                    ),
                                  ),
                                ),

                                // Danh sách các thẻ sở thích trong nhóm
                                Column(
                                  children: category.items.map((item) {
                                    return Padding(
                                      padding: const EdgeInsets.only(bottom: 8),
                                      child: InterestCard(
                                        item: item,
                                        isSelected:
                                            _viewModel.isSelected(item.id),
                                        onTap: () => _viewModel
                                            .toggleInterest(item.id),
                                      ),
                                    );
                                  }).toList(),
                                ),
                              ],
                            ),
                          );
                        }).toList(),
                      ),
                    ),
                  ],
                ),
              ),
            ),

            // Nút CTA "Tiếp tục" cố định ở đáy màn hình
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

  /// Thanh trạng thái iOS mô phỏng chuẩn Stitch
  Widget _buildStatusBar(AppPalette colors) {
    final statusColor = colors.textPrimary;
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 10, 24, 0),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            '9:41',
            style: TextStyle(
              color: statusColor,
              fontSize: 14,
              fontWeight: FontWeight.w500,
              letterSpacing: -0.2,
            ),
          ),
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              // Cột sóng di động (4 vạch)
              Row(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  _signalBar(4, statusColor),
                  const SizedBox(width: 1.5),
                  _signalBar(6.5, statusColor),
                  const SizedBox(width: 1.5),
                  _signalBar(9, statusColor),
                  const SizedBox(width: 1.5),
                  _signalBar(12, statusColor),
                ],
              ),
              const SizedBox(width: 6),
              // Biểu tượng Wifi
              Icon(Icons.wifi, size: 14, color: statusColor),
              const SizedBox(width: 6),
              // Biểu tượng Pin
              Container(
                width: 22,
                height: 11,
                padding: const EdgeInsets.all(1.5),
                decoration: BoxDecoration(
                  border: Border.all(color: statusColor.withValues(alpha: 0.8), width: 1.1),
                  borderRadius: BorderRadius.circular(3.5),
                ),
                child: Container(
                  width: 14,
                  decoration: BoxDecoration(
                    color: statusColor,
                    borderRadius: BorderRadius.circular(1),
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _signalBar(double height, Color color) {
    return Container(
      width: 2.5,
      height: height,
      decoration: BoxDecoration(
        color: color,
        borderRadius: BorderRadius.circular(0.6),
      ),
    );
  }

  /// Nút quay lại và thanh tiến trình 6 đoạn phân đoạn
  Widget _buildNavigationAndProgress(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 8, 20, 8),
      child: Row(
        children: [
          // Nút Quay lại
          GestureDetector(
            onTap: () => _viewModel.onBack(onNavigateBack: widget.onBack),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 4),
              child: Icon(
                Icons.arrow_back_ios_new,
                size: 20,
                color: colors.textPrimary,
              ),
            ),
          ),
          const SizedBox(width: 12),

          // Thanh tiến trình 6 đoạn (5 hoàn thành xanh ngọc, 1 tím active)
          Expanded(
            child: Row(
              children: [
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF10B981),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF10B981),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF10B981),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF10B981),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF10B981),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                // Step 6: Active Purple with glow
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: colors.primaryDark,
                      borderRadius: BorderRadius.circular(999),
                      boxShadow: [
                        BoxShadow(
                          color: colors.glowColor,
                          blurRadius: 8,
                          spreadRadius: 0,
                        ),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildProgressSegment({required Widget child}) {
    return Expanded(
      child: SizedBox(
        height: 4,
        child: child,
      ),
    );
  }

  /// Khu vực Tiêu đề và Mô tả
  Widget _buildHeaderTitles(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 10, 16, 22),
      child: Column(
        children: [
          Text(
            _viewModel.title,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 23,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              letterSpacing: -0.4,
              height: 1.25,
            ),
          ),
          const SizedBox(height: 6),
          Text(
            _viewModel.subtitle,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 13,
              fontWeight: FontWeight.normal,
              color: colors.textSecondary,
              letterSpacing: 0.1,
            ),
          ),
        ],
      ),
    );
  }

  /// Nút CTA "Tiếp tục" cố định ở đáy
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
          stops: const [0.0, 0.4, 0.8],
        ),
      ),
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 14),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: double.infinity,
            height: 56,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(16),
              gradient: colors.ctaGradient,
              boxShadow: colors.glowShadow,
            ),
            child: Material(
              color: Colors.transparent,
              child: InkWell(
                borderRadius: BorderRadius.circular(16),
                onTap: () {
                  _viewModel.onContinue(onNavigate: widget.onContinue);
                },
                child: const Center(
                  child: Text(
                    'Tiếp tục',
                    style: TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: ['Roboto', 'sans-serif'],
                      color: Colors.white,
                      fontSize: 16,
                      fontWeight: FontWeight.w600,
                      letterSpacing: 0.3,
                    ),
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(height: 14),
          // iOS Home Indicator
          Container(
            width: 128,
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
