// lib/features/social_proof/models/review_model.dart

/// Nguồn cửa hàng ứng dụng mà học viên đã tải và để lại đánh giá
enum StorePlatform {
  googlePlay,
  appStore;

  String get line1 => this == googlePlay ? 'Google' : 'App';
  String get line2 => this == googlePlay ? 'Play' : 'Store';
}

/// Model dữ liệu cho từng lượt đánh giá từ người dùng
class ReviewItem {
  final String id;
  final String authorName;
  final int rating;
  final StorePlatform platform;
  final String content;

  const ReviewItem({
    required this.id,
    required this.authorName,
    this.rating = 5,
    required this.platform,
    required this.content,
  });
}

/// Dữ liệu tổng hợp tiêu đề và bằng chứng xã hội (Social Proof)
class SocialProofHeaderData {
  final String mainTitle;
  final String subtitle;
  final String ratingLabel;
  final String ratingScore;
  final int starCount;

  const SocialProofHeaderData({
    this.mainTitle = 'Hơn 30 triệu người',
    this.subtitle = 'đang học với Praktika',
    this.ratingLabel = 'Đánh giá ứng dụng:',
    this.ratingScore = '4.7*',
    this.starCount = 5,
  });
}
