import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/vocabulary_test_result/views/vocabulary_test_result_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render vocabulary_test_result', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'vocabulary_test_result',
      builder: (key) => VocabularyTestResultScreen(key: key),
    );
  });
}
