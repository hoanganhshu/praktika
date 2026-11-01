/// A completed talking-avatar clip. The audio must be multiplexed into [videoUrl]
/// so playback and lip movement always share the same clock.
class AvatarGeneration {
  const AvatarGeneration({required this.jobId, required this.videoUrl});

  final String jobId;
  final Uri videoUrl;
}

/// Settings passed with `--dart-define` instead of committing a service token.
class AvatarApiConfig {
  const AvatarApiConfig({required this.baseUrl, required this.token});

  factory AvatarApiConfig.fromEnvironment() => const AvatarApiConfig(
    // 10.0.2.2 is the Android-emulator route to the developer machine.
    // Production builds must override this with HTTPS via --dart-define.
    baseUrl: String.fromEnvironment(
      'AVATAR_API_BASE_URL',
      defaultValue: 'http://10.0.2.2:8000',
    ),
    token: String.fromEnvironment('AVATAR_API_TOKEN'),
  );

  final String baseUrl;
  final String token;

  bool get isConfigured => baseUrl.isNotEmpty;
  Uri resolve(String path) => Uri.parse(
    baseUrl.endsWith('/') ? '$baseUrl${path.substring(1)}' : '$baseUrl$path',
  );
}
