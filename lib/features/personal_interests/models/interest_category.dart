// lib/features/personal_interests/models/interest_category.dart
import 'interest_item.dart';

/// Model nhóm sở thích theo danh mục
class InterestCategory {
  final String id;
  final String title;
  final List<InterestItem> items;

  const InterestCategory({
    required this.id,
    required this.title,
    required this.items,
  });
}
