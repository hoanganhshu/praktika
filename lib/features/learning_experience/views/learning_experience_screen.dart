import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/learning_experience_viewmodel.dart';
import 'widgets/experience_option_card_widget.dart';

/// Màn hình Khảo sát trải nghiệm học ngôn ngữ trước đây (Learning Experience Survey Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class LearningExperienceScreen extends StatefulWidget {
  final LearningExperienceViewModel? viewModel;
  final VoidCallback? onBack;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const LearningExperienceScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<LearningExperienceScreen> createState() =>
      _LearningExperienceScreenState();
}

class _LearningExperienceScreenState extends State<LearningExperienceScreen> {
  late final LearningExperienceViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? LearningExperienceViewModel();
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Scaffold(
      backgroundColor: colors.background,
      body: SafeArea(
        bottom: false,
        child: SizedBox.expand(
          child: Stack(
            children: [
              // Nội dung chính
              Positioned.fill(
                child: Column(
                  children: [
                    // Mock Status Bar (nếu bật)
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Top Navigation Bar (Nút quay lại + Thanh tiến trình 4 đoạn)
                    _buildTopNavigation(context, colors),

                    // Nội dung khảo sát cuộn mượt
                    Expanded(
                      child: ListenableBuilder(
                        listenable: _viewModel,
                        builder: (context, _) {
                          return SingleChildScrollView(
                            physics: const ClampingScrollPhysics(),
                            padding: const EdgeInsets.fromLTRB(20, 10, 20, 120),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                // Tiêu đề chính
                                Text(
                                  _viewModel.title,
                                  style: TextStyle(
                                    color: colors.textPrimary,
                                    fontSize: 26,
                                    fontWeight: FontWeight.w700,
                                    letterSpacing: -0.4,
                                    height: 1.25,
                                  ),
                                ),
                                const SizedBox(height: 8),

                                // Tiêu đề phụ
                                Text(
                                  _viewModel.subtitle,
                                  style: TextStyle(
                                    color: colors.textSecondary,
                                    fontSize: 13,
                                    fontWeight: FontWeight.w400,
                                    height: 1.4,
                                  ),
                                ),
                                const SizedBox(height: 20),

                                // Danh sách 6 tùy chọn lý do
                                ..._viewModel.options.map((item) {
                                  final isSelected =
                                      _viewModel.isSelected(item.id);
                                  return Padding(
                                    padding:
                                        const EdgeInsets.only(bottom: 12.0),
                                    child: ExperienceOptionCardWidget(
                                      item: item,
                                      isSelected: isSelected,
                                      onTap: () =>
                                          _viewModel.toggleOption(item.id),
                                    ),
                                  );
                                }),
                              ],
                            ),
                          );
                        },
                      ),
                    ),
                  ],
                ),
              ),

              // Thanh điều hướng đáy (Nút Tiếp tục CTA cố định)
              Positioned(
                left: 0,
                right: 0,
                bottom: 0,
                child: _buildBottomActionBar(context, colors),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// Thanh trạng thái (Status Bar) mô phỏng thiết kế iOS / Mobile
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            '9:41',
            style: TextStyle(
              color: colors.textPrimary,
              fontSize: 13.5,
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
                  _signalBar(11.5, colors),
                ],
              ),
              const SizedBox(width: 6),
              // Biểu tượng Wifi
              Icon(Icons.wifi, size: 15, color: colors.textPrimary),
              const SizedBox(width: 6),
              // Biểu tượng Pin
              Container(
                width: 20,
                height: 11,
                padding: const EdgeInsets.all(1.5),
                decoration: BoxDecoration(
                  border:
                      Border.all(color: colors.textPrimary, width: 1.1),
                  borderRadius: BorderRadius.circular(3),
                ),
                child: Container(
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

  /// Thanh điều hướng đầu trang: Nút Back tròn và Thanh tiến trình 4 đoạn
  Widget _buildTopNavigation(BuildContext context, AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 4, 20, 8),
      child: Row(
        children: [
          // Nút Back hình tròn
          GestureDetector(
            onTap: widget.onBack ??
                () {
                  if (Navigator.canPop(context)) {
                    Navigator.pop(context);
                  }
                },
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
                  Icons.chevron_left_rounded,
                  color: colors.textPrimary,
                  size: 22,
                ),
              ),
            ),
          ),
          const SizedBox(width: 12),

          // Thanh tiến trình 4 đoạn (2 xanh ngọc, 1 tím neon, 1 xám)
          Expanded(
            child: Row(
              children: [
                _buildProgressSegment(const Color(0xFF10B981)), // 1. Xanh ngọc
                const SizedBox(width: 6),
                _buildProgressSegment(const Color(0xFF10B981)), // 2. Xanh ngọc
                const SizedBox(width: 6),
                _buildProgressSegment(colors.primaryDark), // 3. Tím
                const SizedBox(width: 6),
                _buildProgressSegment(colors.border), // 4. Mờ
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildProgressSegment(Color color) {
    return Expanded(
      child: Container(
        height: 6,
        decoration: BoxDecoration(
          color: color,
          borderRadius: BorderRadius.circular(999),
        ),
      ),
    );
  }

  /// Thanh hành động dưới cùng chứa nút Tiếp tục CTA và thanh Home Indicator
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
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: double.infinity,
            height: 54,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(16),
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
                  borderRadius: BorderRadius.circular(16),
                ),
              ),
              child: const Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    'Tiếp tục',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 16,
                      fontWeight: FontWeight.w600,
                      letterSpacing: 0.2,
                    ),
                  ),
                  SizedBox(width: 8),
                  Icon(
                    Icons.arrow_forward_rounded,
                    color: Colors.white,
                    size: 18,
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          // iOS Home Indicator Bar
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
