// lib/features/personal_interests/viewmodels/personal_interests_viewmodel.dart
import 'package:flutter/material.dart';
import '../models/interest_category.dart';
import '../models/personal_interests_model.dart';

/// ViewModel quản lý luồng chọn sở thích cá nhân theo mô hình MVVM
class PersonalInterestsViewModel extends ChangeNotifier {
  late List<InterestCategory> _categories;
  final Set<String> _selectedIds;
  final String title;
  final String subtitle;

  PersonalInterestsViewModel({
    List<InterestCategory>? initialCategories,
    Set<String>? initialSelectedIds,
    this.title = 'Sở thích cá nhân của bạn là gì?',
    this.subtitle = 'Chọn chủ đề để thảo luận với gia sư của bạn',
  }) : _selectedIds = initialSelectedIds ?? {'cooking', 'photography'} {
    _categories =
        initialCategories ?? List.from(PersonalInterestsModel.defaultCategories);
  }

  List<InterestCategory> get categories => List.unmodifiable(_categories);
  Set<String> get selectedIds => Set.unmodifiable(_selectedIds);
  int get selectedCount => _selectedIds.length;

  bool isSelected(String id) => _selectedIds.contains(id);

  /// Bật/tắt lựa chọn một sở thích
  void toggleInterest(String id) {
    if (_selectedIds.contains(id)) {
      _selectedIds.remove(id);
    } else {
      _selectedIds.add(id);
    }
    notifyListeners();
  }

  /// Xử lý nút quay lại
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Xử lý nút Tiếp tục
  void onContinue({void Function(List<String> selectedIds)? onNavigate}) {
    if (onNavigate != null) {
      onNavigate(_selectedIds.toList());
    }
  }
}
