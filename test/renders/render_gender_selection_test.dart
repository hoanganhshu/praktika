import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/gender_selection/views/gender_selection_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render gender_selection', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'gender_selection',
      builder: (key) => GenderSelectionScreen(key: key),
    );
  });
}
