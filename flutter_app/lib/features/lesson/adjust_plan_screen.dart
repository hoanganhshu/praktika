import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import '../language/language_selection_screen.dart';
import '../onboarding/onboarding_flow_screen.dart';
import 'adjust_plan_view_model.dart';

export 'adjust_plan_view_model.dart';

class AdjustPlanScreen extends StatefulWidget {
  const AdjustPlanScreen({super.key});

  @override
  State<AdjustPlanScreen> createState() => _AdjustPlanScreenState();
}

class _AdjustPlanScreenState extends State<AdjustPlanScreen> {
  final AdjustPlanViewModel _viewModel = AdjustPlanViewModel();

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  void _showAdjustDialog(AdjustPlanUiState state) {
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: MeliyaColors.surfaceSheet,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(20, 20, 20, 28),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Điều chỉnh lộ trình học',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700),
            ),
            const SizedBox(height: 16),
            const Text(
              'Cấp độ mục tiêu',
              style: TextStyle(color: MeliyaColors.textSecondary, fontSize: 13),
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 10,
              children: ['HSK 1', 'HSK 2', 'HSK 3', 'HSK 4', 'HSK 5'].map((
                lvl,
              ) {
                final selected = state.level == lvl;
                return ChoiceChip(
                  label: Text(lvl),
                  selected: selected,
                  selectedColor: MeliyaColors.purple,
                  backgroundColor: MeliyaColors.cardElevated,
                  labelStyle: TextStyle(
                    color: selected ? Colors.white : MeliyaColors.textLight,
                    fontWeight: FontWeight.w700,
                  ),
                  onSelected: (_) {
                    _viewModel.updatePlan(level: lvl);
                    Navigator.of(ctx).pop();
                  },
                );
              }).toList(),
            ),
            const SizedBox(height: 16),
            const Text(
              'Thời lượng mỗi ngày',
              style: TextStyle(color: MeliyaColors.textSecondary, fontSize: 13),
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 10,
              children: [5, 10, 15, 20].map((mins) {
                final selected = state.dailyMinutes == mins;
                return ChoiceChip(
                  label: Text('$mins phút'),
                  selected: selected,
                  selectedColor: MeliyaColors.purple,
                  backgroundColor: MeliyaColors.cardElevated,
                  labelStyle: TextStyle(
                    color: selected ? Colors.white : MeliyaColors.textLight,
                    fontWeight: FontWeight.w700,
                  ),
                  onSelected: (_) {
                    _viewModel.updatePlan(dailyMinutes: mins);
                    Navigator.of(ctx).pop();
                  },
                );
              }).toList(),
            ),
            const SizedBox(height: 20),
            SizedBox(
              width: double.infinity,
              child: OutlinedButton.icon(
                onPressed: () {
                  Navigator.of(ctx).pop();
                  Navigator.of(context).push(
                    MaterialPageRoute<void>(
                      builder: (_) => OnboardingFlowScreen(
                        onFinished: () => Navigator.of(context).pop(),
                      ),
                    ),
                  );
                },
                icon: const Icon(Icons.auto_awesome_rounded),
                label: const Text('Làm lại khảo sát lộ trình (Onboarding)'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Column(
              children: [
                // Top-left back button
                Align(
                  alignment: Alignment.centerLeft,
                  child: Padding(
                    padding: const EdgeInsets.fromLTRB(16, 10, 16, 0),
                    child: MeliyaCircleIconButton(
                      icon: Icons.arrow_back_ios_new_rounded,
                      size: 42,
                      iconSize: 18,
                      backgroundColor: const Color(0xFF1A1A20),
                      onTap: () => Navigator.of(context).pop(),
                    ),
                  ),
                ),
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.fromLTRB(16, 6, 16, 24),
                    child: Column(
                      children: [
                        // Chinese course identity: flag, HSK level and topic.
                        const CountryFlagWidget(
                          code: 'zh',
                          width: 68,
                          height: 46,
                        ),
                        const SizedBox(height: 14),
                        GestureDetector(
                          onTap: () async {
                            final selected = await Navigator.of(context)
                                .push<String>(
                                  MaterialPageRoute<String>(
                                    builder: (_) =>
                                        const LanguageSelectionScreen(),
                                  ),
                                );
                            if (!mounted || selected == null) return;
                            if (selected != 'zh') {
                              ScaffoldMessenger.of(this.context).showSnackBar(
                                const SnackBar(
                                  content: Text(
                                    'Hiện tại lộ trình chi tiết đang hỗ trợ Tiếng Trung HSK 1.',
                                  ),
                                ),
                              );
                            }
                          },
                          child: Row(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              Text(
                                state.languageName,
                                style: const TextStyle(
                                  fontSize: 24,
                                  fontWeight: FontWeight.w800,
                                  color: Colors.white,
                                  letterSpacing: -0.4,
                                ),
                              ),
                              const SizedBox(width: 4),
                              const Icon(
                                Icons.chevron_right_rounded,
                                color: MeliyaColors.textSecondary,
                                size: 22,
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 6),
                        Text(
                          '${state.level} · ${state.focusTrack} · ${state.dailyMinutes} phút/ngày',
                          style: const TextStyle(
                            fontSize: 14.5,
                            color: MeliyaColors.textSecondary,
                          ),
                        ),
                        const SizedBox(height: 18),
                        // Adjust plan pill button
                        Material(
                          color: const Color(0xFF23193A),
                          borderRadius: BorderRadius.circular(24),
                          child: InkWell(
                            borderRadius: BorderRadius.circular(24),
                            onTap: () => _showAdjustDialog(state),
                            child: Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 20,
                                vertical: 11,
                              ),
                              decoration: BoxDecoration(
                                borderRadius: BorderRadius.circular(24),
                                border: Border.all(
                                  color: const Color(0xFF3E2B6B),
                                  width: 1,
                                ),
                              ),
                              child: const Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Icon(
                                    Icons.tune_rounded,
                                    size: 18,
                                    color: Color(0xFFC084FC),
                                  ),
                                  SizedBox(width: 8),
                                  Text(
                                    'Điều chỉnh lộ trình',
                                    style: TextStyle(
                                      fontSize: 15,
                                      fontWeight: FontWeight.w700,
                                      color: Color(0xFFE9D5FF),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(height: 24),
                        // Expandable Topic Card
                        Container(
                          decoration: BoxDecoration(
                            color: const Color(0xFF141418),
                            borderRadius: BorderRadius.circular(22),
                            border: Border.all(
                              color: const Color(0xFF25252E),
                              width: 1,
                            ),
                          ),
                          child: Column(
                            children: [
                              // Topic Header
                              InkWell(
                                borderRadius: BorderRadius.circular(22),
                                onTap: _viewModel.toggleExpanded,
                                child: Padding(
                                  padding: const EdgeInsets.fromLTRB(
                                    18,
                                    18,
                                    18,
                                    16,
                                  ),
                                  child: Row(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      const Padding(
                                        padding: EdgeInsets.only(top: 2),
                                        child: QuarterProgressRing(
                                          active: true,
                                          size: 22,
                                        ),
                                      ),
                                      const SizedBox(width: 14),
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Text(
                                              state.topicTitle,
                                              style: const TextStyle(
                                                fontSize: 16,
                                                fontWeight: FontWeight.w700,
                                                color: Colors.white,
                                                height: 1.25,
                                              ),
                                            ),
                                            const SizedBox(height: 4),
                                            Text(
                                              state.topicLabel,
                                              style: const TextStyle(
                                                fontSize: 13.5,
                                                color:
                                                    MeliyaColors.textSecondary,
                                              ),
                                            ),
                                          ],
                                        ),
                                      ),
                                      Icon(
                                        state.isExpanded
                                            ? Icons.keyboard_arrow_up_rounded
                                            : Icons.keyboard_arrow_down_rounded,
                                        color: MeliyaColors.textSecondary,
                                        size: 22,
                                      ),
                                    ],
                                  ),
                                ),
                              ),
                              if (state.isExpanded) ...[
                                const Divider(
                                  height: 1,
                                  thickness: 1,
                                  color: Color(0xFF22222A),
                                ),
                                ...List.generate(state.lessons.length, (index) {
                                  final lesson = state.lessons[index];
                                  final isSelected =
                                      state.selectedLessonId == lesson.id;
                                  return Column(
                                    children: [
                                      InkWell(
                                        onTap: () =>
                                            _viewModel.selectLesson(lesson.id),
                                        child: Padding(
                                          padding: const EdgeInsets.symmetric(
                                            horizontal: 18,
                                            vertical: 17,
                                          ),
                                          child: Row(
                                            children: [
                                              QuarterProgressRing(
                                                active:
                                                    lesson.isActive ||
                                                    isSelected,
                                                size: 22,
                                                progress: lesson.progress,
                                              ),
                                              const SizedBox(width: 14),
                                              Expanded(
                                                child: Text(
                                                  lesson.title,
                                                  style: TextStyle(
                                                    fontSize: 15,
                                                    fontWeight: isSelected
                                                        ? FontWeight.w600
                                                        : FontWeight.w400,
                                                    color: Colors.white
                                                        .withValues(
                                                          alpha: 0.92,
                                                        ),
                                                  ),
                                                ),
                                              ),
                                            ],
                                          ),
                                        ),
                                      ),
                                      if (index < state.lessons.length - 1)
                                        const Divider(
                                          height: 1,
                                          thickness: 1,
                                          color: Color(0xFF22222A),
                                        ),
                                    ],
                                  );
                                }),
                                const SizedBox(height: 12),
                              ],
                            ],
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                const MeliyaHomeIndicator(),
              ],
            ),
          ),
        );
      },
    );
  }
}
