// lib/features/few_more_questions/views/few_more_questions_screen.dart
import 'dart:io';
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/few_more_questions_viewmodel.dart';
import 'widgets/milestone_progress_bar.dart';
import 'widgets/target_milestone_illustration.dart';

/// Màn hình "Chỉ còn vài câu hỏi nữa thôi!" (Few More Questions Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class FewMoreQuestionsScreen extends StatefulWidget {
  final FewMoreQuestionsViewModel? viewModel;
  final VoidCallback? onBack;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const FewMoreQuestionsScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<FewMoreQuestionsScreen> createState() => _FewMoreQuestionsScreenState();
}

class _FewMoreQuestionsScreenState extends State<FewMoreQuestionsScreen> {
  late final FewMoreQuestionsViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? FewMoreQuestionsViewModel();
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
            // Nội dung chính
            Positioned.fill(
              child: Column(
                children: [
                  // iOS Mock Status Bar
                  if (widget.showStatusBar) _buildStatusBar(colors),

                  // Thanh điều hướng quay lại & Progress bar 6 đoạn
                  _buildNavigationAndProgress(colors),

                  const SizedBox(height: 64),

                  // Khu vực Tiêu đề và Mô tả
                  _buildHeaderTitles(colors),

                  // Khu vực minh họa (Illustration) đẩy xuống đáy trên nút CTA
                  const Spacer(),

                  Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 24),
                    child: _buildIllustration(),
                  ),

                  const SizedBox(height: 120), // Khoảng trống cho Bottom CTA
                ],
              ),
            ),

            // Thanh CTA cố định ở đáy màn hình với Gradient che mờ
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

  Widget _buildIllustration() {
    if (_viewModel.imageBytes != null) {
      return Image.memory(
        _viewModel.imageBytes!,
        width: double.infinity,
        fit: BoxFit.contain,
        alignment: Alignment.bottomCenter,
      );
    }

    final file = File(_viewModel.imagePath);
    if (file.existsSync()) {
      return Image.file(
        file,
        width: double.infinity,
        fit: BoxFit.contain,
        alignment: Alignment.bottomCenter,
        errorBuilder: (context, error, stackTrace) =>
            const TargetMilestoneIllustration(height: 190),
      );
    }

    return Image.asset(
      _viewModel.imagePath,
      width: double.infinity,
      fit: BoxFit.contain,
      alignment: Alignment.bottomCenter,
      errorBuilder: (context, error, stackTrace) =>
          const TargetMilestoneIllustration(height: 190),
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
                  border:
                      Border.all(color: statusColor.withValues(alpha: 0.8), width: 1.1),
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

  /// Thanh điều hướng và tiến trình 6 đoạn
  Widget _buildNavigationAndProgress(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 12, 24, 0),
      child: Row(
        children: [
          // Nút Quay lại dạng icon phẳng
          GestureDetector(
            onTap: () => _viewModel.onBack(onNavigateBack: widget.onBack),
            child: SizedBox(
              width: 28,
              height: 28,
              child: Center(
                child: Icon(
                  Icons.arrow_back_ios_new,
                  size: 18,
                  color: colors.textPrimary,
                ),
              ),
            ),
          ),
          const SizedBox(width: 12),

          // Thanh tiến trình phân đoạn 6 bước
          Expanded(
            child: MilestoneProgressBar(
              totalSteps: _viewModel.totalSteps,
              completedSteps: _viewModel.completedSteps,
            ),
          ),
        ],
      ),
    );
  }

  /// Khu vực Tiêu đề và Mô tả
  Widget _buildHeaderTitles(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 24),
      child: Column(
        children: [
          Text(
            _viewModel.title,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 30,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              letterSpacing: -0.8,
              height: 1.22,
            ),
          ),
          const SizedBox(height: 14),
          Text(
            _viewModel.subtitle,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 14.5,
              fontWeight: FontWeight.normal,
              color: colors.textSecondary,
              letterSpacing: 0.1,
              height: 1.5,
            ),
          ),
        ],
      ),
    );
  }

  /// Thanh tác vụ dưới cùng: Gradient nền mờ + Nút CTA + iOS Home Indicator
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
          stops: const [0.0, 0.45, 0.9],
        ),
      ),
      padding: const EdgeInsets.fromLTRB(24, 24, 24, 12),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          // Nút Tiếp tục Gradient
          Container(
            width: double.infinity,
            height: 56,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(999),
              gradient: colors.ctaGradient,
              boxShadow: colors.glowShadow,
            ),
            child: Material(
              color: Colors.transparent,
              child: InkWell(
                borderRadius: BorderRadius.circular(999),
                onTap: () {
                  _viewModel.onContinue(onNavigateNext: widget.onContinue);
                },
                child: Center(
                  child: Text(
                    _viewModel.buttonText,
                    style: const TextStyle(
                      fontFamily: 'Segoe UI',
                      fontFamilyFallback: ['Roboto', 'sans-serif'],
                      color: Colors.white,
                      fontSize: 17,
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
            width: 144,
            height: 4.5,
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
