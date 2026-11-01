import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/native_language_viewmodel.dart';
import 'widgets/native_language_item_card.dart';
import 'widgets/search_input_widget.dart';

class NativeLanguageSelectionScreen extends StatefulWidget {
  final NativeLanguageViewModel? viewModel;

  const NativeLanguageSelectionScreen({
    super.key,
    this.viewModel,
  });

  @override
  State<NativeLanguageSelectionScreen> createState() =>
      _NativeLanguageSelectionScreenState();
}

class _NativeLanguageSelectionScreenState
    extends State<NativeLanguageSelectionScreen> {
  late final NativeLanguageViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? NativeLanguageViewModel();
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
            final languages = _viewModel.filteredLanguages;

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
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                'Ngôn ngữ mẹ đẻ của bạn là\ngì?',
                                style: TextStyle(
                                  color: colors.textPrimary,
                                  fontSize: 26,
                                  fontWeight: FontWeight.w800,
                                  letterSpacing: -0.5,
                                  height: 1.25,
                                ),
                              ),
                              const SizedBox(height: 8),
                              Text(
                                'Chọn ngôn ngữ bạn thành thạo nhất để cá nhân hóa toàn bộ lộ trình học.',
                                style: TextStyle(
                                  color: colors.textSecondary,
                                  fontSize: 14,
                                  fontWeight: FontWeight.w400,
                                  height: 1.4,
                                ),
                              ),
                              const SizedBox(height: 18),
                              SearchInputWidget(
                                onChanged: _viewModel.updateSearch,
                                onClear: _viewModel.clearSearch,
                              ),
                            ],
                          ),
                        ),
                      ),

                      // List Items
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(20, 0, 20, 110),
                        sliver: SliverList(
                          delegate: SliverChildBuilderDelegate(
                            (context, index) {
                              final item = languages[index];
                              final isSelected =
                                  _viewModel.selectedLanguageId == item.id;

                              return Padding(
                                padding: const EdgeInsets.only(bottom: 10),
                                child: NativeLanguageItemCard(
                                  item: item,
                                  isSelected: isSelected,
                                  onTap: () => _viewModel.selectLanguage(item.id),
                                ),
                              );
                            },
                            childCount: languages.length,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                // Sticky Bottom CTA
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
                    padding: const EdgeInsets.fromLTRB(20, 20, 20, 24),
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
                                  final sel = _viewModel.selectedLanguage;
                                  if (sel != null) {
                                    ScaffoldMessenger.of(context).showSnackBar(
                                      SnackBar(
                                        content: Text(
                                            'Đã chọn: ${sel.title} (${sel.subtitle})'),
                                        backgroundColor:
                                            colors.primaryDark,
                                        duration: const Duration(seconds: 2),
                                      ),
                                    );
                                  }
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
