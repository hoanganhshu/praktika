import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/native_language_selection/views/native_language_selection_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render native_language_selection', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'native_language_selection',
      builder: (key) => NativeLanguageSelectionScreen(key: key),
    );
  });
}
