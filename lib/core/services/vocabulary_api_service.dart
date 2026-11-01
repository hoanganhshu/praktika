import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;
import '../../features/vocabulary_survey/models/vocabulary_item_model.dart';
import '../../features/vocabulary_survey/models/vocabulary_survey_model.dart';
import '../../features/intermediate_vocabulary_survey/models/intermediate_vocab_item.dart';
import '../../features/intermediate_vocabulary_survey/models/intermediate_vocab_model.dart';
import '../../features/advanced_vocabulary_survey/models/advanced_vocab_item.dart';
import '../../features/advanced_vocabulary_survey/models/advanced_vocab_model.dart';

/// Dịch vụ tải dữ liệu từ vựng khảo sát từ API với cơ chế tự động Fallback
/// sang dữ liệu cố định (Hardcoded default) khi không có mạng hoặc API gặp sự cố.
class VocabularyApiService {
  /// Base URL mặc định cho API từ vựng (có thể cấu hình lại)
  static String baseUrl = 'https://api.praktika.ai/v1/vocabulary';

  /// Endpoint tuỳ biến nếu người dùng muốn chỉ định trực tiếp
  final String? customBaseUrl;

  /// Client HTTP để thực hiện request (cho phép inject MockClient khi test)
  final http.Client _client;

  /// Thời gian chờ timeout cho request
  final Duration timeout;

  /// Ghi nhận nguồn dữ liệu của lần tải gần nhất ('api' hoặc 'hardcoded_fallback')
  String lastSource = 'none';

  /// Trạng thái thành công từ API hay dùng fallback
  bool lastFetchFromApi = false;

  /// Thông báo chi tiết lần gọi gần nhất
  String? lastStatusMessage;

  final bool _isCustomClient;

  VocabularyApiService({
    this.customBaseUrl,
    http.Client? client,
    Duration? timeout,
  })  : _isCustomClient = client != null,
        _client = client ?? http.Client(),
        timeout = timeout ??
            (kIsWeb
                ? const Duration(seconds: 4)
                : (Platform.environment.containsKey('FLUTTER_TEST')
                    ? const Duration(milliseconds: 200)
                    : const Duration(seconds: 4)));

  String get _effectiveBaseUrl => customBaseUrl ?? baseUrl;

  /// Tải danh sách từ vựng cơ bản (A1-A2)
  Future<List<VocabularyItemModel>> fetchBasicVocabulary({
    String? customUrl,
  }) async {
    final url = customUrl ?? '$_effectiveBaseUrl/survey/beginner';
    try {
      if (!_isCustomClient &&
          !kIsWeb &&
          Platform.environment.containsKey('FLUTTER_TEST') &&
          customUrl == null) {
        // Trong môi trường test Flutter không có mock server, dùng ngay fallback an toàn
        _setFallback('Chế độ test môi trường flutter_test');
        return List.from(VocabularySurveyModel.defaultWords);
      }

      debugPrint('[VocabularyApiService] Đang gửi yêu cầu GET: $url');
      final response = await _client.get(
        Uri.parse(url),
        headers: {
          'Accept': 'application/json',
          'Content-Type': 'application/json',
        },
      ).timeout(timeout);

      if (response.statusCode == 200) {
        final decoded = jsonDecode(utf8.decode(response.bodyBytes));
        final list = _extractList(decoded);
        if (list.isNotEmpty) {
          final words = list
              .map((item) => VocabularyItemModel.fromJson(
                  item is Map<String, dynamic> ? item : {'hanzi': item.toString()}))
              .toList();
          _setSuccess('Lấy thành công ${words.length} từ vựng A1-A2 từ API');
          return words;
        }
      }
      throw HttpException('HTTP Status ${response.statusCode}');
    } catch (e) {
      _setFallback('Không thể quét dữ liệu từ API ($e). Chuyển sang dữ liệu cố định (fix cứng).');
      return List.from(VocabularySurveyModel.defaultWords);
    }
  }

