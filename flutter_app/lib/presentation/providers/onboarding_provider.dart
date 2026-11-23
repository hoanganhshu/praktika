import 'package:flutter/foundation.dart';
import '../../domain/entities/onboarding_session.dart';
import '../../domain/usecases/save_onboarding_answer_usecase.dart';

enum OnboardingStep {
  targetLanguage,
  age,
  gender,
  nativeLanguage,
  learningGoal,
  currentLevel,
  targetLevel,
  learningExperience,
  studyMethod,
  lastStudied,
  usageContext,
  interests,
  upcomingEvent,
  callingName,
  vocabA1,
  vocabB1,
  vocabC1,
  result,
  personalizedPlan,
  superiorExperience,
}

class OnboardingProvider extends ChangeNotifier {
  OnboardingProvider({
    required this.saveAnswerUseCase,
    OnboardingSession? initialSession,
  }) : _session = initialSession ?? const OnboardingSession();

  final SaveOnboardingAnswerUseCase saveAnswerUseCase;
  OnboardingSession _session;
  int _currentStepIndex = 0;
  bool _isLoading = false;

  OnboardingSession get session => _session;
  int get currentStepIndex => _currentStepIndex;
  bool get isLoading => _isLoading;
  OnboardingStep get currentStep => OnboardingStep.values[_currentStepIndex];

  void setLoading(bool loading) {
    _isLoading = loading;
    notifyListeners();
  }

  int get totalSteps => OnboardingStep.values.length;
  double get progress => (_currentStepIndex + 1) / totalSteps;

  void nextStep() {
    if (_currentStepIndex < totalSteps - 1) {
      _currentStepIndex++;
      notifyListeners();
    }
  }

  void previousStep() {
    if (_currentStepIndex > 0) {
      _currentStepIndex--;
      notifyListeners();
    }
  }

  void goToStep(int index) {
    if (index >= 0 && index < totalSteps) {
      _currentStepIndex = index;
      notifyListeners();
    }
  }

  Future<void> setTargetLanguage(String v) async {
    _session = _session.copyWith(targetLanguage: v);
    notifyListeners();
    await saveAnswerUseCase(SaveOnboardingAnswerParams(
      stepIndex: _currentStepIndex,
      key: 'target_language',
      value: v,
    ));
  }

  Future<void> setAgeGroup(String v) async {
    _session = _session.copyWith(ageGroup: v);
    notifyListeners();
    await saveAnswerUseCase(SaveOnboardingAnswerParams(
      stepIndex: _currentStepIndex,
      key: 'age',
      value: v,
    ));
  }

  Future<void> setGender(String v) async {
    _session = _session.copyWith(gender: v);
    notifyListeners();
    await saveAnswerUseCase(SaveOnboardingAnswerParams(
      stepIndex: _currentStepIndex,
      key: 'gender',
      value: v,
    ));
  }

  Future<void> setNativeLanguage(String v) async {
    _session = _session.copyWith(nativeLanguage: v);
    notifyListeners();
    await saveAnswerUseCase(SaveOnboardingAnswerParams(
      stepIndex: _currentStepIndex,
      key: 'native_language',
      value: v,
    ));
  }

  Future<void> setLearningGoal(String v) async {
    _session = _session.copyWith(learningGoal: v);
    notifyListeners();
    await saveAnswerUseCase(SaveOnboardingAnswerParams(
      stepIndex: _currentStepIndex,
      key: 'learning_goal',
      value: v,
    ));
  }

  Future<void> setCurrentLevel(String v) async {
    _session = _session.copyWith(currentLevel: v);
    notifyListeners();
  }

  Future<void> setTargetLevel(String v) async {
    _session = _session.copyWith(targetLevel: v);
    notifyListeners();
  }

  void toggleExperience(String v) {
    final current = Set<String>.from(_session.learningExperience);
    if (current.contains(v)) {
      current.remove(v);
    } else {
      current.add(v);
    }
    _session = _session.copyWith(learningExperience: current);
    notifyListeners();
  }

  void toggleStudyMethod(String v) {
    final current = Set<String>.from(_session.studyMethods);
    if (current.contains(v)) {
      current.remove(v);
    } else {
      current.add(v);
    }
    _session = _session.copyWith(studyMethods: current);
    notifyListeners();
  }

  void setLastStudied(String v) {
    _session = _session.copyWith(lastStudied: v);
    notifyListeners();
  }

  void toggleUsageContext(String v) {
    final current = Set<String>.from(_session.usageContexts);
    if (current.contains(v)) {
      current.remove(v);
    } else {
      current.add(v);
    }
    _session = _session.copyWith(usageContexts: current);
    notifyListeners();
  }

  void toggleInterest(String v) {
    final current = Set<String>.from(_session.interests);
    if (current.contains(v)) {
      current.remove(v);
    } else {
      current.add(v);
    }
    _session = _session.copyWith(interests: current);
    notifyListeners();
  }

  void setUpcomingEvent(String v) {
    _session = _session.copyWith(upcomingEvent: v);
    notifyListeners();
  }

  void setCallingName(String v) {
    _session = _session.copyWith(tutorCallingName: v);
    notifyListeners();
  }

  void toggleVocabA1(String word) {
    final current = Set<String>.from(_session.knownA1Words);
    if (current.contains(word)) {
      current.remove(word);
    } else {
      current.add(word);
    }
    _session = _session.copyWith(knownA1Words: current);
    notifyListeners();
  }

  void toggleVocabB1(String word) {
    final current = Set<String>.from(_session.knownB1Words);
    if (current.contains(word)) {
      current.remove(word);
    } else {
      current.add(word);
    }
    _session = _session.copyWith(knownB1Words: current);
    notifyListeners();
  }

  void toggleVocabC1(String word) {
    final current = Set<String>.from(_session.knownC1Words);
    if (current.contains(word)) {
      current.remove(word);
    } else {
      current.add(word);
    }
    _session = _session.copyWith(knownC1Words: current);
    notifyListeners();
  }

  void setResultEmail(String v) {
    _session = _session.copyWith(resultEmail: v);
    notifyListeners();
  }
}
