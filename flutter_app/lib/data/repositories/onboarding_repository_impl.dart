import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';
import '../../domain/entities/onboarding_session.dart';
import '../../domain/repositories/onboarding_repository.dart';

class OnboardingRepositoryImpl implements OnboardingRepository {
  static const _storageKey = 'meliya_onboarding_session';

  @override
  Future<OnboardingSession> getSession() async {
    final prefs = await SharedPreferences.getInstance();
    final jsonStr = prefs.getString(_storageKey);
    if (jsonStr == null) return const OnboardingSession();
    try {
      final map = jsonDecode(jsonStr) as Map<String, dynamic>;
      return OnboardingSession(
        targetLanguage: map['targetLanguage'] as String? ?? 'zh',
        ageGroup: map['ageGroup'] as String? ?? '18–24',
        gender: map['gender'] as String? ?? 'Nữ',
        nativeLanguage: map['nativeLanguage'] as String? ?? 'Vietnamese',
        learningGoal: map['learningGoal'] as String? ?? 'Giao tiếp hàng ngày',
        currentLevel: map['currentLevel'] as String? ?? 'Hoàn toàn mới',
        targetLevel: map['targetLevel'] as String? ?? 'Tự tin giao tiếp tự nhiên',
        tutorCallingName: map['tutorCallingName'] as String? ?? '',
        resultEmail: map['resultEmail'] as String? ?? '',
      );
    } catch (_) {
      return const OnboardingSession();
    }
  }

  @override
  Future<void> saveAnswer(int stepIndex, String key, String value) async {
    final prefs = await SharedPreferences.getInstance();
    final session = await getSession();
    final updated = _applyAnswer(session, key, value);
    final map = {
      'targetLanguage': updated.targetLanguage,
      'ageGroup': updated.ageGroup,
      'gender': updated.gender,
      'nativeLanguage': updated.nativeLanguage,
      'learningGoal': updated.learningGoal,
      'currentLevel': updated.currentLevel,
      'targetLevel': updated.targetLevel,
      'tutorCallingName': updated.tutorCallingName,
      'resultEmail': updated.resultEmail,
    };
    await prefs.setString(_storageKey, jsonEncode(map));
  }

  @override
  Future<void> completeOnboarding(OnboardingSession session) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('onboarding_completed', true);
  }

  OnboardingSession _applyAnswer(OnboardingSession s, String key, String val) {
    switch (key) {
      case 'target_language':
        return s.copyWith(targetLanguage: val);
      case 'age':
        return s.copyWith(ageGroup: val);
      case 'gender':
        return s.copyWith(gender: val);
      case 'native_language':
        return s.copyWith(nativeLanguage: val);
      case 'learning_goal':
        return s.copyWith(learningGoal: val);
      case 'user_name':
        return s.copyWith(tutorCallingName: val);
      case 'email':
        return s.copyWith(resultEmail: val);
      default:
        return s;
    }
  }
}
