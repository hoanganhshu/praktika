// lib/features/dictionary/models/dictionary_model.dart

/// Dữ liệu 'Từ của ngày' (Word Of The Day)
class WordOfTheDay {
  final String word;
  final String categoryTitle;
  final String watermarkLetter;

  const WordOfTheDay({
    required this.word,
    this.categoryTitle = 'Từ của ngày',
    this.watermarkLetter = '文',
  });
}

/// Trạng thái tổng thể của màn hình Từ điển
class DictionaryState {
  final WordOfTheDay wordOfTheDay;
  final bool isEmpty;
  final int selectedNavIndex;

  const DictionaryState({
    this.wordOfTheDay = const WordOfTheDay(word: 'cook'),
    this.isEmpty = true,
    this.selectedNavIndex = 2, // Mặc định chọn tab "Từ điển" (index 2)
  });

  DictionaryState copyWith({
    WordOfTheDay? wordOfTheDay,
    bool? isEmpty,
    int? selectedNavIndex,
  }) {
    return DictionaryState(
      wordOfTheDay: wordOfTheDay ?? this.wordOfTheDay,
      isEmpty: isEmpty ?? this.isEmpty,
      selectedNavIndex: selectedNavIndex ?? this.selectedNavIndex,
    );
  }
}
