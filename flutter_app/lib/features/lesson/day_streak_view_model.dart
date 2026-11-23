import 'package:flutter/foundation.dart';

class DayStreakUiState {
  const DayStreakUiState({
    this.streakDays = 0,
    this.freezesAvailable = 1,
    this.year = 2026,
    this.month = 11,
    this.todayDay = 2,
    this.completedDays = const {},
    this.showWidgetBanner = true,
  });

  final int streakDays;
  final int freezesAvailable;
  final int year;
  final int month;
  final int todayDay;
  final Set<int> completedDays;
  final bool showWidgetBanner;

  String get monthLabel {
    const months = [
      'January',
      'February',
      'March',
      'April',
      'May',
      'June',
      'July',
      'August',
      'September',
      'October',
      'November',
      'December',
    ];
    return '${months[(month - 1).clamp(0, 11)]} $year';
  }

  int get daysInMonth {
    final nextMonth = month == 12
        ? DateTime(year + 1, 1, 1)
        : DateTime(year, month + 1, 1);
    return nextMonth.subtract(const Duration(days: 1)).day;
  }

  /// 0 = Sunday, 1 = Monday, ..., 6 = Saturday
  int get firstWeekdayOffset {
    final wd = DateTime(year, month, 1).weekday; // Mon=1..Sun=7
    return wd == 7 ? 0 : wd;
  }

  DayStreakUiState copyWith({
    int? streakDays,
    int? freezesAvailable,
    int? year,
    int? month,
    int? todayDay,
    Set<int>? completedDays,
    bool? showWidgetBanner,
  }) => DayStreakUiState(
    streakDays: streakDays ?? this.streakDays,
    freezesAvailable: freezesAvailable ?? this.freezesAvailable,
    year: year ?? this.year,
    month: month ?? this.month,
    todayDay: todayDay ?? this.todayDay,
    completedDays: completedDays ?? this.completedDays,
    showWidgetBanner: showWidgetBanner ?? this.showWidgetBanner,
  );
}

class DayStreakViewModel extends ChangeNotifier {
  DayStreakViewModel({DayStreakUiState? initial})
    : _state = initial ?? const DayStreakUiState();

  DayStreakUiState _state;
  DayStreakUiState get state => _state;

  void previousMonth() {
    if (_state.month == 1) {
      _state = _state.copyWith(year: _state.year - 1, month: 12);
    } else {
      _state = _state.copyWith(month: _state.month - 1);
    }
    notifyListeners();
  }

  void nextMonth() {
    if (_state.month == 12) {
      _state = _state.copyWith(year: _state.year + 1, month: 1);
    } else {
      _state = _state.copyWith(month: _state.month + 1);
    }
    notifyListeners();
  }

  void dismissWidgetBanner() {
    _state = _state.copyWith(showWidgetBanner: false);
    notifyListeners();
  }

  void toggleDayPractice(int day) {
    final next = Set<int>.from(_state.completedDays);
    if (next.contains(day)) {
      next.remove(day);
    } else {
      next.add(day);
    }
    _state = _state.copyWith(completedDays: next, streakDays: next.length);
    notifyListeners();
  }
}
