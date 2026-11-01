import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/proficiency_selection/views/proficiency_selection_screen.dart';

Future<void> _loadFonts() async {
  // Load Material Icons
  const iconsPath = r'C:\src\flutter\bin\cache\artifacts\material_fonts\MaterialIcons-Regular.otf';
  if (File(iconsPath).existsSync()) {
    final bytes = File(iconsPath).readAsBytesSync();
    final loader = FontLoader('MaterialIcons');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();
  }

  // Load Segoe UI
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
  });

  testWidgets('Render ProficiencySelectionScreen to PNG', (WidgetTester tester) async {
    final GlobalKey repaintKey = GlobalKey();

    // 390 x 1014 (matching 197x512 aspect ratio of Stitch reference preview)
    tester.view.physicalSize = const Size(390 * 2, 1014 * 2);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      MaterialApp(
        debugShowCheckedModeBanner: false,
        themeMode: ThemeMode.dark,
        darkTheme: ThemeData(
          brightness: Brightness.dark,
          scaffoldBackgroundColor: const Color(0xFF0F0F13),
          fontFamily: 'Segoe UI',
          useMaterial3: true,
        ),
        home: RepaintBoundary(
          key: repaintKey,
          child: const ProficiencySelectionScreen(),
        ),
      ),
    );

    await tester.pump(const Duration(milliseconds: 500));

    final boundary = repaintKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
    final image = await boundary.toImage(pixelRatio: 1.0);
    final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
    final pngBytes = byteData!.buffer.asUint8List();

    final outDir = Directory('stitch_out/screen_goal');
    if (!outDir.existsSync()) {
      outDir.createSync(recursive: true);
    }
    final outFile = File('stitch_out/screen_goal/rendered_flutter.png');
    outFile.writeAsBytesSync(pngBytes);
  });
}
