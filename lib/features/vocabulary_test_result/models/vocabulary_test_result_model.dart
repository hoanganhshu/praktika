// lib/features/vocabulary_test_result/models/vocabulary_test_result_model.dart

/// Model dữ liệu cho màn hình "Sẵn sàng xem kết quả test từ vựng?"
class VocabularyTestResultModel {
  final String title;
  final String subtitle;
  final String email;
  final String emailPlaceholder;
  final String buttonText;
  final String globalUsersCount;
  final String reviewsCount;
  final String bannerTitle;

  const VocabularyTestResultModel({
    this.title = 'Sẵn sàng xem kết quả test\ntừ vựng?',
    this.subtitle = 'Vui lòng đăng nhập để nhận điểm của bạn',
    this.email = '',
    this.emailPlaceholder = 'Email',
    this.buttonText = 'Tiếp tục',
    this.globalUsersCount = '30M+',
    this.reviewsCount = 'Hơn 1M review',
    this.bannerTitle = 'Tham gia cùng hơn 30M+ học viên',
  });

  VocabularyTestResultModel copyWith({
    String? title,
    String? subtitle,
    String? email,
    String? emailPlaceholder,
    String? buttonText,
    String? globalUsersCount,
    String? reviewsCount,
    String? bannerTitle,
  }) {
    return VocabularyTestResultModel(
      title: title ?? this.title,
      subtitle: subtitle ?? this.subtitle,
      email: email ?? this.email,
      emailPlaceholder: emailPlaceholder ?? this.emailPlaceholder,
      buttonText: buttonText ?? this.buttonText,
      globalUsersCount: globalUsersCount ?? this.globalUsersCount,
      reviewsCount: reviewsCount ?? this.reviewsCount,
      bannerTitle: bannerTitle ?? this.bannerTitle,
    );
  }
}
