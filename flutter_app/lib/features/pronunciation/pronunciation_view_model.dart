import 'dart:async';

import 'package:flutter/foundation.dart';

class PronunciationWord {
  const PronunciationWord({
    required this.word,
    required this.pinyin,
    required this.meaning,
  });

  final String word;
  final String pinyin;
  final String meaning;
}

class CommunityLearner {
  const CommunityLearner({
    required this.name,
    required this.score,
    required this.isGoldAvatar,
  });

  final String name;
  final String score;
  final bool isGoldAvatar;
}

class PronunciationUiState {
  const PronunciationUiState({
    this.motto = 'Có công mài sắt, có ngày nên kim',
    this.words = defaultWords,
    this.currentIndex = 0,
    this.isPlayingNormal = false,
    this.isPlayingSlow = false,
    this.isRecording = false,
    this.lastScore,
    this.learners = defaultLearners,
  });

  final String motto;
  final List<PronunciationWord> words;
  final int currentIndex;
  final bool isPlayingNormal;
  final bool isPlayingSlow;
  final bool isRecording;
  final double? lastScore;
  final List<CommunityLearner> learners;

  PronunciationWord get currentWord => words[currentIndex];

  static const defaultWords = [
    PronunciationWord(
      word: '进',
      pinyin: 'jìn',
      meaning: 'tiến; tiến lên; tiến vào',
    ),
    PronunciationWord(
      word: '出',
      pinyin: 'chū',
      meaning: 'ra; đi ra; xuất hiện',
    ),
    PronunciationWord(word: '来', pinyin: 'lái', meaning: 'đến; tới'),
    PronunciationWord(word: '去', pinyin: 'qù', meaning: 'đi; rời đi'),
    PronunciationWord(word: '好', pinyin: 'hǎo', meaning: 'tốt; khỏe; hay'),
  ];

  static const defaultLearners = [
    CommunityLearner(name: 'Net Nguy...', score: '100.0', isGoldAvatar: true),
    CommunityLearner(name: 'diepngoc...', score: '100.0', isGoldAvatar: false),
    CommunityLearner(name: 'Minh Anh', score: '98.5', isGoldAvatar: false),
  ];

  PronunciationUiState copyWith({
    int? currentIndex,
    bool? isPlayingNormal,
    bool? isPlayingSlow,
    bool? isRecording,
    double? lastScore,
    bool clearScore = false,
  }) => PronunciationUiState(
    motto: motto,
    words: words,
    currentIndex: currentIndex ?? this.currentIndex,
    isPlayingNormal: isPlayingNormal ?? this.isPlayingNormal,
    isPlayingSlow: isPlayingSlow ?? this.isPlayingSlow,
    isRecording: isRecording ?? this.isRecording,
    lastScore: clearScore ? null : (lastScore ?? this.lastScore),
    learners: learners,
  );
}

class PronunciationViewModel extends ChangeNotifier {
  PronunciationUiState _state = const PronunciationUiState();
  PronunciationUiState get state => _state;

  Timer? _audioTimer;

  void nextWord() {
    final next = (_state.currentIndex + 1) % _state.words.length;
    _state = _state.copyWith(currentIndex: next, clearScore: true);
    notifyListeners();
  }

  void previousWord() {
    final prev =
        (_state.currentIndex - 1 + _state.words.length) % _state.words.length;
    _state = _state.copyWith(currentIndex: prev, clearScore: true);
    notifyListeners();
  }

  void playNormalAudio() {
    _audioTimer?.cancel();
    _state = _state.copyWith(isPlayingNormal: true, isPlayingSlow: false);
    notifyListeners();
    _audioTimer = Timer(const Duration(milliseconds: 900), () {
      _state = _state.copyWith(isPlayingNormal: false);
      notifyListeners();
    });
  }

  void playSlowAudio() {
    _audioTimer?.cancel();
    _state = _state.copyWith(isPlayingNormal: false, isPlayingSlow: true);
    notifyListeners();
    _audioTimer = Timer(const Duration(milliseconds: 1300), () {
      _state = _state.copyWith(isPlayingSlow: false);
      notifyListeners();
    });
  }

  void toggleRecording() {
    if (_state.isRecording) {
      _state = _state.copyWith(isRecording: false, lastScore: 100.0);
    } else {
      _state = _state.copyWith(isRecording: true, clearScore: true);
    }
    notifyListeners();
  }

  @override
  void dispose() {
    _audioTimer?.cancel();
    super.dispose();
  }
}
