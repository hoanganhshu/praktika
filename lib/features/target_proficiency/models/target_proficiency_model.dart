// lib/features/target_proficiency/models/target_proficiency_model.dart

/// Enum bieu tuong muc tieu trinh do
enum ProficiencyGoalIconType {
  nativeSpeaker,
  movies,
  conversation,
  reading,
}

/// Model dai dien cho mot muc tieu trinh do mong muon
class TargetProficiencyItem {
  final String id;
  final String title;
  final String subtitle;
  final ProficiencyGoalIconType iconType;

  const TargetProficiencyItem({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.iconType,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is TargetProficiencyItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
