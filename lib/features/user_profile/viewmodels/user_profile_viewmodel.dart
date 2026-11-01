// lib/features/user_profile/viewmodels/user_profile_viewmodel.dart
import 'dart:io';
import 'dart:typed_data';
import 'package:flutter/material.dart';
import '../models/user_profile_model.dart';

/// ViewModel quản lý dữ liệu và logic cho màn hình Hồ sơ người dùng
/// Tuân thủ kiến trúc MVVM
class UserProfileViewModel extends ChangeNotifier {
  UserProfileState _state;

  UserProfileViewModel({UserProfileState? initialState})
      : _state = initialState ?? _buildDefaultState();

  UserProfileState get state => _state;
  String get userName => _state.userName;
  String get email => _state.email;
  int get currentStreakDays => _state.currentStreakDays;
  int get bestStreakDays => _state.bestStreakDays;
  List<DayStreakItem> get weekDays => _state.weekDays;
  String get tutorName => _state.tutorName;
  String get tutorType => _state.tutorType;
  String get tutorImageAsset => _state.tutorImageAsset;
  Uint8List? get tutorImageBytes => _state.tutorImageBytes;
  int get completedLessonsCount => _state.completedLessonsCount;
  List<CompletedLessonItem> get completedLessons => _state.completedLessons;
  int get selectedNavIndex => _state.selectedNavIndex;

  static UserProfileState _buildDefaultState() {
    Uint8List? bytes;
    try {
      final file = File('assets/images/tutor_tama.png');
      if (file.existsSync()) {
        bytes = file.readAsBytesSync();
      }
    } catch (_) {}

    return UserProfileState(
      userName: 'Myname',
      email: 'hoanganh4709@gmail.com',
      currentStreakDays: 0,
      bestStreakDays: 2,
      weekDays: const [
        DayStreakItem(dayLabel: 'Th 7', isCompleted: true, isCurrentDay: true),
        DayStreakItem(dayLabel: 'CN'),
        DayStreakItem(dayLabel: 'Th 2'),
        DayStreakItem(dayLabel: 'Th 3'),
        DayStreakItem(dayLabel: 'Th 4'),
        DayStreakItem(dayLabel: 'Th 5'),
        DayStreakItem(dayLabel: 'Th 6'),
      ],
      tutorName: 'Tama',
      tutorType: 'Standard',
      tutorImageAsset: 'assets/images/tutor_tama.png',
      tutorImageBytes: bytes,
      completedLessonsCount: 2,
      completedLessons: const [
        CompletedLessonItem(
          id: '1',
          title: 'Warmup: 2 truths ...',
          category: 'Bài học',
          date: '5 Mar 2024',
        ),
      ],
      selectedNavIndex: 3, // "Hồ sơ" đang được chọn
    );
  }

  void selectTab(int index) {
    if (_state.selectedNavIndex != index) {
      _state = _state.copyWith(selectedNavIndex: index);
      notifyListeners();
    }
  }

  void onSettingsTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onTutorTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onInviteFriendsTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onCompletedLessonsTap({VoidCallback? callback}) {
    callback?.call();
  }
}
