import 'package:flutter/foundation.dart';
import '../../core/usecases/usecase.dart';
import '../../domain/entities/tutor_profile.dart';
import '../../domain/usecases/get_tutors_usecase.dart';

class TutorProvider extends ChangeNotifier {
  TutorProvider({required this.getTutorsUseCase}) {
    loadTutors();
  }

  final GetTutorsUseCase getTutorsUseCase;
  List<TutorProfileEntity> _tutors = [];
  String _selectedTutorId = 'leo';
  bool _isLoading = false;

  List<TutorProfileEntity> get tutors => _tutors;
  String get selectedTutorId => _selectedTutorId;
  bool get isLoading => _isLoading;

  TutorProfileEntity? get selectedTutor {
    try {
      return _tutors.firstWhere((t) => t.id == _selectedTutorId);
    } catch (_) {
      return _tutors.isNotEmpty ? _tutors.first : null;
    }
  }

  Future<void> loadTutors() async {
    _isLoading = true;
    notifyListeners();
    try {
      _tutors = await getTutorsUseCase(const NoParams());
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  void selectTutor(String id) {
    _selectedTutorId = id;
    notifyListeners();
  }
}
