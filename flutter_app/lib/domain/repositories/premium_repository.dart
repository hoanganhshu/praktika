import '../entities/premium_plan.dart';

abstract class PremiumRepository {
  Future<List<PremiumPlanEntity>> getPlans();
  Future<bool> subscribe(String planId);
}
