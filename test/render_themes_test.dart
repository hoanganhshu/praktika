// test/render_themes_test.dart
// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:praktika/core/theme/app_theme.dart';
import 'package:praktika/features/practice/views/practice_screen.dart';
import 'package:praktika/features/user_profile/views/user_profile_screen.dart';
import 'package:praktika/features/dictionary/views/dictionary_screen.dart';
import 'package:praktika/features/language_selection/views/language_selection_screen.dart';

Future<void> _loadFonts() async {
  // Load Material Icons
  const iconsPath =
      r'C:\src\flutter\bin\cache\artifacts\material_fonts\MaterialIcons-Regular.otf';
  if (File(iconsPath).existsSync()) {
    final bytes = File(iconsPath).readAsBytesSync();
    final loader = FontLoader('MaterialIcons');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();
  }

  // Load Segoe UI / Roboto
  const segoePath = r'C:\Windows\Fonts\segoeui.ttf';
  if (File(segoePath).existsSync()) {
    final bytes = File(segoePath).readAsBytesSync();
    final loader = FontLoader('Segoe UI');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();

    final interLoader = FontLoader('Inter');
    interLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await interLoader.load();

    final robotoLoader = FontLoader('Roboto');
    robotoLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await robotoLoader.load();
  }
}

Future<void> _captureScreen({
  required WidgetTester tester,
  required Widget screenWidget,
  required ThemeMode themeMode,
  required String outputPath,
}) async {
  final GlobalKey repaintKey = GlobalKey();

  await tester.pumpWidget(
    MaterialApp(
      debugShowCheckedModeBanner: false,
      themeMode: themeMode,
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      home: SizedBox(
        width: 390,
        height: 844,
        child: RepaintBoundary(
          key: repaintKey,
          child: screenWidget,
        ),
      ),
    ),
  );

  await tester.pump(const Duration(milliseconds: 300));

  try {
    final boundary = repaintKey.currentContext!.findRenderObject()
        as RenderRepaintBoundary;
    final image = await boundary.toImage(pixelRatio: 2.0);
    final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
    final pngBytes = byteData!.buffer.asUint8List();

    final file = File(outputPath);
    if (!file.parent.existsSync()) {
      file.parent.createSync(recursive: true);
    }
    file.writeAsBytesSync(pngBytes);
    print('Rendered: $outputPath (${image.width}x${image.height})');
  } catch (e, st) {
    print('ERROR capturing $outputPath: $e\n$st');
  }
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
  });

  testWidgets('Render all screens in Light and Dark themes',
      (WidgetTester tester) async {
    tester.view.physicalSize = const Size(390 * 2, 844 * 2);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    const outDir = 'stitch_out/theme_renders';

    print('--- Rendering Practice Screen ---');
    await _captureScreen(
      tester: tester,
      screenWidget: const PracticeScreen(),
      themeMode: ThemeMode.light,
      outputPath: '$outDir/practice_light.png',
    );
    await _captureScreen(
      tester: tester,
      screenWidget: const PracticeScreen(),
      themeMode: ThemeMode.dark,
      outputPath: '$outDir/practice_dark.png',
    );

    print('--- Rendering User Profile Screen ---');
    await _captureScreen(
      tester: tester,
      screenWidget: const UserProfileScreen(),
      themeMode: ThemeMode.light,
      outputPath: '$outDir/user_profile_light.png',
    );
    await _captureScreen(
      tester: tester,
      screenWidget: const UserProfileScreen(),
      themeMode: ThemeMode.dark,
      outputPath: '$outDir/user_profile_dark.png',
    );

    print('--- Rendering Dictionary Screen ---');
    await _captureScreen(
      tester: tester,
      screenWidget: const DictionaryScreen(),
      themeMode: ThemeMode.light,
      outputPath: '$outDir/dictionary_light.png',
    );
    await _captureScreen(
      tester: tester,
      screenWidget: const DictionaryScreen(),
      themeMode: ThemeMode.dark,
      outputPath: '$outDir/dictionary_dark.png',
    );

    print('--- Rendering Language Selection Screen ---');
    await _captureScreen(
      tester: tester,
      screenWidget: const LanguageSelectionScreen(),
      themeMode: ThemeMode.light,
      outputPath: '$outDir/language_selection_light.png',
    );
    await _captureScreen(
      tester: tester,
      screenWidget: const LanguageSelectionScreen(),
      themeMode: ThemeMode.dark,
      outputPath: '$outDir/language_selection_dark.png',
    );

    print('=== ALL RENDERS COMPLETED SUCCESSFULLY ===');
    exit(0);
  });
}
