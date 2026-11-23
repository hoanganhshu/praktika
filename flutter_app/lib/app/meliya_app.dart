import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../core/theme/meliya_theme.dart';
import '../data/repositories/lesson_repository_impl.dart';
import '../data/repositories/onboarding_repository_impl.dart';
import '../data/repositories/premium_repository_impl.dart';
import '../data/repositories/tutor_repository_impl.dart';
import '../domain/usecases/get_lesson_roadmap_usecase.dart';
import '../domain/usecases/get_premium_plans_usecase.dart';
import '../domain/usecases/get_tutors_usecase.dart';
import '../domain/usecases/save_onboarding_answer_usecase.dart';
import '../features/home/home_shell.dart';
import '../features/language/language_selection_screen.dart';
import '../features/onboarding/onboarding_flow_screen.dart';
import '../features/tutors/tutor_selection_screen.dart';
import '../presentation/providers/lesson_roadmap_provider.dart';
import '../presentation/providers/onboarding_provider.dart';
import '../presentation/providers/premium_provider.dart';
import '../presentation/providers/tutor_provider.dart';

enum _AppStage { language, onboarding, tutor, home }

class MeliyaApp extends StatefulWidget {
  const MeliyaApp({required this.preferences, super.key});
  final SharedPreferences preferences;

  @override
  State<MeliyaApp> createState() => _MeliyaAppState();
}

class _MeliyaAppState extends State<MeliyaApp> {
  static const _onboardingKey = 'onboarding_complete';
  static const _tutorKey = 'selected_tutor';
  static const _languageKey = 'target_language';

  late _AppStage _stage;
  late String _selectedTutor;
  late String _targetLanguage;

  late final OnboardingRepositoryImpl _onboardingRepo;
  late final LessonRepositoryImpl _lessonRepo;
  late final PremiumRepositoryImpl _premiumRepo;
  late final TutorRepositoryImpl _tutorRepo;

  @override
  void initState() {
    super.initState();
    _onboardingRepo = OnboardingRepositoryImpl();
    _lessonRepo = LessonRepositoryImpl();
    _premiumRepo = PremiumRepositoryImpl();
    _tutorRepo = TutorRepositoryImpl();

    final completed = widget.preferences.getBool(_onboardingKey) ?? false;
    _selectedTutor = widget.preferences.getString(_tutorKey) ?? 'leo';
    _targetLanguage = widget.preferences.getString(_languageKey) ?? 'zh';
    _stage = completed ? _AppStage.home : _AppStage.language;
  }

  Future<void> _selectLanguage(String language) async {
    await widget.preferences.setString(_languageKey, language);
    if (!mounted) return;
    setState(() {
      _targetLanguage = language;
      _stage = _AppStage.onboarding;
    });
  }

  Future<void> _selectTutor(String tutor) async {
    await widget.preferences.setString(_tutorKey, tutor);
    await widget.preferences.setBool(_onboardingKey, true);
    if (!mounted) return;
    setState(() {
      _selectedTutor = tutor;
      _stage = _AppStage.home;
    });
  }

  Future<void> _signOut() async {
    await widget.preferences.setBool(_onboardingKey, false);
    if (!mounted) return;
    setState(() => _stage = _AppStage.language);
  }

  Widget _buildStage() {
    switch (_stage) {
      case _AppStage.language:
        return LanguageSelectionScreen(
          initialLanguageId: _targetLanguage,
          onContinue: _selectLanguage,
        );
      case _AppStage.onboarding:
        return OnboardingFlowScreen(
          initialStepIndex: 1,
          initialTargetLanguage: _targetLanguage,
          initialTutor: _selectedTutor,
          onFinished: () => _selectTutor(_selectedTutor),
          onFinishedWithTutor: (tutor) => _selectTutor(tutor),
        );
      case _AppStage.tutor:
        return TutorSelectionScreen(
          initialTutor: _selectedTutor,
          onContinue: _selectTutor,
          onClose: () => setState(() {
            _stage = widget.preferences.getBool(_onboardingKey) == true
                ? _AppStage.home
                : _AppStage.onboarding;
          }),
        );
      case _AppStage.home:
        return HomeShell(
          selectedTutor: _selectedTutor,
          onChangeTutor: () => setState(() => _stage = _AppStage.tutor),
          onSignOut: _signOut,
        );
    }
  }

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(
          create: (_) => OnboardingProvider(
            saveAnswerUseCase: SaveOnboardingAnswerUseCase(_onboardingRepo),
          ),
        ),
        ChangeNotifierProvider(
          create: (_) => LessonRoadmapProvider(
            getRoadmapUseCase: GetLessonRoadmapUseCase(_lessonRepo),
          ),
        ),
        ChangeNotifierProvider(
          create: (_) => PremiumProvider(
            getPlansUseCase: GetPremiumPlansUseCase(_premiumRepo),
          ),
        ),
        ChangeNotifierProvider(
          create: (_) => TutorProvider(
            getTutorsUseCase: GetTutorsUseCase(_tutorRepo),
          ),
        ),
      ],
      child: MaterialApp(
        debugShowCheckedModeBanner: false,
        title: 'Meliya',
        theme: MeliyaTheme.dark,
        home: KeyedSubtree(key: ValueKey(_stage), child: _buildStage()),
      ),
    );
  }
}
