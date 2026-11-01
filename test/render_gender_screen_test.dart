import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/gender_selection/views/gender_selection_screen.dart';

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

  // Load Segoe UI Emoji
  const emojiPath = r'C:\Windows\Fonts\seguiemj.ttf';
  if (File(emojiPath).existsSync()) {
    final bytes = File(emojiPath).readAsBytesSync();
    final loader = FontLoader('Segoe UI Emoji');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();
  }
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
  });

  testWidgets('Render GenderSelectionScreen to PNG', (WidgetTester tester) async {
    final GlobalKey repaintKey = GlobalKey();

    // 390 x 600 (matching 333x512 aspect ratio of Stitch design preview)
    tester.view.physicalSize = const Size(390 * 2, 600 * 2);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      MaterialApp(
        debugShowCheckedModeBanner: false,
        themeMode: ThemeMode.dark,
        darkTheme: ThemeData(
          brightness: Brightness.dark,
          scaffoldBackgroundColor: const Color(0xFF0D0D11),
          fontFamily: 'Segoe UI',
          fontFamilyFallback: const ['Segoe UI Emoji', 'sans-serif'],
          useMaterial3: true,
        ),
        home: RepaintBoundary(
          key: repaintKey,
          child: const GenderSelectionScreen(showBottomButton: false),
        ),
      ),
    );

    await tester.pump(const Duration(milliseconds: 500));

    final boundary = repaintKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
    final image = await boundary.toImage(pixelRatio: 1.0);
    final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
    final pngBytes = byteData!.buffer.asUint8List();

    final outDir = Directory('stitch_out/screen_level');
    if (!outDir.existsSync()) {
      outDir.createSync(recursive: true);
    }
    final outFile = File('stitch_out/screen_level/rendered_flutter.png');
    outFile.writeAsBytesSync(pngBytes);
  });
}
