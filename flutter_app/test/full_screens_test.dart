import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:meliya_flutter/core/theme/meliya_theme.dart';
import 'package:meliya_flutter/features/auth/login_screen.dart';
import 'package:meliya_flutter/features/avatar/avatar_tutor_screen.dart';
import 'package:meliya_flutter/features/language/language_selection_screen.dart';
import 'package:meliya_flutter/features/onboarding/onboarding_flow_screen.dart';
import 'package:meliya_flutter/features/practice/practice_collections_screen.dart';
import 'package:meliya_flutter/features/premium/premium_screen.dart';
import 'package:meliya_flutter/features/profile/app_language_screen.dart';
import 'package:meliya_flutter/features/profile/completed_lessons_screen.dart';
import 'package:meliya_flutter/features/profile/native_language_screen.dart';
import 'package:meliya_flutter/features/profile/notification_screen.dart';
import 'package:meliya_flutter/features/vocabulary/dictionary_word_screen.dart';
import 'package:meliya_flutter/features/vocabulary/single_flashcard_screen.dart';

Future<void> _loadFont(String family, List<String> paths) async {
  final loader = FontLoader(family);
  var added = false;
  for (final path in paths) {
    final f = File(path);
    if (f.existsSync()) {
      final bytes = await f.readAsBytes();
      loader.addFont(Future.value(ByteData.sublistView(bytes)));
      added = true;
    }
  }
  if (added) await loader.load();
}

Future<void> _loadRealFonts() async {
  const sdkFonts = r'C:\src\flutter\bin\cache\artifacts\material_fonts';
  const winFonts = r'C:\Windows\Fonts';

  await _loadFont('MaterialIcons', ['$sdkFonts\\materialicons-regular.otf']);
  await _loadFont('Roboto', [
    '$sdkFonts\\roboto-regular.ttf',
    '$sdkFonts\\roboto-medium.ttf',
    '$sdkFonts\\roboto-bold.ttf',
    '$sdkFonts\\roboto-black.ttf',
  ]);
  await _loadFont('SegoeUI', ['$winFonts\\segoeui.ttf', '$winFonts\\segoeuib.ttf']);
  await _loadFont('MSYH', ['$winFonts\\msyh.ttc', '$winFonts\\msyhbd.ttc']);
  await _loadFont('Malgun', ['$winFonts\\malgun.ttf', '$winFonts\\malgunbd.ttf']);
  await _loadFont('Leelawadee', ['$winFonts\\leelawui.ttf', '$winFonts\\leeluisl.ttf', '$winFonts\\tahoma.ttf']);
  await _loadFont('SegoeEmoji', ['$winFonts\\seguiemj.ttf']);
}

ThemeData _testTheme() {
  final base = MeliyaTheme.dark;
  const fallback = ['SegoeUI', 'MSYH', 'Malgun', 'Leelawadee', 'SegoeEmoji', 'Roboto'];
  return base.copyWith(
    textTheme: base.textTheme.apply(
      fontFamily: 'Roboto',
      fontFamilyFallback: fallback,
    ),
  );
}

Future<void> _renderGolden(
  WidgetTester tester,
  String name,
  Widget child,
) async {
  tester.view.physicalSize = const Size(780, 1688);
  tester.view.devicePixelRatio = 2.0;
  addTearDown(() {
    tester.view.resetPhysicalSize();
    tester.view.resetDevicePixelRatio();
  });

  await tester.pumpWidget(
    MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: _testTheme(),
      home: DefaultTextStyle.merge(
        style: const TextStyle(
          fontFamily: 'Roboto',
          fontFamilyFallback: ['SegoeUI', 'MSYH', 'Malgun', 'Leelawadee', 'SegoeEmoji'],
        ),
        child: child,
      ),
    ),
  );

  await tester.runAsync(() async {
    final elements = find.byType(Image).evaluate().toList();
    for (final el in elements) {
      final img = el.widget as Image;
      await precacheImage(img.image, el);
    }
  });
  await tester.pump(const Duration(milliseconds: 200));

  await expectLater(
    find.byType(MaterialApp),
    matchesGoldenFile('goldens/$name.png'),
  );
}

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await _loadRealFonts();
  });

  // Batch A: 11 functional screens
  testWidgets('render avatar_tutor', (t) => _renderGolden(t, 'avatar_tutor', const AvatarTutorScreen()));
  testWidgets('render premium', (t) => _renderGolden(t, 'premium', const PremiumScreen()));
  testWidgets('render notifications', (t) => _renderGolden(t, 'notifications', const NotificationScreen()));
  testWidgets('render app_language', (t) => _renderGolden(t, 'app_language', const AppLanguageScreen()));
  testWidgets('render native_language', (t) => _renderGolden(t, 'native_language', const NativeLanguageScreen()));
  testWidgets('render language_selection', (t) => _renderGolden(t, 'language_selection', const LanguageSelectionScreen()));
  testWidgets('render word_of_day', (t) => _renderGolden(t, 'word_of_day', const SingleFlashcardScreen()));
  testWidgets('render dictionary_word', (t) => _renderGolden(t, 'dictionary_word', const DictionaryWordScreen()));
  testWidgets('render completed_lessons', (t) => _renderGolden(t, 'completed_lessons', const CompletedLessonsScreen()));
  testWidgets('render practice_collections', (t) => _renderGolden(t, 'practice_collections', const PracticeCollectionsScreen()));
  testWidgets('render login', (t) => _renderGolden(t, 'login', LoginScreen(onAuthenticated: () {})));

  // Batch B: Key Onboarding Stitch screens + full 23-step walkthrough test
  testWidgets('render onboarding_age', (t) => _renderGolden(
    t,
    'onboarding_age',
    OnboardingFlowScreen(initialStepIndex: OnboardingStep.age.index, onFinished: () {}),
  ));
  testWidgets('render onboarding_level', (t) => _renderGolden(
    t,
    'onboarding_level',
    OnboardingFlowScreen(initialStepIndex: OnboardingStep.currentLevel.index, onFinished: () {}),
  ));
  testWidgets('render onboarding_interests', (t) => _renderGolden(
    t,
    'onboarding_interests',
    OnboardingFlowScreen(initialStepIndex: OnboardingStep.interests.index, onFinished: () {}),
  ));
  testWidgets('render onboarding_vocab_a1', (t) => _renderGolden(
    t,
    'onboarding_vocab_a1',
    OnboardingFlowScreen(initialStepIndex: OnboardingStep.vocabularyA1.index, onFinished: () {}),
  ));
  testWidgets('render onboarding_personalized_plan', (t) => _renderGolden(
    t,
    'onboarding_personalized_plan',
    OnboardingFlowScreen(initialStepIndex: OnboardingStep.personalizedPlan.index, onFinished: () {}),
  ));

  testWidgets('full 23-step OnboardingFlowScreen completes end-to-end without overflow', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(780, 1688);
    tester.view.devicePixelRatio = 2.0;
    addTearDown(() {
      tester.view.resetPhysicalSize();
      tester.view.resetDevicePixelRatio();
    });

    var finished = false;
    await tester.pumpWidget(
      MaterialApp(
        theme: _testTheme(),
        home: OnboardingFlowScreen(onFinished: () => finished = true),
      ),
    );
    await tester.pump();

    for (var i = 0; i < OnboardingStep.values.length; i++) {
      expect(find.text('Tiếp tục'), findsOneWidget);
      await tester.tap(find.text('Tiếp tục'));
      await tester.pump(const Duration(milliseconds: 100));
    }
    expect(finished, isTrue);
  });
}
