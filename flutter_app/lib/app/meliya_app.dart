import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../core/theme/meliya_theme.dart';
import '../features/home/home_shell.dart';
import '../features/tutors/tutor_selection_screen.dart';

class MeliyaApp extends StatefulWidget {
  const MeliyaApp({required this.preferences, super.key});
  final SharedPreferences preferences;

  @override
  State<MeliyaApp> createState() => _MeliyaAppState();
}

class _MeliyaAppState extends State<MeliyaApp> {
  static const onboardingKey = 'onboarding_complete';
  static const tutorKey = 'selected_tutor';
  late bool onboardingComplete;
  late String selectedTutor;

  @override
  void initState() {
    super.initState();
    onboardingComplete = widget.preferences.getBool(onboardingKey) ?? false;
    selectedTutor = widget.preferences.getString(tutorKey) ?? 'leo';
  }

  Future<void> selectTutor(String tutor) async {
    await widget.preferences.setString(tutorKey, tutor);
    await widget.preferences.setBool(onboardingKey, true);
    if (!mounted) return;
    setState(() {
      selectedTutor = tutor;
      onboardingComplete = true;
    });
  }

  @override
  Widget build(BuildContext context) => MaterialApp(
    debugShowCheckedModeBanner: false,
    title: 'Meliya',
    theme: MeliyaTheme.dark,
    home: onboardingComplete
        ? HomeShell(
            selectedTutor: selectedTutor,
            onChangeTutor: () => setState(() => onboardingComplete = false),
          )
        : TutorSelectionScreen(
            initialTutor: selectedTutor,
            onContinue: selectTutor,
          ),
  );
}
