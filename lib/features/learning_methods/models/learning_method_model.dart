// lib/features/learning_methods/models/learning_method_model.dart

/// Enum các biểu tượng phương pháp học
enum LearningMethodIconType {
  mobileApp,     // Ứng dụng di động
  onlineTutor,   // Gia sư online
  languageSchool,// Trường ngoại ngữ
  onlineCourses, // Khóa học online
  youtube,       // YouTube
  movies,        // Xem phim
  music,         // Nghe nhạc
}

/// Model đại diện cho một phương pháp học
class LearningMethodItem {
  final String id;
  final String title;
  final LearningMethodIconType iconType;

  const LearningMethodItem({
    required this.id,
    required this.title,
    required this.iconType,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is LearningMethodItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
