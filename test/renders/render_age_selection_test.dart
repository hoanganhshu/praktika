import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/age_selection/views/age_selection_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render age_selection', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'age_selection',
      builder: (key) => AgeSelectionScreen(key: key),
    );
  });
}
