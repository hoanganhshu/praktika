import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/superior_experience/views/superior_experience_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render superior_experience', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'superior_experience',
      builder: (key) => SuperiorExperienceScreen(key: key),
    );
  });
}
