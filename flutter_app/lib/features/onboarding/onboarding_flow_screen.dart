import 'package:flutter/material.dart';

import '../language/language_selection_screen.dart';
import 'onboarding_steps_1.dart';
import 'onboarding_steps_2.dart';
import 'onboarding_view_model.dart';

export 'onboarding_view_model.dart';

class OnboardingFlowScreen extends StatefulWidget {
  const OnboardingFlowScreen({
    required this.onFinished,
    this.onFinishedWithTutor,
    this.initialStepIndex = 0,
    this.initialTargetLanguage = 'zh',
    this.initialTutor = 'leo',
    super.key,
  });

  final VoidCallback onFinished;
  final ValueChanged<String>? onFinishedWithTutor;
  final int initialStepIndex;
  final String initialTargetLanguage;
  final String initialTutor;

  @override
  State<OnboardingFlowScreen> createState() => _OnboardingFlowScreenState();
}

class _OnboardingFlowScreenState extends State<OnboardingFlowScreen> {
  late final OnboardingViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = OnboardingViewModel(
      initialStepIndex: widget.initialStepIndex,
      initialTargetLanguage: widget.initialTargetLanguage,
      initialTutor: widget.initialTutor,
    );
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  void _handleContinue() {
    if (_viewModel.isLastStep) {
      if (widget.onFinishedWithTutor != null) {
        widget.onFinishedWithTutor!(_viewModel.state.selectedTutorId);
      } else {
        widget.onFinished();
      }
    } else {
      _viewModel.nextStep();
    }
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final step = _viewModel.state.currentStep;
        if (step == OnboardingStep.targetLanguage) {
          return LanguageSelectionScreen(
            initialLanguageId: _viewModel.state.targetLanguage,
            onContinue: (langId) {
              _viewModel.setTargetLanguage(langId);
              _viewModel.nextStep();
            },
          );
        }

        final canBack = _viewModel.state.stepIndex > widget.initialStepIndex;
        final onBack = canBack ? _viewModel.previousStep : null;
        if (_viewModel.state.stepIndex <= OnboardingStep.lastStudied.index) {
          return buildOnboardingStepPart1(
            vm: _viewModel,
            onNext: _handleContinue,
            onBack: onBack,
          );
        }
        return buildOnboardingStepPart2(
          vm: _viewModel,
          onNext: _handleContinue,
          onBack: onBack,
        );
      },
    );
  }
}
