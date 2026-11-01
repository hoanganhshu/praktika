// lib/features/superior_experience/models/superior_experience_model.dart

/// Model dữ liệu cho màn hình Giới thiệu trải nghiệm học tập vượt trội
class SuperiorExperienceModel {
  final String title;
  final String subtitle;
  final int totalSteps;
  final int completedSteps;

  const SuperiorExperienceModel({
    this.title = 'Praktika mang đến trải\nnghiệm học tập vượt trội',
    this.subtitle =
        'Cảm giác như học với một gia sư thật, nhưng thú\nvị hơn, tiện hơn và chỉ tốn một phần nhỏ chi phí',
    this.totalSteps = 4,
    this.completedSteps = 3,
  });
}
