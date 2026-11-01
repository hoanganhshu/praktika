import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/few_more_questions/views/few_more_questions_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render few_more_questions', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'few_more_questions',
      builder: (key) => FewMoreQuestionsScreen(key: key),
    );
  });
}
