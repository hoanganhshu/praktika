// lib/features/intermediate_vocabulary_survey/models/intermediate_vocab_item.dart
import 'package:flutter/foundation.dart';

/// Model biểu diễn một từ vựng tiếng Trung trình độ trung cấp B1-B2
class IntermediateVocabItem {
  final String id;
  final String hanzi;
  final String pinyin;
  final bool isSelected;

  const IntermediateVocabItem({
    required this.id,
    required this.hanzi,
    required this.pinyin,
    this.isSelected = false,
  });

  /// Chuỗi hiển thị kết hợp Hán tự và Pinyin, ví dụ: "未来 (Wèilái)"
  String get displayText => '$hanzi ($pinyin)';

  IntermediateVocabItem copyWith({
    String? id,
    String? hanzi,
    String? pinyin,
    bool? isSelected,
  }) {
    return IntermediateVocabItem(
      id: id ?? this.id,
      hanzi: hanzi ?? this.hanzi,
      pinyin: pinyin ?? this.pinyin,
      isSelected: isSelected ?? this.isSelected,
    );
  }

  factory IntermediateVocabItem.fromJson(Map<String, dynamic> json) {
    return IntermediateVocabItem(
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
