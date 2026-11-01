import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/target_proficiency_viewmodel.dart';
import 'widgets/proficiency_goal_card_widget.dart';

/// Man hinh Chon muc tieu trinh do mong muon (Desired Proficiency Goal Screen)
/// Tuan thu kien truc MVVM, ho tro Lavender White & Dark
class TargetProficiencyScreen extends StatefulWidget {
  final TargetProficiencyViewModel? viewModel;
  final VoidCallback? onContinue;

  const TargetProficiencyScreen({
    super.key,
    this.viewModel,
    this.onContinue,
  });

  @override
  State<TargetProficiencyScreen> createState() => _TargetProficiencyScreenState();
}

class _TargetProficiencyScreenState extends State<TargetProficiencyScreen> {
  late final TargetProficiencyViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? TargetProficiencyViewModel();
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
              // Noi dung cuon chinh
              Positioned.fill(
                child: ListenableBuilder(
                  listenable: _viewModel,
                  builder: (context, _) {
                    return SingleChildScrollView(
                      physics: const ClampingScrollPhysics(),
                      padding: const EdgeInsets.fromLTRB(20, 20, 20, 110),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          // 1. Tieu de chinh
                          Text(
                            _viewModel.title,
                            style: TextStyle(
                              color: colors.textPrimary,
                              fontSize: 24.5,
                              fontWeight: FontWeight.w800,
                              letterSpacing: -0.4,
                              height: 1.2,
                            ),
                          ),
                          const SizedBox(height: 6),

                          // 2. Tieu de phu
                          Text(
                            _viewModel.subtitle,
                            style: TextStyle(
                              color: colors.textSecondary,
                              fontSize: 12.5,
                              fontWeight: FontWeight.w400,
                              height: 1.35,
                            ),
                          ),
                          const SizedBox(height: 20),

                          // 3. Danh sach 4 the muc tieu trinh do
                          ..._viewModel.goals.map((item) {
                            final isSelected = _viewModel.isSelected(item.id);
                            return Padding(
                              padding: const EdgeInsets.only(bottom: 12.0),
                              child: ProficiencyGoalCardWidget(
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

              // Thanh hanh dong day man hinh (CTA)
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
      padding: const EdgeInsets.fromLTRB(20, 14, 20, 12),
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
            child: Material(
              color: Colors.transparent,
              child: InkWell(
                onTap: widget.onContinue,
                borderRadius: BorderRadius.circular(16),
                child: const Center(
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(
                        'Tiếp tục',
                        style: TextStyle(
                          color: Colors.white,
                          fontSize: 16,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 0.2,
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
            ),
          ),
          const SizedBox(height: 12),
          // iOS Home Indicator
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
