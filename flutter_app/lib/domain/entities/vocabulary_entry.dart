class VocabularyEntryEntity {
  const VocabularyEntryEntity({
    required this.hanzi,
    required this.pinyin,
    required this.meaning,
    this.level = 'HSK 1',
    this.audioUrl,
    this.exampleSentence,
    this.exampleTranslation,
  });

  final String hanzi;
  final String pinyin;
  final String meaning;
  final String level;
  final String? audioUrl;
  final String? exampleSentence;
  final String? exampleTranslation;
}
