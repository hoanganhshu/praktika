// lib/features/dictionary/viewmodels/dictionary_viewmodel.dart
import 'package:flutter/material.dart';
import '../models/dictionary_model.dart';

/// ViewModel quản lý dữ liệu và luồng tương tác của màn hình Từ điển
/// Tuân thủ kiến trúc MVVM
class DictionaryViewModel extends ChangeNotifier {
  DictionaryState _state;

  DictionaryViewModel({DictionaryState? initialState})
      : _state = initialState ?? const DictionaryState();

  DictionaryState get state => _state;
  WordOfTheDay get wordOfTheDay => _state.wordOfTheDay;
  bool get isEmpty => _state.isEmpty;
  int get selectedNavIndex => _state.selectedNavIndex;

  void selectTab(int index) {
    if (_state.selectedNavIndex != index) {
      _state = _state.copyWith(selectedNavIndex: index);
      notifyListeners();
    }
  }

  void onMenuTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onAddTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onSearchTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onWordOfTheDayTap({VoidCallback? callback}) {
    callback?.call();
  }

  void onOpenLessonsTap({VoidCallback? callback}) {
    callback?.call();
  }
}
