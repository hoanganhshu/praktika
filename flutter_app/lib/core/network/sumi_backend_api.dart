import 'dart:convert';

import 'package:http/http.dart' as http;

/// The production endpoint is safe to embed: it contains no secret.
/// Use --dart-define=SUMI_API_BASE_URL=https://example.com to override it.
abstract final class SumiApiConfig {
  static const baseUrl = String.fromEnvironment(
    'SUMI_API_BASE_URL',
    defaultValue: 'https://api.sumispeak.io.vn',
  );
}

class SumiBackendHealth {
  const SumiBackendHealth({required this.status});

  final String status;
  bool get isUp => status.toUpperCase() == 'UP';
}

/// Small shared client entry point for all server-owned data and actions.
/// Auth tokens, when implemented, belong in request headers here — never in UI.
abstract final class SumiBackendApi {
  static Future<SumiBackendHealth> checkHealth() async {
    final client = http.Client();
    try {
      final response = await client
          .get(Uri.parse('${SumiApiConfig.baseUrl}/actuator/health'))
          .timeout(const Duration(seconds: 8));
      if (response.statusCode != 200) {
        throw SumiBackendException(
          'Health check returned ${response.statusCode}',
        );
      }
      final body = jsonDecode(response.body);
      if (body is! Map<String, dynamic> || body['status'] is! String) {
        throw const SumiBackendException(
          'Health response has an invalid format',
        );
      }
      return SumiBackendHealth(status: body['status'] as String);
    } finally {
      client.close();
    }
  }
}

class SumiBackendException implements Exception {
  const SumiBackendException(this.message);
  final String message;

  @override
  String toString() => message;
}
