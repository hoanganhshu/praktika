import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/proficiency_selection/views/proficiency_selection_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render proficiency_selection', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'proficiency_selection',
      builder: (key) => ProficiencySelectionScreen(key: key),
    );
  });
}
