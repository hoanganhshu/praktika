import 'package:flutter/foundation.dart';
import '../models/proficiency_level_model.dart';

class ProficiencyViewModel extends ChangeNotifier {
  final List<ProficiencyLevel> _levels = const [
    ProficiencyLevel(
      id: 'hoan-toan-moi',
      title: 'Hoàn toàn mới',
      stage: ProficiencyStage.sprout1,
    ),
    ProficiencyLevel(
      id: 'moi-bat-dau',
      title: 'Mới bắt đầu',
      stage: ProficiencyStage.sprout2,
    ),
    ProficiencyLevel(
      id: 'so-trung-cap',
      title: 'Sơ trung cấp',
      stage: ProficiencyStage.sapling,
    ),
    ProficiencyLevel(
      id: 'trung-cap',
      title: 'Trung cấp',
      stage: ProficiencyStage.youngTree,
    ),
    ProficiencyLevel(
      id: 'trung-cap-tren',
      title: 'Trung cấp trên',
      stage: ProficiencyStage.fullTree,
    ),
    ProficiencyLevel(
      id: 'nang-cao',
      title: 'Nâng cao',
      stage: ProficiencyStage.matureTree,
    ),
    ProficiencyLevel(
      id: 'thanh-thao',
      title: 'Thành thạo',
      stage: ProficiencyStage.appleTree,
      isFeatured: true,
    ),
  ];

  String _selectedLevelId = 'so-trung-cap';

  List<ProficiencyLevel> get levels => _levels;
  String get selectedLevelId => _selectedLevelId;

  ProficiencyLevel get selectedLevel =>
      _levels.firstWhere((l) => l.id == _selectedLevelId, orElse: () => _levels[2]);

  void selectLevel(String id) {
    if (_selectedLevelId != id) {
      _selectedLevelId = id;
      notifyListeners();
    }
  }
}
