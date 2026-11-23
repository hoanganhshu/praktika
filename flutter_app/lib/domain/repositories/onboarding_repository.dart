import '../entities/onboarding_session.dart';

abstract class OnboardingRepository {
  Future<OnboardingSession> getSession();
  Future<void> saveAnswer(int stepIndex, String key, String value);
  Future<void> completeOnboarding(OnboardingSession session);
}
