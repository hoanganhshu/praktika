import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/learning_methods/views/learning_methods_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render learning_methods', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'learning_methods',
      builder: (key) => LearningMethodsScreen(key: key),
    );
  });
}
