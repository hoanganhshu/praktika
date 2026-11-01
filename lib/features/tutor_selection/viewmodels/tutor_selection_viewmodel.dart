// lib/features/tutor_selection/viewmodels/tutor_selection_viewmodel.dart
import 'package:flutter/material.dart';
import '../models/tutor_item.dart';
import '../models/tutor_selection_model.dart';

/// ViewModel quản lý màn hình Chọn gia sư AI theo mô hình MVVM
class TutorSelectionViewModel extends ChangeNotifier {
  late List<TutorItem> _tutors;
  String _selectedTutorId = 'tama'; // Mặc định chọn Tama theo thiết kế
  final String title;
  final String subtitle;

  TutorSelectionViewModel({
    List<TutorItem>? initialTutors,
    String initialSelectedId = 'tama',
    this.title = 'Chọn gia sư của bạn',
    this.subtitle = 'Bạn có thể đổi gia sư bất cứ lúc nào',
  }) {
    _tutors = initialTutors ?? TutorSelectionModel.defaultTutorsWithBytes;
    _selectedTutorId = initialSelectedId;
  }

  List<TutorItem> get tutors => List.unmodifiable(_tutors);
  String get selectedTutorId => _selectedTutorId;

  TutorItem? get selectedTutor {
    try {
      return _tutors.firstWhere((t) => t.id == _selectedTutorId);
    } catch (_) {
      return null;
    }
  }

  bool isSelected(String id) => _selectedTutorId == id;

  /// Chọn một gia sư
  void selectTutor(String id) {
    if (_selectedTutorId != id) {
      _selectedTutorId = id;
      notifyListeners();
    }
  }

  /// Xử lý nút quay lại
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Xử lý nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    if (onNavigate != null) {
      onNavigate();
    }
  }
}
