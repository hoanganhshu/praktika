import '../../core/usecases/usecase.dart';
import '../entities/lesson_node.dart';
import '../repositories/lesson_repository.dart';

class GetLessonRoadmapUseCase implements UseCase<List<LessonNode>, NoParams> {
  GetLessonRoadmapUseCase(this.repository);
  final LessonRepository repository;

  @override
  Future<List<LessonNode>> call(NoParams params) {
    return repository.getRoadmapNodes();
  }
}
