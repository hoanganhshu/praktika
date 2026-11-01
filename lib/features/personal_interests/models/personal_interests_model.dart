// lib/features/personal_interests/models/personal_interests_model.dart
import 'interest_category.dart';
import 'interest_item.dart';

/// Dữ liệu tổng thể khảo sát sở thích cá nhân chuẩn thiết kế Stitch
class PersonalInterestsModel {
  final String title;
  final String subtitle;
  final List<InterestCategory> categories;

  const PersonalInterestsModel({
    required this.title,
    required this.subtitle,
    required this.categories,
  });

  /// 5 danh mục sở thích chuẩn ứng dụng Praktika Mobile
  static const List<InterestCategory> defaultCategories = [
    // Danh mục 1: Phong cách sống
    InterestCategory(
      id: 'lifestyle',
      title: 'PHONG CÁCH SỐNG',
      items: [
        InterestItem(id: 'shopping', name: 'Mua sắm', emoji: '🛍️', categoryId: 'lifestyle'),
        InterestItem(id: 'cooking', name: 'Nấu ăn', emoji: '🧑‍🍳', categoryId: 'lifestyle'),
        InterestItem(id: 'fitness', name: 'Thể dục', emoji: '🏋️', categoryId: 'lifestyle'),
        InterestItem(id: 'fashion', name: 'Thời trang', emoji: '👗', categoryId: 'lifestyle'),
        InterestItem(id: 'yoga', name: 'Yoga', emoji: '🧘', categoryId: 'lifestyle'),
        InterestItem(id: 'gardening', name: 'Làm vườn', emoji: '🧑‍🌾', categoryId: 'lifestyle'),
      ],
    ),
    // Danh mục 2: Nghệ thuật & văn hóa
    InterestCategory(
      id: 'arts_culture',
      title: 'NGHỆ THUẬT & VĂN HÓA',
      items: [
        InterestItem(id: 'music', name: 'Âm nhạc', emoji: '🎹', categoryId: 'arts_culture'),
        InterestItem(id: 'history', name: 'Lịch sử', emoji: '🏛️', categoryId: 'arts_culture'),
        InterestItem(id: 'photography', name: 'Nhiếp ảnh', emoji: '📷', categoryId: 'arts_culture'),
        InterestItem(id: 'art', name: 'Nghệ thuật', emoji: '🎨', categoryId: 'arts_culture'),
      ],
    ),
    // Danh mục 3: Cuộc sống năng động
    InterestCategory(
      id: 'active_life',
      title: 'CUỘC SỐNG NĂNG ĐỘNG',
      items: [
        InterestItem(id: 'sports', name: 'Thể thao', emoji: '⚽', categoryId: 'active_life'),
        InterestItem(id: 'travel', name: 'Du lịch', emoji: '✈️', categoryId: 'active_life'),
        InterestItem(id: 'dance', name: 'Nhảy múa', emoji: '💃', categoryId: 'active_life'),
        InterestItem(id: 'cycling', name: 'Đạp xe', emoji: '🚴', categoryId: 'active_life'),
      ],
    ),
    // Danh mục 4: Giải trí
    InterestCategory(
      id: 'entertainment',
      title: 'GIẢI TRÍ',
      items: [
        InterestItem(id: 'gaming', name: 'Chơi game', emoji: '🎮', categoryId: 'entertainment'),
        InterestItem(id: 'social_media', name: 'Mạng xã hội', emoji: '📱', categoryId: 'entertainment'),
        InterestItem(id: 'chatting', name: 'Tán gẫu', emoji: '💬', categoryId: 'entertainment'),
        InterestItem(id: 'reading', name: 'Đọc sách', emoji: '📚', categoryId: 'entertainment'),
      ],
    ),
    // Danh mục 5: Năng suất
    InterestCategory(
      id: 'productivity',
      title: 'NĂNG SUẤT',
      items: [
        InterestItem(id: 'interview', name: 'Phỏng vấn', emoji: '💻', categoryId: 'productivity'),
        InterestItem(id: 'technology', name: 'Công nghệ', emoji: '🤖', categoryId: 'productivity'),
        InterestItem(id: 'finance', name: 'Tài chính', emoji: '💰', categoryId: 'productivity'),
        InterestItem(id: 'management', name: 'Quản lý', emoji: '💼', categoryId: 'productivity'),
      ],
    ),
  ];
}
