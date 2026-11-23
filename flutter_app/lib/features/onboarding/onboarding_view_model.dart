import 'package:flutter/foundation.dart';

enum OnboardingStep {
  targetLanguage,
  age,
  gender,
  nativeLanguage,
  currentLevel,
  targetLevel,
  learningGoal,
  usageContext,
  learningExperience,
  studyMethod,
  lastStudied,
  upcomingEvent,
  eventDate,
  interests,
  learnerName,
  vocabularyA1,
  vocabularyB1,
  vocabularyC1,
  vocabularyResult,
  superiorExperience,
  appRating,
  tutorSelection,
  buildingExperience,
  personalizedPlan,
}

class OnboardingUiState {
  const OnboardingUiState({
    this.stepIndex = 0,
    this.targetLanguage = 'zh',
    this.ageGroup = '18–24',
    this.gender = 'Nam',
    this.nativeLanguage = 'Vietnamese',
    this.currentLevel = 'Sơ trung cấp',
    this.targetLevel = 'Giao tiếp tự tin',
    this.learningGoals = const {'Phát triển sự nghiệp'},
    this.usageContexts = const {'Công sở', 'Du lịch'},
    this.learningExperience = 'Tự học qua ứng dụng',
    this.studyMethods = const {'Ứng dụng di động'},
    this.lastStudied = 'Gần đây',
    this.upcomingEvent = 'Du lịch',
    this.eventMonth = 'Tháng 12, 2026',
    this.interests = const {'Nấu ăn'},
    this.learnerName = 'hoang anh',
    this.knownA1Words = const {'水 (Shuǐ)'},
    this.knownB1Words = const {'经验 (Jīngyàn)'},
    this.knownC1Words = const {},
    this.selectedTutorId = 'stella',
  });

  final int stepIndex;
  final String targetLanguage;
  final String ageGroup;
  final String gender;
  final String nativeLanguage;
  final String currentLevel;
  final String targetLevel;
  final Set<String> learningGoals;
  final Set<String> usageContexts;
  final String learningExperience;
  final Set<String> studyMethods;
  final String lastStudied;
  final String upcomingEvent;
  final String eventMonth;
  final Set<String> interests;
  final String learnerName;
  final Set<String> knownA1Words;
  final Set<String> knownB1Words;
  final Set<String> knownC1Words;
  final String selectedTutorId;

  OnboardingStep get currentStep => OnboardingStep.values[stepIndex];
  int get totalSteps => OnboardingStep.values.length;
  int get activeSegment => ((stepIndex / totalSteps) * 6).floor().clamp(0, 5);
  int get totalKnownWords =>
      knownA1Words.length + knownB1Words.length + knownC1Words.length;

  String get estimatedCefr {
    if (knownC1Words.length >= 4) return 'C1';
    if (knownB1Words.length >= 4) return 'B1';
    if (knownA1Words.length >= 5) return 'A2';
    return 'A1';
  }

  OnboardingUiState copyWith({
    int? stepIndex,
    String? targetLanguage,
    String? ageGroup,
    String? gender,
    String? nativeLanguage,
    String? currentLevel,
    String? targetLevel,
    Set<String>? learningGoals,
    Set<String>? usageContexts,
    String? learningExperience,
    Set<String>? studyMethods,
    String? lastStudied,
    String? upcomingEvent,
    String? eventMonth,
    Set<String>? interests,
    String? learnerName,
    Set<String>? knownA1Words,
    Set<String>? knownB1Words,
    Set<String>? knownC1Words,
    String? selectedTutorId,
  }) => OnboardingUiState(
    stepIndex: stepIndex ?? this.stepIndex,
    targetLanguage: targetLanguage ?? this.targetLanguage,
    ageGroup: ageGroup ?? this.ageGroup,
    gender: gender ?? this.gender,
    nativeLanguage: nativeLanguage ?? this.nativeLanguage,
    currentLevel: currentLevel ?? this.currentLevel,
    targetLevel: targetLevel ?? this.targetLevel,
    learningGoals: learningGoals ?? this.learningGoals,
    usageContexts: usageContexts ?? this.usageContexts,
    learningExperience: learningExperience ?? this.learningExperience,
    studyMethods: studyMethods ?? this.studyMethods,
    lastStudied: lastStudied ?? this.lastStudied,
    upcomingEvent: upcomingEvent ?? this.upcomingEvent,
    eventMonth: eventMonth ?? this.eventMonth,
    interests: interests ?? this.interests,
    learnerName: learnerName ?? this.learnerName,
    knownA1Words: knownA1Words ?? this.knownA1Words,
    knownB1Words: knownB1Words ?? this.knownB1Words,
    knownC1Words: knownC1Words ?? this.knownC1Words,
    selectedTutorId: selectedTutorId ?? this.selectedTutorId,
  );
}

