import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/core/theme/app_colors.dart';
import 'package:praktika/features/language_selection/views/language_selection_screen.dart';

Future<void> _loadFonts() async {
  // Load Material Icons
  const iconsPath = r'C:\src\flutter\bin\cache\artifacts\material_fonts\MaterialIcons-Regular.otf';
  if (File(iconsPath).existsSync()) {
    final bytes = File(iconsPath).readAsBytesSync();
    final loader = FontLoader('MaterialIcons');
    loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await loader.load();
  }

  // Load Segoe UI / Arial as default sans-serif font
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

  // Load CJK font for Chinese, Japanese
  const yaheiPath = r'C:\Windows\Fonts\msyh.ttc';
  if (File(yaheiPath).existsSync()) {
    final bytes = File(yaheiPath).readAsBytesSync();
    final cjkLoader = FontLoader('Microsoft YaHei');
    cjkLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await cjkLoader.load();
  }

  // Load Korean (Malgun Gothic)
  const malgunPath = r'C:\Windows\Fonts\malgun.ttf';
  if (File(malgunPath).existsSync()) {
    final bytes = File(malgunPath).readAsBytesSync();
    final koreanLoader = FontLoader('Malgun Gothic');
    koreanLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await koreanLoader.load();
  }

  // Load Thai (Tahoma)
  const tahomaPath = r'C:\Windows\Fonts\tahoma.ttf';
  if (File(tahomaPath).existsSync()) {
    final bytes = File(tahomaPath).readAsBytesSync();
    final thaiLoader = FontLoader('Tahoma');
    thaiLoader.addFont(Future.value(ByteData.view(bytes.buffer)));
    await thaiLoader.load();
  }
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadFonts();
  });

  testWidgets('Render LanguageSelectionScreen to PNG with real typography', (WidgetTester tester) async {
    final GlobalKey repaintKey = GlobalKey();

    // Screen height 844 to comfortably fit all 4 rows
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
          scaffoldBackgroundColor: AppColors.background,
          fontFamily: 'Segoe UI',
          fontFamilyFallback: const ['Microsoft YaHei', 'Malgun Gothic', 'Tahoma', 'Segoe UI Emoji', 'sans-serif'],
          useMaterial3: true,
        ),
        home: RepaintBoundary(
          key: repaintKey,
          child: const LanguageSelectionScreen(),
        ),
      ),
    );

    await tester.pump(const Duration(milliseconds: 500));

    final boundary = repaintKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
    final image = await boundary.toImage(pixelRatio: 1.0);
    final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
    final pngBytes = byteData!.buffer.asUint8List();

    final outFile = File('stitch_out/target_screen/rendered_flutter.png');
    outFile.writeAsBytesSync(pngBytes);
  });
}
