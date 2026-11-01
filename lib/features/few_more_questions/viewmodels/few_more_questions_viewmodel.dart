// lib/features/few_more_questions/viewmodels/few_more_questions_viewmodel.dart
import 'dart:io';
import 'package:flutter/foundation.dart';
import '../models/few_more_questions_model.dart';

/// ViewModel cho màn hình "Chỉ còn vài câu hỏi nữa thôi!"
/// Tuân thủ mô hình MVVM và quản lý luồng điều hướng
class FewMoreQuestionsViewModel extends ChangeNotifier {
  FewMoreQuestionsModel _model;

  FewMoreQuestionsViewModel({FewMoreQuestionsModel? model})
      : _model = model ?? _initDefaultModel();

  static FewMoreQuestionsModel _initDefaultModel() {
    Uint8List? bytes;
    try {
      final file = File('assets/images/few_more_questions.png');
      if (file.existsSync()) {
        bytes = file.readAsBytesSync();
      }
    } catch (_) {}
    return FewMoreQuestionsModel(imageBytes: bytes);
  }

  FewMoreQuestionsModel get model => _model;

  String get title => _model.title;
  String get subtitle => _model.subtitle;
  String get imagePath => _model.imagePath;
  Uint8List? get imageBytes => _model.imageBytes;
  int get totalSteps => _model.totalSteps;
  int get completedSteps => _model.completedSteps;
  String get buttonText => _model.buttonText;

  void updateModel(FewMoreQuestionsModel newModel) {
    _model = newModel;
    notifyListeners();
  }

  /// Xử lý sự kiện quay lại màn hình trước
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Xử lý sự kiện nhấn nút Tiếp tục
  void onContinue({VoidCallback? onNavigateNext}) {
    if (onNavigateNext != null) {
      onNavigateNext();
    }
  }
}
