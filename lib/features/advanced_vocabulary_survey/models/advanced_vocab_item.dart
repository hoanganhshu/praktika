// lib/features/advanced_vocabulary_survey/models/advanced_vocab_item.dart
import 'package:flutter/foundation.dart';

enum AdvancedVocabSelectionType {
  none,
  purple, // Kiểu chọn màu tím (như '裁员')
  green,  // Kiểu chọn màu xanh ngọc (như '匮乏')
}

/// Model biểu diễn từ vựng trình độ nâng cao C1-C2
class AdvancedVocabItem {
  final String id;
  final String hanzi;
  final String pinyin;
  final AdvancedVocabSelectionType selectionType;

  const AdvancedVocabItem({
    required this.id,
    required this.hanzi,
    required this.pinyin,
    this.selectionType = AdvancedVocabSelectionType.none,
  });

  bool get isSelected => selectionType != AdvancedVocabSelectionType.none;

  /// Chuỗi hiển thị kết hợp Hán tự và Pinyin, ví dụ: "沟通 (Gōutōng)"
  String get displayText => '$hanzi ($pinyin)';

  AdvancedVocabItem copyWith({
    String? id,
    String? hanzi,
    String? pinyin,
    AdvancedVocabSelectionType? selectionType,
  }) {
    return AdvancedVocabItem(
      id: id ?? this.id,
      hanzi: hanzi ?? this.hanzi,
      pinyin: pinyin ?? this.pinyin,
      selectionType: selectionType ?? this.selectionType,
    );
  }

  factory AdvancedVocabItem.fromJson(Map<String, dynamic> json) {
    AdvancedVocabSelectionType type = AdvancedVocabSelectionType.none;
    final rawType = json['selectionType']?.toString().toLowerCase();
    if (rawType == 'purple' || json['isPurple'] == true) {
      type = AdvancedVocabSelectionType.purple;
    } else if (rawType == 'green' || json['isGreen'] == true) {
      type = AdvancedVocabSelectionType.green;
    } else if (json['isSelected'] == true || json['selected'] == true) {
      type = AdvancedVocabSelectionType.purple;
    }

    return AdvancedVocabItem(
      id: json['id']?.toString() ?? UniqueKey().toString(),
      hanzi: json['hanzi']?.toString() ??
          json['word']?.toString() ??
          json['text']?.toString() ??
          '',
      pinyin: json['pinyin']?.toString() ??
          json['reading']?.toString() ??
          json['pronunciation']?.toString() ??
          '',
      selectionType: type,
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'hanzi': hanzi,
    'pinyin': pinyin,
    'selectionType': selectionType.name,
  };
}
