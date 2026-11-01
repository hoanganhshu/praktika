import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/event_date/views/event_date_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render event_date', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'event_date',
      builder: (key) => EventDateScreen(key: key),
    );
  });
}
