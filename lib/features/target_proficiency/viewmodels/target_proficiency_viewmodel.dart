// lib/features/target_proficiency/viewmodels/target_proficiency_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/target_proficiency_model.dart';

/// ViewModel quan ly trang thai lua chon muc tieu trinh do mong muon
class TargetProficiencyViewModel extends ChangeNotifier {
  final String title = 'Bạn muốn đạt trình độ nào?';
  final String subtitle = 'Chọn mục tiêu bạn hướng tới khi luyện tập giao tiếp mỗi ngày';

  final List<TargetProficiencyItem> _goals = const [
    TargetProficiencyItem(
      id: 'native_speaker',
      title: 'Nói tự tin với người bản xứ',
      subtitle: 'Giao tiếp tự nhiên, phát âm chuẩn',
      iconType: ProficiencyGoalIconType.nativeSpeaker,
    ),
    TargetProficiencyItem(
      id: 'movies',
      title: 'Xem phim không cần phụ đề',
      subtitle: 'Bắt kịp tốc độ đối thoại điện ảnh',
      iconType: ProficiencyGoalIconType.movies,
    ),
    TargetProficiencyItem(
      id: 'conversation',
      title: 'Hiểu hội thoại dễ dàng',
      subtitle: 'Phản xạ nhạy bén trong công việc',
      iconType: ProficiencyGoalIconType.conversation,
    ),
    TargetProficiencyItem(
      id: 'reading',
      title: 'Đọc văn bản trôi chảy',
      subtitle: 'Đọc tin tức, tài liệu chuyên môn',
      iconType: ProficiencyGoalIconType.reading,
    ),
  ];

  String _selectedId = 'native_speaker';

  List<TargetProficiencyItem> get goals => _goals;
  String get selectedId => _selectedId;

  bool isSelected(String id) => _selectedId == id;

  /// Chon muc tieu trinh do
  void selectGoal(String id) {
    if (_selectedId != id) {
      _selectedId = id;
      notifyListeners();
    }
  }
}
