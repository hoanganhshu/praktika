import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/gender_viewmodel.dart';
import 'widgets/gender_card.dart';
import 'widgets/privacy_note_widget.dart';

class GenderSelectionScreen extends StatefulWidget {
  final GenderViewModel? viewModel;
  final bool showBottomButton;

  const GenderSelectionScreen({
    super.key,
    this.viewModel,
    this.showBottomButton = true,
  });

  @override
  State<GenderSelectionScreen> createState() => _GenderSelectionScreenState();
}

class _GenderSelectionScreenState extends State<GenderSelectionScreen> {
  late final GenderViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? GenderViewModel();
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
        child: ListenableBuilder(
          listenable: _viewModel,
          builder: (context, _) {
            final options = _viewModel.options;

            return Column(
              children: [
                // Top Content Area
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.center,
                      children: [
                        const SizedBox(height: 12),

                        // Title
                        Text(
                          'Giới tính của bạn là gì?',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            color: colors.textPrimary,
                            fontSize: 28,
                            fontWeight: FontWeight.w800,
                            letterSpacing: -0.5,
                            height: 1.25,
                          ),
                        ),
                        const SizedBox(height: 10),

                        // Subtitle
                        ConstrainedBox(
                          constraints: const BoxConstraints(maxWidth: 280),
                          child: Text(
                            'Gia sư của chúng tôi muốn xưng hô đúng với bạn',
                            textAlign: TextAlign.center,
                            style: TextStyle(
                              color: colors.textSecondary,
                              fontSize: 14,
                              fontWeight: FontWeight.w400,
                              height: 1.45,
                            ),
                          ),
                        ),
                        const SizedBox(height: 32),

                        // 3 Gender Cards
                        ...options.map((option) {
                          final isSelected =
                              _viewModel.selectedGenderId == option.id;
                          return Padding(
                            padding: const EdgeInsets.only(bottom: 14),
                            child: GenderCard(
                              option: option,
                              isSelected: isSelected,
                              onTap: () => _viewModel.selectGender(option.id),
                            ),
                          );
                        }),

                        const SizedBox(height: 18),

                        // Privacy Note
                        const PrivacyNoteWidget(),
                      ],
                    ),
                  ),
                ),

                // Bottom Action Button (if enabled)
                if (widget.showBottomButton)
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.fromLTRB(24, 12, 24, 20),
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
                                final opt = _viewModel.selectedOption;
                                ScaffoldMessenger.of(context).showSnackBar(
                                  SnackBar(
                                    content: Text('Đã chọn: ${opt.title}'),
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
              ],
            );
          },
        ),
      ),
    );
  }
}
