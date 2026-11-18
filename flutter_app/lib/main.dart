import 'dart:async';

import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'app/meliya_app.dart';
import 'core/network/sumi_backend_api.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final preferences = await SharedPreferences.getInstance();
  unawaited(
    SumiBackendApi.checkHealth()
        .then((health) {
          debugPrint('Sumi backend: ${health.isUp ? 'UP' : 'UNAVAILABLE'}');
        })
        .catchError((Object error, StackTrace stackTrace) {
          debugPrint('Sumi backend is unavailable: $error');
        }),
  );
  runApp(MeliyaApp(preferences: preferences));
}
