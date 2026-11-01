import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/learning_methods_viewmodel.dart';
import 'widgets/learning_method_card_widget.dart';

/// Màn hình Khảo sát phương pháp học trước đây (Learning Methods Survey Screen)
/// Tuân thủ kiến trúc MVVM, hỗ trợ Lavender White & Dark
class LearningMethodsScreen extends StatefulWidget {
  final LearningMethodsViewModel? viewModel;
  final VoidCallback? onContinue;

  const LearningMethodsScreen({
    super.key,
    this.viewModel,
    this.onContinue,
  });

  @override
  State<LearningMethodsScreen> createState() => _LearningMethodsScreenState();
}

class _LearningMethodsScreenState extends State<LearningMethodsScreen> {
  late final LearningMethodsViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? LearningMethodsViewModel();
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
                      padding: const EdgeInsets.fromLTRB(20, 24, 20, 110),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          // Tiêu đề câu hỏi chính
                          Padding(
                            padding: const EdgeInsets.symmetric(horizontal: 4.0),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  _viewModel.title,
                                  style: TextStyle(
                                    color: colors.textPrimary,
                                    fontSize: 27,
                                    fontWeight: FontWeight.w700,
                                    letterSpacing: -0.4,
                                    height: 1.2,
                                  ),
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  _viewModel.subtitle,
                                  style: TextStyle(
                                    color: colors.textSecondary,
                                    fontSize: 13,
                                    fontWeight: FontWeight.w400,
                                    height: 1.4,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          const SizedBox(height: 20),

                          // Danh sách 7 phương pháp học
                          ..._viewModel.methods.map((item) {
                            final isSelected = _viewModel.isSelected(item.id);
                            return Padding(
                              padding: const EdgeInsets.only(bottom: 12.0),
                              child: LearningMethodCardWidget(
                                item: item,
                                isSelected: isSelected,
                                onTap: () => _viewModel.toggleMethod(item.id),
                              ),
                            );
                          }),
                        ],
                      ),
                    );
                  },
                ),
              ),

              // Thanh nút CTA cố định ở đáy màn hình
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

  /// Thanh hành động dưới cùng với nút "Tiếp tục" bo tròn kiểu viên thuốc (rounded-full)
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
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: double.infinity,
            height: 56,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(999),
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
                shape: const StadiumBorder(),
              ),
              child: const Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    'Tiếp tục',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 16,
                      fontWeight: FontWeight.w600,
                      letterSpacing: 0.2,
                    ),
                  ),
                  SizedBox(width: 8),
                  Icon(
                    Icons.arrow_forward_rounded,
                    color: Colors.white,
                    size: 18,
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          // iOS Home indicator bar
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
