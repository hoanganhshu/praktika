// lib/features/user_name_input/models/user_name_model.dart

/// Model dữ liệu cho màn hình nhập tên người dùng để gia sư xưng hô
class UserNameModel {
  final String title;
  final String placeholder;
  final String userName;

  const UserNameModel({
    this.title = 'Bạn muốn gia sư gọi bạn là gì?',
    this.placeholder = 'Tên của bạn',
    this.userName = '',
  });

  bool get isValid => userName.trim().isNotEmpty;

  UserNameModel copyWith({
    String? title,
    String? placeholder,
    String? userName,
  }) {
    return UserNameModel(
      title: title ?? this.title,
      placeholder: placeholder ?? this.placeholder,
      userName: userName ?? this.userName,
    );
  }
}
