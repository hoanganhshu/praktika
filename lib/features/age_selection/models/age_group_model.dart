class AgeGroup {
  final String id;
  final String title;
  final String description;

  const AgeGroup({
    required this.id,
    required this.title,
    required this.description,
  });

  String get fullTitle => title;

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is AgeGroup &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
