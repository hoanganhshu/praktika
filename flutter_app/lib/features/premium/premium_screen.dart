import 'dart:async';
import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class PremiumPlanOption {
  const PremiumPlanOption({
    required this.id,
    required this.duration,
    required this.discountBadge,
    required this.originalTotal,
    required this.discountedTotal,
    required this.originalDaily,
    required this.dailyPrice,
    this.isPopular = false,
  });

  final String id;
  final String duration;
  final String discountBadge;
  final String originalTotal;
  final String discountedTotal;
  final String originalDaily;
  final String dailyPrice;
  final bool isPopular;
}

class PremiumUiState {
  const PremiumUiState({
    this.selectedPlanId = 'annual',
    this.countdownText = '9:25',
    this.plans = defaultPlans,
  });

  final String selectedPlanId;
  final String countdownText;
  final List<PremiumPlanOption> plans;

  static const defaultPlans = [
    PremiumPlanOption(
      id: 'monthly',
      duration: '1 tháng',
      discountBadge: 'TIẾT KIỆM 33%',
      originalTotal: '473.999 đ',
      discountedTotal: '316.015 đ',
      originalDaily: '15.800 đ',
      dailyPrice: '10.534',
    ),
    PremiumPlanOption(
      id: 'annual',
      duration: '1 năm',
      discountBadge: 'TIẾT KIỆM 50%',
      originalTotal: '3.158.999 đ',
      discountedTotal: '1.579.499 đ',
      originalDaily: '8.655 đ',
      dailyPrice: '4.327',
      isPopular: true,
    ),
    PremiumPlanOption(
      id: 'quarterly',
      duration: '3 tháng',
      discountBadge: 'TIẾT KIỆM 30%',
      originalTotal: '1.263.999 đ',
      discountedTotal: '631.999 đ',
      originalDaily: '14.044 đ',
      dailyPrice: '7.022',
    ),
  ];

  PremiumUiState copyWith({String? selectedPlanId}) => PremiumUiState(
    selectedPlanId: selectedPlanId ?? this.selectedPlanId,
    countdownText: countdownText,
    plans: plans,
  );
}

class PremiumViewModel extends ChangeNotifier {
  PremiumUiState _state = const PremiumUiState();
  PremiumUiState get state => _state;

  void selectPlan(String planId) {
    _state = _state.copyWith(selectedPlanId: planId);
    notifyListeners();
  }
}

class PremiumScreen extends StatefulWidget {
  const PremiumScreen({super.key});

  @override
  State<PremiumScreen> createState() => _PremiumScreenState();
}

class _PremiumScreenState extends State<PremiumScreen> {
  final PremiumViewModel _viewModel = PremiumViewModel();
  Timer? _countdownTimer;
  int _remainingSeconds = 9 * 60 + 25;

