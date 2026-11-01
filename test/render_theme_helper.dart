// test/render_theme_helper.dart
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/core/theme/app_theme.dart';

Future<void> loadFonts() async {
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

  // Load Microsoft YaHei for Chinese characters
  const yaheiPath = r'C:\Windows\Fonts\msyh.ttc';
  if (File(yaheiPath).existsSync()) {
    final bytes = File(yaheiPath).readAsBytesSync();
    final cjkLoader = FontLoader('Microsoft YaHei');
    cjkLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await cjkLoader.load();
  }
}

Widget buildThemeComparison({
  required String screenName,
  required Widget Function(Key key) builder,
}) {
  return Scaffold(
    backgroundColor: const Color(0xFF14121E),
    body: Center(
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        child: SingleChildScrollView(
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
  );
}

Future<void> renderComparisonScreen(
  WidgetTester tester, {
  required String screenName,
  required Widget Function(Key key) builder,
}) async {
  tester.view.physicalSize = const Size(1000 * 2, 1000 * 2);
  tester.view.devicePixelRatio = 2.0;

  final combinedKey = GlobalKey();

  await tester.pumpWidget(
    MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      home: RepaintBoundary(
        key: combinedKey,
        child: buildThemeComparison(screenName: screenName, builder: builder),
      ),
    ),
  );

  // Precache all images in async zone to ensure full decoding
  await tester.runAsync(() async {
    for (final element in find.byType(Image).evaluate()) {
      final widget = element.widget as Image;
      try {
        await precacheImage(widget.image, element);
      } catch (_) {}
    }
    await Future.delayed(const Duration(milliseconds: 100));
  });

  await tester.pump();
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
  stdout.writeln('SUCCESS: Rendered $outPath (${image.width}x${image.height})');
  exit(0);
}
