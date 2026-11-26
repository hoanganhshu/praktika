import 'package:flutter/material.dart';

class PracticeModeTile {
  const PracticeModeTile({
    required this.id,
    required this.label,
    required this.icon,
    required this.bgColor,
    required this.borderColor,
    required this.iconColor,
  });

  final String id;
  final String label;
  final IconData icon;
  final Color bgColor;
  final Color borderColor;
  final Color iconColor;
}

class QuickScenarioChip {
  const QuickScenarioChip({
    required this.id,
    required this.title,
    required this.icon,
    required this.iconBg,
    required this.iconColor,
  });

  final String id;
  final String title;
  final IconData icon;
  final Color iconBg;
  final Color iconColor;
}

class PracticeTopicCardData {
  const PracticeTopicCardData({
    required this.id,
    required this.sectionTitle,
    required this.title,
    required this.activityCountLabel,
    required this.imageAsset,
  });

  final String id;
  final String sectionTitle;
  final String title;
  final String activityCountLabel;
  final String imageAsset;
}

class PracticeUiState {
  const PracticeUiState({
    this.energyDrops = 0,
    this.modes = defaultModes,
    this.row1Scenarios = defaultRow1,
    this.row2Scenarios = defaultRow2,
    this.topicCards = defaultTopics,
  });

  final int energyDrops;
  final List<PracticeModeTile> modes;
  final List<QuickScenarioChip> row1Scenarios;
  final List<QuickScenarioChip> row2Scenarios;
  final List<PracticeTopicCardData> topicCards;

  static const defaultModes = [
    PracticeModeTile(
      id: 'pronunciation',
      label: 'Phát âm',
      icon: Icons.chat_bubble_rounded,
      bgColor: Color(0xFF2B1C47),
      borderColor: Color(0xFF472E78),
      iconColor: Color(0xFFA855F7),
    ),
    PracticeModeTile(
      id: 'handwriting',
      label: 'Tập viết',
      icon: Icons.edit_rounded,
      bgColor: Color(0xFF3A2713),
      borderColor: Color(0xFF5E3F1E),
      iconColor: Color(0xFFF59E0B),
    ),
    PracticeModeTile(
      id: 'quiz',
      label: 'Trắc nghiệm',
      icon: Icons.quiz_rounded,
      bgColor: Color(0xFF3E1920),
      borderColor: Color(0xFF6B2834),
      iconColor: Color(0xFFF87171),
    ),
    PracticeModeTile(
      id: 'interview',
      label: 'Phỏng vấn',
      icon: Icons.record_voice_over_rounded,
      bgColor: Color(0xFF102E40),
      borderColor: Color(0xFF1B4D6B),
      iconColor: Color(0xFF38BDF8),
    ),
  ];

  static const defaultRow1 = [
    QuickScenarioChip(
      id: 'pronunciation',
      title: 'Hỏi đáp xin Visa',
      icon: Icons.badge_rounded,
      iconBg: Color(0xFF1D4ED8),
      iconColor: Colors.white,
    ),
    QuickScenarioChip(
      id: 'handwriting',
      title: 'Tập viết chữ Hán 进',
      icon: Icons.edit_rounded,
      iconBg: Color(0xFF6C5CE7),
      iconColor: Colors.white,
    ),
    QuickScenarioChip(
      id: 'documents',
      title: 'Kiểm tra hồ sơ',
      icon: Icons.description_rounded,
      iconBg: Color(0xFF374151),
      iconColor: Colors.white,
    ),
  ];

  static const defaultRow2 = [
    QuickScenarioChip(
      id: 'quiz',
      title: 'Đăng ký thi HSK',
      icon: Icons.assignment_rounded,
      iconBg: Color(0xFF4B3B2B),
      iconColor: Color(0xFFFBBF24),
    ),
    QuickScenarioChip(
      id: 'pronunciation',
      title: 'Luyện phát âm 进',
      icon: Icons.mic_rounded,
      iconBg: Color(0xFF5B21B6),
      iconColor: Colors.white,
    ),
    QuickScenarioChip(
      id: 'interview',
      title: 'Phỏng vấn xin việc',
      icon: Icons.work_rounded,
      iconBg: Color(0xFF4A2E2E),
      iconColor: Color(0xFFFCA5A5),
    ),
  ];

  static const defaultTopics = [
    PracticeTopicCardData(
      id: 'restaurant',
      sectionTitle: 'Đời sống',
      title: 'Nhà hàng & Ẩm thực',
      activityCountLabel: '3 hoạt động',
      imageAsset: 'assets/images/restaurant_lifestyle.png',
    ),
    PracticeTopicCardData(
      id: 'art',
      sectionTitle: 'Nghệ thuật',
      title: 'Bảo tàng & Văn hóa',
      activityCountLabel: '2 hoạt động',
      imageAsset: 'assets/images/practice_history_museum.png',
    ),
    PracticeTopicCardData(
      id: 'travel',
      sectionTitle: 'Du lịch',
      title: 'Biển & Khu nghỉ dưỡng',
      activityCountLabel: '2 hoạt động',
      imageAsset: 'assets/images/practice_beach.png',
    ),
  ];
}

class PracticeViewModel extends ChangeNotifier {
  final PracticeUiState _state = const PracticeUiState();
  PracticeUiState get state => _state;
}
