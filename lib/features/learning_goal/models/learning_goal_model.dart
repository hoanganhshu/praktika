// lib/features/learning_goal/models/learning_goal_model.dart

/// Loại biểu tượng mục tiêu học tập
enum GoalIconType {
  career,
  travel,
  study,
  liveAbroad,
  selfGrowth,
}

/// Model dữ liệu mục tiêu học tập (Learning Goal)
class LearningGoalItem {
  final String id;
  final String title;
  final GoalIconType iconType;

  const LearningGoalItem({
    required this.id,
    required this.title,
    required this.iconType,
  });
}
