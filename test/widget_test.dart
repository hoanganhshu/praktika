import 'package:flutter_test/flutter_test.dart';
import 'package:praktika/main.dart';

void main() {
  testWidgets('App launches and displays language selection title', (WidgetTester tester) async {
    await tester.pumpWidget(const PraktikaApp());
    await tester.pump(const Duration(milliseconds: 300));

    expect(find.text('Bạn muốn học ngôn ngữ nào?'), findsOneWidget);
    expect(find.text('Tiếp tục'), findsOneWidget);
  });
}
