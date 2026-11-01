import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/learning_goal_viewmodel.dart';
import 'widgets/goal_card_widget.dart';

/// Màn hình Lựa chọn mục tiêu học tập (Learning Goal Onboarding Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class LearningGoalScreen extends StatefulWidget {
  final LearningGoalViewModel? viewModel;
  final VoidCallback? onContinue;

  const LearningGoalScreen({
    super.key,
    this.viewModel,
    this.onContinue,
  });

  @override
  State<LearningGoalScreen> createState() => _LearningGoalScreenState();
}

class _LearningGoalScreenState extends State<LearningGoalScreen> {
  late final LearningGoalViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? LearningGoalViewModel();
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Scaffold(
      backgroundColor: colors.background,
      body: SafeArea(
        bottom: false,
        child: SizedBox.expand(
          child: Stack(
            children: [
              // Nội dung cuộn chính
              Positioned.fill(
                child: ListenableBuilder(
                  listenable: _viewModel,
                  builder: (context, _) {
                    return SingleChildScrollView(
                      physics: const ClampingScrollPhysics(),
                      padding: const EdgeInsets.fromLTRB(18, 14, 18, 110),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          // 1. Tiêu đề chính
                          Text(
                            _viewModel.title,
                            style: TextStyle(
                              color: colors.textPrimary,
                              fontSize: 25,
                              fontWeight: FontWeight.w800,
                              height: 1.2,
                              letterSpacing: -0.4,
                            ),
                          ),
                          const SizedBox(height: 8),

                          // 2. Tiêu đề phụ
                          Text(
                            _viewModel.subtitle,
                            style: TextStyle(
                              color: colors.textSecondary,
                              fontSize: 13.5,
                              fontWeight: FontWeight.w400,
                              height: 1.4,
                            ),
                          ),
                          const SizedBox(height: 20),

                          // 3. Danh sách các thẻ mục tiêu học tập
                          ..._viewModel.goals.map((item) {
                            final isSelected = _viewModel.selectedId == item.id;
                            return Padding(
                              padding: const EdgeInsets.only(bottom: 12.0),
                              child: GoalCardWidget(
                                item: item,
                                isSelected: isSelected,
                                onTap: () => _viewModel.selectGoal(item.id),
                              ),
                            );
                          }),
                        ],
                      ),
                    );
                  },
                ),
              ),

              // Nút CTA cố định ở đáy màn hình
              Positioned(
                left: 0,
                right: 0,
                bottom: 0,
                child: _buildBottomActionBar(context, colors),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildBottomActionBar(BuildContext context, AppPalette colors) {
    return Container(
      decoration: BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [
            colors.background.withValues(alpha: 0.0),
            colors.background.withValues(alpha: 0.9),
            colors.background,
          ],
          stops: const [0.0, 0.35, 0.7],
        ),
      ),
      padding: const EdgeInsets.fromLTRB(18, 14, 18, 12),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: double.infinity,
            height: 52,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(16),
              gradient: colors.ctaGradient,
              boxShadow: colors.glowShadow,
            ),
            child: ElevatedButton(
              onPressed: () {
                _viewModel.onContinue(onNavigate: widget.onContinue);
              },
              style: ElevatedButton.styleFrom(
                backgroundColor: Colors.transparent,
                shadowColor: Colors.transparent,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(16),
                ),
              ),
              child: const Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    'Tiếp tục',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 16.5,
                      fontWeight: FontWeight.w700,
                      letterSpacing: 0.3,
                    ),
                  ),
                  SizedBox(width: 8),
                  Icon(
                    Icons.arrow_forward,
                    color: Colors.white,
                    size: 20,
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 10),
          // iOS Home indicator
          Container(
            width: 128,
            height: 4,
            decoration: BoxDecoration(
              color: colors.homeIndicator,
              borderRadius: BorderRadius.circular(2),
            ),
          ),
        ],
      ),
    );
  }
}
