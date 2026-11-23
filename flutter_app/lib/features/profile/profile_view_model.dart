import 'package:flutter/foundation.dart';

class ProfileUiState {
  const ProfileUiState({
    this.displayName = 'Myname',
    this.email = 'hoanganh4709@gmail.com',
    this.currentStreak = 0,
    this.bestStreak = 2,
    this.completedSessionsCount = 2,
    this.weekDays = const [
      'Th 7',
      'CN',
      'Th 2',
      'Th 3',
      'Th 4',
      'Th 5',
      'Th 6',
    ],
    this.activeDayIndices = const {0},
  });

  final String displayName;
  final String email;
  final int currentStreak;
  final int bestStreak;
  final int completedSessionsCount;
  final List<String> weekDays;
  final Set<int> activeDayIndices;
}

class ProfileViewModel extends ChangeNotifier {
  final ProfileUiState _state = const ProfileUiState();
  ProfileUiState get state => _state;
}
