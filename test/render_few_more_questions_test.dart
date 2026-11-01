// test/render_few_more_questions_test.dart
// ignore_for_file: avoid_print
import 'dart:io';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/few_more_questions/models/few_more_questions_model.dart';
import 'package:praktika/features/few_more_questions/viewmodels/few_more_questions_viewmodel.dart';
import 'package:praktika/features/few_more_questions/views/few_more_questions_screen.dart';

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
  });

  testWidgets('Render FewMoreQuestionsScreen to PNG', (WidgetTester tester) async {
    final GlobalKey repaintKey = GlobalKey();

    tester.view.physicalSize = const Size(390 * 2, 844 * 2);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    // Read illustration bytes
    final imageFile = File('assets/images/few_more_questions.png');
    Uint8List? imageBytes;
    if (imageFile.existsSync()) {
      imageBytes = imageFile.readAsBytesSync();
    }

    final model = FewMoreQuestionsModel(imageBytes: imageBytes);
    final viewModel = FewMoreQuestionsViewModel(model: model);

    await tester.pumpWidget(
      MaterialApp(
        debugShowCheckedModeBanner: false,
        themeMode: ThemeMode.dark,
        darkTheme: ThemeData(
          brightness: Brightness.dark,
          scaffoldBackgroundColor: const Color(0xFF12101E),
          fontFamily: 'Segoe UI',
          useMaterial3: true,
        ),
        home: SizedBox(
          width: 390,
          height: 844,
          child: RepaintBoundary(
            key: repaintKey,
            child: FewMoreQuestionsScreen(viewModel: viewModel),
          ),
        ),
      ),
    );

    // Precache in async engine zone
    if (imageBytes != null) {
      await tester.runAsync(() async {
        final element = tester.element(find.byType(FewMoreQuestionsScreen));
        await precacheImage(MemoryImage(imageBytes!), element);
      });
    }

    await tester.pumpAndSettle();

    try {
      final boundary = repaintKey.currentContext!.findRenderObject() as RenderRepaintBoundary;
      final image = await boundary.toImage(pixelRatio: 2.0);
      final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
      final pngBytes = byteData!.buffer.asUint8List();

      final outDir = Directory('stitch_out/screen_4ece');
      if (!outDir.existsSync()) {
        outDir.createSync(recursive: true);
      }
      final outFile = File('stitch_out/screen_4ece/rendered_flutter.png');
      outFile.writeAsBytesSync(pngBytes);
      print('Rendered successfully: ${outFile.path} (${image.width}x${image.height})');
    } catch (e, st) {
      print('ERROR: $e\n$st');
    }
  });
}
