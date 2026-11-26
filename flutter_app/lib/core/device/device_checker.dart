import 'dart:io';

import 'package:flutter/services.dart';

/// Checks whether the app is currently running on an Android/iOS emulator.
class DeviceChecker {
  DeviceChecker._();

  static const MethodChannel _channel = MethodChannel('sumi/avatar_runtime');
  static bool? _cachedIsEmulator;

  /// Returns `true` when running on an emulator/simulator, `false` on real
  /// physical devices or unsupported platforms (including headless widget tests).
  static Future<bool> isEmulator() async {
    if (_cachedIsEmulator != null) return _cachedIsEmulator!;
    if (!Platform.isAndroid && !Platform.isIOS) {
      _cachedIsEmulator = false;
      return false;
    }
    try {
      final result = await _channel.invokeMethod<bool>('isEmulator');
      _cachedIsEmulator = result ?? false;
    } on MissingPluginException {
      _cachedIsEmulator = false;
    } on PlatformException {
      _cachedIsEmulator = false;
    }
    return _cachedIsEmulator!;
  }

  /// Clears cached result (useful in tests).
  static void resetCache() {
    _cachedIsEmulator = null;
  }
}
