enum LessonNodeStatus {
  completed,
  current,
  locked,
}

class LessonNode {
  const LessonNode({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.status,
    this.estimatedMinutes = 15,
    this.isMilestone = false,
  });

  final String id;
  final String title;
  final String subtitle;
  final LessonNodeStatus status;
  final int estimatedMinutes;
  final bool isMilestone;
}
