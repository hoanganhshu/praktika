import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/features/social_proof/views/social_proof_screen.dart';
import '../render_theme_helper.dart';

void main() {
  setUpAll(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    await loadFonts();
  });

  testWidgets('Render social_proof', (tester) async {
    await renderComparisonScreen(
      tester,
      screenName: 'social_proof',
      builder: (key) => SocialProofScreen(key: key),
    );
  });
}
