// lib/features/upcoming_event/models/event_option.dart

/// Model biểu diễn một lựa chọn sự kiện quan trọng sắp tới
class EventOption {
  final String id;
  final String title;
  final String emoji;

  const EventOption({
    required this.id,
    required this.title,
    required this.emoji,
  });
}
