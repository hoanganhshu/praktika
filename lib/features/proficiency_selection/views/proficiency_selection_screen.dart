import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/proficiency_viewmodel.dart';
import 'widgets/proficiency_card.dart';

class ProficiencySelectionScreen extends StatefulWidget {
  final ProficiencyViewModel? viewModel;

  const ProficiencySelectionScreen({
    super.key,
    this.viewModel,
  });

  @override
  State<ProficiencySelectionScreen> createState() =>
      _ProficiencySelectionScreenState();
}

class _ProficiencySelectionScreenState
    extends State<ProficiencySelectionScreen> {
  late final ProficiencyViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? ProficiencyViewModel();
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
            final regularLevels =
                _viewModel.levels.where((l) => !l.isFeatured).toList();
            final featuredLevel =
                _viewModel.levels.firstWhere((l) => l.isFeatured);

            return Stack(
              children: [
                // Scrollable Content
                Positioned.fill(
                  child: CustomScrollView(
                    slivers: [
                      // Header Section
                      SliverToBoxAdapter(
                        child: Padding(
                          padding: const EdgeInsets.fromLTRB(20, 20, 20, 16),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.center,
                            children: [
                              Text(
                                'Trình độ ngôn ngữ hiện tại của\nbạn là gì?',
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
                              ConstrainedBox(
                                constraints: const BoxConstraints(maxWidth: 320),
                                child: Text(
                                  'Chúng tôi sẽ cá nhân hóa giáo trình và bài thực hành hội thoại thông minh phù hợp nhất.',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    color: colors.textSecondary,
                                    fontSize: 13.5,
                                    fontWeight: FontWeight.w400,
                                    height: 1.45,
                                  ),
                                ),
                              ),
                              const SizedBox(height: 12),
                            ],
                          ),
                        ),
                      ),

                      // 2-Column Grid for first 6 levels
                      SliverPadding(
                        padding: const EdgeInsets.symmetric(horizontal: 20),
                        sliver: SliverGrid(
                          gridDelegate:
                              const SliverGridDelegateWithFixedCrossAxisCount(
                            crossAxisCount: 2,
                            mainAxisSpacing: 12,
                            crossAxisSpacing: 12,
                            childAspectRatio: 0.98,
                          ),
                          delegate: SliverChildBuilderDelegate(
                            (context, index) {
                              final level = regularLevels[index];
                              final isSelected =
                                    _viewModel.selectedLevelId == level.id;

                              return ProficiencyCard(
                                level: level,
                                isSelected: isSelected,
                                onTap: () => _viewModel.selectLevel(level.id),
                              );
                            },
                            childCount: regularLevels.length,
                          ),
                        ),
                      ),

                      // Centered 7th Level (Thành thạo)
                      SliverToBoxAdapter(
                        child: Padding(
                          padding: const EdgeInsets.only(top: 12, bottom: 120),
                          child: Center(
                            child: SizedBox(
                              width: 175,
                              child: ProficiencyCard(
                                level: featuredLevel,
                                isSelected:
                                    _viewModel.selectedLevelId == featuredLevel.id,
                                onTap: () =>
                                    _viewModel.selectLevel(featuredLevel.id),
                              ),
                            ),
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
                                  final sel = _viewModel.selectedLevel;
                                  ScaffoldMessenger.of(context).showSnackBar(
                                    SnackBar(
                                      content: Text('Đã chọn: ${sel.title}'),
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
