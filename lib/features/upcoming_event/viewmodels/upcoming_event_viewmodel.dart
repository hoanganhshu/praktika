// lib/features/upcoming_event/viewmodels/upcoming_event_viewmodel.dart
import 'package:flutter/material.dart';
import '../models/event_option.dart';
import '../models/upcoming_event_model.dart';

/// ViewModel quản lý khảo sát sự kiện quan trọng sắp tới theo kiến trúc MVVM
class UpcomingEventViewModel extends ChangeNotifier {
  late List<EventOption> _options;
  String _selectedOptionId;
  final String title;
  final String subtitle;
  final String stepText;

  UpcomingEventViewModel({
    List<EventOption>? initialOptions,
    String initialSelectedId = 'relocation',
    this.title = 'Có sự kiện quan trọng nào sắp tới bạn muốn chuẩn bị không?',
    this.subtitle = 'Giúp tụi mình hiểu kế hoạch của bạn',
    this.stepText = 'Bước 4/6',
  }) : _selectedOptionId = initialSelectedId {
    _options = initialOptions ?? List.from(UpcomingEventModel.defaultOptions);
  }

  List<EventOption> get options => List.unmodifiable(_options);
  String get selectedOptionId => _selectedOptionId;

  bool isSelected(String id) => _selectedOptionId == id;

  /// Chọn một sự kiện
  void selectOption(String id) {
    if (_selectedOptionId != id) {
      _selectedOptionId = id;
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
  void onContinue({void Function(String selectedId)? onNavigate}) {
    if (onNavigate != null) {
      onNavigate(_selectedOptionId);
    }
  }
}
