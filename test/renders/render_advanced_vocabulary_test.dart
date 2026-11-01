import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/advanced_vocabulary_survey/views/advanced_vocabulary_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render advanced_vocabulary', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'advanced_vocabulary',
      builder: (key) => AdvancedVocabularyScreen(key: key),
    );
  });
}
