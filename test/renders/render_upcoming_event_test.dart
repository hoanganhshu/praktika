import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/upcoming_event/views/upcoming_event_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render upcoming_event', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'upcoming_event',
      builder: (key) => UpcomingEventScreen(key: key),
    );
  });
}
