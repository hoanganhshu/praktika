import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/vocabulary_test_result_viewmodel.dart';
import 'widgets/all_green_progress_bar.dart';
import 'widgets/social_proof_card.dart';

/// Màn hình "Sẵn sàng xem kết quả test từ vựng?" (Vocabulary Test Result Screen)
/// Tuân thủ kiến trúc MVVM, chuẩn thiết kế Stitch 100%
class VocabularyTestResultScreen extends StatefulWidget {
  final VocabularyTestResultViewModel? viewModel;
  final VoidCallback? onBack;
  final void Function(String email)? onSubmit;
  final bool showStatusBar;

  const VocabularyTestResultScreen({
    super.key,
    this.viewModel,
    this.onBack,
    this.onSubmit,
    this.showStatusBar = true,
  });

  @override
  State<VocabularyTestResultScreen> createState() =>
      _VocabularyTestResultScreenState();
}

class _VocabularyTestResultScreenState extends State<VocabularyTestResultScreen> {
  late final VocabularyTestResultViewModel _viewModel;
  late final TextEditingController _emailController;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? VocabularyTestResultViewModel();
    _viewModel.addListener(_onViewModelUpdate);
    _emailController = TextEditingController(text: _viewModel.email);
  }

  @override
  void dispose() {
    _emailController.dispose();
    if (widget.viewModel == null) {
      _viewModel.dispose();
    } else {
      _viewModel.removeListener(_onViewModelUpdate);
    }
    super.dispose();
  }

  void _onViewModelUpdate() {
    if (_emailController.text != _viewModel.email) {
      _emailController.text = _viewModel.email;
    }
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

            // Thanh tiến trình xanh toàn bộ + nút quay lại
            _buildTopNavigationAndProgress(colors),

            // Toàn bộ nội dung form & thẻ social proof ở đáy
            Expanded(
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 24),
                child: Column(
                  children: [
                    const SizedBox(height: 8),

                    // Tiêu đề và Mô tả
                    _buildHeaderTitles(colors),

                    const SizedBox(height: 24),

                    // Form nhập email
                    _buildEmailInput(colors),

                    const SizedBox(height: 12),

                    // Thông báo pháp lý (Legal notice)
                    _buildLegalNotice(colors),

                    const SizedBox(height: 20),

                    // Nút Tiếp tục
                    _buildSubmitButton(colors),

                    const Spacer(),

                    // Thẻ minh chứng xã hội (Social Proof Banner)
                    SocialProofCard(
                      globalUsersCount: _viewModel.globalUsersCount,
                      reviewsCount: _viewModel.reviewsCount,
                      bannerTitle: _viewModel.bannerTitle,
                    ),

                    const SizedBox(height: 12),

                    // iOS Home Indicator
                    _buildHomeIndicator(colors),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// Mock iOS Status Bar
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(28, 10, 28, 0),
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
                  border:
                      Border.all(color: colors.textPrimary, width: 1.1),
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

  /// Thanh tiến trình 6 đoạn xanh ngọc và nút quay lại bên dưới
  Widget _buildTopNavigationAndProgress(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 10, 20, 8),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // 6 đoạn xanh biểu thị đã hoàn thành toàn bộ test
          const AllGreenProgressBar(totalSteps: 6),

          const SizedBox(height: 12),

          // Nút Quay lại
          GestureDetector(
            onTap: () => _viewModel.onBack(onNavigateBack: widget.onBack),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 4),
              child: Icon(
                Icons.arrow_back_ios_new,
                size: 20,
                color: colors.textPrimary,
              ),
            ),
          ),
        ],
      ),
    );
  }

  /// Tiêu đề & Mô tả phụ
  Widget _buildHeaderTitles(AppPalette colors) {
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
            height: 1.25,
          ),
        ),
        const SizedBox(height: 8),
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
    );
  }

  /// Ô nhập Email
  Widget _buildEmailInput(AppPalette colors) {
    return Container(
      height: 52,
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
      ),
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Center(
        child: TextField(
          controller: _emailController,
          onChanged: (val) => _viewModel.setEmail(val),
          keyboardType: TextInputType.emailAddress,
          style: TextStyle(
            fontFamily: 'Segoe UI',
            fontFamilyFallback: const ['Roboto', 'sans-serif'],
            color: colors.textPrimary,
            fontSize: 15,
          ),
          decoration: InputDecoration(
            hintText: _viewModel.emailPlaceholder,
            hintStyle: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              color: colors.textSecondary,
              fontSize: 15,
            ),
            border: InputBorder.none,
            isDense: true,
            contentPadding: EdgeInsets.zero,
          ),
        ),
      ),
    );
  }

  /// Đoạn thông báo Điều khoản & Chính sách quyền riêng tư
  Widget _buildLegalNotice(AppPalette colors) {
    return Align(
      alignment: Alignment.centerLeft,
      child: Text.rich(
        TextSpan(
          text: 'Bằng cách gửi, bạn chấp nhận ',
          style: TextStyle(
            fontFamily: 'Segoe UI',
            fontFamilyFallback: const ['Roboto', 'sans-serif'],
            fontSize: 12,
            color: colors.textSecondary,
            height: 1.3,
          ),
          children: [
            TextSpan(
              text: 'Điều khoản sử dụng',
              style: TextStyle(
                fontWeight: FontWeight.w700,
                color: colors.textPrimary,
              ),
            ),
            const TextSpan(text: ' và '),
            TextSpan(
              text: 'Chính sách quyền riêng tư',
              style: TextStyle(
                fontWeight: FontWeight.w700,
                color: colors.textPrimary,
              ),
            ),
            const TextSpan(text: ' của Praktika'),
          ],
        ),
      ),
    );
  }

  /// Nút Tiếp tục (Đổi trạng thái khi email hợp lệ)
  Widget _buildSubmitButton(AppPalette colors) {
    final isValid = _viewModel.isEmailValid;

    return Container(
      width: double.infinity,
      height: 52,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(999),
        gradient: isValid ? colors.ctaGradient : null,
        color: isValid ? null : (colors.isDark ? const Color(0xFF2A2A30) : colors.border),
        boxShadow: isValid ? colors.glowShadow : null,
      ),
      child: Material(
        color: Colors.transparent,
        child: InkWell(
          borderRadius: BorderRadius.circular(999),
          onTap: () {
            _viewModel.onSubmit(onNavigateNext: widget.onSubmit);
          },
          child: Center(
            child: Text(
              _viewModel.buttonText,
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                color: isValid ? Colors.white : (colors.isDark ? const Color(0xFF71717A) : colors.textSecondary),
                fontSize: 15,
                fontWeight: FontWeight.w600,
                letterSpacing: 0.2,
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildHomeIndicator(AppPalette colors) {
    return Container(
      width: 144,
      height: 4.5,
      decoration: BoxDecoration(
        color: colors.homeIndicator,
        borderRadius: BorderRadius.circular(2),
      ),
    );
  }
}
