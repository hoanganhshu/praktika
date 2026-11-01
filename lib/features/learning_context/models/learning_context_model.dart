// lib/features/learning_context/models/learning_context_model.dart

/// Danh sách các loại icon biểu tượng ngữ cảnh giao tiếp
enum ContextIconType {
  interview,
  presentation,
  negotiation,
  meetings,
  conferences,
  networking,
  smallTalk,
}

/// Model đại diện cho một mục ngữ cảnh sử dụng ngôn ngữ
class LearningContextItem {
  final String id;
  final String title;
  final ContextIconType iconType;

  const LearningContextItem({
    required this.id,
    required this.title,
    required this.iconType,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is LearningContextItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
