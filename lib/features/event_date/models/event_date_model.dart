// lib/features/event_date/models/event_date_model.dart

/// Model dữ liệu cho màn hình "Chọn ngày sự kiện"
class EventDateModel {
  final DateTime selectedDate;
  final String title;
  final String subtitle;
  final String helperText;
  final String buttonText;

  const EventDateModel({
    required this.selectedDate,
    this.title = 'Sự kiện được lên lịch vào ngày\nnào?',
    this.subtitle =
        'Chúng tôi sẽ tính ngày này khi chuẩn bị kế\nhoạch học tập của bạn',
    this.helperText = 'Lộ trình cá nhân hóa dựa trên ngày thi & sự kiện',
    this.buttonText = 'Tiếp tục',
  });

  /// Định dạng chuỗi ngày dạng DD.MM.YYYY
  String get formattedDate {
    final day = selectedDate.day.toString().padLeft(2, '0');
    final month = selectedDate.month.toString().padLeft(2, '0');
    final year = selectedDate.year.toString();
    return '$day.$month.$year';
  }

  EventDateModel copyWith({
    DateTime? selectedDate,
    String? title,
    String? subtitle,
    String? helperText,
    String? buttonText,
  }) {
    return EventDateModel(
      selectedDate: selectedDate ?? this.selectedDate,
      title: title ?? this.title,
      subtitle: subtitle ?? this.subtitle,
      helperText: helperText ?? this.helperText,
      buttonText: buttonText ?? this.buttonText,
    );
  }
}
