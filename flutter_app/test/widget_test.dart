import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:meliya_flutter/features/tutors/tutor_selection_screen.dart';

void main() {
  testWidgets('tutor selection shows both fixed tutors', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: TutorSelectionScreen(initialTutor: 'leo', onContinue: (_) {}),
      ),
    );

    expect(find.text('Pick your AI tutor'), findsOneWidget);
    expect(find.text('Leo'), findsOneWidget);
    expect(find.text('Stella'), findsOneWidget);
    expect(find.text('Continue'), findsOneWidget);
  });
}
