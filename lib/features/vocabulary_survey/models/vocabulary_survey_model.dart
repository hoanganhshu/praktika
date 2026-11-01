// lib/features/vocabulary_survey/models/vocabulary_survey_model.dart
import 'vocabulary_item_model.dart';

/// Model chứa dữ liệu tổng thể của màn hình khảo sát từ vựng
class VocabularySurveyModel {
  final String title;
  final String subtitle;
  final List<VocabularyItemModel> items;

  const VocabularySurveyModel({
    required this.title,
    required this.subtitle,
    required this.items,
  });

  /// Danh sách 30 từ vựng tiếng Trung chuẩn thiết kế Stitch
  static const List<VocabularyItemModel> defaultWords = [
    VocabularyItemModel(id: '1', hanzi: '水', pinyin: '(Shuǐ)', isSelected: true),
    VocabularyItemModel(id: '2', hanzi: '朋友', pinyin: '(Péngyou)'),
    VocabularyItemModel(id: '3', hanzi: '年', pinyin: '(Nián)'),
    VocabularyItemModel(id: '4', hanzi: '吃', pinyin: '(Chī)'),
    VocabularyItemModel(id: '5', hanzi: '便宜', pinyin: '(Piányi)'),
    VocabularyItemModel(id: '6', hanzi: '白色', pinyin: '(Báisè)'),
    VocabularyItemModel(id: '7', hanzi: '路', pinyin: '(Lù)'),
    VocabularyItemModel(id: '8', hanzi: '车', pinyin: '(Chē)'),
    VocabularyItemModel(id: '9', hanzi: '喝', pinyin: '(Hē)'),
    VocabularyItemModel(id: '10', hanzi: '早上', pinyin: '(Zǎoshang)'),
    VocabularyItemModel(id: '11', hanzi: '医生', pinyin: '(Yīshēng)'),
    VocabularyItemModel(id: '12', hanzi: '睡觉', pinyin: '(Shuìjiào)'),
    VocabularyItemModel(id: '13', hanzi: '大', pinyin: '(Dà)'),
    VocabularyItemModel(id: '14', hanzi: '家人', pinyin: '(Jiārén)'),
    VocabularyItemModel(id: '15', hanzi: '猫', pinyin: '(Māo)'),
    VocabularyItemModel(id: '16', hanzi: '孩子', pinyin: '(Háizi)'),
    VocabularyItemModel(id: '17', hanzi: '晚上', pinyin: '(Wǎnshang)'),
    VocabularyItemModel(id: '18', hanzi: '快', pinyin: '(Kuài)'),
    VocabularyItemModel(id: '19', hanzi: '雨', pinyin: '(Yǔ)'),
    VocabularyItemModel(id: '20', hanzi: '工作', pinyin: '(Gōngzuò)'),
    VocabularyItemModel(id: '21', hanzi: '红色', pinyin: '(Hóngsè)'),
    VocabularyItemModel(id: '22', hanzi: '小', pinyin: '(Xiǎo)'),
    VocabularyItemModel(id: '23', hanzi: '去', pinyin: '(Qù)'),
    VocabularyItemModel(id: '24', hanzi: '书', pinyin: '(Shū)'),
    VocabularyItemModel(id: '25', hanzi: '手', pinyin: '(Shǒu)'),
    VocabularyItemModel(id: '26', hanzi: '妈妈', pinyin: '(Māma)'),
    VocabularyItemModel(id: '27', hanzi: '电视', pinyin: '(Diànshì)'),
    VocabularyItemModel(id: '28', hanzi: '每天', pinyin: '(Měitiān)'),
    VocabularyItemModel(id: '29', hanzi: '漂亮', pinyin: '(Piàoliang)'),
    VocabularyItemModel(id: '30', hanzi: '穿', pinyin: '(Chuān)'),
  ];
}
