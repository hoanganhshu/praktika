import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../viewmodels/personalized_plan_viewmodel.dart';
import 'widgets/growth_chart_widget.dart';
import 'widgets/plan_progress_bar.dart';

/// Màn hình "Kế hoạch cá nhân hóa của bạn đã sẵn sàng!" (Personalized Plan Ready Screen)
/// Tuân thủ kiến trúc MVVM, chuẩn thiết kế Stitch 100%
class PersonalizedPlanReadyScreen extends StatefulWidget {
  final PersonalizedPlanViewModel? viewModel;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const PersonalizedPlanReadyScreen({
    super.key,
    this.viewModel,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<PersonalizedPlanReadyScreen> createState() =>
      _PersonalizedPlanReadyScreenState();
}

class _PersonalizedPlanReadyScreenState
    extends State<PersonalizedPlanReadyScreen> {
  late final PersonalizedPlanViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? PersonalizedPlanViewModel();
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
        child: Column(
          children: [
            // Mock iOS Status Bar
            if (widget.showStatusBar) _buildStatusBar(colors),

            // Thanh tiến trình 6 đoạn màu xanh ngọc hoàn thành
            _buildTopProgressBar(),

            // Phần nội dung chính (Hero Title + Growth Chart + Nút Tiếp tục)
            Expanded(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(24, 20, 24, 8),
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    // Tiêu đề & Mô tả kế hoạch
                    _buildHeroHeader(colors),

                    // Biểu đồ so sánh lộ trình phát triển (Growth Comparison Chart)
                    const Expanded(
                      child: Center(
                        child: Padding(
                          padding: EdgeInsets.symmetric(vertical: 8),
                          child: GrowthChartWidget(),
                        ),
                      ),
                    ),

                    // Nút bấm Tiếp tục & iOS Home Indicator
                    _buildBottomActionSection(colors),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// Mock iOS Status Bar chuẩn
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(28, 12, 28, 0),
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
              // Cột sóng di động (4 cột)
              Row(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  _signalBar(3, colors),
                  const SizedBox(width: 1.5),
                  _signalBar(6, colors),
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
                width: 20,
                height: 10,
                padding: const EdgeInsets.all(1),
                decoration: BoxDecoration(
                  border:
                      Border.all(color: colors.textPrimary, width: 1.0),
                  borderRadius: BorderRadius.circular(2.5),
                ),
                child: Container(
                  decoration: BoxDecoration(
                    color: colors.textPrimary,
                    borderRadius: BorderRadius.circular(0.8),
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
      width: 2.8,
      height: height,
      decoration: BoxDecoration(
        color: colors.textPrimary,
        borderRadius: BorderRadius.circular(0.5),
      ),
    );
  }

  /// Thanh tiến trình 6 đoạn màu xanh ngọc hoàn thành
  Widget _buildTopProgressBar() {
    return const Padding(
      padding: EdgeInsets.fromLTRB(20, 14, 20, 8),
      child: PlanProgressBar(totalSteps: 6),
    );
  }

  /// Tiêu đề Hero Header & Mô tả mục tiêu cá nhân
  Widget _buildHeroHeader(AppPalette colors) {
    return Column(
      children: [
        Text(
          _viewModel.title,
          textAlign: TextAlign.center,
          style: TextStyle(
            fontFamily: 'Segoe UI',
            fontFamilyFallback: const ['Roboto', 'sans-serif'],
            fontSize: 26,
            fontWeight: FontWeight.w700,
            color: colors.textPrimary,
            letterSpacing: -0.5,
            height: 1.28,
          ),
        ),
        const SizedBox(height: 12),
        ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 320),
          child: Text(
            _viewModel.subtitle,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 15,
              fontWeight: FontWeight.normal,
              color: colors.textSecondary,
              height: 1.5,
            ),
          ),
        ),
      ],
    );
  }

  /// Khu vực hành động dưới cùng (Nút Tiếp tục + Home Indicator)
  Widget _buildBottomActionSection(AppPalette colors) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        // Nút 'Tiếp tục'
        Container(
          width: double.infinity,
          height: 56,
          decoration: BoxDecoration(
            gradient: colors.ctaGradient,
            borderRadius: BorderRadius.circular(999),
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
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
            ),
          ),
        ),
        const SizedBox(height: 20),
        // iOS Home Indicator
        Container(
          width: 128,
          height: 4,
          decoration: BoxDecoration(
            color: colors.homeIndicator,
            borderRadius: BorderRadius.circular(2),
          ),
        ),
        const SizedBox(height: 2),
      ],
    );
  }
}
