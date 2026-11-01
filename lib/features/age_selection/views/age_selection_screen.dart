import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/age_selection_viewmodel.dart';
import 'widgets/age_card.dart';
import 'widgets/quiz_badge_widget.dart';

class AgeSelectionScreen extends StatefulWidget {
  final AgeSelectionViewModel? viewModel;

  const AgeSelectionScreen({
    super.key,
    this.viewModel,
  });

  @override
  State<AgeSelectionScreen> createState() => _AgeSelectionScreenState();
}

class _AgeSelectionScreenState extends State<AgeSelectionScreen> {
  late final AgeSelectionViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? AgeSelectionViewModel();
  }

  @override
  void dispose() {
    if (widget.viewModel == null) {
      _viewModel.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Scaffold(
      backgroundColor: colors.background,
      body: SafeArea(
        bottom: false,
        child: ListenableBuilder(
          listenable: _viewModel,
          builder: (context, _) {
            final groups = _viewModel.groups;

            return Stack(
              children: [
                // Scrollable Content
                Positioned.fill(
                  child: CustomScrollView(
                    slivers: [
                      // Header Section
                      SliverToBoxAdapter(
                        child: Padding(
                          padding: const EdgeInsets.fromLTRB(20, 16, 20, 12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.center,
                            children: [
                              const SizedBox(height: 8),

                              // Title
                              Text(
                                'Bắt đầu nói ngôn ngữ mới\nvới Praktika',
                                textAlign: TextAlign.center,
                                style: TextStyle(
                                  color: colors.textPrimary,
                                  fontSize: 26,
                                  fontWeight: FontWeight.w800,
                                  letterSpacing: -0.5,
                                  height: 1.25,
                                ),
                              ),
                              const SizedBox(height: 8),

                              // Subtitle
                              ConstrainedBox(
                                constraints: const BoxConstraints(maxWidth: 320),
                                child: Text(
                                  'Nhận kế hoạch học tập cá nhân hóa theo mục tiêu ngôn ngữ của bạn',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    color: colors.textSecondary,
                                    fontSize: 14,
                                    fontWeight: FontWeight.w400,
                                    height: 1.45,
                                  ),
                                ),
                              ),
                              const SizedBox(height: 16),

                              // Quiz badge
                              const QuizBadgeWidget(label: 'Bài quiz 3 phút'),
                              const SizedBox(height: 16),
                            ],
                          ),
                        ),
                      ),

                      // 2x2 Grid of Age Groups
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(20, 0, 20, 120),
                        sliver: SliverGrid(
                          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                            crossAxisCount: 2,
                            mainAxisSpacing: 14,
                            crossAxisSpacing: 14,
                            childAspectRatio: 0.77,
                          ),
                          delegate: SliverChildBuilderDelegate(
                            (context, index) {
                              final group = groups[index];
                              final isSelected =
                                  _viewModel.selectedGroupId == group.id;

                              return AgeCard(
                                ageGroup: group,
                                isSelected: isSelected,
                                onTap: () => _viewModel.selectAgeGroup(group.id),
                              );
                            },
                            childCount: groups.length,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                // Sticky Bottom CTA Button
                Positioned(
                  left: 0,
                  right: 0,
                  bottom: 0,
                  child: Container(
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        begin: Alignment.topCenter,
                        end: Alignment.bottomCenter,
                        colors: [
                          colors.background.withValues(alpha: 0.0),
                          colors.background.withValues(alpha: 0.95),
                          colors.background,
                        ],
                        stops: const [0.0, 0.45, 1.0],
                      ),
                    ),
                    padding: const EdgeInsets.fromLTRB(20, 16, 20, 24),
                    child: SafeArea(
                      top: false,
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Container(
                            width: double.infinity,
                            height: 56,
                            decoration: BoxDecoration(
                              borderRadius: BorderRadius.circular(16),
                              gradient: colors.ctaGradient,
                              boxShadow: colors.glowShadow,
                            ),
                            child: Material(
                              color: Colors.transparent,
                              child: InkWell(
                                onTap: () {
                                  final sel = _viewModel.selectedGroup;
                                  ScaffoldMessenger.of(context).showSnackBar(
                                    SnackBar(
                                      content: Text('Đã chọn nhóm: ${sel.fullTitle}'),
                                      backgroundColor: colors.primaryDark,
                                      duration: const Duration(seconds: 2),
                                    ),
                                  );
                                },
                                borderRadius: BorderRadius.circular(16),
                                splashColor: Colors.white.withValues(alpha: 0.2),
                                child: const Center(
                                  child: Row(
                                    mainAxisAlignment: MainAxisAlignment.center,
                                    children: [
                                      Text(
                                        'Tiếp tục',
                                        style: TextStyle(
                                          color: Colors.white,
                                          fontSize: 16,
                                          fontWeight: FontWeight.bold,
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
                          // Home indicator line
                          Container(
                            width: 120,
                            height: 4,
                            decoration: BoxDecoration(
                              color: colors.homeIndicator,
                              borderRadius: BorderRadius.circular(2),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            );
          },
        ),
      ),
    );
  }
}
