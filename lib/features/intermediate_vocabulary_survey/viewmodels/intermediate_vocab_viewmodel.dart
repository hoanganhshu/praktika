// lib/features/intermediate_vocabulary_survey/viewmodels/intermediate_vocab_viewmodel.dart
import 'package:flutter/material.dart';
import '../../../core/services/vocabulary_api_service.dart';
import '../models/intermediate_vocab_item.dart';
import '../models/intermediate_vocab_model.dart';

/// ViewModel quản lý trạng thái khảo sát từ vựng B1-B2 theo mô hình MVVM
/// Hỗ trợ lấy dữ liệu từ API và tự động Fallback sang danh sách fix cứng khi lỗi.
class IntermediateVocabViewModel extends ChangeNotifier {
  final VocabularyApiService _apiService;
  late List<IntermediateVocabItem> _words;
  final String title;
  final String subtitle;
  bool _isLoading = false;

  IntermediateVocabViewModel({
    List<IntermediateVocabItem>? initialWords,
    VocabularyApiService? apiService,
    this.title = 'Chọn tất cả từ bạn biết:',
    this.subtitle = 'Trình độ trung cấp B1-B2',
    bool autoFetch = true,
  }) : _apiService = apiService ?? VocabularyApiService() {
    _words = initialWords ?? List.from(IntermediateVocabModel.defaultWords);
    if (initialWords == null && autoFetch) {
      fetchWords();
    }
  }

  List<IntermediateVocabItem> get words => List.unmodifiable(_words);

  bool get isLoading => _isLoading;

  bool get isLoadedFromApi => _apiService.lastFetchFromApi;

  String get dataSource => _apiService.lastSource;

  int get selectedCount => _words.where((w) => w.isSelected).length;

  /// Tải danh sách từ vựng B1-B2 từ API với Fallback fix cứng tự động
  Future<void> fetchWords({String? customUrl}) async {
    _isLoading = true;
    notifyListeners();

    try {
      final fetched = await _apiService.fetchIntermediateVocabulary(customUrl: customUrl);
      if (fetched.isNotEmpty) {
        _words = fetched;
      }
    } catch (_) {
      if (_words.isEmpty) {
        _words = List.from(IntermediateVocabModel.defaultWords);
      }
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Phân bổ các từ thành các hàng căn giữa chuẩn thiết kế Stitch
  /// Tự động thích ứng linh hoạt nếu API trả về danh sách từ khác độ dài
  List<List<IntermediateVocabItem>> get rows {
    if (_words.isEmpty) return [];

    // Mẫu chuẩn 13 hàng: 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 (tổng 28 từ)
    final pattern = [3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2];
    List<List<IntermediateVocabItem>> result = [];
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

  /// Bật/tắt trạng thái chọn của một từ vựng
  void toggleSelection(String id) {
    final index = _words.indexWhere((w) => w.id == id);
    if (index != -1) {
      _words[index] = _words[index].copyWith(
        isSelected: !_words[index].isSelected,
      );
      notifyListeners();
    }
  }

  /// Nhấn nút quay lại
  void onBack({VoidCallback? onNavigateBack}) {
    if (onNavigateBack != null) {
      onNavigateBack();
    }
  }

  /// Nhấn nút tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    if (onNavigate != null) {
      onNavigate();
    }
  }
}
