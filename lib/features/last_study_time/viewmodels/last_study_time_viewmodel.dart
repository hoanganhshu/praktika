// lib/features/last_study_time/viewmodels/last_study_time_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/last_study_time_model.dart';

/// ViewModel quan ly trang thai lua chon lan gan nhat hoc ngon ngu
class LastStudyTimeViewModel extends ChangeNotifier {
  final String title = 'Lần gần nhất bạn học một ngôn\nngữ mới là khi nào?';
  final String subtitle = 'Giúp chúng tôi thiết kế lộ trình phù hợp với tốc độ của\nbạn';

  final List<LastStudyTimeItem> _items = const [
    LastStudyTimeItem(
      id: 'recent',
      title: 'Trong vòng 6 tháng qua',
      iconType: LastStudyTimeIconType.recent,
    ),
    LastStudyTimeItem(
      id: 'oneToTwoYears',
      title: '1 - 2 năm trước',
      iconType: LastStudyTimeIconType.oneToTwoYears,
    ),
    LastStudyTimeItem(
      id: 'moreThanThreeYears',
      title: 'Hơn 3 năm trước',
      iconType: LastStudyTimeIconType.moreThanThreeYears,
    ),
    LastStudyTimeItem(
      id: 'never',
      title: 'Chưa từng học trước đây',
      iconType: LastStudyTimeIconType.never,
    ),
  ];

  String _selectedId = 'recent';

  List<LastStudyTimeItem> get items => _items;
  String get selectedId => _selectedId;

  bool isSelected(String id) => _selectedId == id;

  /// Chon thoi gian hoc gan nhat
  void selectItem(String id) {
    if (_selectedId != id) {
      _selectedId = id;
      notifyListeners();
    }
  }
}
