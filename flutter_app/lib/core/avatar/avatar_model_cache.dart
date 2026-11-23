import 'dart:convert';
import 'dart:io';

import 'package:crypto/crypto.dart';
import 'package:http/http.dart' as http;
import 'package:path_provider/path_provider.dart';
import 'package:flutter/services.dart';

import '../network/sumi_backend_api.dart';

/// The app never bundles lip-sync models.  It obtains this manifest after a
/// tutor is selected, then keeps verified copies in app-private storage.
class AvatarRuntimeManifest {
  const AvatarRuntimeManifest({
    required this.avatarKey,
    required this.version,
    required this.models,
  });

  final String avatarKey;
  final String version;
  final List<AvatarModelArtifact> models;

  factory AvatarRuntimeManifest.fromJson(Map<String, dynamic> json) {
    final models = (json['models'] as List<dynamic>? ?? const [])
        .map(
          (item) => AvatarModelArtifact.fromJson(item as Map<String, dynamic>),
        )
        .toList(growable: false);
    return AvatarRuntimeManifest(
      avatarKey: json['avatarKey'] as String,
      version: json['version'] as String,
      models: models,
    );
  }
}

class AvatarModelArtifact {
  const AvatarModelArtifact({
    required this.id,
    required this.resolution,
    required this.url,
    required this.sha256,
    required this.bytes,
  });

  final String id;
  final int resolution;
  final Uri url;
  final String sha256;
  final int bytes;

  factory AvatarModelArtifact.fromJson(Map<String, dynamic> json) =>
      AvatarModelArtifact(
        id: json['id'] as String,
        resolution: json['resolution'] as int,
        url: Uri.parse(json['url'] as String),
        sha256: json['sha256'] as String,
        bytes: json['bytes'] as int,
      );
}

class AvatarDownloadProgress {
  const AvatarDownloadProgress({
    required this.completedBytes,
    required this.totalBytes,
    required this.label,
  });

  final int completedBytes;
  final int totalBytes;
  final String label;
  double get fraction => totalBytes == 0 ? 0 : completedBytes / totalBytes;
}

class AvatarModelCache {
  AvatarModelCache({http.Client? client}) : _client = client ?? http.Client();
  final http.Client _client;

  /// Return the 128px and 224px renderers bundled with the app.  This is the
  /// normal chat path; network artifacts remain only as an upgrade path.
  Future<List<Map<String, dynamic>>> bundledModels(String tutorId) async {
    const channel = MethodChannel('sumi/avatar_runtime');
    final models = await channel.invokeListMethod<dynamic>(
      'prepareBundledModels',
      {'avatarKey': tutorId},
    );
    if (models == null || models.length < 2) {
      throw StateError(
        'Không tìm thấy đủ model 128px và 224px trong ứng dụng.',
      );
    }
    return models
        .map((model) => Map<String, dynamic>.from(model as Map))
        .toList(growable: false);
  }

  Future<Map<String, dynamic>> selectBundledModel(
    String tutorId,
    int resolution,
  ) async {
    final models = await bundledModels(tutorId);
    return models.firstWhere(
      (model) => model['resolution'] == resolution,
      orElse: () => models.first,
    );
  }

  Future<AvatarRuntimeManifest> fetchManifest(String tutorId) async {
    final response = await _client
        .get(
          Uri.parse('${SumiApiConfig.baseUrl}/api/v1/avatar-runtime/$tutorId'),
        )
        .timeout(const Duration(seconds: 12));
    if (response.statusCode != 200) {
      throw HttpException(
        'Không có model cho $tutorId (${response.statusCode})',
      );
    }
    return AvatarRuntimeManifest.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<Map<String, File>> ensureReady(
    String tutorId, {
    void Function(AvatarDownloadProgress progress)? onProgress,
  }) async {
    final manifest = await fetchManifest(tutorId);
    if (manifest.models.length < 2) {
      throw StateError('Tutor này chưa có đủ model 224 và 128 trên máy chủ.');
    }
    final root = await getApplicationSupportDirectory();
    final modelDir = Directory(
      '${root.path}/avatar_models/$tutorId/${manifest.version}',
    );
    await modelDir.create(recursive: true);
    final total = manifest.models.fold<int>(0, (sum, item) => sum + item.bytes);
    var completed = 0;
    final output = <String, File>{};
    for (final artifact in manifest.models) {
      final target = File('${modelDir.path}/${artifact.id}.tflite');
      final valid = await _isValid(target, artifact);
      if (!valid) {
        await _download(
          artifact,
          target,
          completed,
          total,
          tutorId,
          onProgress,
        );
      }
      completed += artifact.bytes;
      onProgress?.call(
        AvatarDownloadProgress(
          completedBytes: completed,
          totalBytes: total,
          label: 'Đã tải ${artifact.resolution}px',
        ),
      );
      output[artifact.id] = target;
    }
    return output;
  }

  /// Delegates the real 224/128 throughput test to LiteRT on Android. The
  /// threshold policy is implemented natively so it matches the prior engine.
  Future<Map<String, dynamic>> selectForDevice(
    String tutorId,
    Map<String, File> files,
  ) async {
    final manifest = await fetchManifest(tutorId);
    const channel = MethodChannel('sumi/avatar_runtime');
    final models = manifest.models
        .map(
          (model) => <String, dynamic>{
            'id': model.id,
            'resolution': model.resolution,
            'path': files[model.id]!.path,
          },
        )
        .toList(growable: false);
    final selected = await channel.invokeMapMethod<String, dynamic>(
      'selectDownloadedModel',
      {'models': models},
    );
    if (selected == null) {
      throw StateError('Không thể benchmark model trên thiết bị.');
    }
    return selected;
  }

  Future<bool> _isValid(File file, AvatarModelArtifact artifact) async {
    if (!await file.exists() || await file.length() != artifact.bytes) {
      return false;
    }
    return await _sha256(file) == artifact.sha256;
  }

  Future<void> _download(
    AvatarModelArtifact artifact,
    File target,
    int alreadyComplete,
    int total,
    String tutorId,
    void Function(AvatarDownloadProgress progress)? onProgress,
  ) async {
    final temporary = File('${target.path}.part');
    if (await temporary.exists()) await temporary.delete();
    final response = await _client.send(http.Request('GET', artifact.url));
    if (response.statusCode != 200) {
      throw HttpException(
        'Tải ${artifact.id} thất bại (${response.statusCode})',
      );
    }
    final sink = temporary.openWrite();
    var received = 0;
    try {
      await for (final chunk in response.stream) {
        sink.add(chunk);
        received += chunk.length;
        onProgress?.call(
          AvatarDownloadProgress(
            completedBytes: alreadyComplete + received,
            totalBytes: total,
            label: 'Đang tải model $tutorId ${artifact.resolution}px',
          ),
        );
      }
    } finally {
      await sink.close();
    }
    if (await temporary.length() != artifact.bytes ||
        await _sha256(temporary) != artifact.sha256) {
      await temporary.delete();
      throw const HttpException('File model không hợp lệ, vui lòng tải lại.');
    }
    if (await target.exists()) await target.delete();
    await temporary.rename(target.path);
  }

  Future<String> _sha256(File file) async {
    final digest = await sha256.bind(file.openRead()).first;
    return digest.toString();
  }
}
