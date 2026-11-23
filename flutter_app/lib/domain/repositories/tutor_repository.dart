import '../entities/tutor_profile.dart';

abstract class TutorRepository {
  Future<List<TutorProfileEntity>> getTutors();
  Future<TutorProfileEntity?> getTutorById(String id);
}
