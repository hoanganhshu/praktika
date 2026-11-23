import '../../domain/entities/premium_plan.dart';
import '../../domain/repositories/premium_repository.dart';

class PremiumRepositoryImpl implements PremiumRepository {
  @override
  Future<List<PremiumPlanEntity>> getPlans() async {
    return const [
      PremiumPlanEntity(
        id: 'plan_yearly',
        name: 'Gói 12 tháng',
        price: '₫119.000',
        billingCycle: 'Thanh toán hàng năm (₫1.428.000)',
        savingsBadge: 'TIẾT KIỆM 50%',
        isDefault: true,
      ),
      PremiumPlanEntity(
        id: 'plan_monthly',
        name: 'Gói 1 tháng',
        price: '₫239.000',
        billingCycle: 'Thanh toán hàng tháng',
        savingsBadge: null,
        isDefault: false,
      ),
    ];
  }

  @override
  Future<bool> subscribe(String planId) async => true;
}
