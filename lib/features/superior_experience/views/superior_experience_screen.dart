// lib/features/superior_experience/views/superior_experience_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/superior_experience_viewmodel.dart';
import 'widgets/tutors_illustration_widget.dart';

/// Màn hình Giới thiệu trải nghiệm học tập vượt trội (Superior Learning Experience Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class SuperiorExperienceScreen extends StatefulWidget {
  final SuperiorExperienceViewModel? viewModel;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const SuperiorExperienceScreen({
    super.key,
    this.viewModel,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<SuperiorExperienceScreen> createState() =>
      _SuperiorExperienceScreenState();
}

class _SuperiorExperienceScreenState extends State<SuperiorExperienceScreen> {
  late final SuperiorExperienceViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? SuperiorExperienceViewModel();
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Scaffold(
      backgroundColor: colors.background,
      body: Container(
        decoration: BoxDecoration(
          gradient: colors.isDark
              ? const RadialGradient(
                  center: Alignment(0.0, -0.6),
                  radius: 1.1,
                  colors: [
                    Color(0xFF302652),
                    Color(0xFF1C1733),
                    Color(0xFF130F24),
                  ],
                  stops: [0.0, 0.55, 1.0],
                )
              : const RadialGradient(
                  center: Alignment(0.0, -0.6),
                  radius: 1.1,
                  colors: [
                    Color(0xFFF5EFFF),
                    Color(0xFFFAF8FF),
                    Color(0xFFFFFFFF),
                  ],
                  stops: [0.0, 0.55, 1.0],
                ),
        ),
        child: SafeArea(
          bottom: false,
          child: Column(
            children: [
              // Mock Status Bar (nếu bật)
              if (widget.showStatusBar) _buildStatusBar(colors),

              // Thanh tiến trình 4 đoạn (3 xanh ngọc, 1 tím mờ)
              _buildProgressBar(colors),

              // Nội dung chính (Tiêu đề, mô tả và hình ảnh 2 gia sư)
              Expanded(
                child: Stack(
                  clipBehavior: Clip.hardEdge,
                  children: [
                    // Khối hình ảnh 2 gia sư AI đặt phía dưới, khoảng cách chuẩn tới phần mô tả
                    const Positioned(
                      top: 110,
                      bottom: 0,
                      left: -15,
                      right: -15,
                      child: TutorsIllustrationWidget(),
                    ),

                    // Khu vực tiêu đề và mô tả
                    Positioned(
                      top: 16,
                      left: 0,
                      right: 0,
                      child: Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 24),
                        child: Column(
                          children: [
                            Text(
                              _viewModel.title,
                              textAlign: TextAlign.center,
                              style: TextStyle(
                                fontFamily: 'Arial Black',
                                fontFamilyFallback: const [
                                  'Segoe UI',
                                  'Arial',
                                  'sans-serif',
                                ],
                                color: colors.textPrimary,
                                fontSize: 27,
                                fontWeight: FontWeight.w900,
                                letterSpacing: -0.5,
                                height: 1.25,
                              ),
                            ),
                            const SizedBox(height: 14),
                            Text(
                              _viewModel.subtitle,
                              textAlign: TextAlign.center,
                              style: TextStyle(
                                color: colors.textSecondary,
                                fontSize: 15,
                                fontWeight: FontWeight.w400,
                                height: 1.45,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),

              // Nút CTA cố định ở đáy màn hình
              _buildBottomActionBar(context, colors),
            ],
          ),
        ),
      ),
    );
  }


  /// Mock iOS Status Bar
  Widget _buildStatusBar(AppPalette colors) {
    final statusColor = colors.textPrimary;
    return Padding(
      padding: const EdgeInsets.fromLTRB(28, 6, 28, 0),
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

  /// Thanh tiến trình 4 đoạn (3 xanh ngọc, 1 tím mờ)
  Widget _buildProgressBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 10, 24, 8),
      child: Row(
        children: [
          _buildProgressSegment(const Color(0xFF10B981)), // 1. Xanh ngọc
          const SizedBox(width: 8),
          _buildProgressSegment(const Color(0xFF10B981)), // 2. Xanh ngọc
          const SizedBox(width: 8),
          _buildProgressSegment(const Color(0xFF10B981)), // 3. Xanh ngọc
          const SizedBox(width: 8),
          _buildProgressSegment(colors.primaryDark), // 4. Tím lavender
        ],
      ),
    );
  }

  Widget _buildProgressSegment(Color color) {
    return Expanded(
      child: Container(
        height: 4,
        decoration: BoxDecoration(
          color: color,
          borderRadius: BorderRadius.circular(999),
        ),
      ),
    );
  }

  /// Thanh hành động dưới cùng với nút "Tiếp tục" bo tròn kiểu viên thuốc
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
      padding: const EdgeInsets.fromLTRB(24, 8, 24, 14),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: double.infinity,
            height: 58,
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
                  _viewModel.onContinue(onNavigate: widget.onContinue);
                },
                child: const Center(
                  child: Text(
                    'Tiếp tục',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 17,
                      fontWeight: FontWeight.w700,
                      letterSpacing: 0.3,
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
        ],
      ),
    );
  }
}
