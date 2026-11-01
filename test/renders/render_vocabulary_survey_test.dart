import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/vocabulary_survey/views/vocabulary_survey_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render vocabulary_survey', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'vocabulary_survey',
      builder: (key) => VocabularySurveyScreen(key: key),
    );
  });
}
