import 'package:flutter/foundation.dart';
import '../models/gender_model.dart';

class GenderViewModel extends ChangeNotifier {
  final List<GenderOption> _options = const [
    GenderOption(
      id: 'male',
      title: 'Nam',
      subtitle: 'Anh / Bạn nam',
      type: GenderType.male,
      emoji: '👱‍♂️',
    ),
    GenderOption(
      id: 'female',
      title: 'Nữ',
      subtitle: 'Chị / Bạn nữ',
      type: GenderType.female,
      emoji: '👱‍♀️',
    ),
    GenderOption(
      id: 'other',
      title: 'Không muốn nói',
      subtitle: 'Giữ riêng tư',
      type: GenderType.other,
      emoji: '🤔',
    ),
  ];

  String _selectedGenderId = 'male';

  List<GenderOption> get options => _options;
  String get selectedGenderId => _selectedGenderId;

  GenderOption get selectedOption =>
      _options.firstWhere((o) => o.id == _selectedGenderId, orElse: () => _options.first);

  void selectGender(String id) {
    if (_selectedGenderId != id) {
      _selectedGenderId = id;
      notifyListeners();
    }
  }
}
