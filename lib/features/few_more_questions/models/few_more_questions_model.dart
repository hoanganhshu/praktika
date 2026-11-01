// lib/features/few_more_questions/models/few_more_questions_model.dart
import 'package:flutter/foundation.dart';

/// Model dữ liệu cho màn hình "Chỉ còn vài câu hỏi nữa thôi!"
class FewMoreQuestionsModel {
  final String title;
  final String subtitle;
  final String imagePath;
  final Uint8List? imageBytes;
  final int totalSteps;
  final int completedSteps;
  final String buttonText;

  const FewMoreQuestionsModel({
    this.title = 'Chỉ còn vài câu hỏi nữa\nthôi!',
    this.subtitle =
        'Giúp Praktika hiểu cách cá nhân hóa kế hoạch\nhọc tập của bạn',
    this.imagePath = 'assets/images/few_more_questions.png',
    this.imageBytes,
    this.totalSteps = 6,
    this.completedSteps = 5,
    this.buttonText = 'Tiếp tục',
  });

  FewMoreQuestionsModel copyWith({
    String? title,
    String? subtitle,
    String? imagePath,
    Uint8List? imageBytes,
    int? totalSteps,
    int? completedSteps,
    String? buttonText,
  }) {
    return FewMoreQuestionsModel(
      title: title ?? this.title,
      subtitle: subtitle ?? this.subtitle,
      imagePath: imagePath ?? this.imagePath,
      imageBytes: imageBytes ?? this.imageBytes,
      totalSteps: totalSteps ?? this.totalSteps,
      completedSteps: completedSteps ?? this.completedSteps,
      buttonText: buttonText ?? this.buttonText,
    );
  }
}
