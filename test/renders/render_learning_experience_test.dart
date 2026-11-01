import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/learning_experience/views/learning_experience_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render learning_experience', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'learning_experience',
      builder: (key) => LearningExperienceScreen(key: key),
    );
  });
}
