// lib/features/tutor_selection/models/tutor_selection_model.dart
import 'dart:io';
import 'tutor_item.dart';

/// Dữ liệu mẫu màn hình Chọn gia sư chuẩn thiết kế Stitch
class TutorSelectionModel {
  final String title;
  final String subtitle;
  final List<TutorItem> tutors;

  const TutorSelectionModel({
    required this.title,
    required this.subtitle,
    required this.tutors,
  });

  /// Danh sách 4 gia sư AI chuẩn Praktika Mobile
  static const List<TutorItem> defaultTutors = [
    TutorItem(
      id: 'tama',
      name: 'Tama',
      badge: 'Mới',
      accent: 'Standard',
      tags: ['Warm', 'Big', 'Soft'],
      featureBadge: 'Teaches in your native language',
      avatarAsset: 'assets/images/tutor_tama.png',
    ),
    TutorItem(
      id: 'skye',
      name: 'Skye',
      badge: 'Mới',
      accent: 'Standard',
      tags: ['Stylish', 'Cheering', 'Bright'],
      featureBadge: 'Teaches in your native language',
      avatarAsset: 'assets/images/tutor_skye.png',
    ),
    TutorItem(
      id: 'raven',
      name: 'Raven',
      badge: 'Mới',
      accent: 'Standard',
      tags: ['Goth', 'Fun', 'Lazy'],
      featureBadge: 'Teaches in your native language',
      avatarAsset: 'assets/images/tutor_raven.png',
    ),
    TutorItem(
      id: 'noah',
      name: 'Noah',
      badge: 'Mới',
      accent: 'Standard',
      tags: ['Tech', 'Modern', 'Chill'],
      featureBadge: 'Teaches in your native language',
      avatarAsset: 'assets/images/tutor_noah.png',
    ),
  ];

  /// Danh sách 4 gia sư với avatar bytes được nạp sẵn để hiển thị ngay lập tức
  static List<TutorItem> get defaultTutorsWithBytes {
    return defaultTutors.map((t) {
      try {
        final file = File(t.avatarAsset);
        if (file.existsSync()) {
          return t.copyWith(avatarBytes: file.readAsBytesSync());
        }
      } catch (_) {}
      return t;
    }).toList();
  }
}
