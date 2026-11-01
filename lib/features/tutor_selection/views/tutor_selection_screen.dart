import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../viewmodels/tutor_selection_viewmodel.dart';
import 'widgets/tutor_card.dart';

/// Màn hình Chọn gia sư của bạn (Tutor Selection Screen)
/// Tuân thủ kiến trúc MVVM, chuẩn thiết kế Stitch 100%
class TutorSelectionScreen extends StatefulWidget {
  final TutorSelectionViewModel? viewModel;
  final VoidCallback? onBack;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const TutorSelectionScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<TutorSelectionScreen> createState() => _TutorSelectionScreenState();
}

class _TutorSelectionScreenState extends State<TutorSelectionScreen> {
  late final TutorSelectionViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? TutorSelectionViewModel();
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
            // Toàn bộ nội dung cuộn (Status bar, Navigation & Progress, Tiêu đề & Danh sách gia sư)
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

                    // Danh sách 4 thẻ gia sư
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 16),
                      child: Column(
                        children: _viewModel.tutors.map((tutor) {
                          return Padding(
                            padding: const EdgeInsets.only(bottom: 14),
                            child: TutorCard(
                              item: tutor,
                              isSelected: _viewModel.isSelected(tutor.id),
                              onTap: () => _viewModel.selectTutor(tutor.id),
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
              child: _buildBottomActionBar(context),
            ),
          ],
        ),
      ),
    );
  }

  /// Thanh trạng thái iOS mô phỏng chuẩn Stitch
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 10, 20, 0),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            '9:41',
            style: TextStyle(
              color: colors.textPrimary,
              fontSize: 14,
              fontWeight: FontWeight.w600,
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
                  _signalBar(4, colors),
                  const SizedBox(width: 1.5),
                  _signalBar(6.5, colors),
                  const SizedBox(width: 1.5),
                  _signalBar(9, colors),
                  const SizedBox(width: 1.5),
                  _signalBar(12, colors),
                ],
              ),
              const SizedBox(width: 6),
              // Biểu tượng Wifi
              Icon(Icons.wifi, size: 14, color: colors.textPrimary),
              const SizedBox(width: 6),
              // Biểu tượng Pin
              Container(
                width: 22,
                height: 11,
                padding: const EdgeInsets.all(1.5),
                decoration: BoxDecoration(
                  border: Border.all(color: colors.textPrimary, width: 1.1),
                  borderRadius: BorderRadius.circular(3),
                ),
                child: Container(
                  width: 14,
                  decoration: BoxDecoration(
                    color: colors.textPrimary,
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

  Widget _signalBar(double height, AppPalette colors) {
    return Container(
      width: 2.5,
      height: height,
      decoration: BoxDecoration(
        color: colors.textPrimary,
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
          // Nút Quay lại (w-8 h-8 rounded-full bg-neutral-800/80)
          GestureDetector(
            onTap: () => _viewModel.onBack(onNavigateBack: widget.onBack),
            child: Container(
              width: 32,
              height: 32,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: colors.isDark ? const Color(0xCC262626) : const Color(0xFFF1E8FF),
              ),
              child: Center(
                child: Icon(
                  Icons.arrow_back_ios_new,
                  size: 13,
                  color: colors.textPrimary,
                ),
              ),
            ),
          ),
          const SizedBox(width: 12),

          // Thanh tiến trình 6 đoạn (Segmented Progress Bar)
          Expanded(
            child: Row(
              children: [
                // Step 1: Emerald Completed
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF22C55E),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                // Step 2: Emerald Completed
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF22C55E),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                // Step 3: Emerald Completed
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF22C55E),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                // Step 4: Emerald Completed
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0xFF22C55E),
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                // Step 5: Purple Active with subtle glow
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: colors.primary,
                      borderRadius: BorderRadius.circular(999),
                      boxShadow: colors.glowShadow,
                    ),
                  ),
                ),
                const SizedBox(width: 6),
                // Step 6: Upcoming Neutral
                _buildProgressSegment(
                  child: Container(
                    decoration: BoxDecoration(
                      color: colors.border,
                      borderRadius: BorderRadius.circular(999),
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
        height: 5,
        child: child,
      ),
    );
  }

  /// Khu vực Tiêu đề và Mô tả
  Widget _buildHeaderTitles(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 14, 16, 14),
      child: Column(
        children: [
          Text(
            _viewModel.title,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 25,
              fontWeight: FontWeight.w800,
              color: colors.textPrimary,
              letterSpacing: -0.4,
            ),
          ),
          const SizedBox(height: 4),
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
  Widget _buildBottomActionBar(BuildContext context) {
    final colors = AppTheme.of(context);
    return Container(
      decoration: BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [
            colors.background.withValues(alpha: 0.0),
            colors.background.withValues(alpha: 0.95),
            colors.background,
          ],
          stops: const [0.0, 0.4, 0.8],
        ),
      ),
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: double.infinity,
            height: 52,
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
          const SizedBox(height: 16),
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
