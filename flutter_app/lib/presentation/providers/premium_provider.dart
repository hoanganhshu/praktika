import 'package:flutter/foundation.dart';
import '../../core/usecases/usecase.dart';
import '../../domain/entities/premium_plan.dart';
import '../../domain/usecases/get_premium_plans_usecase.dart';

class PremiumProvider extends ChangeNotifier {
  PremiumProvider({required this.getPlansUseCase}) {
    loadPlans();
  }

  final GetPremiumPlansUseCase getPlansUseCase;
  List<PremiumPlanEntity> _plans = [];
  String _selectedPlanId = 'plan_yearly';
  bool _isLoading = false;

  List<PremiumPlanEntity> get plans => _plans;
  String get selectedPlanId => _selectedPlanId;
  bool get isLoading => _isLoading;

  Future<void> loadPlans() async {
    _isLoading = true;
    notifyListeners();
    try {
      _plans = await getPlansUseCase(const NoParams());
      if (_plans.isNotEmpty && !_plans.any((p) => p.id == _selectedPlanId)) {
        _selectedPlanId = _plans.firstWhere((p) => p.isDefault, orElse: () => _plans.first).id;
      }
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  void selectPlan(String planId) {
    _selectedPlanId = planId;
    notifyListeners();
  }
}
