// lib/features/learning_goal/viewmodels/learning_goal_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/learning_goal_model.dart';

/// ViewModel quản lý trạng thái chọn mục tiêu học tập theo MVVM
class LearningGoalViewModel extends ChangeNotifier {
  final String title = 'Tại sao bạn muốn học một\nngôn ngữ mới?';
  final String subtitle =
      'Chọn mục tiêu chính để chúng tôi điều chỉnh nội dung hội thoại phù hợp dành riêng cho bạn.';

  final List<LearningGoalItem> _goals = const [
    LearningGoalItem(
      id: 'career',
      title: 'Phát triển sự nghiệp',
      iconType: GoalIconType.career,
    ),
    LearningGoalItem(
      id: 'travel',
      title: 'Du\nlịch',
      iconType: GoalIconType.travel,
    ),
    LearningGoalItem(
      id: 'study',
      title: 'Du\nhọc',
      iconType: GoalIconType.study,
    ),
    LearningGoalItem(
      id: 'live_abroad',
      title: 'Sống ở nước\nngoài',
      iconType: GoalIconType.liveAbroad,
    ),
    LearningGoalItem(
      id: 'self_growth',
      title: 'Phát triển bản thân',
      iconType: GoalIconType.selfGrowth,
    ),
  ];

  String _selectedId = 'career';

  List<LearningGoalItem> get goals => _goals;
  String get selectedId => _selectedId;

  /// Chọn mục tiêu học tập
  void selectGoal(String id) {
    if (_selectedId != id) {
      _selectedId = id;
      notifyListeners();
    }
  }

  /// Xử lý chuyển bước tiếp theo
  void onContinue({VoidCallback? onNavigate}) {
    onNavigate?.call();
  }
}
