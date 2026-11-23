import '../entities/vocabulary_entry.dart';

abstract class VocabularyRepository {
  Future<List<VocabularyEntryEntity>> getWordOfDay();
  Future<List<VocabularyEntryEntity>> getHskDeck(int level);
  Future<List<VocabularyEntryEntity>> searchDictionary(String query);
}
