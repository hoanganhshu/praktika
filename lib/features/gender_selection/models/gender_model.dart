enum GenderType {
  male,
  female,
  other,
}

class GenderOption {
  final String id;
  final String title;
  final String subtitle;
  final GenderType type;
  final String emoji;

  const GenderOption({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.type,
    required this.emoji,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is GenderOption &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
