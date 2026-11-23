import '../../core/usecases/usecase.dart';
import '../entities/premium_plan.dart';
import '../repositories/premium_repository.dart';

class GetPremiumPlansUseCase implements UseCase<List<PremiumPlanEntity>, NoParams> {
  GetPremiumPlansUseCase(this.repository);
  final PremiumRepository repository;

  @override
  Future<List<PremiumPlanEntity>> call(NoParams params) {
    return repository.getPlans();
  }
}