  /// Tải danh sách từ vựng trung cấp (B1-B2)
  Future<List<IntermediateVocabItem>> fetchIntermediateVocabulary({
    String? customUrl,
  }) async {
    final url = customUrl ?? '$_effectiveBaseUrl/survey/intermediate';
    try {
      if (!_isCustomClient &&
          !kIsWeb &&
          Platform.environment.containsKey('FLUTTER_TEST') &&
          customUrl == null) {
        _setFallback('Chế độ test môi trường flutter_test');
        return List.from(IntermediateVocabModel.defaultWords);
      }

      debugPrint('[VocabularyApiService] Đang gửi yêu cầu GET: $url');
      final response = await _client.get(
        Uri.parse(url),
        headers: {
          'Accept': 'application/json',
          'Content-Type': 'application/json',
        },
      ).timeout(timeout);

      if (response.statusCode == 200) {
        final decoded = jsonDecode(utf8.decode(response.bodyBytes));
        final list = _extractList(decoded);
        if (list.isNotEmpty) {
          final words = list
              .map((item) => IntermediateVocabItem.fromJson(
                  item is Map<String, dynamic> ? item : {'hanzi': item.toString()}))
              .toList();
          _setSuccess('Lấy thành công ${words.length} từ vựng B1-B2 từ API');
          return words;
        }
      }
      throw HttpException('HTTP Status ${response.statusCode}');
    } catch (e) {
      _setFallback('Không thể quét dữ liệu từ API ($e). Chuyển sang dữ liệu cố định (fix cứng).');
      return List.from(IntermediateVocabModel.defaultWords);
    }
  }

  /// Tải danh sách từ vựng nâng cao (C1-C2)
  Future<List<AdvancedVocabItem>> fetchAdvancedVocabulary({
    String? customUrl,
  }) async {
    final url = customUrl ?? '$_effectiveBaseUrl/survey/advanced';
    try {
      if (!_isCustomClient &&
          !kIsWeb &&
          Platform.environment.containsKey('FLUTTER_TEST') &&
          customUrl == null) {
        _setFallback('Chế độ test môi trường flutter_test');
        return List.from(AdvancedVocabModel.defaultWords);
      }

      debugPrint('[VocabularyApiService] Đang gửi yêu cầu GET: $url');
      final response = await _client.get(
        Uri.parse(url),
        headers: {
          'Accept': 'application/json',
          'Content-Type': 'application/json',
        },
      ).timeout(timeout);

      if (response.statusCode == 200) {
        final decoded = jsonDecode(utf8.decode(response.bodyBytes));
        final list = _extractList(decoded);
        if (list.isNotEmpty) {
          final words = list
              .map((item) => AdvancedVocabItem.fromJson(
                  item is Map<String, dynamic> ? item : {'hanzi': item.toString()}))
              .toList();
          _setSuccess('Lấy thành công ${words.length} từ vựng C1-C2 từ API');
          return words;
        }
      }
      throw HttpException('HTTP Status ${response.statusCode}');
    } catch (e) {
      _setFallback('Không thể quét dữ liệu từ API ($e). Chuyển sang dữ liệu cố định (fix cứng).');
      return List.from(AdvancedVocabModel.defaultWords);
    }
  }

  /// Trích xuất danh sách JSON từ nhiều định dạng cấu trúc backend
  List<dynamic> _extractList(dynamic decoded) {
    if (decoded is List) {
      return decoded;
    } else if (decoded is Map) {
      if (decoded['data'] is List) return decoded['data'] as List;
      if (decoded['words'] is List) return decoded['words'] as List;
      if (decoded['items'] is List) return decoded['items'] as List;
      if (decoded['results'] is List) return decoded['results'] as List;
    }
    return [];
  }

  void _setSuccess(String message) {
    lastSource = 'api';
    lastFetchFromApi = true;
    lastStatusMessage = message;
    debugPrint('[VocabularyApiService] $message');
  }

  void _setFallback(String reason) {
    lastSource = 'hardcoded_fallback';
    lastFetchFromApi = false;
    lastStatusMessage = reason;
    debugPrint('[VocabularyApiService] $reason');
  }

  void dispose() {
    _client.close();
  }
}
