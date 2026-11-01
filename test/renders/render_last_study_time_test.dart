import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/last_study_time/views/last_study_time_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render last_study_time', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'last_study_time',
      builder: (key) => LastStudyTimeScreen(key: key),
    );
  });
}
