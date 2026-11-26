import 'package:flutter/foundation.dart';

import '../../core/avatar/avatar_model_cache.dart';

class TutorData {
  const TutorData({
    required this.id,
    required this.name,
    required this.accent,
    required this.image,
    this.isNew = false,
    this.isUnlocked = true,
  });

  final String id;
  final String name;
  final String accent;
  final String image;
  final bool isNew;
  final bool isUnlocked;
}

abstract final class Tutors {
  static const leo = TutorData(
    id: 'leo',
    name: 'Leo',
    accent: 'Standard',
    image: 'assets/images/tutor_leo.png',
    isUnlocked: true,
  );

  static const skye = TutorData(
    id: 'skye',
    name: 'Skye',
    accent: 'American',
    image: 'assets/images/tutor_skye.png',
    isUnlocked: false,
  );

  static const raven = TutorData(
    id: 'raven',
    name: 'Raven',
    accent: 'American',
    image: 'assets/images/tutor_raven.png',
    isNew: true,
    isUnlocked: false,
  );

  static const noah = TutorData(
    id: 'noah',
    name: 'Noah',
    accent: 'American',
    image: 'assets/images/tutor_noah.png',
    isNew: true,
    isUnlocked: false,
  );

  static const susan = TutorData(
    id: 'susan',
    name: 'Susan',
    accent: 'American',
    image: 'assets/images/tutor_susan.png',
    isUnlocked: false,
  );

  static const alisha = TutorData(
    id: 'alisha',
    name: 'Alisha',
    accent: 'American',
    image: 'assets/images/tutor_alisha.png',
    isUnlocked: false,
  );

  static const all = [leo];

  static List<TutorData> get unlocked => all;

  static TutorData byId(String id) => leo;
}

class TutorSelectionUiState {
  const TutorSelectionUiState({
    required this.selectedTutorId,
    this.tutors = Tutors.all,
    this.downloadProgress,
    this.downloadError,
    this.isPreparing = false,
  });

  final String selectedTutorId;
  final List<TutorData> tutors;
  final AvatarDownloadProgress? downloadProgress;
  final String? downloadError;
  final bool isPreparing;

  TutorSelectionUiState copyWith({
    String? selectedTutorId,
    AvatarDownloadProgress? downloadProgress,
    String? downloadError,
    bool? isPreparing,
    bool clearDownload = false,
  }) =>
      TutorSelectionUiState(
        selectedTutorId: selectedTutorId ?? this.selectedTutorId,
        tutors: tutors,
        downloadProgress: clearDownload
            ? null
            : (downloadProgress ?? this.downloadProgress),
        downloadError: clearDownload ? null : (downloadError ?? this.downloadError),
        isPreparing: isPreparing ?? this.isPreparing,
      );
}

class TutorSelectionViewModel extends ChangeNotifier {
  TutorSelectionViewModel({String initialTutor = 'leo', AvatarModelCache? cache})
    : _cache = cache ?? AvatarModelCache(),
      _state = TutorSelectionUiState(selectedTutorId: initialTutor),
      selectedTutorNotifier = ValueNotifier(initialTutor);

  final AvatarModelCache _cache;
  final ValueNotifier<String> selectedTutorNotifier;
  TutorSelectionUiState _state;
  TutorSelectionUiState get state => _state;

  void selectTutor(String id) {
    final tutor = Tutors.byId(id);
    if (!tutor.isUnlocked) return;
    if (_state.selectedTutorId == id) return;
    _state = _state.copyWith(selectedTutorId: id, clearDownload: true);
    selectedTutorNotifier.value = id;
    // Models are a conversation runtime dependency, not a tutor-picker dependency.
  }

  @override
  void dispose() {
    selectedTutorNotifier.dispose();
    super.dispose();
  }

  Future<bool> prepareSelectedTutor() async {
    final tutor = Tutors.byId(_state.selectedTutorId);
    if (!tutor.isUnlocked) return false;
    if (_state.isPreparing) return false;
    _state = _state.copyWith(isPreparing: true, clearDownload: true);
    notifyListeners();
    try {
      final files = await _cache.ensureReady(
        tutor.id,
        onProgress: (progress) {
          _state = _state.copyWith(downloadProgress: progress, isPreparing: true);
          notifyListeners();
        },
      );
      _state = _state.copyWith(
        downloadProgress: const AvatarDownloadProgress(
          completedBytes: 1,
          totalBytes: 1,
          label: 'Đang kiểm tra model phù hợp với thiết bị',
        ),
        isPreparing: true,
      );
      notifyListeners();
      await _cache.selectForDevice(tutor.id, files);
      _state = _state.copyWith(isPreparing: false);
      notifyListeners();
      return true;
    } catch (error) {
      _state = _state.copyWith(
        isPreparing: false,
        downloadError: error.toString().replaceFirst('Exception: ', ''),
      );
      notifyListeners();
      return false;
    }
  }
}
