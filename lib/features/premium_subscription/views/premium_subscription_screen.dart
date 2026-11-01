import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';
import '../viewmodels/premium_subscription_viewmodel.dart';
import 'widgets/countdown_banner.dart';
import 'widgets/payment_methods_widget.dart';
import 'widgets/plan_card_widget.dart';
import 'widgets/security_badge_widget.dart';

/// Màn hình "Mở khóa kế hoạch Susan - Praktika Premium Mobile"
/// Chuẩn kiến trúc MVVM và quy chuẩn thiết kế Stitch 100%
class PremiumSubscriptionScreen extends StatefulWidget {
  final PremiumSubscriptionViewModel? viewModel;
  final VoidCallback? onClose;
  final VoidCallback? onContinue;
  final bool showStatusBar;

  const PremiumSubscriptionScreen({
    super.key,
    this.viewModel,
    this.onClose,
    this.onContinue,
    this.showStatusBar = true,
  });

  @override
  State<PremiumSubscriptionScreen> createState() =>
      _PremiumSubscriptionScreenState();
}

class _PremiumSubscriptionScreenState extends State<PremiumSubscriptionScreen> {
  late final PremiumSubscriptionViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ??
        PremiumSubscriptionViewModel(autoStartTimer: true);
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
            // Mock iOS Status Bar (height 44 matching h-11)
            if (widget.showStatusBar) _buildStatusBar(colors),

            // Dải đếm ngược thời gian ưu đãi + nút đóng
            CountdownBanner(
              countdownText: _viewModel.countdownFormatted,
              onClose: () => _viewModel.onClose(onDismiss: widget.onClose),
            ),

            // Nội dung cuộn chính
            Expanded(
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.fromLTRB(20, 12, 20, 16),
                child: Column(
                  children: [
                    // Brand Header: Logo + Tiêu đề + Phụ đề
                    const SizedBox(height: 8),
                    _buildBrandHeader(colors),

                    const SizedBox(height: 24),

                    // Nhóm 3 thẻ gói đăng ký (space-y-3.5)
                    _buildPricingPlans(),

                    const SizedBox(height: 24),

                    // Nút Tiếp tục & Cổng thanh toán & Bảo mật
                    _buildCtaAndTrustSection(colors),

                    const SizedBox(height: 20),

                    // Thông báo pháp lý & Liên kết điều khoản
                    _buildLegalDisclaimers(colors),

                    const SizedBox(height: 20),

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

  /// Mock iOS Status Bar với chiều cao chuẩn 44px (h-11)
  Widget _buildStatusBar(AppPalette colors) {
    return Container(
      height: 44,
      padding: const EdgeInsets.symmetric(horizontal: 28),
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

  /// Phần đầu thương hiệu (Logo Praktika Premium + Tiêu đề + Phụ đề)
  Widget _buildBrandHeader(AppPalette colors) {
    return Column(
      children: [
        // Logo & Huy hiệu Praktika Premium
        Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              width: 20,
              height: 20,
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(5),
                gradient: const LinearGradient(
                  colors: [Color(0xFF9333EA), Color(0xFFEC4899)],
                  begin: Alignment.bottomLeft,
                  end: Alignment.topRight,
                ),
              ),
              child: const Center(
                child: Icon(
                  Icons.chat_bubble_rounded,
                  size: 11,
                  color: Colors.white,
                ),
              ),
            ),
            const SizedBox(width: 6),
            Text(
              'Praktika ',
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 18,
                fontWeight: FontWeight.w700,
                color: colors.textPrimary,
                letterSpacing: -0.3,
              ),
            ),
            ShaderMask(
              shaderCallback: (bounds) => const LinearGradient(
                colors: [Color(0xFFA855F7), Color(0xFFEC4899)],
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
              ).createShader(bounds),
              child: const Text(
                'Premium',
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: ['Roboto', 'sans-serif'],
                  fontSize: 18,
                  fontWeight: FontWeight.w700,
                  color: Colors.white,
                  letterSpacing: -0.3,
                ),
              ),
            ),
          ],
        ),
        const SizedBox(height: 10),

        // Tiêu đề chính (20px font-extrabold, leading-tight)
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Text(
            'Mở khóa kế hoạch của Susan\ndành cho bạn',
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 20,
              fontWeight: FontWeight.w800,
              color: colors.textPrimary,
              height: 1.25,
              letterSpacing: -0.4,
            ),
          ),
        ),
        const SizedBox(height: 6),

