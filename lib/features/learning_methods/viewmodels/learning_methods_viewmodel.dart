// lib/features/learning_methods/viewmodels/learning_methods_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/learning_method_model.dart';

/// ViewModel quản lý trạng thái khảo sát phương pháp học trước đây
/// Tuân thủ mô hình MVVM, kế thừa ChangeNotifier
class LearningMethodsViewModel extends ChangeNotifier {
  final String title = 'Bạn đã học bằng cách nào?';
  final String subtitle =
      'Chọn các phương pháp bạn từng trải nghiệm để chúng tôi cá nhân hóa lộ trình.';

  final List<LearningMethodItem> _methods = const [
    LearningMethodItem(
      id: 'mobile-app',
      title: 'Ứng dụng di động',
      iconType: LearningMethodIconType.mobileApp,
    ),
    LearningMethodItem(
      id: 'online-tutor',
      title: 'Gia sư online',
      iconType: LearningMethodIconType.onlineTutor,
    ),
    LearningMethodItem(
      id: 'language-center',
      title: 'Trường ngoại ngữ',
      iconType: LearningMethodIconType.languageSchool,
    ),
    LearningMethodItem(
      id: 'online-courses',
      title: 'Khóa học online',
      iconType: LearningMethodIconType.onlineCourses,
    ),
    LearningMethodItem(
      id: 'youtube',
      title: 'YouTube',
      iconType: LearningMethodIconType.youtube,
    ),
    LearningMethodItem(
      id: 'movies',
      title: 'Xem phim',
      iconType: LearningMethodIconType.movies,
    ),
    LearningMethodItem(
      id: 'music',
      title: 'Nghe nhạc',
      iconType: LearningMethodIconType.music,
    ),
  ];

  final Set<String> _selectedIds = {'mobile-app'};

  List<LearningMethodItem> get methods => _methods;
  Set<String> get selectedIds => Set.unmodifiable(_selectedIds);

  bool isSelected(String id) => _selectedIds.contains(id);

  /// Chuyển đổi trạng thái chọn / bỏ chọn phương pháp học
  void toggleMethod(String id) {
    if (_selectedIds.contains(id)) {
      _selectedIds.remove(id);
    } else {
      _selectedIds.add(id);
    }
    notifyListeners();
  }

  /// Xử lý khi nhấn nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    onNavigate?.call();
  }
}
