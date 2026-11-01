import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/avatar_tutor/views/avatar_tutor_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render avatar_tutor', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'avatar_tutor',
      builder: (key) => AvatarTutorScreen(key: key),
    );
  });
}
