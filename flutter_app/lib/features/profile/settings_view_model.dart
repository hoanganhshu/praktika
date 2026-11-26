import 'package:flutter/foundation.dart';

class SettingsUiState {
  const SettingsUiState({
    this.name = 'Myname',
    this.email = 'hoanganh4709@gmail.com',
    this.nativeLanguage = 'Vietnamese',
    this.appLanguage = 'English',
    this.tutorName = 'Leo',
    this.planSummary = 'Tiếng Trung · HSK 1',
    this.streakReminder = true,
    this.dailyReminder = true,
    this.smartReminder = false,
    this.wordOfDayReminder = true,
    this.userId = 'MLY-2823-9041',
  });

  final String name;
  final String email;
  final String nativeLanguage;
  final String appLanguage;
  final String tutorName;
  final String planSummary;
  final bool streakReminder;
  final bool dailyReminder;
  final bool smartReminder;
  final bool wordOfDayReminder;
  final String userId;

  SettingsUiState copyWith({
    String? name,
    String? email,
    String? nativeLanguage,
    String? appLanguage,
    bool? streakReminder,
    bool? dailyReminder,
    bool? smartReminder,
    bool? wordOfDayReminder,
  }) => SettingsUiState(
    name: name ?? this.name,
    email: email ?? this.email,
    nativeLanguage: nativeLanguage ?? this.nativeLanguage,
    appLanguage: appLanguage ?? this.appLanguage,
    tutorName: tutorName,
    planSummary: planSummary,
    streakReminder: streakReminder ?? this.streakReminder,
    dailyReminder: dailyReminder ?? this.dailyReminder,
    smartReminder: smartReminder ?? this.smartReminder,
    wordOfDayReminder: wordOfDayReminder ?? this.wordOfDayReminder,
    userId: userId,
  );
}

class SettingsViewModel extends ChangeNotifier {
  SettingsViewModel({required String tutorName})
    : _state = SettingsUiState(tutorName: tutorName);

  SettingsUiState _state;
  SettingsUiState get state => _state;

  void setName(String name) {
    if (name.trim().isEmpty) return;
    _state = _state.copyWith(name: name.trim());
    notifyListeners();
  }

  void setEmail(String email) {
    if (email.trim().isEmpty) return;
    _state = _state.copyWith(email: email.trim());
    notifyListeners();
  }

  void setNativeLanguage(String lang) {
    _state = _state.copyWith(nativeLanguage: lang);
    notifyListeners();
  }

  void setAppLanguage(String lang) {
    _state = _state.copyWith(appLanguage: lang);
    notifyListeners();
  }

  void toggleStreakReminder() {
    _state = _state.copyWith(streakReminder: !_state.streakReminder);
    notifyListeners();
  }

  void toggleDailyReminder() {
    _state = _state.copyWith(dailyReminder: !_state.dailyReminder);
    notifyListeners();
  }

  void toggleSmartReminder() {
    _state = _state.copyWith(smartReminder: !_state.smartReminder);
    notifyListeners();
  }

  void toggleWordOfDayReminder() {
    _state = _state.copyWith(wordOfDayReminder: !_state.wordOfDayReminder);
    notifyListeners();
  }
}
