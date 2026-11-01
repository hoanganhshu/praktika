import 'package:flutter/foundation.dart';
import '../models/age_group_model.dart';

class AgeSelectionViewModel extends ChangeNotifier {
  final List<AgeGroup> _groups = const [
    AgeGroup(
      id: '18-24',
      title: 'Tuổi: 18–24',
      description: '18-24 tuổi',
    ),
    AgeGroup(
      id: '25-34',
      title: 'Tuổi: 25–34',
      description: '25-34 tuổi',
    ),
    AgeGroup(
      id: '35-44',
      title: 'Tuổi: 35–44',
      description: '35-44 tuổi',
    ),
    AgeGroup(
      id: '45+',
      title: 'Tuổi: 45+',
      description: '45+ tuổi',
    ),
  ];

  String _selectedGroupId = '18-24';

  List<AgeGroup> get groups => _groups;
  String get selectedGroupId => _selectedGroupId;

  AgeGroup get selectedGroup =>
      _groups.firstWhere((g) => g.id == _selectedGroupId, orElse: () => _groups.first);

  void selectAgeGroup(String id) {
    if (_selectedGroupId != id) {
      _selectedGroupId = id;
      notifyListeners();
    }
  }
}
