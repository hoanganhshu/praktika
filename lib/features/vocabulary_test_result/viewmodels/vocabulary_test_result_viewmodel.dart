// lib/features/vocabulary_test_result/viewmodels/vocabulary_test_result_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/vocabulary_test_result_model.dart';

/// ViewModel cho màn hình "Sẵn sàng xem kết quả test từ vựng?"
/// Tuân thủ kiến trúc MVVM và quản lý form nhập email
class VocabularyTestResultViewModel extends ChangeNotifier {
  VocabularyTestResultModel _model;

  VocabularyTestResultViewModel({VocabularyTestResultModel? model})
      : _model = model ?? const VocabularyTestResultModel();

  VocabularyTestResultModel get model => _model;

  String get title => _model.title;
  String get subtitle => _model.subtitle;
  String get email => _model.email;
  String get emailPlaceholder => _model.emailPlaceholder;
  String get buttonText => _model.buttonText;
  String get globalUsersCount => _model.globalUsersCount;
  String get reviewsCount => _model.reviewsCount;
  String get bannerTitle => _model.bannerTitle;

  bool get isEmailValid {
    final trimmed = _model.email.trim();
    return trimmed.isNotEmpty &&
        RegExp(r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$')
            .hasMatch(trimmed);
  }

  void setEmail(String newEmail) {
    if (_model.email != newEmail) {
      _model = _model.copyWith(email: newEmail);
      notifyListeners();
    }
  }

  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  void onSubmit({void Function(String email)? onNavigateNext}) {
    if (onNavigateNext != null) {
      onNavigateNext(_model.email.trim());
    }
  }
}
