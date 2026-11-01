// lib/features/user_name_input/views/user_name_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/user_name_viewmodel.dart';
import 'widgets/user_name_text_field.dart';

/// Màn hình Nhập tên người dùng để gia sư xưng hô (User Name Input Screen)
/// Tuân thủ kiến trúc MVVM, chuẩn thiết kế Stitch 100%
class UserNameScreen extends StatefulWidget {
  final UserNameViewModel? viewModel;
  final VoidCallback? onBack;
  final void Function(String name)? onContinue;
  final bool showStatusBar;

  const UserNameScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<UserNameScreen> createState() => _UserNameScreenState();
}

class _UserNameScreenState extends State<UserNameScreen> {
  late final UserNameViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? UserNameViewModel();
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
            // Mock Status Bar iOS
            if (widget.showStatusBar) _buildStatusBar(colors),

            // Thanh tiến trình 6 đoạn phân đoạn
            _buildProgressBar(colors),

            // Nút quay lại góc trái
            _buildBackButton(colors),

            // Nội dung chính
            Expanded(
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.symmetric(horizontal: 24),
                child: Column(
                  children: [
                    const SizedBox(height: 28),

                    // Tiêu đề câu hỏi
                    Text(
                      _viewModel.title,
                      textAlign: TextAlign.center,
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: const ['Roboto', 'sans-serif'],
                        fontSize: 28,
                        fontWeight: FontWeight.w700,
                        color: colors.textPrimary,
                        height: 1.25,
                        letterSpacing: -0.5,
                      ),
                    ),

                    const SizedBox(height: 40),

                    // Form nhập tên và nút CTA
                    ConstrainedBox(
                      constraints: const BoxConstraints(maxWidth: 380),
                      child: Column(
                        children: [
                          // Ô nhập tên
                          UserNameTextField(
                            controller: _viewModel.textController,
                            placeholder: _viewModel.placeholder,
                            onSubmitted: () {
                              if (_viewModel.isContinueEnabled) {
                                _viewModel.onContinue(
                                  onNavigate: widget.onContinue,
                                );
                              }
                            },
                          ),

                          const SizedBox(height: 16),

                          // Nút Tiếp tục bo tròn dạng pill
                          _buildSubmitButton(colors),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),

            // iOS Home Indicator
            _buildHomeIndicator(colors),
          ],
        ),
      ),
    );
  }

  /// Thanh trạng thái iOS mô phỏng chuẩn Stitch
  Widget _buildStatusBar(AppPalette colors) {
    final statusColor = colors.textPrimary;
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 6, 24, 0),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            '9:41',
            style: TextStyle(
              color: statusColor,
              fontSize: 15,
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
              Icon(Icons.wifi, size: 15, color: statusColor),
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

  /// Thanh tiến trình 6 đoạn phân đoạn đặt ngay dưới Status Bar
  Widget _buildProgressBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 10, 20, 4),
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
          // Step 5: Purple Active with subtle glow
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
          // Step 6: Upcoming Neutral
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
        height: 4,
        child: child,
      ),
    );
  }

  /// Nút quay lại (đặt phía dưới thanh tiến trình theo thiết kế Stitch)
  Widget _buildBackButton(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 2, 16, 0),
      child: Align(
        alignment: Alignment.centerLeft,
        child: IconButton(
          onPressed: () => _viewModel.onBack(onNavigateBack: widget.onBack),
          icon: Icon(
            Icons.arrow_back_ios_new,
            size: 20,
            color: colors.textPrimary,
          ),
          splashRadius: 20,
          padding: EdgeInsets.zero,
          constraints: const BoxConstraints(
            minWidth: 40,
            minHeight: 40,
          ),
        ),
      ),
    );
  }

  /// Nút Tiếp tục dạng Pill (chuyển trạng thái khi có/không có text)
  Widget _buildSubmitButton(AppPalette colors) {
    final isEnabled = _viewModel.isContinueEnabled;

    return AnimatedContainer(
      duration: const Duration(milliseconds: 200),
      width: double.infinity,
      height: 56,
      decoration: BoxDecoration(
        gradient: isEnabled ? colors.ctaGradient : null,
        color: isEnabled
            ? null
            : (colors.isDark ? const Color(0xFF272733) : const Color(0xFFEDE9FE)),
        borderRadius: BorderRadius.circular(999),
        boxShadow: isEnabled ? colors.glowShadow : null,
      ),
      child: Material(
        color: Colors.transparent,
        child: InkWell(
          borderRadius: BorderRadius.circular(999),
          onTap: isEnabled
              ? () => _viewModel.onContinue(onNavigate: widget.onContinue)
              : null,
          child: Center(
            child: Text(
              'Tiếp tục',
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                color: isEnabled ? Colors.white : colors.textSecondary,
                fontSize: 16,
                fontWeight: FontWeight.w600,
                letterSpacing: 0.2,
              ),
            ),
          ),
        ),
      ),
    );
  }

  /// iOS Home Bar Indicator
  Widget _buildHomeIndicator(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8, top: 12),
      child: Container(
        width: 144,
        height: 5,
        decoration: BoxDecoration(
          color: colors.homeIndicator,
          borderRadius: BorderRadius.circular(999),
        ),
      ),
    );
  }
}
