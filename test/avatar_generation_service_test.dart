import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:praktika/features/avatar_tutor/models/avatar_generation.dart';
import 'package:praktika/features/avatar_tutor/services/avatar_generation_service.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('returns an immediately available generated video', () async {
    final client = MockClient((request) async {
      expect(request.method, 'POST');
      expect(request.url.path, '/v1/avatar/generations');
      expect(jsonDecode(request.body)['text'], 'Hello');
      return http.Response(
        jsonEncode({
          'id': 'job-1',
          'video_url': 'https://cdn.example.com/linh.mp4',
        }),
        201,
      );
    });
    final service = AvatarGenerationService(
      const AvatarApiConfig(
        baseUrl: 'https://avatar.example.com',
        token: 'secret',
      ),
      client: client,
    );

    final result = await service.generate(text: 'Hello');

    expect(result.jobId, 'job-1');
    expect(result.videoUrl.toString(), 'https://cdn.example.com/linh.mp4');
    service.dispose();
  });

  test('requires an API URL before making a request', () async {
    final service = AvatarGenerationService(
      const AvatarApiConfig(baseUrl: '', token: ''),
      client: MockClient((_) async => http.Response('', 500)),
    );
    expect(
      service.generate(text: 'Hello'),
      throwsA(isA<AvatarConfigurationException>()),
    );
    service.dispose();
  });
}
