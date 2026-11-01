// lib/features/advanced_vocabulary_survey/models/advanced_vocab_model.dart
import 'advanced_vocab_item.dart';

/// Model tổng thể khảo sát từ vựng C1-C2 chuẩn thiết kế Stitch
class AdvancedVocabModel {
  final String title;
  final String subtitle;
  final List<AdvancedVocabItem> items;

  const AdvancedVocabModel({
    required this.title,
    required this.subtitle,
    required this.items,
  });

  /// 29 từ vựng tiếng Trung C1-C2 chuẩn thiết kế Stitch
  static const List<AdvancedVocabItem> defaultWords = [
    // Hàng 1
    AdvancedVocabItem(id: '1', hanzi: '沟', pinyin: 'Gōu'),
    AdvancedVocabItem(id: '2', hanzi: '拔', pinyin: 'Bá'),
    AdvancedVocabItem(id: '3', hanzi: '和睦', pinyin: 'Hémù'),
    AdvancedVocabItem(id: '4', hanzi: '徘徊', pinyin: 'Páihuái'),
    // Hàng 2
    AdvancedVocabItem(
      id: '5',
      hanzi: '裁员',
      pinyin: 'Cáiyuán',
      selectionType: AdvancedVocabSelectionType.purple,
    ),
    AdvancedVocabItem(id: '6', hanzi: '嘲笑', pinyin: 'Cháoxiào'),
    AdvancedVocabItem(id: '7', hanzi: '慌张', pinyin: 'Huāngzhāng'),
    // Hàng 3
    AdvancedVocabItem(id: '8', hanzi: '狼狈', pinyin: 'Lángbèi'),
    AdvancedVocabItem(id: '9', hanzi: '偷懒', pinyin: 'Tōulǎn'),
    AdvancedVocabItem(id: '10', hanzi: '深切', pinyin: 'Shēnqiè'),
    // Hàng 4
    AdvancedVocabItem(id: '11', hanzi: '露骨', pinyin: 'Lùgǔ'),
    AdvancedVocabItem(id: '12', hanzi: '贯彻', pinyin: 'Guànchè'),
    AdvancedVocabItem(id: '13', hanzi: '一味', pinyin: 'Yīwèi'),
    // Hàng 5
    AdvancedVocabItem(id: '14', hanzi: '果断', pinyin: 'Guǒduàn'),
    AdvancedVocabItem(
      id: '15',
      hanzi: '匮乏',
      pinyin: 'Kuìfá',
      selectionType: AdvancedVocabSelectionType.green,
    ),
    AdvancedVocabItem(id: '16', hanzi: '成立', pinyin: 'Chénglì'),
    // Hàng 6
    AdvancedVocabItem(id: '17', hanzi: '清爽', pinyin: 'Qīngshuǎng'),
    AdvancedVocabItem(id: '18', hanzi: '人质', pinyin: 'Rénzhì'),
    AdvancedVocabItem(id: '19', hanzi: '斡旋', pinyin: 'Wòxuán'),
    // Hàng 7
    AdvancedVocabItem(id: '20', hanzi: '衰退', pinyin: 'Shuāituì'),
    AdvancedVocabItem(id: '21', hanzi: '滴落', pinyin: 'Dīluò'),
    AdvancedVocabItem(id: '22', hanzi: '余地', pinyin: 'Yúdì'),
    AdvancedVocabItem(id: '23', hanzi: '疲惫', pinyin: 'Píbèi'),
    // Hàng 8
    AdvancedVocabItem(id: '24', hanzi: '油腻', pinyin: 'Yóunì'),
    AdvancedVocabItem(id: '25', hanzi: '蓄意', pinyin: 'Xùyì'),
    AdvancedVocabItem(id: '26', hanzi: '朴素', pinyin: 'Pǔsù'),
    // Hàng 9
    AdvancedVocabItem(id: '27', hanzi: '着手', pinyin: 'Zhuóshǒu'),
    AdvancedVocabItem(id: '28', hanzi: '特有', pinyin: 'Tèyǒu'),
    AdvancedVocabItem(id: '29', hanzi: '体贴', pinyin: 'Tǐtiē'),
  ];
}
