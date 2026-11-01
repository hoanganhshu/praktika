// lib/features/vocabulary_survey/viewmodels/vocabulary_survey_viewmodel.dart
import 'package:flutter/material.dart';
import '../../../core/services/vocabulary_api_service.dart';
import '../models/vocabulary_item_model.dart';
import '../models/vocabulary_survey_model.dart';

/// ViewModel quản lý trạng thái khảo sát từ vựng theo mô hình MVVM
/// Hỗ trợ lấy dữ liệu từ API và tự động Fallback sang danh sách fix cứng khi lỗi.
class VocabularySurveyViewModel extends ChangeNotifier {
  final VocabularyApiService _apiService;
  late List<VocabularyItemModel> _words;
  final String title;
  final String subtitle;
  bool _isLoading = false;

  VocabularySurveyViewModel({
    List<VocabularyItemModel>? initialWords,
    VocabularyApiService? apiService,
    this.title = 'Hãy chọn tất cả các từ bạn biết:',
    this.subtitle = 'Trình độ A1-A2 sơ cấp',
    bool autoFetch = true,
  }) : _apiService = apiService ?? VocabularyApiService() {
    _words = initialWords ?? List.from(VocabularySurveyModel.defaultWords);
    if (initialWords == null && autoFetch) {
      fetchWords();
    }
  }

  List<VocabularyItemModel> get words => List.unmodifiable(_words);

  bool get isLoading => _isLoading;

  bool get isLoadedFromApi => _apiService.lastFetchFromApi;

  String get dataSource => _apiService.lastSource;

  /// Số lượng từ đã chọn
  int get selectedCount => _words.where((w) => w.isSelected).length;

  /// Tải dữ liệu từ API với cơ chế tự động Fallback fix cứng
  Future<void> fetchWords({String? customUrl}) async {
    _isLoading = true;
    notifyListeners();

    try {
      final fetched = await _apiService.fetchBasicVocabulary(customUrl: customUrl);
      if (fetched.isNotEmpty) {
        _words = fetched;
      }
    } catch (_) {
      // Fallback về dữ liệu cố định nếu chưa có
      if (_words.isEmpty) {
        _words = List.from(VocabularySurveyModel.defaultWords);
      }
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Các dòng từ vựng hiển thị chuẩn thiết kế Stitch (11 hàng căn giữa)
  /// Tự động thích ứng nếu dữ liệu từ API có số lượng từ linh hoạt
  List<List<VocabularyItemModel>> get rows {
    if (_words.isEmpty) return [];

    // Mẫu phân bổ 11 hàng: 3, 3, 3, 2, 3, 3, 3, 3, 3, 2, 2 (tổng 30 từ)
    final pattern = [3, 3, 3, 2, 3, 3, 3, 3, 3, 2, 2];
    List<List<VocabularyItemModel>> result = [];
    int currentIndex = 0;
    int patternIndex = 0;

    while (currentIndex < _words.length) {
      final chunkSize = (patternIndex < pattern.length)
          ? pattern[patternIndex]
          : 3;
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

  /// Xử lý nhấn nút Tiếp tục
  void onContinue({VoidCallback? onNavigate}) {
    if (onNavigate != null) {
      onNavigate();
    }
  }
}