        // Phụ đề
        Text(
          'Con đường nhanh nhất đến phát triển sự nghiệp',
          textAlign: TextAlign.center,
          style: TextStyle(
            fontFamily: 'Segoe UI',
            fontFamilyFallback: const ['Roboto', 'sans-serif'],
            fontSize: 13,
            fontWeight: FontWeight.normal,
            color: colors.textSecondary,
          ),
        ),
      ],
    );
  }

  /// Danh sách 3 gói đăng ký (khoảng cách 14px chuẩn space-y-3.5)
  Widget _buildPricingPlans() {
    return Column(
      children: [
        for (int i = 0; i < _viewModel.plans.length; i++) ...[
          if (i > 0) const SizedBox(height: 14),
          PlanCardWidget(
            plan: _viewModel.plans[i],
            isSelected: _viewModel.selectedPlanId == _viewModel.plans[i].id,
            onTap: () => _viewModel.selectPlan(_viewModel.plans[i].id),
          ),
        ],
      ],
    );
  }

  /// Nút Tiếp tục & Logo cổng thanh toán & Huy hiệu bảo mật
  Widget _buildCtaAndTrustSection(AppPalette colors) {
    return Column(
      children: [
        // Nút 'Tiếp tục'
        Container(
          width: double.infinity,
          height: 52,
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
              child: const Center(
                child: Text(
                  'Tiếp tục',
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: ['Roboto', 'sans-serif'],
                    color: Colors.white,
                    fontSize: 16,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
            ),
          ),
        ),
        const SizedBox(height: 18),

        // Các cổng thanh toán
        const PaymentMethodsWidget(),

        const SizedBox(height: 16),

        // Huy hiệu bảo mật
        const SecurityBadgeWidget(),
      ],
    );
  }

  /// Các thông báo pháp lý & Điều khoản
  Widget _buildLegalDisclaimers(AppPalette colors) {
    return Column(
      children: [
        RichText(
          textAlign: TextAlign.center,
          text: TextSpan(
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 11,
              height: 1.6,
              color: colors.textSecondary,
            ),
            children: [
              const TextSpan(text: 'Gói đăng ký của bạn sẽ tự động gia hạn với giá '),
              TextSpan(
                text: '3.158.999 đ',
                style: TextStyle(
                  fontWeight: FontWeight.w600,
                  color: colors.textPrimary,
                ),
              ),
              const TextSpan(
                text:
                    ' mỗi năm cho đến khi bạn hủy. Bạn có thể hủy bất cứ lúc nào trước ngày gia hạn trong phần cài đặt tài khoản, bằng cách liên hệ với chúng tôi, hoặc qua App Store nếu bạn đã đăng ký ở đó. Các khoản đã thanh toán không được hoàn lại, trừ khi pháp luật yêu cầu hoặc theo chính sách hoàn tiền của chúng tôi.',
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),

        // Các liên kết chính sách
        Wrap(
          alignment: WrapAlignment.center,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 6,
          children: [
            Text(
              'Chính sách quyền riêng tư',
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 11.5,
                fontWeight: FontWeight.w700,
                color: colors.textPrimary,
              ),
            ),
            Text(
              '·',
              style: TextStyle(
                color: colors.textSecondary,
                fontWeight: FontWeight.bold,
              ),
            ),
            Text(
              'Điều khoản & Điều kiện',
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 11.5,
                fontWeight: FontWeight.w700,
                color: colors.textPrimary,
              ),
            ),
            Text(
              '·',
              style: TextStyle(
                color: colors.textSecondary,
                fontWeight: FontWeight.bold,
              ),
            ),
            Text(
              'Chính sách đăng ký',
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 11.5,
                fontWeight: FontWeight.w700,
                color: colors.textPrimary,
              ),
            ),
          ],
        ),
      ],
    );
  }

  /// iOS Home Indicator
  Widget _buildHomeIndicator(AppPalette colors) {
    return Container(
      width: 128,
      height: 4,
      decoration: BoxDecoration(
        color: colors.homeIndicator,
        borderRadius: BorderRadius.circular(2),
      ),
    );
  }
}
