// lib/features/personalized_plan_ready/viewmodels/personalized_plan_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/personalized_plan_model.dart';

/// ViewModel cho màn hình "Kế hoạch cá nhân hóa sẵn sàng"
/// Tuân thủ kiến trúc MVVM
class PersonalizedPlanViewModel extends ChangeNotifier {
  PersonalizedPlanModel _model;

  PersonalizedPlanViewModel({PersonalizedPlanModel? model})
      : _model = model ?? const PersonalizedPlanModel();

  PersonalizedPlanModel get model => _model;

  String get userName => _model.userName;
  String get title => _model.formattedTitle;
  String get subtitle => _model.subtitle;
  String get buttonText => _model.buttonText;

  void setUserName(String name) {
    if (_model.userName != name) {
      _model = _model.copyWith(userName: name);
      notifyListeners();
    }
  }

  void onContinue({VoidCallback? onNavigateNext}) {
    if (onNavigateNext != null) {
      onNavigateNext();
    }
  }
}
