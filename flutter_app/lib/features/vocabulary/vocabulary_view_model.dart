import 'package:flutter/foundation.dart';

import 'hsk1_local_data.dart';

class ExploreDeckSummary {
  const ExploreDeckSummary({
    required this.id,
    required this.emoji,
    required this.title,
    required this.cardCount,
    required this.levelBadge,
    this.isAdded = false,
  });
  final String id;
  final String emoji;
  final String title;
  final int cardCount;
  final String levelBadge;
  final bool isAdded;
  ExploreDeckSummary copyWith({bool? isAdded}) => ExploreDeckSummary(
    id: id,
    emoji: emoji,
    title: title,
    cardCount: cardCount,
    levelBadge: levelBadge,
    isAdded: isAdded ?? this.isAdded,
  );
}

class VocabularyUiState {
  const VocabularyUiState({
    this.wordOfDay = '',
    this.wordOfDayPinyin = '',
    this.wordOfDayMeaning = '',
    this.cardsForToday = 0,
    this.notStudied = 0,
    this.learning = 0,
    this.mastered = 0,
    this.exploreDecks = const [],
    this.isLoading = true,
    this.error,
  });
  final String wordOfDay;
  final String wordOfDayPinyin;
  final String wordOfDayMeaning;
  final int cardsForToday;
  final int notStudied;
  final int learning;
  final int mastered;
  final List<ExploreDeckSummary> exploreDecks;
  final bool isLoading;
  final String? error;
  VocabularyUiState copyWith({
    String? wordOfDay,
    String? wordOfDayPinyin,
    String? wordOfDayMeaning,
    int? cardsForToday,
    int? notStudied,
    int? learning,
    int? mastered,
    List<ExploreDeckSummary>? exploreDecks,
    bool? isLoading,
    String? error,
    bool clearError = false,
  }) => VocabularyUiState(
    wordOfDay: wordOfDay ?? this.wordOfDay,
    wordOfDayPinyin: wordOfDayPinyin ?? this.wordOfDayPinyin,
    wordOfDayMeaning: wordOfDayMeaning ?? this.wordOfDayMeaning,
    cardsForToday: cardsForToday ?? this.cardsForToday,
    notStudied: notStudied ?? this.notStudied,
    learning: learning ?? this.learning,
    mastered: mastered ?? this.mastered,
    exploreDecks: exploreDecks ?? this.exploreDecks,
    isLoading: isLoading ?? this.isLoading,
    error: clearError ? null : error ?? this.error,
  );
}

/// Temporary offline catalogue used while the backend is unavailable.
class VocabularyViewModel extends ChangeNotifier {
  VocabularyUiState _state = const VocabularyUiState();
  VocabularyUiState get state => _state;

  Future<void> load() async {
    _state = _state.copyWith(isLoading: true, clearError: true);
    notifyListeners();
    final words = Hsk1LocalData.words;
    final dayIndex =
        DateTime.now().difference(DateTime(2024)).inDays.abs() % words.length;
    final word = words[dayIndex];
    final decks = Hsk1LocalData.decks
        .map(
          (deck) => ExploreDeckSummary(
            id: deck.key,
            emoji: deck.emoji,
            title: deck.title,
            cardCount: Hsk1LocalData.wordsFor(deck.key).length,
            levelBadge: 'HSK 1',
          ),
        )
        .toList(growable: false);
    _state = _state.copyWith(
      wordOfDay: word.word,
      wordOfDayPinyin: word.pinyin,
      wordOfDayMeaning: word.meaning,
      cardsForToday: words.length,
      notStudied: words.length,
      learning: 0,
      mastered: 0,
      exploreDecks: decks,
      isLoading: false,
      clearError: true,
    );
    notifyListeners();
  }

  void toggleDeckAdded(String deckId) {
    _state = _state.copyWith(
      exploreDecks: _state.exploreDecks
          .map(
            (deck) => deck.id == deckId
                ? deck.copyWith(isAdded: !deck.isAdded)
                : deck,
          )
          .toList(),
    );
    notifyListeners();
  }
}
