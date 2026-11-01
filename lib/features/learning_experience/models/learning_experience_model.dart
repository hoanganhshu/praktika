// lib/features/learning_experience/models/learning_experience_model.dart

/// Model đại diện cho một lý do / trải nghiệm học ngôn ngữ trước đây
class LearningExperienceItem {
  final String id;
  final String text;

  const LearningExperienceItem({
    required this.id,
    required this.text,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is LearningExperienceItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
