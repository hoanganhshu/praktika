// lib/features/premium_subscription/viewmodels/premium_subscription_viewmodel.dart
import 'dart:async';
import 'package:flutter/foundation.dart';
import '../models/subscription_plan_model.dart';

/// ViewModel quản lý trạng thái và logic chọn gói cho màn hình Praktika Premium
/// Tuân thủ kiến trúc MVVM
class PremiumSubscriptionViewModel extends ChangeNotifier {
  final List<SubscriptionPlan> _plans;
  String _selectedPlanId;
  int _countdownSeconds;
  Timer? _timer;

  PremiumSubscriptionViewModel({
    List<SubscriptionPlan>? plans,
    this._selectedPlanId = '1year',
    this._countdownSeconds = 9 * 60 + 27, // 9 phút 27 giây
    bool autoStartTimer = false,
  })  : _plans = plans ?? SubscriptionPlan.defaultPlans {
    if (autoStartTimer) {
      _startCountdown();
    }
  }

  List<SubscriptionPlan> get plans => List.unmodifiable(_plans);
  String get selectedPlanId => _selectedPlanId;
  int get countdownSeconds => _countdownSeconds;

  SubscriptionPlan get selectedPlan => _plans.firstWhere(
        (p) => p.id == _selectedPlanId,
        orElse: () => _plans.first,
      );

  String get countdownFormatted {
    final minutes = _countdownSeconds ~/ 60;
    final seconds = _countdownSeconds % 60;
    return '$minutes:${seconds < 10 ? '0' : ''}$seconds';
  }

  void _startCountdown() {
    _timer?.cancel();
    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (_countdownSeconds > 0) {
        _countdownSeconds--;
        notifyListeners();
      } else {
        timer.cancel();
      }
    });
  }

  void selectPlan(String planId) {
    if (_selectedPlanId != planId) {
      _selectedPlanId = planId;
      notifyListeners();
    }
  }

  void onContinue({VoidCallback? onNavigateNext}) {
    if (onNavigateNext != null) {
      onNavigateNext();
    }
  }

  void onClose({VoidCallback? onDismiss}) {
    if (onDismiss != null) {
      onDismiss();
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }
}
