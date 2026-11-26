import 'dart:async';

import 'package:flutter/material.dart';

class HanziItem {
  const HanziItem({
    required this.char,
    required this.pinyin,
    required this.meaning,
  });

  final String char;
  final String pinyin;
  final String meaning;
}

class HandwritingUiState {
  const HandwritingUiState({
    this.selected = defaultCharactersFirst,
    this.characters = defaultCharacters,
    this.isFreeWriteEnabled = true,
    this.showStrokeGuide = true,
    this.showStrokeOrder = false,
    this.isPlayingAudio = false,
    this.searchQuery = '',
    this.strokes = const [],
  });

  final HanziItem selected;
  final List<HanziItem> characters;
  final bool isFreeWriteEnabled;
  final bool showStrokeGuide;
  final bool showStrokeOrder;
  final bool isPlayingAudio;
  final String searchQuery;
  final List<List<Offset>> strokes;

  static const defaultCharactersFirst = HanziItem(
    char: '进',
    pinyin: 'jìn',
    meaning: 'Tiến; tiến vào',
  );

  static const defaultCharacters = [
    defaultCharactersFirst,
    HanziItem(char: '穿', pinyin: 'chuān', meaning: 'Mặc; xuyên qua'),
    HanziItem(char: '度', pinyin: 'dù', meaning: 'Độ; mức độ'),
    HanziItem(char: '零', pinyin: 'líng', meaning: 'Số không'),
    HanziItem(char: '雪', pinyin: 'xuě', meaning: 'Tuyết'),
    HanziItem(char: '妻', pinyin: 'qī', meaning: 'Vợ'),
    HanziItem(char: '子', pinyin: 'zǐ', meaning: 'Con; hạt'),
    HanziItem(char: '得', pinyin: 'dé', meaning: 'Được'),
  ];

  List<HanziItem> get filteredCharacters {
    if (searchQuery.trim().isEmpty) return characters;
    final q = searchQuery.trim().toLowerCase();
    return characters
        .where(
          (c) =>
              c.char.contains(q) ||
              c.pinyin.toLowerCase().contains(q) ||
              c.meaning.toLowerCase().contains(q),
        )
        .toList();
  }

  HandwritingUiState copyWith({
    HanziItem? selected,
    bool? isFreeWriteEnabled,
    bool? showStrokeGuide,
    bool? showStrokeOrder,
    bool? isPlayingAudio,
    String? searchQuery,
    List<List<Offset>>? strokes,
  }) => HandwritingUiState(
    selected: selected ?? this.selected,
    characters: characters,
    isFreeWriteEnabled: isFreeWriteEnabled ?? this.isFreeWriteEnabled,
    showStrokeGuide: showStrokeGuide ?? this.showStrokeGuide,
    showStrokeOrder: showStrokeOrder ?? this.showStrokeOrder,
    isPlayingAudio: isPlayingAudio ?? this.isPlayingAudio,
    searchQuery: searchQuery ?? this.searchQuery,
    strokes: strokes ?? this.strokes,
  );
}

class HandwritingViewModel extends ChangeNotifier {
  HandwritingUiState _state = const HandwritingUiState();
  HandwritingUiState get state => _state;

  Timer? _audioTimer;

  void selectCharacter(String char) {
    final found = _state.characters.firstWhere(
      (c) => c.char == char,
      orElse: () => _state.selected,
    );
    _state = _state.copyWith(selected: found, strokes: const []);
    notifyListeners();
  }

  void toggleFreeWrite() {
    _state = _state.copyWith(isFreeWriteEnabled: !_state.isFreeWriteEnabled);
    notifyListeners();
  }

  void toggleStrokeGuide() {
    _state = _state.copyWith(showStrokeGuide: !_state.showStrokeGuide);
    notifyListeners();
  }

  void toggleStrokeOrder() {
    _state = _state.copyWith(showStrokeOrder: !_state.showStrokeOrder);
    notifyListeners();
  }

  void addStroke(List<Offset> points) {
    if (points.isEmpty) return;
    _state = _state.copyWith(strokes: [..._state.strokes, points]);
    notifyListeners();
  }

  void undoLastStroke() {
    if (_state.strokes.isEmpty) return;
    _state = _state.copyWith(
      strokes: _state.strokes.sublist(0, _state.strokes.length - 1),
    );
    notifyListeners();
  }

  void clearCanvas() {
    _state = _state.copyWith(strokes: const []);
    notifyListeners();
  }

  void updateSearchQuery(String query) {
    _state = _state.copyWith(searchQuery: query);
    notifyListeners();
  }

  void playAudio() {
    _audioTimer?.cancel();
    _state = _state.copyWith(isPlayingAudio: true);
    notifyListeners();
    _audioTimer = Timer(const Duration(milliseconds: 900), () {
      _state = _state.copyWith(isPlayingAudio: false);
      notifyListeners();
    });
  }

  @override
  void dispose() {
    _audioTimer?.cancel();
    super.dispose();
  }
}
