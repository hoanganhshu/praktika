import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/vocabulary_survey_viewmodel.dart';
import 'widgets/vocabulary_chip_widget.dart';

/// Màn hình Khảo sát Từ vựng (Vocabulary Survey Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class VocabularySurveyScreen extends StatefulWidget {
  final VocabularySurveyViewModel? viewModel;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const VocabularySurveyScreen({
    super.key,
    this.viewModel,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<VocabularySurveyScreen> createState() => _VocabularySurveyScreenState();
}

class _VocabularySurveyScreenState extends State<VocabularySurveyScreen> {
  late final VocabularySurveyViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? VocabularySurveyViewModel();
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
            // 1. Toàn bộ nội dung cuộn (Status bar, tiến trình, tiêu đề & danh sách từ)
            Positioned.fill(
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.only(bottom: 105),
                child: Column(
                  children: [
                    // Mock Status Bar (nếu bật)
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Thanh tiến trình 5 đoạn
                    _buildProgressBar(colors),

                    // Tiêu đề và mô tả
                    _buildHeaderTitles(colors),

                    const SizedBox(height: 14),

                    // Lưới 11 hàng các thẻ từ vựng (căn giữa)
                    ..._viewModel.rows.map((row) {
                      return Padding(
                        padding: const EdgeInsets.only(bottom: 12),
                        child: FittedBox(
                          fit: BoxFit.scaleDown,
                          child: Row(
                            mainAxisAlignment: MainAxisAlignment.center,
                            mainAxisSize: MainAxisSize.min,
                            children: row.map((item) {
                              return Padding(
                                padding: const EdgeInsets.symmetric(horizontal: 4),
                                child: VocabularyChipWidget(
                                  item: item,
                                  onTap: () => _viewModel.toggleSelection(item.id),
                                ),
                              );
                            }).toList(),
                          ),
                        ),
                      );
                    }),
                  ],
                ),
              ),
            ),

            // 2. Thanh hành động dưới cùng với nút "Tiếp tục" đè lên đáy mờ ảo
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

  /// Thanh trạng thái (Status Bar) mô phỏng thiết kế iOS / Mobile
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(28, 12, 28, 4),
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
                  _signalBar(3, colors),
                  const SizedBox(width: 2),
                  _signalBar(6, colors),
                  const SizedBox(width: 2),
                  _signalBar(9, colors),
                  const SizedBox(width: 2),
                  _signalBar(12, colors),
                ],
              ),
              const SizedBox(width: 6),
              // Biểu tượng Wifi
              Icon(Icons.wifi, size: 15, color: colors.textPrimary),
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

  /// Thanh tiến trình 5 đoạn
  Widget _buildProgressBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 12, 24, 8),
      child: Row(
        children: [
          _buildProgressSegment(const Color(0xFF22C55E)), // 1. Xanh ngọc
          const SizedBox(width: 6),
          _buildProgressSegment(const Color(0xFF22C55E)), // 2. Xanh ngọc
          const SizedBox(width: 6),
          _buildProgressSegment(const Color(0xFF22C55E)), // 3. Xanh ngọc
          const SizedBox(width: 6),
          _buildProgressSegment(colors.primaryDark), // 4. Tím hoạt động
          const SizedBox(width: 6),
          _buildProgressSegment(colors.border), // 5. Chưa chọn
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

  /// Khu vực Tiêu đề và Mô tả
  Widget _buildHeaderTitles(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 10),
      child: Column(
        children: [
          Text(
            _viewModel.title,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['sans-serif'],
              fontSize: 27,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              height: 1.25,
              letterSpacing: -0.5,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            _viewModel.subtitle,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['sans-serif'],
              fontSize: 14.5,
              fontWeight: FontWeight.w500,
              color: colors.textSecondary,
              height: 1.4,
              letterSpacing: 0.1,
            ),
          ),
        ],
      ),
    );
  }

  /// Thanh hành động dưới cùng với nút "Tiếp tục" bo tròn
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
      padding: const EdgeInsets.fromLTRB(24, 10, 24, 16),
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
