import '../../domain/entities/vocabulary_entry.dart';
import '../../domain/repositories/vocabulary_repository.dart';

class VocabularyRepositoryImpl implements VocabularyRepository {
  @override
  Future<List<VocabularyEntryEntity>> getWordOfDay() async {
    return const [
      VocabularyEntryEntity(
        hanzi: '梦想',
        pinyin: 'mèngxiǎng',
        meaning: 'Ước mơ, hoài bão',
        level: 'HSK 3',
        exampleSentence: '每个人都有自己的梦想。',
        exampleTranslation: 'Mỗi người đều có ước mơ của riêng mình.',
      ),
      VocabularyEntryEntity(
        hanzi: '坚持',
        pinyin: 'jiānchí',
        meaning: 'Kiên trì, bền bỉ',
        level: 'HSK 3',
        exampleSentence: '只要坚持，就一定会成功。',
        exampleTranslation: 'Chỉ cần kiên trì, nhất định sẽ thành công.',
      ),
    ];
  }

  @override
  Future<List<VocabularyEntryEntity>> getHskDeck(int level) async {
    return const [
      VocabularyEntryEntity(hanzi: '水', pinyin: 'shuǐ', meaning: 'Nước', level: 'HSK 1'),
      VocabularyEntryEntity(hanzi: '吃', pinyin: 'chī', meaning: 'Ăn', level: 'HSK 1'),
      VocabularyEntryEntity(hanzi: '喝', pinyin: 'hē', meaning: 'Uống', level: 'HSK 1'),
      VocabularyEntryEntity(hanzi: '朋友', pinyin: 'péngyou', meaning: 'Bạn bè', level: 'HSK 1'),
      VocabularyEntryEntity(hanzi: '同事', pinyin: 'tóngshì', meaning: 'Đồng nghiệp', level: 'HSK 3'),
    ];
  }

  @override
  Future<List<VocabularyEntryEntity>> searchDictionary(String query) async {
    final all = await getHskDeck(1);
    if (query.isEmpty) return all;
    return all.where((e) =>
      e.hanzi.contains(query) ||
      e.pinyin.toLowerCase().contains(query.toLowerCase()) ||
      e.meaning.toLowerCase().contains(query.toLowerCase())
    ).toList();
  }
}
