// lib/features/user_profile/models/user_profile_model.dart
import 'dart:typed_data';

/// Mô hình thông tin một ngày trong chuỗi Streak tuần
class DayStreakItem {
  final String dayLabel;
  final bool isCompleted;
  final bool isCurrentDay;

  const DayStreakItem({
    required this.dayLabel,
    this.isCompleted = false,
    this.isCurrentDay = false,
  });
}

/// Mô hình buổi học đã hoàn thành
class CompletedLessonItem {
  final String id;
  final String title;
  final String category;
  final String date;

  const CompletedLessonItem({
    required this.id,
    required this.title,
    required this.category,
    required this.date,
  });
}

/// Trạng thái tổng thể của màn hình Hồ sơ người dùng
class UserProfileState {
  final String userName;
  final String email;
  final int currentStreakDays;
  final int bestStreakDays;
  final List<DayStreakItem> weekDays;
  final String tutorName;
  final String tutorType;
  final String tutorImageAsset;
  final Uint8List? tutorImageBytes;
  final int completedLessonsCount;
  final List<CompletedLessonItem> completedLessons;
  final int selectedNavIndex;

  const UserProfileState({
    this.userName = 'Myname',
    this.email = 'hoanganh4709@gmail.com',
    this.currentStreakDays = 0,
    this.bestStreakDays = 2,
    this.weekDays = const [],
    this.tutorName = 'Tama',
    this.tutorType = 'Standard',
    this.tutorImageAsset = 'assets/images/tutor_tama.png',
    this.tutorImageBytes,
    this.completedLessonsCount = 2,
    this.completedLessons = const [],
    this.selectedNavIndex = 3, // Mặc định chọn tab "Hồ sơ"
  });

  UserProfileState copyWith({
    String? userName,
    String? email,
    int? currentStreakDays,
    int? bestStreakDays,
    List<DayStreakItem>? weekDays,
    String? tutorName,
    String? tutorType,
    String? tutorImageAsset,
    Uint8List? tutorImageBytes,
    int? completedLessonsCount,
    List<CompletedLessonItem>? completedLessons,
    int? selectedNavIndex,
  }) {
    return UserProfileState(
      userName: userName ?? this.userName,
      email: email ?? this.email,
      currentStreakDays: currentStreakDays ?? this.currentStreakDays,
      bestStreakDays: bestStreakDays ?? this.bestStreakDays,
      weekDays: weekDays ?? this.weekDays,
      tutorName: tutorName ?? this.tutorName,
      tutorType: tutorType ?? this.tutorType,
      tutorImageAsset: tutorImageAsset ?? this.tutorImageAsset,
      tutorImageBytes: tutorImageBytes ?? this.tutorImageBytes,
      completedLessonsCount:
          completedLessonsCount ?? this.completedLessonsCount,
      completedLessons: completedLessons ?? this.completedLessons,
      selectedNavIndex: selectedNavIndex ?? this.selectedNavIndex,
    );
  }
}
