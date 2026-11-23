import '../entities/lesson_node.dart';

abstract class LessonRepository {
  Future<List<LessonNode>> getRoadmapNodes();
  Future<void> completeNode(String nodeId);
  Future<int> getStreakDays();
}
