class OnboardingSession {
  const OnboardingSession({
    this.targetLanguage = 'zh',
    this.ageGroup = '18–24',
    this.gender = 'Nữ',
    this.nativeLanguage = 'Vietnamese',
    this.learningGoal = 'Giao tiếp hàng ngày',
    this.currentLevel = 'Hoàn toàn mới',
    this.targetLevel = 'Tự tin giao tiếp tự nhiên',
    this.learningExperience = const {'Từ vựng'},
    this.studyMethods = const {'App học tập'},
    this.lastStudied = 'Gần đây',
    this.usageContexts = const {'Công sở', 'Du lịch'},
    this.interests = const {'Du lịch', 'Ẩm thực'},
    this.upcomingEvent = 'Không có',
    this.tutorCallingName = '',
    this.knownA1Words = const {},
    this.knownB1Words = const {},
    this.knownC1Words = const {},
    this.resultEmail = '',
  });

  final String targetLanguage;
  final String ageGroup;
  final String gender;
  final String nativeLanguage;
  final String learningGoal;
  final String currentLevel;
  final String targetLevel;
  final Set<String> learningExperience;
  final Set<String> studyMethods;
  final String lastStudied;
  final Set<String> usageContexts;
  final Set<String> interests;
  final String upcomingEvent;
  final String tutorCallingName;
  final Set<String> knownA1Words;
  final Set<String> knownB1Words;
  final Set<String> knownC1Words;
  final String resultEmail;

  OnboardingSession copyWith({
    String? targetLanguage,
    String? ageGroup,
    String? gender,
    String? nativeLanguage,
    String? learningGoal,
    String? currentLevel,
    String? targetLevel,
    Set<String>? learningExperience,
    Set<String>? studyMethods,
    String? lastStudied,
    Set<String>? usageContexts,
    Set<String>? interests,
    String? upcomingEvent,
    String? tutorCallingName,
    Set<String>? knownA1Words,
    Set<String>? knownB1Words,
    Set<String>? knownC1Words,
    String? resultEmail,
  }) {
    return OnboardingSession(
      targetLanguage: targetLanguage ?? this.targetLanguage,
      ageGroup: ageGroup ?? this.ageGroup,
      gender: gender ?? this.gender,
      nativeLanguage: nativeLanguage ?? this.nativeLanguage,
      learningGoal: learningGoal ?? this.learningGoal,
      currentLevel: currentLevel ?? this.currentLevel,
      targetLevel: targetLevel ?? this.targetLevel,
      learningExperience: learningExperience ?? this.learningExperience,
      studyMethods: studyMethods ?? this.studyMethods,
      lastStudied: lastStudied ?? this.lastStudied,
      usageContexts: usageContexts ?? this.usageContexts,
      interests: interests ?? this.interests,
      upcomingEvent: upcomingEvent ?? this.upcomingEvent,
      tutorCallingName: tutorCallingName ?? this.tutorCallingName,
      knownA1Words: knownA1Words ?? this.knownA1Words,
      knownB1Words: knownB1Words ?? this.knownB1Words,
      knownC1Words: knownC1Words ?? this.knownC1Words,
      resultEmail: resultEmail ?? this.resultEmail,
    );
  }
}
