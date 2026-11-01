// lib/features/learning_experience/viewmodels/learning_experience_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/learning_experience_model.dart';

/// ViewModel quản lý trạng thái khảo sát trải nghiệm học ngôn ngữ trước đây
/// Tuân thủ kiến trúc MVVM, kế thừa ChangeNotifier
class LearningExperienceViewModel extends ChangeNotifier {
  final String title = 'Bạn nghĩ gì về trải nghiệm\ntrước đây của mình?';
  final String subtitle =
      'Chọn các lý do khiến bạn chưa đạt kết quả mong muốn để chúng tôi điều chỉnh bài học phù hợp.';

  final List<LearningExperienceItem> _options = const [
    LearningExperienceItem(
      id: 'high-cost',
      text: 'Chi phí quá cao, mình không muốn bỏ ra nhiều đến vậy.',
    ),
    LearningExperienceItem(
      id: 'need-speaking',
      text: 'Mình cần luyện nói nhiều hơn để vượt qua rào cản ngôn ngữ.',
    ),
    LearningExperienceItem(
      id: 'hard-schedule',
      text: 'Mình thấy khó sắp xếp thời gian và không thể tiếp tục.',
    ),
    LearningExperienceItem(
      id: 'uncomfortable',
      text: 'Mình thấy không thoải mái khi luyện nói trước người khác.',
    ),
    LearningExperienceItem(
      id: 'no-suitable-program',
      text: 'Không có chương trình phù hợp với nhu cầu của mình.',
    ),
    LearningExperienceItem(
      id: 'tutor-schedule',
      text: 'Lịch rảnh của mình không khớp với lịch của gia sư.',
    ),
  ];

  final Set<String> _selectedIds = {'need-speaking'};

  List<LearningExperienceItem> get options => _options;
  Set<String> get selectedIds => Set.unmodifiable(_selectedIds);

  bool isSelected(String id) => _selectedIds.contains(id);

  /// Chuyển đổi trạng thái chọn / bỏ chọn lý do
  void toggleOption(String id) {
    if (_selectedIds.contains(id)) {
      _selectedIds.remove(id);
    } else {
      _selectedIds.add(id);
    }
    notifyListeners();
  }

  /// Xử lý sự kiện khi nhấn nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    onNavigate?.call();
  }
}
