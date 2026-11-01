// lib/features/upcoming_event/views/upcoming_event_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/upcoming_event_viewmodel.dart';
import 'widgets/event_option_card.dart';

/// Màn hình Khảo sát Sự kiện quan trọng sắp tới (Upcoming Important Event Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class UpcomingEventScreen extends StatefulWidget {
  final UpcomingEventViewModel? viewModel;
  final VoidCallback? onBack;
  final void Function(String selectedId)? onContinue;
  final bool showStatusBar;

  const UpcomingEventScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<UpcomingEventScreen> createState() => _UpcomingEventScreenState();
}

class _UpcomingEventScreenState extends State<UpcomingEventScreen> {
  late final UpcomingEventViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? UpcomingEventViewModel();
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
            // Toàn bộ nội dung cuộn (Status bar, Navigation & Progress, Tiêu đề & Danh sách sự kiện)
            Positioned.fill(
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.only(bottom: 110),
                child: Column(
                  children: [
                    // Mock Status Bar iOS
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Thanh điều hướng quay lại & Bước 4/6
                    _buildNavigationRow(colors),

                    // Thanh tiến trình 6 đoạn phân đoạn
                    _buildProgressBar(colors),

                    // Khu vực Tiêu đề và Mô tả
                    _buildHeaderTitles(colors),

                    // Danh sách 6 lựa chọn sự kiện sắp tới
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 20),
                      child: Column(
                        children: _viewModel.options.map((option) {
                          return Padding(
                            padding: const EdgeInsets.only(bottom: 12),
                            child: EventOptionCard(
                              option: option,
                              isSelected: _viewModel.isSelected(option.id),
                              onTap: () => _viewModel.selectOption(option.id),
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
      padding: const EdgeInsets.fromLTRB(28, 10, 28, 0),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            '9:41',
            style: TextStyle(
              color: statusColor,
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
                  borderRadius: BorderRadius.circular(3),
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

  /// Hàng nút quay lại và nhãn Bước 4/6
  Widget _buildNavigationRow(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 10, 20, 12),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          // Nút Quay lại
          GestureDetector(
            onTap: () => _viewModel.onBack(onNavigateBack: widget.onBack),
            child: Container(
              width: 36,
              height: 36,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: colors.card,
                border: Border.all(
                  color: colors.border,
                  width: 1,
                ),
              ),
              child: Center(
                child: Icon(
                  Icons.arrow_back_ios_new,
                  size: 15,
                  color: colors.textPrimary,
                ),
              ),
            ),
          ),

          // Nhãn Bước 4/6
          Text(
            _viewModel.stepText,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 12,
              fontWeight: FontWeight.w600,
              color: colors.textSecondary,
            ),
          ),
        ],
      ),
    );
  }

  /// Thanh tiến trình 6 đoạn phân đoạn
  Widget _buildProgressBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 0, 20, 14),
      child: Row(
        children: [
          // Step 1: Emerald Completed
          _buildProgressSegment(
            child: Container(
              decoration: BoxDecoration(
                color: const Color(0xFF10B981),
                borderRadius: BorderRadius.circular(999),
              ),
            ),
          ),
          const SizedBox(width: 6),
          // Step 2: Emerald Completed
          _buildProgressSegment(
            child: Container(
              decoration: BoxDecoration(
                color: const Color(0xFF10B981),
                borderRadius: BorderRadius.circular(999),
              ),
            ),
          ),
          const SizedBox(width: 6),
          // Step 3: Emerald Completed
          _buildProgressSegment(
            child: Container(
              decoration: BoxDecoration(
                color: const Color(0xFF10B981),
                borderRadius: BorderRadius.circular(999),
              ),
            ),
          ),
          const SizedBox(width: 6),
          // Step 4: Emerald Completed
          _buildProgressSegment(
            child: Container(
              decoration: BoxDecoration(
                color: const Color(0xFF10B981),
                borderRadius: BorderRadius.circular(999),
              ),
            ),
          ),
          const SizedBox(width: 6),
          // Step 5: Purple Active with glow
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
          const SizedBox(width: 6),
          // Step 6: Upcoming Inactive
          _buildProgressSegment(
            child: Container(
              decoration: BoxDecoration(
                color: colors.isDark ? const Color(0xFF24242D) : const Color(0xFFE9E4F2),
                borderRadius: BorderRadius.circular(999),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildProgressSegment({required Widget child}) {
    return Expanded(
      child: SizedBox(
        height: 6,
        child: child,
      ),
    );
  }

  /// Khu vực Tiêu đề và Mô tả
  Widget _buildHeaderTitles(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 6, 16, 24),
      child: Column(
        children: [
          Text(
            _viewModel.title,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 25,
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
              fontSize: 14,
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
            colors.background.withValues(alpha: 0.95),
            colors.background,
          ],
          stops: const [0.0, 0.4, 0.8],
        ),
      ),
      padding: const EdgeInsets.fromLTRB(20, 10, 20, 16),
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
