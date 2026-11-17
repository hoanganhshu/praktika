import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'app/meliya_app.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final preferences = await SharedPreferences.getInstance();
  runApp(MeliyaApp(preferences: preferences));
}
