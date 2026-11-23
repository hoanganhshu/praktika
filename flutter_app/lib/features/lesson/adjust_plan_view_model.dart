import 'package:flutter/foundation.dart';

class PlanLessonItem {
  const PlanLessonItem({
    required this.id,
    required this.title,
    this.isActive = false,
    this.progress = 0.0,
  });

  final String id;
  final String title;
  final bool isActive;
  final double progress;
}

class AdjustPlanUiState {
  const AdjustPlanUiState({
    this.languageName = 'Tiếng Trung',
    this.level = 'HSK 1',
    this.focusTrack = 'Giao tiếp cơ bản',
    this.dailyMinutes = 15,
    this.topicTitle = 'Làm quen và tự giới thiệu',
    this.topicLabel = 'Chủ đề 01 · 10 từ vựng',
    this.isExpanded = true,
    this.selectedLessonId = 'l_1',
    this.lessons = defaultLessons,
  });

  final String languageName;
  final String level;
  final String focusTrack;
  final int dailyMinutes;
  final String topicTitle;
  final String topicLabel;
  final bool isExpanded;
  final String selectedLessonId;
  final List<PlanLessonItem> lessons;

  static const defaultLessons = [
    PlanLessonItem(
      id: 'l_1',
      title: 'Từ vựng chào hỏi cơ bản',
      isActive: true,
      progress: 0.25,
    ),
    PlanLessonItem(id: 'l_2', title: 'Tôi tên là…'),
    PlanLessonItem(id: 'l_3', title: 'Hỏi tên và quốc tịch'),
    PlanLessonItem(id: 'l_4', title: 'Chào hỏi theo thời điểm'),
    PlanLessonItem(id: 'l_5', title: 'Giới thiệu bạn bè'),
    PlanLessonItem(id: 'l_6', title: 'Hội thoại làm quen'),
  ];

  AdjustPlanUiState copyWith({
    String? languageName,
    String? level,
    String? focusTrack,
    int? dailyMinutes,
    bool? isExpanded,
    String? selectedLessonId,
  }) => AdjustPlanUiState(
    languageName: languageName ?? this.languageName,
    level: level ?? this.level,
    focusTrack: focusTrack ?? this.focusTrack,
    dailyMinutes: dailyMinutes ?? this.dailyMinutes,
    topicTitle: topicTitle,
    topicLabel: topicLabel,
    isExpanded: isExpanded ?? this.isExpanded,
    selectedLessonId: selectedLessonId ?? this.selectedLessonId,
    lessons: lessons,
  );
}

class AdjustPlanViewModel extends ChangeNotifier {
  AdjustPlanViewModel({AdjustPlanUiState? initial})
    : _state = initial ?? const AdjustPlanUiState();

  AdjustPlanUiState _state;
  AdjustPlanUiState get state => _state;

  void toggleExpanded() {
    _state = _state.copyWith(isExpanded: !_state.isExpanded);
    notifyListeners();
  }

  void selectLesson(String id) {
    _state = _state.copyWith(selectedLessonId: id);
    notifyListeners();
  }

  void updatePlan({String? level, int? dailyMinutes}) {
    _state = _state.copyWith(
      level: level ?? _state.level,
      dailyMinutes: dailyMinutes ?? _state.dailyMinutes,
    );
    notifyListeners();
  }
}
