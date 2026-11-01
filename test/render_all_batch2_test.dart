// test/render_all_batch2_test.dart
// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:praktika/core/theme/app_theme.dart';
import 'package:praktika/features/vocabulary_survey/views/vocabulary_survey_screen.dart';
import 'package:praktika/features/intermediate_vocabulary_survey/views/intermediate_vocabulary_screen.dart';
import 'package:praktika/features/advanced_vocabulary_survey/views/advanced_vocabulary_screen.dart';
import 'package:praktika/features/vocabulary_test_result/views/vocabulary_test_result_screen.dart';
import 'package:praktika/features/user_name_input/views/user_name_screen.dart';
import 'package:praktika/features/personal_interests/views/personal_interests_screen.dart';
import 'package:praktika/features/age_selection/views/age_selection_screen.dart';

Future<void> _loadFonts() async {
  const iconsPath =
      r'C:\src\flutter\bin\cache\artifacts\material_fonts\MaterialIcons-Regular.otf';
  if (File(iconsPath).existsSync()) {
    final bytes = File(iconsPath).readAsBytesSync();
    final loader = FontLoader('MaterialIcons');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();
  }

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

Future<void> _renderScreenPair(
  WidgetTester tester, {
  required String screenName,
  required Widget Function(Key key) builder,
}) async {
  final combinedKey = GlobalKey();

  await tester.pumpWidget(
    MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      home: Scaffold(
        backgroundColor: const Color(0xFF14121E),
        body: Center(
          child: SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            child: SingleChildScrollView(
              child: RepaintBoundary(
                key: combinedKey,
                child: Container(
                  color: const Color(0xFF14121E),
                  padding: const EdgeInsets.symmetric(horizontal: 40, vertical: 30),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Padding(
                        padding: const EdgeInsets.only(bottom: 24),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            SizedBox(
                              width: 390,
                              child: Text(
                                '☀️ THEME LIGHT: LAVENDER WHITE',
                                textAlign: TextAlign.center,
                                style: const TextStyle(
                                  fontFamily: 'Segoe UI',
                                  fontSize: 16,
                                  fontWeight: FontWeight.w800,
                                  color: Color(0xFFC9A7FF),
                                  letterSpacing: 1.0,
                                ),
                              ),
                            ),
                            const SizedBox(width: 48),
                            SizedBox(
                              width: 390,
                              child: Text(
                                '🌙 THEME DARK: LAVENDER DARK',
                                textAlign: TextAlign.center,
                                style: const TextStyle(
                                  fontFamily: 'Segoe UI',
                                  fontSize: 16,
                                  fontWeight: FontWeight.w800,
                                  color: Color(0xFFC9A7FF),
                                  letterSpacing: 1.0,
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),
                      Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          ClipRRect(
                            borderRadius: BorderRadius.circular(44),
                            child: Container(
                              width: 390,
                              height: 844,
                              decoration: BoxDecoration(
                                border: Border.all(
                                  color: const Color(0xFFE9E4F2),
                                  width: 8,
                                ),
                                borderRadius: BorderRadius.circular(44),
                              ),
                              child: Theme(
                                data: AppTheme.lightTheme,
                                child: SizedBox(
                                  width: 390,
                                  height: 844,
                                  child: builder(ValueKey('${screenName}_light')),
                                ),
                              ),
                            ),
                          ),
                          const SizedBox(width: 48),
                          ClipRRect(
                            borderRadius: BorderRadius.circular(44),
                            child: Container(
                              width: 390,
                              height: 844,
                              decoration: BoxDecoration(
                                border: Border.all(
                                  color: const Color(0xFF2B253E),
                                  width: 8,
                                ),
                                borderRadius: BorderRadius.circular(44),
                              ),
                              child: Theme(
                                data: AppTheme.darkTheme,
                                child: SizedBox(
                                  width: 390,
                                  height: 844,
                                  child: builder(ValueKey('${screenName}_dark')),
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    ),
  );

  await tester.pump(const Duration(milliseconds: 300));

  final boundary =
      combinedKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
  final image = await boundary.toImage(pixelRatio: 2.0);
  final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
  final pngBytes = byteData!.buffer.asUint8List();

  final outPath = 'stitch_out/theme_renders/${screenName}_comparison.png';
  final file = File(outPath);
  file.parent.createSync(recursive: true);
  file.writeAsBytesSync(pngBytes);
  print('SUCCESS: Rendered $outPath (${image.width}x${image.height})');
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
  });

  testWidgets('Render Batch 2 Screens (Vocabulary & Demographics 1)',
      (WidgetTester tester) async {
    tester.view.physicalSize = const Size(1000 * 2, 1000 * 2);
    tester.view.devicePixelRatio = 2.0;

    await _renderScreenPair(
      tester,
      screenName: 'vocabulary_survey',
      builder: (key) => VocabularySurveyScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'intermediate_vocabulary',
      builder: (key) => IntermediateVocabularyScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'advanced_vocabulary',
      builder: (key) => AdvancedVocabularyScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'vocabulary_test_result',
      builder: (key) => VocabularyTestResultScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'user_name',
      builder: (key) => UserNameScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'personal_interests',
      builder: (key) => PersonalInterestsScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'age_selection',
      builder: (key) => AgeSelectionScreen(key: key),
    );

    print('FINISHED BATCH 2 RENDERING');
    exit(0);
  });
}
