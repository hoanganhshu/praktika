import '../../core/usecases/usecase.dart';
import '../repositories/onboarding_repository.dart';

class SaveOnboardingAnswerParams {
  const SaveOnboardingAnswerParams({
    required this.stepIndex,
    required this.key,
    required this.value,
  });

  final int stepIndex;
  final String key;
  final String value;
}

class SaveOnboardingAnswerUseCase implements UseCase<void, SaveOnboardingAnswerParams> {
  SaveOnboardingAnswerUseCase(this.repository);
  final OnboardingRepository repository;

  @override
  Future<void> call(SaveOnboardingAnswerParams params) {
    return repository.saveAnswer(params.stepIndex, params.key, params.value);
  }
}
