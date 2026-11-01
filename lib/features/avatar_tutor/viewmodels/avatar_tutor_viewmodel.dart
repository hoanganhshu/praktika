import 'package:flutter/foundation.dart';

import '../models/avatar_generation.dart';
import '../services/avatar_generation_service.dart';

enum AvatarTutorStatus { idle, generating, ready, error }

class AvatarTutorViewModel extends ChangeNotifier {
  AvatarTutorViewModel({AvatarGenerationService? service})
    : _service =
          service ?? AvatarGenerationService(AvatarApiConfig.fromEnvironment());

  final AvatarGenerationService _service;
  AvatarTutorStatus _status = AvatarTutorStatus.idle;
  Uri? _videoUrl;
  String? _error;

  AvatarTutorStatus get status => _status;
  Uri? get videoUrl => _videoUrl;
  String? get error => _error;

  Future<void> speak(String text) async {
    final normalized = text.trim();
    if (normalized.isEmpty) return;
    _status = AvatarTutorStatus.generating;
    _error = null;
    _videoUrl = null;
    notifyListeners();
    try {
      _videoUrl = (await _service.generate(text: normalized)).videoUrl;
      _status = AvatarTutorStatus.ready;
    } on AvatarConfigurationException {
      _status = AvatarTutorStatus.error;
      _error = 'Dịch vụ LiteAvatar chưa chạy. Hãy khởi động bridge cục bộ trước khi tạo video.';
    } on AvatarGenerationException catch (error) {
      _status = AvatarTutorStatus.error;
      _error = error.message;
    } catch (_) {
      _status = AvatarTutorStatus.error;
      _error = 'Không thể kết nối tới dịch vụ avatar. Vui lòng thử lại.';
    }
    notifyListeners();
  }

  @override
  void dispose() {
    _service.dispose();
    super.dispose();
  }
}
