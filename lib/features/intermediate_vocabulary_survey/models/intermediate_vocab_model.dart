// lib/features/intermediate_vocabulary_survey/models/intermediate_vocab_model.dart
import 'intermediate_vocab_item.dart';

/// Model tổng thể cho khảo sát từ vựng trình độ trung cấp B1-B2
class IntermediateVocabModel {
  final String title;
  final String subtitle;
  final List<IntermediateVocabItem> items;

  const IntermediateVocabModel({
    required this.title,
    required this.subtitle,
    required this.items,
  });

  /// 28 từ vựng tiếng Trung trung cấp chuẩn thiết kế Stitch
  static const List<IntermediateVocabItem> defaultWords = [
    // Hàng 1
    IntermediateVocabItem(id: '1', hanzi: '同事', pinyin: 'Tóngshì'),
    IntermediateVocabItem(id: '2', hanzi: '未来', pinyin: 'Wèilái', isSelected: true),
    IntermediateVocabItem(id: '3', hanzi: '饿', pinyin: 'È'),
    // Hàng 2
    IntermediateVocabItem(id: '4', hanzi: '酸', pinyin: 'Suān'),
    IntermediateVocabItem(id: '5', hanzi: '煮', pinyin: 'Zhǔ'),
    IntermediateVocabItem(id: '6', hanzi: '换衣服', pinyin: 'Huàn yīfu'),
    // Hàng 3
    IntermediateVocabItem(id: '7', hanzi: '速度', pinyin: 'Sùdù'),
    IntermediateVocabItem(id: '8', hanzi: '热闹', pinyin: 'Rènao'),
    // Hàng 4
    IntermediateVocabItem(id: '9', hanzi: '平均', pinyin: 'Píngjūn'),
    IntermediateVocabItem(id: '10', hanzi: '就业', pinyin: 'Jiùyè'),
    // Hàng 5
    IntermediateVocabItem(id: '11', hanzi: '管理', pinyin: 'Guǎnlǐ'),
    IntermediateVocabItem(id: '12', hanzi: '营养', pinyin: 'Yíngyǎng', isSelected: true),
    // Hàng 6
    IntermediateVocabItem(id: '13', hanzi: '孝顺', pinyin: 'Xiàoshùn'),
    IntermediateVocabItem(id: '14', hanzi: '积极', pinyin: 'Jījí'),
    // Hàng 7
    IntermediateVocabItem(id: '15', hanzi: '解决', pinyin: 'Jiějué'),
    IntermediateVocabItem(id: '16', hanzi: '炫耀', pinyin: 'Xuànyào'),
    // Hàng 8
    IntermediateVocabItem(id: '17', hanzi: '变质', pinyin: 'Biànzhì'),
    IntermediateVocabItem(id: '18', hanzi: '抚摸', pinyin: 'Fǔmō'),
    // Hàng 9
    IntermediateVocabItem(id: '19', hanzi: '睡眠不足', pinyin: 'Shuìmián bùzú'),
    IntermediateVocabItem(id: '20', hanzi: '确认', pinyin: 'Quèrèn'),
    // Hàng 10
    IntermediateVocabItem(id: '21', hanzi: '传染', pinyin: 'Chuánrǎn', isSelected: true),
    IntermediateVocabItem(id: '22', hanzi: '有效', pinyin: 'Yǒuxiào'),
    // Hàng 11
    IntermediateVocabItem(id: '23', hanzi: '忽视', pinyin: 'Hūshì'),
    IntermediateVocabItem(id: '24', hanzi: '雇用', pinyin: 'Gùyòng'),
    // Hàng 12
    IntermediateVocabItem(id: '25', hanzi: '赤字', pinyin: 'Chìzì'),
    IntermediateVocabItem(id: '26', hanzi: '发电站', pinyin: 'Fādiànzhàn'),
    // Hàng 13
    IntermediateVocabItem(id: '27', hanzi: '仅仅', pinyin: 'Jǐnjǐn'),
    IntermediateVocabItem(id: '28', hanzi: '大幅', pinyin: 'Dàfú', isSelected: true),
  ];
}
