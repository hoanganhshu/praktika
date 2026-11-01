// lib/features/social_proof/viewmodels/social_proof_viewmodel.dart
import 'package:flutter/foundation.dart';
import '../models/review_model.dart';

/// ViewModel quản lý dữ liệu và logic tương tác cho màn hình Social Proof
class SocialProofViewModel extends ChangeNotifier {
  final SocialProofHeaderData _headerData;
  final List<ReviewItem> _reviews;
  bool _isProcessing = false;

  SocialProofViewModel({
    SocialProofHeaderData? headerData,
    List<ReviewItem>? reviews,
  })  : _headerData = headerData ?? const SocialProofHeaderData(),
        _reviews = reviews ??
            const [
              ReviewItem(
                id: 'rev-1',
                authorName: 'Madie VB',
                rating: 5,
                platform: StorePlatform.googlePlay,
                content:
                    'Ứng dụng làm rất tốt. Mình thích nhiều cách học khác nhau như với gia sư và qua nhiều kiểu trò chơi, nên luyện tập rất vui. Bạn cũng có thể chọn chủ đề muốn luyện ngôn ngữ. Rất tương tác. Hỗ trợ khách hàng phản hồi nhanh và sẵn sàng giúp đỡ. Mình rất hài lòng với ứng dụng này và khuyên dùng mạnh mẽ.',
              ),
              ReviewItem(
                id: 'rev-2',
                authorName: 'Muhtesem',
                rating: 5,
                platform: StorePlatform.appStore,
                content:
                    'Đây là một ứng dụng tuyệt vời, sửa lỗi của bạn, dạy cách tạo câu, giới thiệu từ vựng mới, và cho bạn thảo luận bất kỳ chủ đề nào bạn muốn hoặc các chủ đề được đặt cho ngày hôm đó. Chắc chắn rất đáng tiền.',
              ),
              ReviewItem(
                id: 'rev-3',
                authorName: 'Nabin Khatri',
                rating: 5,
                platform: StorePlatform.googlePlay,
                content:
                    'Mình đã dùng Praktika vài tuần rồi và nó thật sự giúp mình tự tin hơn khi nói tiếng Anh. Các avatar AI trông rất thật và làm cho cuộc trò chuyện vui. tự nhiên. Mình thích việc có thể chọn nhiều giọng và chủ đề khác nhau, nhất là bài học phỏng vấn xin việc và du lịch.',
              ),
            ];

  SocialProofHeaderData get headerData => _headerData;
  List<ReviewItem> get reviews => _reviews;
  bool get isProcessing => _isProcessing;

  /// Xử lý khi người dùng nhấn nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    if (_isProcessing) return;
    _isProcessing = true;
    notifyListeners();

    onNavigate?.call();

    // Reset processing state
    _isProcessing = false;
    notifyListeners();
  }
}
