// lib/features/learning_context/viewmodels/learning_context_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/learning_context_model.dart';

/// ViewModel quan ly trang thai lua chon ngu canh su dung ngon ngu
class LearningContextViewModel extends ChangeNotifier {
  final String title = 'Bạn sẽ dùng ngôn ngữ\nmới ở đâu?';
  final String subtitle = 'Chọn các ngữ cảnh bạn muốn tự tin giao tiếp nhất';

  final List<LearningContextItem> _contexts = const [
    LearningContextItem(
      id: 'interview',
      title: 'Phỏng vấn xin việc',
      iconType: ContextIconType.interview,
    ),
    LearningContextItem(
      id: 'presentation',
      title: 'Thuyết trình công việc',
      iconType: ContextIconType.presentation,
    ),
    LearningContextItem(
      id: 'negotiation',
      title: 'Đàm phán với đối tác',
      iconType: ContextIconType.negotiation,
    ),
    LearningContextItem(
      id: 'meetings',
      title: 'Các cuộc họp công việc',
      iconType: ContextIconType.meetings,
    ),
    LearningContextItem(
      id: 'conferences',
      title: 'Hội nghị chuyên ngành',
      iconType: ContextIconType.conferences,
    ),
    LearningContextItem(
      id: 'networking',
      title: 'Xây dựng mạng lưới hiệu quả',
      iconType: ContextIconType.networking,
    ),
    LearningContextItem(
      id: 'smallTalk',
      title: 'Trò chuyện thân mật ở nơi làm việc',
      iconType: ContextIconType.smallTalk,
    ),
  ];

  final Set<String> _selectedIds = {'interview'};

  List<LearningContextItem> get contexts => _contexts;
  Set<String> get selectedIds => Set.unmodifiable(_selectedIds);

  bool isSelected(String id) => _selectedIds.contains(id);

  /// Chuyen doi trang thai chon / bo chon ngu canh
  void toggleContext(String id) {
    if (_selectedIds.contains(id)) {
      if (_selectedIds.length > 1) {
        _selectedIds.remove(id);
      }
    } else {
      _selectedIds.add(id);
    }
    notifyListeners();
  }

  /// Chon mot ngu canh duy nhat
  void selectSingleContext(String id) {
    _selectedIds
      ..clear()
      ..add(id);
    notifyListeners();
  }
}