  @override
  void initState() {
    super.initState();
    _countdownTimer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (!mounted || _remainingSeconds <= 0) return;
      setState(() => _remainingSeconds--);
    });
  }

  String get _formattedCountdown {
    final m = (_remainingSeconds ~/ 60).toString();
    final s = (_remainingSeconds % 60).toString().padLeft(2, '0');
    return '$m:$s';
  }

  @override
  void dispose() {
    _countdownTimer?.cancel();
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        return Scaffold(
          backgroundColor: const Color(0xFF0E0D14),
          body: SafeArea(
            child: Column(
              children: [
                // Top Countdown Banner matching screen_f8cf
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 12,
                    vertical: 10,
                  ),
                  color: const Color(0xFF171422),
                  child: Row(
                    children: [
                      IconButton(
                        onPressed: () => Navigator.of(context).pop(),
                        padding: EdgeInsets.zero,
                        constraints: const BoxConstraints(
                          minWidth: 32,
                          minHeight: 32,
                        ),
                        icon: const Icon(
                          Icons.close_rounded,
                          color: Color(0xFF9CA3AF),
                          size: 20,
                        ),
                      ),
                      Expanded(
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            const Text(
                              '50% ưu đãi dành riêng trong: ',
                              style: TextStyle(
                                fontSize: 13.5,
                                color: Color(0xFFE5E7EB),
                              ),
                            ),
                            Text(
                              _formattedCountdown,
                              style: const TextStyle(
                                fontSize: 14,
                                fontWeight: FontWeight.w800,
                                color: Color(0xFFA855F7),
                              ),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(width: 32),
                    ],
                  ),
                ),
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.fromLTRB(18, 18, 18, 18),
                    child: Column(
                      children: [
                        // Brand Row
                        Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Container(
                              width: 26,
                              height: 26,
                              decoration: BoxDecoration(
                                gradient: const LinearGradient(
                                  colors: [
                                    Color(0xFFA855F7),
                                    Color(0xFFEC4899),
                                  ],
                                ),
                                borderRadius: BorderRadius.circular(8),
                              ),
                              child: const Icon(
                                Icons.chat_bubble_rounded,
                                size: 15,
                                color: Colors.white,
                              ),
                            ),
                            const SizedBox(width: 8),
                            const Text(
                              'Sumi ',
                              style: TextStyle(
                                fontSize: 20,
                                fontWeight: FontWeight.w800,
                                color: Colors.white,
                              ),
                            ),
                            const Text(
                              'Premium',
                              style: TextStyle(
                                fontSize: 20,
                                fontWeight: FontWeight.w800,
                                color: Color(0xFFD946EF),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 14),
                        const Text(
                          'Mở khóa kế hoạch học\ndành riêng cho bạn',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 25,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                            height: 1.2,
                            letterSpacing: -0.4,
                          ),
                        ),
                        const SizedBox(height: 8),
                        const Text(
                          'Con đường nhanh nhất đến phát triển sự nghiệp',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 14,
                            color: MeliyaColors.textSecondary,
                          ),
                        ),
                        const SizedBox(height: 24),
                        // 3 Plan Cards
                        ...state.plans.map((plan) {
                          final selected = state.selectedPlanId == plan.id;
                          return Padding(
                            padding: EdgeInsets.only(
                              top: plan.isPopular ? 10 : 0,
                              bottom: 14,
                            ),
                            child: _PremiumPlanCard(
                              plan: plan,
                              selected: selected,
                              onTap: () => _viewModel.selectPlan(plan.id),
                            ),
                          );
                        }),
                        const SizedBox(height: 8),
                        // Continue Button
                        SizedBox(
                          width: double.infinity,
                          height: 54,
                          child: DecoratedBox(
                            decoration: BoxDecoration(
                              gradient: const LinearGradient(
                                colors: [Color(0xFF7C3AED), Color(0xFF8B5CF6)],
                              ),
                              borderRadius: BorderRadius.circular(28),
                              boxShadow: [
                                BoxShadow(
                                  color: MeliyaColors.purple.withValues(
                                    alpha: 0.45,
                                  ),
                                  blurRadius: 22,
                                  offset: const Offset(0, 6),
                                ),
                              ],
                            ),
                            child: Material(
                              color: Colors.transparent,
                              child: InkWell(
                                borderRadius: BorderRadius.circular(28),
                                onTap: () {
                                  ScaffoldMessenger.of(context).showSnackBar(
                                    const SnackBar(
                                      content: Text(
                                        'Đã chọn gói Sumi Premium',
                                      ),
                                    ),
                                  );
                                  Navigator.of(context).pop();
                                },
                                child: const Center(
                                  child: Text(
                                    'Tiếp tục',
                                    style: TextStyle(
                                      fontSize: 17,
                                      fontWeight: FontWeight.w800,
                                      color: Colors.white,
                                    ),
                                  ),
                                ),
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(height: 16),
                        // Payment badges strip
                        const Wrap(
                          spacing: 6,
                          runSpacing: 6,
                          alignment: WrapAlignment.center,
                          children: [
                            _PayChip('PayPal', Color(0xFF38BDF8)),
                            _PayChip('VISA', Color(0xFF93C5FD)),
                            _PayChip('AMEX', Color(0xFF0EA5E9)),
                            _PayChip('Apple Pay', Colors.white),
                            _PayChip('G Pay', Colors.white),
                          ],
                        ),
                        const SizedBox(height: 14),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 16,
                            vertical: 8,
                          ),
                          decoration: BoxDecoration(
                            color: const Color(0xFF0B251A),
                            borderRadius: BorderRadius.circular(20),
                            border: Border.all(color: const Color(0xFF155E3E)),
                          ),
                          child: const Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Icon(
                                Icons.verified_user_rounded,
                                size: 16,
                                color: Color(0xFF10B981),
                              ),
                              SizedBox(width: 8),
                              Text(
                                'Thanh toán an toàn và bảo mật',
                                style: TextStyle(
                                  fontSize: 13,
                                  fontWeight: FontWeight.w700,
                                  color: Color(0xFF10B981),
                                ),
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 14),
                        const Text(
                          'Gói đăng ký của bạn sẽ tự động gia hạn cho đến khi bạn hủy. Bạn có thể hủy bất cứ lúc nào trong phần cài đặt tài khoản.',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 11.5,
                            height: 1.45,
                            color: MeliyaColors.textMuted,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                const MeliyaHomeIndicator(),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _PremiumPlanCard extends StatelessWidget {
  const _PremiumPlanCard({
    required this.plan,
    required this.selected,
    required this.onTap,
  });

  final PremiumPlanOption plan;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Stack(
        clipBehavior: Clip.none,
        alignment: Alignment.topCenter,
        children: [
          AnimatedContainer(
            duration: const Duration(milliseconds: 180),
            padding: const EdgeInsets.fromLTRB(16, 20, 16, 18),
            decoration: BoxDecoration(
              color: selected
                  ? const Color(0xFF1B152A)
                  : const Color(0xFF161520),
              borderRadius: BorderRadius.circular(20),
              border: Border.all(
                color: selected
                    ? const Color(0xFF8B5CF6)
                    : const Color(0xFF282638),
                width: selected ? 2 : 1,
              ),
            ),
            child: Row(
              children: [
                // Radio / Check circle
                Container(
                  width: 24,
                  height: 24,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: selected
                        ? const Color(0xFF8B5CF6)
                        : Colors.transparent,
                    border: Border.all(
                      color: selected
                          ? const Color(0xFF8B5CF6)
                          : const Color(0xFF5B596A),
                      width: 2,
                    ),
                  ),
                  child: selected
                      ? const Icon(
                          Icons.check_rounded,
                          size: 15,
                          color: Colors.white,
                        )
                      : null,
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 4,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          Text(
                            plan.duration,
                            style: const TextStyle(
                              fontSize: 17,
                              fontWeight: FontWeight.w800,
                              color: Colors.white,
                            ),
                          ),
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 8,
                              vertical: 3,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFF2D1E4C),
                              borderRadius: BorderRadius.circular(8),
                              border: Border.all(
                                color: const Color(0xFF5B3A9E),
                              ),
                            ),
                            child: Text(
                              plan.discountBadge,
                              style: const TextStyle(
                                fontSize: 10.5,
                                fontWeight: FontWeight.w700,
                                color: Color(0xFFC4B5FD),
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 6),
                      Wrap(
                        spacing: 6,
                        children: [
                          Text(
                            plan.originalTotal,
                            style: const TextStyle(
                              fontSize: 12.5,
                              color: MeliyaColors.textMuted,
                              decoration: TextDecoration.lineThrough,
                            ),
                          ),
                          Text(
                            plan.discountedTotal,
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.w700,
                              color: Color(0xFFE5E7EB),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 8),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.end,
                  children: [
                    Text(
                      plan.originalDaily,
                      style: const TextStyle(
                        fontSize: 12,
                        color: MeliyaColors.textMuted,
                        decoration: TextDecoration.lineThrough,
                      ),
                    ),
                    Text(
                      plan.dailyPrice,
                      style: const TextStyle(
                        fontSize: 22,
                        fontWeight: FontWeight.w900,
                        color: Colors.white,
                        height: 1.1,
                      ),
                    ),
                    const Text(
                      'mỗi ngày',
                      style: TextStyle(
                        fontSize: 11.5,
                        color: MeliyaColors.textSecondary,
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
          if (plan.isPopular)
            Positioned(
              top: -12,
              child: Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 14,
                  vertical: 4,
                ),
                decoration: BoxDecoration(
                  color: const Color(0xFF8B5CF6),
                  borderRadius: BorderRadius.circular(12),
                ),
                child: const Text(
                  'PHỔ BIẾN NHẤT',
                  style: TextStyle(
                    fontSize: 11,
                    fontWeight: FontWeight.w800,
                    letterSpacing: 0.5,
                    color: Colors.white,
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}

class _PayChip extends StatelessWidget {
  const _PayChip(this.label, this.textColor);
  final String label;
  final Color textColor;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
      decoration: BoxDecoration(
        color: const Color(0xFF191923),
        borderRadius: BorderRadius.circular(7),
        border: Border.all(color: const Color(0xFF2B2B38)),
      ),
      child: Text(
        label,
        style: TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w800,
          color: textColor,
        ),
      ),
    );
  }
}
