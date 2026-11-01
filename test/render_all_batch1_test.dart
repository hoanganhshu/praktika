// test/render_all_batch1_test.dart
// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:praktika/core/theme/app_theme.dart';
import 'package:praktika/features/learning_goal/views/learning_goal_screen.dart';
import 'package:praktika/features/learning_context/views/learning_context_screen.dart';
import 'package:praktika/features/proficiency_selection/views/proficiency_selection_screen.dart';
import 'package:praktika/features/target_proficiency/views/target_proficiency_screen.dart';
import 'package:praktika/features/learning_methods/views/learning_methods_screen.dart';
import 'package:praktika/features/last_study_time/views/last_study_time_screen.dart';
import 'package:praktika/features/learning_experience/views/learning_experience_screen.dart';
import 'package:praktika/features/learning_goal/views/widgets/goal_icon_widget.dart';
import 'package:praktika/features/learning_context/views/widgets/context_icon_widget.dart';
import 'package:praktika/features/target_proficiency/views/widgets/proficiency_goal_icon_widget.dart';
import 'package:praktika/features/learning_methods/views/widgets/learning_method_icon_widget.dart';
import 'package:praktika/features/last_study_time/views/widgets/last_study_time_icon_widget.dart';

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
  stdout.writeln('DEBUG: Starting $screenName');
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
  stdout.writeln('DEBUG: Pumped widget $screenName');

  await tester.pump(const Duration(milliseconds: 300));
  stdout.writeln('DEBUG: Pumped duration $screenName');

  final boundary =
      combinedKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
  final image = await boundary.toImage(pixelRatio: 2.0);
  final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
  final pngBytes = byteData!.buffer.asUint8List();

  final outPath = 'stitch_out/theme_renders/${screenName}_comparison.png';
  final file = File(outPath);
  file.parent.createSync(recursive: true);
  file.writeAsBytesSync(pngBytes);
  stdout.writeln('SUCCESS: Rendered $outPath (${image.width}x${image.height})');
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
  });

  testWidgets('Render Batch 1 Screens (Goals & Methods)',
      (WidgetTester tester) async {
    tester.view.physicalSize = const Size(1000 * 2, 1000 * 2);
    tester.view.devicePixelRatio = 2.0;

    await _renderScreenPair(
      tester,
      screenName: 'learning_goal',
      builder: (key) => LearningGoalScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'learning_context',
      builder: (key) => LearningContextScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'proficiency_selection',
      builder: (key) => ProficiencySelectionScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'target_proficiency',
      builder: (key) => TargetProficiencyScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'learning_methods',
      builder: (key) => LearningMethodsScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'last_study_time',
      builder: (key) => LastStudyTimeScreen(key: key),
    );

    await _renderScreenPair(
      tester,
      screenName: 'learning_experience',
      builder: (key) => LearningExperienceScreen(key: key),
    );

    stdout.writeln('FINISHED BATCH 1 RENDERING');
    exit(0);
  });
}
