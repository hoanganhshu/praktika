import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/learning_context_viewmodel.dart';
import 'widgets/context_card_widget.dart';

/// Man hinh Chon ngu canh su dung ngon ngu (Learning Context Onboarding Screen)
/// Tuan thu kien truc MVVM, ho tro Lavender White & Dark
class LearningContextScreen extends StatefulWidget {
  final LearningContextViewModel? viewModel;
  final VoidCallback? onContinue;

  const LearningContextScreen({
    super.key,
    this.viewModel,
    this.onContinue,
  });

  @override
  State<LearningContextScreen> createState() => _LearningContextScreenState();
}

class _LearningContextScreenState extends State<LearningContextScreen> {
  late final LearningContextViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? LearningContextViewModel();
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
                      padding: const EdgeInsets.fromLTRB(20, 16, 20, 110),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.center,
                        children: [
                          // 1. Tieu de chinh
                          Text(
                            _viewModel.title,
                            textAlign: TextAlign.center,
                            style: TextStyle(
                              color: colors.textPrimary,
                              fontSize: 25,
                              fontWeight: FontWeight.w900,
                              height: 1.2,
                              letterSpacing: -0.5,
                            ),
                          ),
                          const SizedBox(height: 8),

                          // 2. Tieu de phu
                          Text(
                            _viewModel.subtitle,
                            textAlign: TextAlign.center,
                            style: TextStyle(
                              color: colors.textSecondary,
                              fontSize: 12.5,
                              fontWeight: FontWeight.w400,
                              height: 1.35,
                            ),
                          ),
                          const SizedBox(height: 20),

                          // 3. Danh sach 7 the ngu canh
                          ..._viewModel.contexts.map((item) {
                            final isSelected = _viewModel.isSelected(item.id);
                            return Padding(
                              padding: const EdgeInsets.only(bottom: 10.0),
                              child: ContextCardWidget(
                                item: item,
                                isSelected: isSelected,
                                onTap: () => _viewModel.toggleContext(item.id),
                              ),
                            );
                          }),
                        ],
                      ),
                    );
                  },
                ),
              ),

              // Nut CTA co dinh o day man hinh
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
