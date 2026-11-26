import 'dart:async';

import 'package:flutter/foundation.dart';

class FlashcardEntry {
  const FlashcardEntry({
    required this.id,
    required this.word,
    required this.ipa,
    required this.pinyin,
    required this.meaning,
    required this.example,
    this.isBookmarked = false,
  });

  final String id;
  final String word;
  final String ipa;
  final String pinyin;
  final String meaning;
  final String example;
  final bool isBookmarked;

  FlashcardEntry copyWith({bool? isBookmarked}) => FlashcardEntry(
    id: id,
    word: word,
    ipa: ipa,
    pinyin: pinyin,
    meaning: meaning,
    example: example,
    isBookmarked: isBookmarked ?? this.isBookmarked,
  );
}

class TodayFlashcardUiState {
  const TodayFlashcardUiState({
    this.cards = defaultCards,
    this.currentIndex = 0,
    this.isFlipped = false,
    this.isPlayingAudio = false,
  });

  final List<FlashcardEntry> cards;
  final int currentIndex;
  final bool isFlipped;
  final bool isPlayingAudio;

  FlashcardEntry get currentCard => cards[currentIndex];
  int get cardsLeft => (cards.length - currentIndex - 1).clamp(0, cards.length);
  bool get canUndo => currentIndex > 0;

  static const defaultCards = [
    FlashcardEntry(
      id: 'fc_1',
      word: '觉得',
      ipa: '/tɕyɛ̌ tɤ/',
      pinyin: 'jué de',
      meaning: 'cảm thấy; cho rằng',
      example: '我觉得今天天气很好。',
    ),
    FlashcardEntry(
      id: 'fc_2',
      word: '汽车',
      ipa: '/tɕʰî tʂʰɤ́/',
      pinyin: 'qì chē',
      meaning: 'xe ô tô',
      example: '这是一辆新汽车。',
    ),
    FlashcardEntry(
      id: 'fc_3',
      word: '火车站',
      ipa: '/xwò tʂʰɤ́ tʂân/',
      pinyin: 'huǒ chē zhàn',
      meaning: 'ga tàu; nhà ga',
      example: '我们去火车站接朋友。',
    ),
    FlashcardEntry(
      id: 'fc_4',
      word: '锻炼',
      ipa: '/twân ljɛ̂n/',
      pinyin: 'duàn liàn',
      meaning: 'tập luyện; rèn luyện',
      example: '我每天早上锻炼身体。',
    ),
  ];

  TodayFlashcardUiState copyWith({
    List<FlashcardEntry>? cards,
    int? currentIndex,
    bool? isFlipped,
    bool? isPlayingAudio,
  }) => TodayFlashcardUiState(
    cards: cards ?? this.cards,
    currentIndex: currentIndex ?? this.currentIndex,
    isFlipped: isFlipped ?? this.isFlipped,
    isPlayingAudio: isPlayingAudio ?? this.isPlayingAudio,
  );
}

class TodayFlashcardViewModel extends ChangeNotifier {
  TodayFlashcardUiState _state = const TodayFlashcardUiState();
  TodayFlashcardUiState get state => _state;

  Timer? _audioTimer;

  void flipCard() {
    _state = _state.copyWith(isFlipped: !_state.isFlipped);
    notifyListeners();
  }

  void toggleBookmark() {
    final idx = _state.currentIndex;
    final updated = List<FlashcardEntry>.from(_state.cards);
    updated[idx] = updated[idx].copyWith(
      isBookmarked: !updated[idx].isBookmarked,
    );
    _state = _state.copyWith(cards: updated);
    notifyListeners();
  }

  void nextCard() {
    final next = (_state.currentIndex + 1) % _state.cards.length;
    _state = _state.copyWith(currentIndex: next, isFlipped: false);
    notifyListeners();
  }

  void undo() {
    if (!_state.canUndo) return;
    _state = _state.copyWith(
      currentIndex: _state.currentIndex - 1,
      isFlipped: false,
    );
    notifyListeners();
  }

  void playAudio() {
    _audioTimer?.cancel();
    _state = _state.copyWith(isPlayingAudio: true);
    notifyListeners();
    _audioTimer = Timer(const Duration(milliseconds: 900), () {
      _state = _state.copyWith(isPlayingAudio: false);
      notifyListeners();
    });
  }

  @override
  void dispose() {
    _audioTimer?.cancel();
    super.dispose();
  }
}
