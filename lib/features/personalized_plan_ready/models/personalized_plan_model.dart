// lib/features/personalized_plan_ready/models/personalized_plan_model.dart

/// Model dữ liệu cho màn hình "Kế hoạch cá nhân hóa sẵn sàng"
class PersonalizedPlanModel {
  final String userName;
  final String subtitle;
  final String buttonText;

  const PersonalizedPlanModel({
    this.userName = 'hoang anh',
    this.subtitle =
        'Chúng tôi đã xây dựng một chiến lược phát triển cá nhân phù hợp với mục tiêu của bạn',
    this.buttonText = 'Tiếp tục',
  });

  String get formattedTitle =>
      '$userName, kế hoạch cá nhân\nhóa của bạn đã sẵn sàng!';

  PersonalizedPlanModel copyWith({
    String? userName,
    String? subtitle,
    String? buttonText,
  }) {
    return PersonalizedPlanModel(
      userName: userName ?? this.userName,
      subtitle: subtitle ?? this.subtitle,
      buttonText: buttonText ?? this.buttonText,
    );
  }
}
