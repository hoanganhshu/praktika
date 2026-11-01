import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'core/theme/app_colors.dart';
import 'core/theme/app_theme.dart';
import 'features/language_selection/views/language_selection_screen.dart';
import 'features/avatar_tutor/views/avatar_tutor_screen.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  SystemChrome.setSystemUIOverlayStyle(
    const SystemUiOverlayStyle(
      statusBarColor: Colors.transparent,
      statusBarIconBrightness: Brightness.dark,
      systemNavigationBarColor: AppColors.lightBackground,
      systemNavigationBarIconBrightness: Brightness.dark,
    ),
  );
  runApp(const PraktikaApp());
}

class PraktikaApp extends StatelessWidget {
  const PraktikaApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Praktika English',
      debugShowCheckedModeBanner: false,
      themeMode: ThemeMode.light, // Mặc định hiển thị Theme "Lavender White"
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      routes: {'/avatar-tutor': (_) => const AvatarTutorScreen()},
      home: const LanguageSelectionScreen(),
    );
  }
}
