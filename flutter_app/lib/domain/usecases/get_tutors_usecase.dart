import '../../core/usecases/usecase.dart';
import '../entities/tutor_profile.dart';
import '../repositories/tutor_repository.dart';

class GetTutorsUseCase implements UseCase<List<TutorProfileEntity>, NoParams> {
  GetTutorsUseCase(this.repository);
  final TutorRepository repository;

  @override
  Future<List<TutorProfileEntity>> call(NoParams params) {
    return repository.getTutors();
  }
}
