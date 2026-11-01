import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/user_name_input/views/user_name_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render user_name', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'user_name',
      builder: (key) => UserNameScreen(key: key),
    );
  });
}
