// lib/features/event_date/views/event_date_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/event_date_viewmodel.dart';
import 'widgets/event_date_card.dart';
import 'widgets/event_progress_bar.dart';

/// Màn hình "Chọn ngày sự kiện" (Event Date Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class EventDateScreen extends StatefulWidget {
  final EventDateViewModel? viewModel;
  final VoidCallback? onBack;
  final void Function(DateTime selectedDate)? onContinue;
  final bool showStatusBar;

  const EventDateScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<EventDateScreen> createState() => _EventDateScreenState();
}

class _EventDateScreenState extends State<EventDateScreen> {
  late final EventDateViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? EventDateViewModel();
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

  Future<void> _pickDate(AppPalette colors) async {
    final picked = await showDatePicker(
      context: context,
      initialDate: _viewModel.selectedDate,
      firstDate: DateTime(2020),
      lastDate: DateTime(2035),
      builder: (context, child) {
        return Theme(
          data: (colors.isDark ? ThemeData.dark() : ThemeData.light()).copyWith(
            colorScheme: ColorScheme(
              brightness: colors.isDark ? Brightness.dark : Brightness.light,
              primary: colors.primaryDark,
              onPrimary: Colors.white,
              surface: colors.card,
              onSurface: colors.textPrimary,
              secondary: colors.primary,
              onSecondary: Colors.white,
              error: Colors.red,
              onError: Colors.white,
            ),
            dialogTheme: DialogThemeData(
              backgroundColor: colors.card,
            ),
          ),
          child: child!,
        );
      },
    );

    if (picked != null) {
      _viewModel.updateDate(picked);
    }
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
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.only(bottom: 120),
                child: Column(
                  children: [
                    // Mock Status Bar iOS
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Thanh điều hướng Top Navigation
                    _buildNavigation(colors),

                    // Segmented Progress Bar 6 bước
                    _buildProgressBar(),

                    const SizedBox(height: 28),

                    // Tiêu đề và Mô tả
                    _buildHeaderTitles(colors),

                    const SizedBox(height: 28),

                    // Thẻ chọn ngày sự kiện
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 24),
                      child: EventDateCard(
                        formattedDate: _viewModel.formattedDate,
                        onTap: () => _pickDate(colors),
                      ),
                    ),

                    const SizedBox(height: 16),

                    // Badge giải thích hỗ trợ (Micro-copy)
                    _buildHelperBadge(colors),
                  ],
                ),
              ),
            ),

            // Nút CTA "Tiếp tục" cố định ở đáy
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

  /// Mock iOS Status Bar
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

  /// Top Navigation Bar với Back button và nhãn KHẢO SÁT
  Widget _buildNavigation(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 10, 20, 10),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          // Nút Quay lại
          GestureDetector(
            onTap: () => _viewModel.onBack(onNavigateBack: widget.onBack),
            child: SizedBox(
              width: 36,
              height: 36,
              child: Center(
                child: Icon(
                  Icons.arrow_back_ios_new,
                  size: 18,
                  color: colors.textPrimary,
                ),
              ),
            ),
          ),

          // Nhãn KHẢO SÁT
          Text(
            'KHẢO SÁT',
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 12,
              fontWeight: FontWeight.w700,
              color: colors.textSecondary,
              letterSpacing: 1.5,
            ),
          ),

          // Spacer để cân đối
          const SizedBox(width: 36),
        ],
      ),
    );
  }

  /// Thanh tiến trình phân đoạn
  Widget _buildProgressBar() {
    return const Padding(
      padding: EdgeInsets.symmetric(horizontal: 24),
      child: EventProgressBar(
        totalSteps: 6,
        completedSteps: 4,
        currentStep: 4,
      ),
    );
  }

  /// Tiêu đề và Phụ đề
  Widget _buildHeaderTitles(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20),
      child: Column(
        children: [
          Text(
            _viewModel.title,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 24.5,
              fontWeight: FontWeight.w800,
              color: colors.textPrimary,
              letterSpacing: -0.4,
              height: 1.25,
            ),
          ),
          const SizedBox(height: 10),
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
              height: 1.45,
            ),
          ),
        ],
      ),
    );
  }

  /// Badge hỗ trợ
  Widget _buildHelperBadge(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 24),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const Icon(
            Icons.check_circle,
            size: 16,
            color: Color(0xFF10B981),
          ),
          const SizedBox(width: 8),
          Flexible(
            child: Text(
              _viewModel.helperText,
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 12.5,
                fontWeight: FontWeight.normal,
                color: colors.textSecondary,
              ),
            ),
          ),
        ],
      ),
    );
  }

  /// Nút Tiếp tục cố định ở đáy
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
      padding: const EdgeInsets.fromLTRB(24, 12, 24, 16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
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
                      fontSize: 16.5,
                      fontWeight: FontWeight.w600,
                      letterSpacing: 0.3,
                    ),
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(height: 18),

          // iOS Home Indicator
          Container(
            width: 136,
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
