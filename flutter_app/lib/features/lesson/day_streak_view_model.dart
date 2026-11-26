import 'package:flutter/foundation.dart';

class DayStreakUiState {
  DayStreakUiState({
    this.streakDays = 0,
    this.freezesAvailable = 1,
    int? year,
    int? month,
    int? todayYear,
    int? todayMonth,
    int? todayDay,
    this.completedDateKeys = const {},
    this.showWidgetBanner = true,
  }) : year = year ?? DateTime.now().year,
       month = month ?? DateTime.now().month,
       todayYear = todayYear ?? DateTime.now().year,
       todayMonth = todayMonth ?? DateTime.now().month,
       todayDay = todayDay ?? DateTime.now().day;

  final int streakDays;
  final int freezesAvailable;
  final int year;
  final int month;
  final int todayYear;
  final int todayMonth;
  final int todayDay;
  final Set<String> completedDateKeys;
  final bool showWidgetBanner;

  static String dateKey(int y, int m, int d) =>
      '$y-${m.toString().padLeft(2, '0')}-${d.toString().padLeft(2, '0')}';

  bool isCompletedDay(int day) =>
      completedDateKeys.contains(dateKey(year, month, day));

  bool isToday(int day) =>
      year == todayYear && month == todayMonth && day == todayDay;

  String get monthLabel => 'Tháng $month, $year';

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
    int? todayYear,
    int? todayMonth,
    int? todayDay,
    Set<String>? completedDateKeys,
    bool? showWidgetBanner,
  }) => DayStreakUiState(
    streakDays: streakDays ?? this.streakDays,
    freezesAvailable: freezesAvailable ?? this.freezesAvailable,
    year: year ?? this.year,
    month: month ?? this.month,
    todayYear: todayYear ?? this.todayYear,
    todayMonth: todayMonth ?? this.todayMonth,
    todayDay: todayDay ?? this.todayDay,
    completedDateKeys: completedDateKeys ?? this.completedDateKeys,
    showWidgetBanner: showWidgetBanner ?? this.showWidgetBanner,
  );
}

class DayStreakViewModel extends ChangeNotifier {
  DayStreakViewModel({DayStreakUiState? initial})
    : _state = initial ?? DayStreakUiState();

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
    final tapped = DateTime(_state.year, _state.month, day);
    final today = DateTime(_state.todayYear, _state.todayMonth, _state.todayDay);
    if (tapped.isAfter(today)) return;

    final key = DayStreakUiState.dateKey(_state.year, _state.month, day);
    final next = Set<String>.from(_state.completedDateKeys);
    if (next.contains(key)) {
      next.remove(key);
    } else {
      next.add(key);
    }

    var streak = 0;
    var cursor = today;
    if (!next.contains(
      DayStreakUiState.dateKey(cursor.year, cursor.month, cursor.day),
    )) {
      cursor = cursor.subtract(const Duration(days: 1));
    }
    while (next.contains(
      DayStreakUiState.dateKey(cursor.year, cursor.month, cursor.day),
    )) {
      streak++;
      cursor = cursor.subtract(const Duration(days: 1));
    }

    _state = _state.copyWith(completedDateKeys: next, streakDays: streak);
    notifyListeners();
  }
}
