// lib/features/personal_interests/models/interest_item.dart

/// Model biểu diễn một sở thích cá nhân
class InterestItem {
  final String id;
  final String name;
  final String emoji;
  final String categoryId;

  const InterestItem({
    required this.id,
    required this.name,
    required this.emoji,
    required this.categoryId,
  });
}
