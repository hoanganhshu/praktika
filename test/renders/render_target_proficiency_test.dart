import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/target_proficiency/views/target_proficiency_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render target_proficiency', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'target_proficiency',
      builder: (key) => TargetProficiencyScreen(key: key),
    );
  });
}
