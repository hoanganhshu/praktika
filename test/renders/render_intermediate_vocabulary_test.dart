import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/intermediate_vocabulary_survey/views/intermediate_vocabulary_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render intermediate_vocabulary', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'intermediate_vocabulary',
      builder: (key) => IntermediateVocabularyScreen(key: key),
    );
  });
}
