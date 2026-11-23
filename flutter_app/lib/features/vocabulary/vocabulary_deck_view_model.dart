import 'package:flutter/foundation.dart';

import 'hsk1_local_data.dart';

class DeckWordCard {
  const DeckWordCard({
    required this.id,
    required this.word,
    required this.pinyin,
    required this.meaning,
    this.isBookmarked = false,
  });
  final String id;
  final String word;
  final String pinyin;
  final String meaning;
  final bool isBookmarked;
  DeckWordCard copyWith({bool? isBookmarked}) => DeckWordCard(
    id: id,
    word: word,
    pinyin: pinyin,
    meaning: meaning,
    isBookmarked: isBookmarked ?? this.isBookmarked,
  );
}

class VocabularyDeckUiState {
  const VocabularyDeckUiState({
    this.deckId = '',
    this.title = 'Tập thẻ',
    this.emoji = '🀄',
    this.notStudied = 0,
    this.learning = 0,
    this.mastered = 0,
    this.isAddedToCollections = false,
    this.cards = const [],
    this.isLoading = true,
    this.error,
  });
  final String deckId;
  final String title;
  final String emoji;
  final int notStudied;
  final int learning;
  final int mastered;
  final bool isAddedToCollections;
  final List<DeckWordCard> cards;
  final bool isLoading;
  final String? error;
  VocabularyDeckUiState copyWith({
    String? title,
    String? emoji,
    int? notStudied,
    bool? isAddedToCollections,
    List<DeckWordCard>? cards,
    bool? isLoading,
    String? error,
    bool clearError = false,
  }) => VocabularyDeckUiState(
    deckId: deckId,
    title: title ?? this.title,
    emoji: emoji ?? this.emoji,
    notStudied: notStudied ?? this.notStudied,
    learning: learning,
    mastered: mastered,
    isAddedToCollections: isAddedToCollections ?? this.isAddedToCollections,
    cards: cards ?? this.cards,
    isLoading: isLoading ?? this.isLoading,
    error: clearError ? null : error ?? this.error,
  );
}

/// Temporary offline deck source used while the backend is unavailable.
class VocabularyDeckViewModel extends ChangeNotifier {
  VocabularyDeckViewModel({required String deckId})
    : _deckKey = deckId,
      _state = VocabularyDeckUiState(deckId: deckId) {
    load();
  }
  final String _deckKey;
  VocabularyDeckUiState _state;
  VocabularyDeckUiState get state => _state;

  Future<void> load() async {
    _state = _state.copyWith(isLoading: true, clearError: true);
    notifyListeners();
    final localDeck = Hsk1LocalData.decks.where((deck) => deck.key == _deckKey);
    final words = Hsk1LocalData.wordsFor(_deckKey);
    final cards = words
        .map(
          (word) => DeckWordCard(
            id: '${word.id}',
            word: word.word,
            pinyin: word.pinyin,
            meaning: word.meaning,
          ),
        )
        .toList(growable: false);
    _state = _state.copyWith(
      title: localDeck.isEmpty ? 'Tập thẻ' : localDeck.first.title,
      notStudied: cards.length,
      cards: cards,
      isLoading: false,
      clearError: true,
    );
    notifyListeners();
  }

  void toggleBookmark(String id) {
    _state = _state.copyWith(
      cards: _state.cards
          .map(
            (card) => card.id == id
                ? card.copyWith(isBookmarked: !card.isBookmarked)
                : card,
          )
          .toList(),
    );
    notifyListeners();
  }

  void toggleCollection() {
    _state = _state.copyWith(
      isAddedToCollections: !_state.isAddedToCollections,
    );
    notifyListeners();
  }
}
