// test/render_superior_experience_test.dart
// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/superior_experience/views/superior_experience_screen.dart';
import 'package:praktika/features/superior_experience/views/widgets/tutors_illustration_widget.dart';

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

  // Load Arial Black
  const ariblkPath = r'C:\Windows\Fonts\ariblk.ttf';
  if (File(ariblkPath).existsSync()) {
    final bytes = File(ariblkPath).readAsBytesSync();
    final loader = FontLoader('Arial Black');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();
  }
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
    await TutorsIllustrationWidget.preDecodeAsset();
  });

  testWidgets('Render SuperiorExperienceScreen to PNG', (WidgetTester tester) async {
    final GlobalKey repaintKey = GlobalKey();

    tester.view.physicalSize = const Size(390 * 2, 844 * 2);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      MaterialApp(
        debugShowCheckedModeBanner: false,
        themeMode: ThemeMode.dark,
        darkTheme: ThemeData(
          brightness: Brightness.dark,
          scaffoldBackgroundColor: const Color(0xFF130F24),
          fontFamily: 'Segoe UI',
          useMaterial3: true,
        ),
        home: SizedBox(
          width: 390,
          height: 844,
          child: RepaintBoundary(
            key: repaintKey,
            child: const SuperiorExperienceScreen(),
          ),
        ),
      ),
    );

    await tester.pump(const Duration(milliseconds: 500));

    try {
      final boundary = repaintKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
      final image = await boundary.toImage(pixelRatio: 2.0);
      final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
      final pngBytes = byteData!.buffer.asUint8List();

      final outDir = Directory('stitch_out/screen_329e');
      if (!outDir.existsSync()) {
        outDir.createSync(recursive: true);
      }
      final outFile = File('stitch_out/screen_329e/rendered_flutter.png');
      outFile.writeAsBytesSync(pngBytes);
      print('Rendered successfully: ${outFile.path} (${image.width}x${image.height})');
    } catch (e, st) {
      print('ERROR: $e\n$st');
    }
  });
}
