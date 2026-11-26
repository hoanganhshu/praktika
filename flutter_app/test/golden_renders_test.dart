import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:meliya_flutter/core/theme/meliya_theme.dart';
import 'package:meliya_flutter/features/handwriting/handwriting_screen.dart';
import 'package:meliya_flutter/features/home/home_shell.dart';
import 'package:meliya_flutter/features/lesson/adjust_plan_screen.dart';
import 'package:meliya_flutter/features/lesson/day_streak_sheet.dart';
import 'package:meliya_flutter/features/onboarding/onboarding_flow_screen.dart';
import 'package:meliya_flutter/features/practice/practice_screen.dart';
import 'package:meliya_flutter/features/profile/profile_screen.dart';
import 'package:meliya_flutter/features/profile/settings_screen.dart';
import 'package:meliya_flutter/features/pronunciation/pronunciation_screen.dart';
import 'package:meliya_flutter/features/quiz/flashcard_quiz_screen.dart';
import 'package:meliya_flutter/features/tutors/tutor_selection_screen.dart';
import 'package:meliya_flutter/features/vocabulary/today_flashcard_screen.dart';
import 'package:meliya_flutter/features/vocabulary/vocabulary_deck_screen.dart';
import 'package:meliya_flutter/features/vocabulary/vocabulary_screen.dart';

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
  if (added) {
    await loader.load();
  }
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
  await _loadFont('SegoeUI', [
    '$winFonts\\segoeui.ttf',
    '$winFonts\\segoeuib.ttf',
  ]);
  await _loadFont('MSYH', [
    '$winFonts\\msyh.ttc',
    '$winFonts\\msyhbd.ttc',
  ]);
  await _loadFont('serif', [
    '$winFonts\\simsun.ttc',
    '$winFonts\\msyh.ttc',
  ]);
  await _loadFont('SegoeEmoji', ['$winFonts\\seguiemj.ttf']);
}

ThemeData _testTheme() {
  final base = MeliyaTheme.dark;
  const fallback = ['SegoeUI', 'MSYH', 'SegoeEmoji', 'Roboto'];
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
          fontFamilyFallback: ['SegoeUI', 'MSYH', 'SegoeEmoji'],
        ),
        child: child,
      ),
    ),
  );

  // Precache every asset image in the widget tree so photos render sharply
  await tester.runAsync(() async {
    final elements = find.byType(Image).evaluate().toList();
    for (final el in elements) {
      final img = el.widget as Image;
      await precacheImage(img.image, el);
    }
  });
  await tester.pump(const Duration(milliseconds: 250));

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

  testWidgets('render tutor_selection', (t) => _renderGolden(
    t,
    'tutor_selection',
    TutorSelectionScreen(initialTutor: 'leo', onContinue: (_) {}),
  ));

  testWidgets('render onboarding_tutor_selection', (t) => _renderGolden(
    t,
    'onboarding_tutor_selection',
    OnboardingFlowScreen(
      initialStepIndex: OnboardingStep.tutorSelection.index,
      onFinished: () {},
    ),
  ));

  testWidgets('render onboarding_building_experience', (t) => _renderGolden(
    t,
    'onboarding_building_experience',
    OnboardingFlowScreen(
      initialStepIndex: OnboardingStep.buildingExperience.index,
      onFinished: () {},
    ),
  ));

  testWidgets('render onboarding_age', (t) => _renderGolden(
    t,
    'onboarding_age',
    OnboardingFlowScreen(
      initialStepIndex: OnboardingStep.age.index,
      onFinished: () {},
    ),
  ));

  testWidgets('render lesson_roadmap', (t) => _renderGolden(
    t,
    'lesson_roadmap',
    HomeShell(selectedTutor: 'leo', onChangeTutor: () {}),
  ));

  testWidgets('render adjust_plan', (t) => _renderGolden(
    t,
    'adjust_plan',
    const AdjustPlanScreen(),
  ));

  testWidgets('render day_streak', (t) => _renderGolden(
    t,
    'day_streak',
    const Scaffold(
      backgroundColor: Colors.black,
      body: Align(alignment: Alignment.bottomCenter, child: DayStreakSheet()),
    ),
  ));

  testWidgets('render practice', (t) => _renderGolden(
    t,
    'practice',
    const Scaffold(body: PracticeScreen()),
  ));

  testWidgets('render pronunciation', (t) => _renderGolden(
    t,
    'pronunciation',
    const PronunciationScreen(),
  ));

  testWidgets('render handwriting', (t) => _renderGolden(
    t,
    'handwriting',
    const HandwritingScreen(),
  ));

  testWidgets('render flashcard_quiz', (t) => _renderGolden(
    t,
    'flashcard_quiz',
    const FlashcardQuizScreen(),
  ));

  testWidgets('render vocabulary', (t) => _renderGolden(
    t,
    'vocabulary',
    const Scaffold(body: VocabularyScreen()),
  ));

  testWidgets('render vocabulary_deck', (t) => _renderGolden(
    t,
    'vocabulary_deck',
    const VocabularyDeckScreen(),
  ));

  testWidgets('render today_flashcard', (t) => _renderGolden(
    t,
    'today_flashcard',
    const TodayFlashcardScreen(),
  ));

  testWidgets('render profile', (t) => _renderGolden(
    t,
    'profile',
    Scaffold(body: ProfileScreen(tutorId: 'leo', onChangeTutor: () {})),
  ));

  testWidgets('render settings', (t) => _renderGolden(
    t,
    'settings',
    SettingsScreen(tutorName: 'Leo', onChangeTutor: () {}),
  ));
}