class OnboardingViewModel extends ChangeNotifier {
  OnboardingViewModel({
    int initialStepIndex = 0,
    String initialTargetLanguage = 'zh',
    String initialTutor = 'stella',
  })  : _state = OnboardingUiState(
          stepIndex: initialStepIndex,
          targetLanguage: initialTargetLanguage,
          selectedTutorId: initialTutor,
        ),
        targetLanguageNotifier = ValueNotifier(initialTargetLanguage),
        ageNotifier = ValueNotifier('18–24'),
        genderNotifier = ValueNotifier('Nam'),
        nativeLanguageNotifier = ValueNotifier('Vietnamese'),
        currentLevelNotifier = ValueNotifier('Sơ trung cấp'),
        targetLevelNotifier = ValueNotifier('Giao tiếp tự tin'),
        learningGoalsNotifier = ValueNotifier(const {'Phát triển sự nghiệp'}),
        usageContextsNotifier = ValueNotifier(const {'Công sở', 'Du lịch'}),
        learningExperienceNotifier = ValueNotifier('Tự học qua ứng dụng'),
        studyMethodsNotifier = ValueNotifier(const {'Ứng dụng di động'}),
        lastStudiedNotifier = ValueNotifier('Gần đây'),
        upcomingEventNotifier = ValueNotifier('Du lịch'),
        eventDateNotifier = ValueNotifier('Tháng 12, 2026'),
        interestsNotifier = ValueNotifier(const {'Nấu ăn'}),
        learnerNameNotifier = ValueNotifier('hoang anh'),
        knownA1Notifier = ValueNotifier(const {'水 (Shuǐ)'}),
        knownB1Notifier = ValueNotifier(const {'经验 (Jīngyàn)'}),
        knownC1Notifier = ValueNotifier(const {}),
        tutorNotifier = ValueNotifier(initialTutor);

  OnboardingUiState _state;
  OnboardingUiState get state => _state;

  final ValueNotifier<String> targetLanguageNotifier;
  final ValueNotifier<String> ageNotifier;
  final ValueNotifier<String> genderNotifier;
  final ValueNotifier<String> nativeLanguageNotifier;
  final ValueNotifier<String> currentLevelNotifier;
  final ValueNotifier<String> targetLevelNotifier;
  final ValueNotifier<Set<String>> learningGoalsNotifier;
  final ValueNotifier<Set<String>> usageContextsNotifier;
  final ValueNotifier<String> learningExperienceNotifier;
  final ValueNotifier<Set<String>> studyMethodsNotifier;
  final ValueNotifier<String> lastStudiedNotifier;
  final ValueNotifier<String> upcomingEventNotifier;
  final ValueNotifier<String> eventDateNotifier;
  final ValueNotifier<Set<String>> interestsNotifier;
  final ValueNotifier<String> learnerNameNotifier;
  final ValueNotifier<Set<String>> knownA1Notifier;
  final ValueNotifier<Set<String>> knownB1Notifier;
  final ValueNotifier<Set<String>> knownC1Notifier;
  final ValueNotifier<String> tutorNotifier;

  bool get canGoBack => _state.stepIndex > 0;
  bool get isLastStep => _state.stepIndex >= _state.totalSteps - 1;

  void nextStep() {
    if (!isLastStep) {
      _state = _state.copyWith(stepIndex: _state.stepIndex + 1);
      notifyListeners();
    }
  }

  void previousStep() {
    if (canGoBack) {
      _state = _state.copyWith(stepIndex: _state.stepIndex - 1);
      notifyListeners();
    }
  }

