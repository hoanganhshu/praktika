// lib/features/upcoming_event/models/upcoming_event_model.dart
import 'event_option.dart';

/// Dữ liệu mẫu màn hình Khảo sát Sự kiện sắp tới chuẩn thiết kế Stitch
class UpcomingEventModel {
  final String title;
  final String subtitle;
  final String stepText;
  final List<EventOption> options;

  const UpcomingEventModel({
    required this.title,
    required this.subtitle,
    required this.stepText,
    required this.options,
  });

  /// 6 lựa chọn sự kiện sắp tới chuẩn thiết kế Praktika Mobile
  static const List<EventOption> defaultOptions = [
    EventOption(
      id: 'new_job',
      title: 'Bắt đầu công việc mới',
      emoji: '💼',
    ),
    EventOption(
      id: 'relocation',
      title: 'Chuyển sang một nước khác',
      emoji: '✈️',
    ),
    EventOption(
      id: 'job_interview',
      title: 'Đi phỏng vấn xin việc',
      emoji: '📞',
    ),
    EventOption(
      id: 'upcoming_exam',
      title: 'Sắp có kỳ thi',
      emoji: '🎓',
    ),
    EventOption(
      id: 'travel_abroad',
      title: 'Đi du lịch nước ngoài',
      emoji: '🏝️',
    ),
    EventOption(
      id: 'no_event',
      title: 'Không có sự kiện nào sắp tới',
      emoji: '✖️',
    ),
  ];
}
