import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import '../models/avatar_generation.dart';

/// Client for the local GenAvatar bridge.
///
/// The bridge owns TTS and avatar inference. Its generated MP4 must contain
/// the synthesized audio track; this is deliberately not split into a Flutter
/// audio player plus a video player, which would drift out of lip-sync.
class AvatarGenerationService {
  AvatarGenerationService(this._config, {http.Client? client})
    : _client = client ?? http.Client();

  final AvatarApiConfig _config;
  final http.Client _client;

  Future<AvatarGeneration> generate({
    required String text,
    String avatarId = 'tama',
    String voice = 'vi-VN-HoaiMyNeural',
  }) async {
    if (!_config.isConfigured) {
      throw const AvatarConfigurationException();
    }

    final response = await _client
        .post(
          _config.resolve('/v1/avatar/generations'),
          headers: _headers,
          body: jsonEncode({
            'text': text,
            'avatar_id': avatarId,
            'voice': voice,
          }),
        )
        .timeout(const Duration(seconds: 30));
    final body = _decode(response);
    final videoUrl = _videoUrl(body);
    if (videoUrl != null) {
      return AvatarGeneration(jobId: _jobId(body), videoUrl: videoUrl);
    }

    final jobId = _jobId(body);
    if (jobId.isEmpty) {
      throw AvatarGenerationException('Máy chủ không trả về mã tác vụ.');
    }
    return _waitForVideo(jobId);
  }

  Future<AvatarGeneration> _waitForVideo(String jobId) async {
    for (var attempt = 0; attempt < 60; attempt++) {
      await Future<void>.delayed(const Duration(seconds: 2));
      final response = await _client
          .get(
            _config.resolve('/v1/avatar/generations/$jobId'),
            headers: _headers,
          )
          .timeout(const Duration(seconds: 15));
      final body = _decode(response);
      final status = (body['status'] as String? ?? '').toLowerCase();
      final videoUrl = _videoUrl(body);
      if (videoUrl != null) {
        return AvatarGeneration(jobId: jobId, videoUrl: videoUrl);
      }
      if (status == 'failed' || status == 'cancelled') {
        throw AvatarGenerationException(
          (body['error'] ?? 'Không thể tạo video gia sư.').toString(),
        );
      }
    }
    throw AvatarGenerationException('Tạo video mất quá lâu. Vui lòng thử lại.');
  }

  Map<String, String> get _headers => {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
    if (_config.token.isNotEmpty) 'Authorization': 'Bearer ${_config.token}',
  };

  Map<String, dynamic> _decode(http.Response response) {
    Map<String, dynamic> body = {};
    try {
      final decoded = jsonDecode(response.body);
      if (decoded is Map<String, dynamic>) body = decoded;
    } on FormatException {
      // The status error below is more useful than a JSON parsing exception.
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw AvatarGenerationException(
        (body['error'] ?? 'Máy chủ avatar trả về lỗi ${response.statusCode}.')
            .toString(),
      );
    }
    return body;
  }

  String _jobId(Map<String, dynamic> body) =>
      (body['id'] ?? body['job_id'] ?? '').toString();

  Uri? _videoUrl(Map<String, dynamic> body) {
    final value = body['video_url'] ?? body['videoUrl'];
    if (value is! String || value.isEmpty) return null;
    return Uri.tryParse(value);
  }

  void dispose() => _client.close();
}

class AvatarConfigurationException implements Exception {
  const AvatarConfigurationException();
  @override
  String toString() => 'Chưa cấu hình AVATAR_API_BASE_URL.';
}

class AvatarGenerationException implements Exception {
  const AvatarGenerationException(this.message);
  final String message;
  @override
  String toString() => message;
}
