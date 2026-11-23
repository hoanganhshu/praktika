class TutorProfileEntity {
  const TutorProfileEntity({
    required this.id,
    required this.name,
    required this.role,
    required this.avatarAsset,
    required this.description,
    this.tag = '',
    this.isPopular = false,
  });

  final String id;
  final String name;
  final String role;
  final String avatarAsset;
  final String description;
  final String tag;
  final bool isPopular;
}
