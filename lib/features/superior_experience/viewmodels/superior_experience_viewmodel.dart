// lib/features/superior_experience/viewmodels/superior_experience_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/superior_experience_model.dart';

/// ViewModel quản lý dữ liệu và hành động của màn hình Trải nghiệm học tập vượt trội
/// Tuân thủ kiến trúc MVVM, kế thừa ChangeNotifier
class SuperiorExperienceViewModel extends ChangeNotifier {
  final SuperiorExperienceModel _model;

  SuperiorExperienceViewModel({SuperiorExperienceModel? model})
      : _model = model ?? const SuperiorExperienceModel();

  String get title => _model.title;
  String get subtitle => _model.subtitle;
  int get totalSteps => _model.totalSteps;
  int get completedSteps => _model.completedSteps;

  /// Xử lý khi nhấn nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    onNavigate?.call();
  }
}
