// lib/features/vocabulary_survey/models/vocabulary_item_model.dart
import 'package:flutter/foundation.dart';

/// Model biểu diễn một từ vựng tiếng Trung trong khảo sát (Hán tự + Pinyin)
class VocabularyItemModel {
  final String id;
  final String hanzi;
  final String pinyin;
  final bool isSelected;

  const VocabularyItemModel({
    required this.id,
    required this.hanzi,
    required this.pinyin,
    this.isSelected = false,
  });

  VocabularyItemModel copyWith({
    String? id,
    String? hanzi,
    String? pinyin,
    bool? isSelected,
  }) {
    return VocabularyItemModel(
      id: id ?? this.id,
      hanzi: hanzi ?? this.hanzi,
      pinyin: pinyin ?? this.pinyin,
      isSelected: isSelected ?? this.isSelected,
    );
  }

  factory VocabularyItemModel.fromJson(Map<String, dynamic> json) {
    return VocabularyItemModel(
      id: json['id']?.toString() ?? UniqueKey().toString(),
      hanzi: json['hanzi']?.toString() ??
          json['word']?.toString() ??
          json['text']?.toString() ??
          '',
      pinyin: json['pinyin']?.toString() ??
          json['reading']?.toString() ??
          json['pronunciation']?.toString() ??
          '',
      isSelected: json['isSelected'] == true || json['selected'] == true,
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'hanzi': hanzi,
    'pinyin': pinyin,
    'isSelected': isSelected,
  };
}
