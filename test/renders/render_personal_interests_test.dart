import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/personal_interests/views/personal_interests_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render personal_interests', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'personal_interests',
      builder: (key) => PersonalInterestsScreen(key: key),
    );
  });
}
