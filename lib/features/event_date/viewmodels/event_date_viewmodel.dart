// lib/features/event_date/viewmodels/event_date_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/event_date_model.dart';

/// ViewModel cho màn hình "Chọn ngày sự kiện"
/// Tuân thủ nguyên tắc MVVM và quản lý trạng thái chọn ngày
class EventDateViewModel extends ChangeNotifier {
  EventDateModel _model;

  EventDateViewModel({EventDateModel? model})
      : _model = model ??
            EventDateModel(
              selectedDate: DateTime(2026, 10, 25),
            );

  EventDateModel get model => _model;

  DateTime get selectedDate => _model.selectedDate;
  String get formattedDate => _model.formattedDate;
  String get title => _model.title;
  String get subtitle => _model.subtitle;
  String get helperText => _model.helperText;
  String get buttonText => _model.buttonText;

  /// Cập nhật ngày sự kiện mới
  void updateDate(DateTime newDate) {
    if (_model.selectedDate != newDate) {
      _model = _model.copyWith(selectedDate: newDate);
      notifyListeners();
    }
  }

  /// Xử lý điều hướng quay lại
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Xử lý nhấn Tiếp tục với ngày đã chọn
  void onContinue({void Function(DateTime selectedDate)? onNavigateNext}) {
    if (onNavigateNext != null) {
      onNavigateNext(_model.selectedDate);
    }
  }
}
