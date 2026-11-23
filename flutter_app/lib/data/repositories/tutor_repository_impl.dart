import '../../domain/entities/tutor_profile.dart';
import '../../domain/repositories/tutor_repository.dart';

class TutorRepositoryImpl implements TutorRepository {
  @override
  Future<List<TutorProfileEntity>> getTutors() async {
    return const [
      TutorProfileEntity(
        id: 'leo',
        name: 'Leo',
        role: 'Gia sư luyện nói AI',
        avatarAsset: 'assets/images/age_20_29.png',
        description: 'Chuyên gia luyện phát âm và đàm thoại đời sống tự nhiên',
        tag: 'PHỔ BIẾN NHẤT',
        isPopular: true,
      ),
      TutorProfileEntity(
        id: 'susan',
        name: 'Susan',
        role: 'Gia sư luyện thi & Công sở',
        avatarAsset: 'assets/images/tutor_girl.png',
        description: 'Chuyên sâu từ vựng thương mại và phỏng vấn xin việc',
        tag: 'KHUYÊN DÙNG',
      ),
    ];
  }

  @override
  Future<TutorProfileEntity?> getTutorById(String id) async {
    final list = await getTutors();
    return list.cast<TutorProfileEntity?>().firstWhere(
      (e) => e?.id == id,
      orElse: () => null,
    );
  }
}
