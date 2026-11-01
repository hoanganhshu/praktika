import 'dart:typed_data';

/// Model biểu diễn một gia sư AI trong màn hình chọn gia sư
class TutorItem {
  final String id;
  final String name;
  final String? badge;
  final String accent;
  final List<String> tags;
  final String featureBadge;
  final String avatarAsset;
  final Uint8List? avatarBytes;

  const TutorItem({
    required this.id,
    required this.name,
    this.badge,
    required this.accent,
    required this.tags,
    required this.featureBadge,
    required this.avatarAsset,
    this.avatarBytes,
  });

  TutorItem copyWith({
    String? id,
    String? name,
    String? badge,
    String? accent,
    List<String>? tags,
    String? featureBadge,
    String? avatarAsset,
    Uint8List? avatarBytes,
  }) {
    return TutorItem(
      id: id ?? this.id,
      name: name ?? this.name,
      badge: badge ?? this.badge,
      accent: accent ?? this.accent,
      tags: tags ?? this.tags,
      featureBadge: featureBadge ?? this.featureBadge,
      avatarAsset: avatarAsset ?? this.avatarAsset,
      avatarBytes: avatarBytes ?? this.avatarBytes,
    );
  }
}
