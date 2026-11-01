// lib/features/advanced_vocabulary_survey/viewmodels/advanced_vocab_viewmodel.dart
import 'package:flutter/material.dart';
import '../../../core/services/vocabulary_api_service.dart';
import '../models/advanced_vocab_item.dart';
import '../models/advanced_vocab_model.dart';

/// ViewModel quản lý khảo sát từ vựng C1-C2 theo kiến trúc MVVM
/// Hỗ trợ lấy dữ liệu từ API và tự động Fallback sang danh sách fix cứng khi lỗi.
class AdvancedVocabViewModel extends ChangeNotifier {
  final VocabularyApiService _apiService;
  late List<AdvancedVocabItem> _words;
  final String title;
  final String subtitle;
  bool _isLoading = false;

  AdvancedVocabViewModel({
    List<AdvancedVocabItem>? initialWords,
    VocabularyApiService? apiService,
    this.title = 'Chọn tất cả từ bạn biết:',
    this.subtitle = 'Trình độ nâng cao C1-C2',
    bool autoFetch = true,
  }) : _apiService = apiService ?? VocabularyApiService() {
    _words = initialWords ?? List.from(AdvancedVocabModel.defaultWords);
    if (initialWords == null && autoFetch) {
      fetchWords();
    }
  }

  List<AdvancedVocabItem> get words => List.unmodifiable(_words);

  bool get isLoading => _isLoading;

  bool get isLoadedFromApi => _apiService.lastFetchFromApi;

  String get dataSource => _apiService.lastSource;

  int get selectedCount => _words.where((w) => w.isSelected).length;

  /// Tải danh sách từ vựng C1-C2 từ API với Fallback fix cứng tự động
  Future<void> fetchWords({String? customUrl}) async {
    _isLoading = true;
    notifyListeners();

    try {
      final fetched = await _apiService.fetchAdvancedVocabulary(customUrl: customUrl);
      if (fetched.isNotEmpty) {
        _words = fetched;
      }
    } catch (_) {
      if (_words.isEmpty) {
        _words = List.from(AdvancedVocabModel.defaultWords);
      }
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Phân bổ 29 từ thành 14 hàng căn giữa chuẩn thiết kế Stitch
  /// Tự động thích ứng linh hoạt nếu API trả về danh sách từ khác độ dài
  List<List<AdvancedVocabItem>> get rows {
    if (_words.isEmpty) return [];

    // Mẫu chuẩn 14 hàng: 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 2, 2, 1 (tổng 29 từ)
    final pattern = [3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 2, 2, 1];
    List<List<AdvancedVocabItem>> result = [];
    int currentIndex = 0;
    int patternIndex = 0;

    while (currentIndex < _words.length) {
      final chunkSize = (patternIndex < pattern.length)
          ? pattern[patternIndex]
          : 2;
      final end = (currentIndex + chunkSize <= _words.length)
          ? currentIndex + chunkSize
          : _words.length;
      result.add(_words.sublist(currentIndex, end));
      currentIndex = end;
      patternIndex++;
    }
    return result;
  }

  /// Bật/tắt trạng thái chọn của một thẻ từ vựng
  void toggleSelection(String id) {
    final index = _words.indexWhere((w) => w.id == id);
    if (index != -1) {
      final currentType = _words[index].selectionType;
      final newType = currentType == AdvancedVocabSelectionType.none
          ? AdvancedVocabSelectionType.purple
          : AdvancedVocabSelectionType.none;

      _words[index] = _words[index].copyWith(selectionType: newType);
      notifyListeners();
    }
  }

  /// Sự kiện bấm nút Back
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Sự kiện bấm nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    if (onNavigate != null) {
      onNavigate();
    }
  }
}
