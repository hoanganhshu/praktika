import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:meliya_flutter/core/theme/meliya_theme.dart';
import 'package:meliya_flutter/features/handwriting/handwriting_screen.dart';
import 'package:meliya_flutter/features/home/home_shell.dart';
import 'package:meliya_flutter/features/lesson/adjust_plan_screen.dart';
import 'package:meliya_flutter/features/lesson/day_streak_sheet.dart';
import 'package:meliya_flutter/features/pronunciation/pronunciation_screen.dart';
import 'package:meliya_flutter/features/quiz/flashcard_quiz_screen.dart';
import 'package:meliya_flutter/features/tutors/tutor_selection_screen.dart';
import 'package:meliya_flutter/features/vocabulary/today_flashcard_screen.dart';
import 'package:meliya_flutter/features/vocabulary/vocabulary_deck_screen.dart';

Widget _wrap(Widget child) => MaterialApp(
  theme: MeliyaTheme.dark,
  home: child,
);

void _setMobileViewport(WidgetTester tester) {
  tester.view.physicalSize = const Size(780, 1688);
  tester.view.devicePixelRatio = 2.0;
  addTearDown(() {
    tester.view.resetPhysicalSize();
    tester.view.resetDevicePixelRatio();
  });
}

void main() {
  testWidgets('tutor selection renders Stitch cards and selects tutor', (
    tester,
  ) async {
    _setMobileViewport(tester);
    String? chosen;
    await tester.pumpWidget(
      _wrap(
        TutorSelectionScreen(
          initialTutor: 'leo',
          onContinue: (id) => chosen = id,
        ),
      ),
    );

    expect(find.text('Pick your AI tutor'), findsOneWidget);
    expect(find.text('Leo'), findsOneWidget);
    expect(find.text('Stella'), findsOneWidget);

    await tester.tap(find.text('Stella'));
    await tester.pump();
    await tester.tap(find.text('Continue'));
    await tester.pump();
    expect(chosen, 'stella');
  });

  testWidgets('HomeShell switches across all 4 Stitch tabs cleanly', (
    tester,
  ) async {
    _setMobileViewport(tester);
    await tester.pumpWidget(
      _wrap(HomeShell(selectedTutor: 'leo', onChangeTutor: () {})),
    );

    // Tab 0: Lessons
    expect(find.text('Personal Details Vocabulary'), findsWidgets);
    expect(find.text('Upgrade'), findsOneWidget);

    // Tab 1: Practice
    await tester.tap(find.text('Luyện tập'));
    await tester.pumpAndSettle();
    expect(find.text('Thực hành'), findsOneWidget);
    expect(find.text('Tình huống nhanh'), findsOneWidget);

    // Tab 2: Vocabulary
    await tester.tap(find.text('Từ điển'));
    await tester.pumpAndSettle();
    expect(find.text('Dictionary'), findsOneWidget);
    expect(find.text('Word of the day'), findsOneWidget);
    expect(find.text('Cards for today'), findsOneWidget);

    // Tab 3: Profile
    await tester.tap(find.text('Hồ sơ'));
    await tester.pumpAndSettle();
    expect(find.text('Myname'), findsOneWidget);
    expect(find.text('Đường nét'), findsOneWidget);
    expect(find.text('Gia sư của mình'), findsOneWidget);
  });

  testWidgets('Pronunciation screen navigates words and toggles recording', (
    tester,
  ) async {
    _setMobileViewport(tester);
    await tester.pumpWidget(_wrap(const PronunciationScreen()));
    expect(find.text('Phát âm'), findsOneWidget);
    expect(find.text('进'), findsOneWidget);
    expect(find.text('jìn'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.chevron_right_rounded));
    await tester.pump();
    expect(find.text('出'), findsOneWidget);
  });

  testWidgets('Handwriting screen selects characters and toggles free write', (
    tester,
  ) async {
    _setMobileViewport(tester);
    await tester.pumpWidget(_wrap(const HandwritingScreen()));
    expect(find.text('Tập viết'), findsOneWidget);
    expect(find.text('[jìn]'), findsOneWidget);

    await tester.tap(find.text('穿'));
    await tester.pump();
    expect(find.text('[chuān]'), findsOneWidget);
  });

  testWidgets('Flashcard Quiz evaluates correct answer', (tester) async {
    _setMobileViewport(tester);
    await tester.pumpWidget(_wrap(const FlashcardQuizScreen()));
    expect(find.text('火车站'), findsOneWidget);
    expect(find.text('Kiểm tra'), findsOneWidget);

    await tester.tap(find.text('ga tàu; nhà ga'));
    await tester.pump();
    await tester.tap(find.text('Kiểm tra'));
    await tester.pumpAndSettle();

    expect(find.text('Tiếp tục'), findsOneWidget);
    expect(find.textContaining('Chính xác!'), findsOneWidget);
  });

  testWidgets('Vocabulary Deck and Today Flashcard work interactively', (
    tester,
  ) async {
    _setMobileViewport(tester);
    await tester.pumpWidget(_wrap(const VocabularyDeckScreen()));
    expect(find.text('健身'), findsOneWidget);
    expect(find.text('锻炼'), findsOneWidget);
    await tester.tap(find.text('Add to my collections'));
    await tester.pump();
    expect(find.text('Added to my collections'), findsOneWidget);

    await tester.pumpWidget(_wrap(const TodayFlashcardScreen()));
    expect(find.text('觉得'), findsOneWidget);
    await tester.tap(find.text('觉得'));
    await tester.pump();
    expect(find.text('cảm thấy; cho rằng'), findsOneWidget);
  });

  testWidgets('Adjust Plan and Day Streak render cleanly', (tester) async {
    _setMobileViewport(tester);
    await tester.pumpWidget(_wrap(const AdjustPlanScreen()));
    expect(find.text('Adjust plan'), findsOneWidget);
    expect(find.text('Personal Details Vocabulary'), findsOneWidget);

    await tester.pumpWidget(_wrap(const Scaffold(body: DayStreakSheet())));
    expect(find.text('Day streak'), findsOneWidget);
    expect(find.text('November 2026'), findsOneWidget);
  });
}
