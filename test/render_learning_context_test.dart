import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/learning_context/views/learning_context_screen.dart';
import 'render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render learning_context', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'learning_context',
      builder: (key) => LearningContextScreen(key: key),
    );
  });
}
