// lib/features/practice/models/practice_model.dart
import 'dart:typed_data';
import 'package:flutter/material.dart';

/// Danh mục hình thức luyện tập cốt lõi (4 Core Practice Modalities)
class PracticeModality {
  final String id;
  final String title;
  final Widget iconWidget;
  final Color backgroundColor;
  final Color borderColor;

  const PracticeModality({
    required this.id,
    required this.title,
    required this.iconWidget,
    required this.backgroundColor,
    required this.borderColor,
  });
}

/// Tình huống nhanh (Quick Scenario)
class QuickScenario {
  final String id;
  final String title;
  final Widget iconWidget;

  const QuickScenario({
    required this.id,
    required this.title,
    required this.iconWidget,
  });
}

/// Chủ đề luyện tập (Topic Card)
class TopicCardItem {
  final String id;
  final String category;
  final String title;
  final int activityCount;
  final String? imageAsset;
  final Uint8List? imageBytes;
  final bool isTeaserOnly;

  const TopicCardItem({
    required this.id,
    required this.category,
    required this.title,
    this.activityCount = 0,
    this.imageAsset,
    this.imageBytes,
    this.isTeaserOnly = false,
  });

  TopicCardItem copyWith({
    String? id,
    String? category,
    String? title,
    int? activityCount,
    String? imageAsset,
    Uint8List? imageBytes,
    bool? isTeaserOnly,
  }) {
    return TopicCardItem(
      id: id ?? this.id,
      category: category ?? this.category,
      title: title ?? this.title,
      activityCount: activityCount ?? this.activityCount,
      imageAsset: imageAsset ?? this.imageAsset,
      imageBytes: imageBytes ?? this.imageBytes,
      isTeaserOnly: isTeaserOnly ?? this.isTeaserOnly,
    );
  }
}

/// Trạng thái tổng thể của màn hình Thực hành
class PracticeState {
  final int streakCount;
  final int selectedNavIndex;
  final List<PracticeModality> modalities;
  final List<List<QuickScenario>> scenarioRows;
  final List<TopicCardItem> topicCards;

  const PracticeState({
    this.streakCount = 0,
    this.selectedNavIndex = 1, // Mặc định chọn tab "Luyện tập"
    this.modalities = const [],
    this.scenarioRows = const [],
    this.topicCards = const [],
  });

  PracticeState copyWith({
    int? streakCount,
    int? selectedNavIndex,
    List<PracticeModality>? modalities,
    List<List<QuickScenario>>? scenarioRows,
    List<TopicCardItem>? topicCards,
  }) {
    return PracticeState(
      streakCount: streakCount ?? this.streakCount,
      selectedNavIndex: selectedNavIndex ?? this.selectedNavIndex,
      modalities: modalities ?? this.modalities,
      scenarioRows: scenarioRows ?? this.scenarioRows,
      topicCards: topicCards ?? this.topicCards,
    );
  }
}
