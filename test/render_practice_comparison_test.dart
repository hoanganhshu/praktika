// test/render_practice_comparison_test.dart
// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:praktika/core/theme/app_theme.dart';
import 'package:praktika/features/practice/views/practice_screen.dart';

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

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
  });

  testWidgets('Render Practice Screen Light and Dark Side-by-Side',
      (WidgetTester tester) async {
    // Kích thước đủ rộng cho 2 màn hình 390px + khoảng cách + padding
    tester.view.physicalSize = const Size(1000 * 2, 1000 * 2);
    tester.view.devicePixelRatio = 2.0;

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
                        // Header so sánh
                        const Padding(
                          padding: EdgeInsets.only(bottom: 24),
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              SizedBox(
                                width: 390,
                                child: Text(
                                  '☀️ THEME LIGHT: LAVENDER WHITE',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    fontFamily: 'Segoe UI',
                                    fontSize: 16,
                                    fontWeight: FontWeight.w800,
                                    color: Color(0xFFC9A7FF),
                                    letterSpacing: 1.0,
                                  ),
                                ),
                              ),
                              SizedBox(width: 48),
                              SizedBox(
                                width: 390,
                                child: Text(
                                  '🌙 THEME DARK: LAVENDER DARK',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    fontFamily: 'Segoe UI',
                                    fontSize: 16,
                                    fontWeight: FontWeight.w800,
                                    color: Color(0xFFA875F5),
                                    letterSpacing: 1.0,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),

                        // Hai màn hình đặt cạnh nhau
                        Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            // Cột Theme Light: Lavender White
                            ClipRRect(
                              borderRadius: BorderRadius.circular(32),
                              child: Container(
                                decoration: BoxDecoration(
                                  borderRadius: BorderRadius.circular(32),
                                  border: Border.all(
                                    color: const Color(0xFF332D48),
                                    width: 2,
                                  ),
                                ),
                                child: Theme(
                                  data: AppTheme.lightTheme,
                                  child: const SizedBox(
                                    width: 390,
                                    height: 844,
                                    child: PracticeScreen(
                                      key: ValueKey('practice_light'),
                                      showStatusBar: true,
                                    ),
                                  ),
                                ),
                              ),
                            ),
                            const SizedBox(width: 48),
                            // Cột Theme Dark: Lavender Dark
                            ClipRRect(
                              borderRadius: BorderRadius.circular(32),
                              child: Container(
                                decoration: BoxDecoration(
                                  borderRadius: BorderRadius.circular(32),
                                  border: Border.all(
                                    color: const Color(0xFF332D48),
                                    width: 2,
                                  ),
                                ),
                                child: Theme(
                                  data: AppTheme.darkTheme,
                                  child: const SizedBox(
                                    width: 390,
                                    height: 844,
                                    child: PracticeScreen(
                                      key: ValueKey('practice_dark'),
                                      showStatusBar: true,
                                    ),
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

    await tester.runAsync(() async {
      for (final element in find.byType(Image).evaluate()) {
        final widget = element.widget as Image;
        try {
          await precacheImage(widget.image, element);
        } catch (_) {}
      }
      await Future.delayed(const Duration(milliseconds: 150));
    });

    await tester.pump();
    await tester.pump(const Duration(milliseconds: 500));

    final boundary =
        combinedKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
    final image = await boundary.toImage(pixelRatio: 2.0);
    final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
    final pngBytes = byteData!.buffer.asUint8List();

    const outPath = 'stitch_out/theme_renders/practice_comparison.png';
    final file = File(outPath);
    file.parent.createSync(recursive: true);
    file.writeAsBytesSync(pngBytes);
    print('SUCCESS: Rendered $outPath (${image.width}x${image.height})');

    exit(0);
  });
}