  void setTargetLanguage(String v) {
    targetLanguageNotifier.value = v;
    _state = _state.copyWith(targetLanguage: v);
  }

  void setAgeGroup(String v) {
    ageNotifier.value = v;
    _state = _state.copyWith(ageGroup: v);
  }

  void setGender(String v) {
    genderNotifier.value = v;
    _state = _state.copyWith(gender: v);
  }

  void setNativeLanguage(String v) {
    nativeLanguageNotifier.value = v;
    _state = _state.copyWith(nativeLanguage: v);
  }

  void setCurrentLevel(String v) {
    currentLevelNotifier.value = v;
    _state = _state.copyWith(currentLevel: v);
  }

  void setTargetLevel(String v) {
    targetLevelNotifier.value = v;
    _state = _state.copyWith(targetLevel: v);
  }

  void setLearningExperience(String v) {
    learningExperienceNotifier.value = v;
    _state = _state.copyWith(learningExperience: v);
  }

  void setLastStudied(String v) {
    lastStudiedNotifier.value = v;
    _state = _state.copyWith(lastStudied: v);
  }

  void setUpcomingEvent(String v) {
    upcomingEventNotifier.value = v;
    _state = _state.copyWith(upcomingEvent: v);
  }

  void setEventMonth(String v) {
    eventDateNotifier.value = v;
    _state = _state.copyWith(eventMonth: v);
  }

  void setLearnerName(String v) {
    learnerNameNotifier.value = v;
    _state = _state.copyWith(learnerName: v);
  }

  void toggleLearningGoal(String v) {
    final next = _toggle(learningGoalsNotifier.value, v);
    learningGoalsNotifier.value = next;
    _state = _state.copyWith(learningGoals: next);
  }

  void toggleUsageContext(String v) {
    final next = _toggle(usageContextsNotifier.value, v);
    usageContextsNotifier.value = next;
    _state = _state.copyWith(usageContexts: next);
  }

  void toggleStudyMethod(String v) {
    final next = _toggle(studyMethodsNotifier.value, v);
    studyMethodsNotifier.value = next;
    _state = _state.copyWith(studyMethods: next);
  }

  void toggleInterest(String v) {
    final next = _toggle(interestsNotifier.value, v);
    interestsNotifier.value = next;
    _state = _state.copyWith(interests: next);
  }

  void toggleA1Word(String v) {
    final next = _toggle(knownA1Notifier.value, v);
    knownA1Notifier.value = next;
    _state = _state.copyWith(knownA1Words: next);
  }

  void toggleB1Word(String v) {
    final next = _toggle(knownB1Notifier.value, v);
    knownB1Notifier.value = next;
    _state = _state.copyWith(knownB1Words: next);
  }

  void toggleC1Word(String v) {
    final next = _toggle(knownC1Notifier.value, v);
    knownC1Notifier.value = next;
    _state = _state.copyWith(knownC1Words: next);
  }

  void setTutor(String tutorId) {
    tutorNotifier.value = tutorId;
    _state = _state.copyWith(selectedTutorId: tutorId);
    notifyListeners();
  }

  Set<String> _toggle(Set<String> current, String item) {
    final next = Set<String>.from(current);
    if (!next.remove(item)) next.add(item);
    return next;
  }

  @override
  void dispose() {
    targetLanguageNotifier.dispose();
    ageNotifier.dispose();
    genderNotifier.dispose();
    nativeLanguageNotifier.dispose();
    currentLevelNotifier.dispose();
    targetLevelNotifier.dispose();
    learningGoalsNotifier.dispose();
    usageContextsNotifier.dispose();
    learningExperienceNotifier.dispose();
    studyMethodsNotifier.dispose();
    lastStudiedNotifier.dispose();
    upcomingEventNotifier.dispose();
    eventDateNotifier.dispose();
    interestsNotifier.dispose();
    learnerNameNotifier.dispose();
    knownA1Notifier.dispose();
    knownB1Notifier.dispose();
    knownC1Notifier.dispose();
    tutorNotifier.dispose();
    super.dispose();
  }
}
