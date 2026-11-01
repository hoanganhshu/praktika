// lib/features/user_name_input/viewmodels/user_name_viewmodel.dart
import 'package:flutter/material.dart';
import '../models/user_name_model.dart';

/// ViewModel quản lý luồng nhập tên người dùng theo kiến trúc MVVM
class UserNameViewModel extends ChangeNotifier {
  late UserNameModel _model;
  final TextEditingController textController = TextEditingController();

  UserNameViewModel({
    String initialName = '',
    String title = 'Bạn muốn gia sư gọi bạn là gì?',
    String placeholder = 'Tên của bạn',
  }) {
    _model = UserNameModel(
      title: title,
      placeholder: placeholder,
      userName: initialName,
    );
    textController.text = initialName;
    textController.addListener(_onTextChanged);
  }

  UserNameModel get model => _model;
  String get userName => _model.userName;
  String get title => _model.title;
  String get placeholder => _model.placeholder;
  bool get isContinueEnabled => _model.isValid;

  void _onTextChanged() {
    final newName = textController.text;
    if (_model.userName != newName) {
      _model = _model.copyWith(userName: newName);
      notifyListeners();
    }
  }

  /// Cập nhật tên thủ công
  void setUserName(String name) {
    if (textController.text != name) {
      textController.text = name;
    }
    _model = _model.copyWith(userName: name);
    notifyListeners();
  }

  /// Xử lý nút quay lại
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Xử lý nút Tiếp tục
  void onContinue({void Function(String name)? onNavigate}) {
    if (isContinueEnabled && onNavigate != null) {
      onNavigate(_model.userName.trim());
    }
  }

  @override
  void dispose() {
    textController.removeListener(_onTextChanged);
    textController.dispose();
    super.dispose();
  }
}
