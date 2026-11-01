// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/learning_goal/views/learning_goal_screen.dart';
import 'package:praktika/features/learning_goal/views/widgets/goal_icon_widget.dart';

Future<void> _loadFonts() async {
  // Load Material Icons
  const iconsPath = r'C:\src\flutter\bin\cache\artifacts\material_fonts\MaterialIcons-Regular.otf';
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

    final robotoLoader = FontLoader('Roboto');
    robotoLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await robotoLoader.load();
  }
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
    await GoalIconWidget.preDecodeAssets();
  });

  testWidgets('Render LearningGoalScreen to PNG', (WidgetTester tester) async {
    FlutterError.onError = (FlutterErrorDetails details) {
      print('FLUTTER ERROR: ${details.exception}');
      print(details.stack);
    };

    final GlobalKey repaintKey = GlobalKey();

    // 390 x 884 (matching 226x512 ratio 0.4414 of Stitch reference)
    tester.view.physicalSize = const Size(390 * 2, 884 * 2);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    print('DEBUG: Before pumpWidget');
    await tester.pumpWidget(
      MaterialApp(
        debugShowCheckedModeBanner: false,
        themeMode: ThemeMode.dark,
        darkTheme: ThemeData(
          brightness: Brightness.dark,
          scaffoldBackgroundColor: const Color(0xFF0D0E12),
          fontFamily: 'Segoe UI',
          useMaterial3: true,
        ),
        home: SizedBox(
          width: 390,
          height: 884,
          child: RepaintBoundary(
            key: repaintKey,
            child: const LearningGoalScreen(),
          ),
        ),
      ),
    );
    print('DEBUG: After pumpWidget');

    // Pump a single frame with duration to avoid infinite frame scheduling
    await tester.pump(const Duration(milliseconds: 500));
    try {
      print('DEBUG: Before toImage');
      final boundary = repaintKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
      final image = await boundary.toImage(pixelRatio: 1.0);
      print('DEBUG: After toImage, size: ${image.width}x${image.height}');
      final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
      final pngBytes = byteData!.buffer.asUint8List();

      final outDir = Directory('stitch_out/screen_b78b');
      if (!outDir.existsSync()) {
        outDir.createSync(recursive: true);
      }
      final outFile = File('stitch_out/screen_b78b/rendered_flutter.png');
      outFile.writeAsBytesSync(pngBytes);
      print('DEBUG: Done writing PNG (${pngBytes.length} bytes)');
    } catch (e, st) {
      print('ERROR: $e\n$st');
    }
  });
}
