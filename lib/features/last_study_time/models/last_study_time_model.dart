// lib/features/last_study_time/models/last_study_time_model.dart

/// Enum bieu tuong thoi gian hoc gan nhat
enum LastStudyTimeIconType {
  recent,
  oneToTwoYears,
  moreThanThreeYears,
  never,
}

/// Model dai dien cho mot lua chon thoi gian hoc gan nhat
class LastStudyTimeItem {
  final String id;
  final String title;
  final LastStudyTimeIconType iconType;

  const LastStudyTimeItem({
    required this.id,
    required this.title,
    required this.iconType,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is LastStudyTimeItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
