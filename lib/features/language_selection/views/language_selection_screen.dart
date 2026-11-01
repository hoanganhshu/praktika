import 'package:flutter/material.dart';

import '../../../core/theme/app_theme.dart';
import '../viewmodels/language_viewmodel.dart';
import 'widgets/continue_button.dart';
import 'widgets/language_card.dart';
import 'widgets/search_bar_widget.dart';
import '../../practice/views/practice_screen.dart';

class LanguageSelectionScreen extends StatefulWidget {
  final LanguageViewModel? viewModel;

  const LanguageSelectionScreen({super.key, this.viewModel});

  @override
  State<LanguageSelectionScreen> createState() =>
      _LanguageSelectionScreenState();
}

class _LanguageSelectionScreenState extends State<LanguageSelectionScreen> {
  late final LanguageViewModel _viewModel;
  bool _isSearchOpen = false;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? LanguageViewModel();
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
                          padding: const EdgeInsets.fromLTRB(20, 24, 20, 12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.center,
                            children: [
                              Text(
                                'Bạn muốn học ngôn ngữ nào?',
                                textAlign: TextAlign.center,
                                style: TextStyle(
                                  color: colors.textPrimary,
                                  fontSize: 24,
                                  fontWeight: FontWeight.w800,
                                  letterSpacing: -0.5,
                                  height: 1.25,
                                ),
                              ),
                              const SizedBox(height: 8),
                              Text(
                                'Chọn ngôn ngữ bạn muốn bắt đầu chinh phục ngay hôm nay',
                                textAlign: TextAlign.center,
                                style: TextStyle(
                                  color: colors.textSecondary,
                                  fontSize: 13.5,
                                  fontWeight: FontWeight.w400,
                                  height: 1.4,
                                ),
                              ),
                              const SizedBox(height: 16),

                              // Search toggle / Search bar
                              Row(
                                children: [
                                  Expanded(
                                    child: _isSearchOpen
                                        ? SearchBarWidget(
                                            onChanged:
                                                _viewModel.updateSearchQuery,
                                            onClear: () {
                                              setState(() {
                                                _isSearchOpen = false;
                                              });
                                            },
                                          )
                                        : Align(
                                            alignment: Alignment.centerLeft,
                                            child: IconButton(
                                              padding: EdgeInsets.zero,
                                              constraints:
                                                  const BoxConstraints(),
                                              icon: Icon(
                                                Icons.search,
                                                color: colors.textSecondary,
                                                size: 22,
                                              ),
                                              onPressed: () {
                                                setState(() {
                                                  _isSearchOpen = true;
                                                });
                                              },
                                            ),
                                          ),
                                  ),
                                  if (_isSearchOpen)
                                    IconButton(
                                      icon: Icon(
                                        Icons.close,
                                        color: colors.textSecondary,
                                        size: 20,
                                      ),
                                      onPressed: () {
                                        _viewModel.clearSearch();
                                        setState(() {
                                          _isSearchOpen = false;
                                        });
                                      },
                                    ),
                                ],
                              ),
                            ],
                          ),
                        ),
                      ),

                      // Language Grid
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(16, 8, 16, 110),
                        sliver: SliverGrid(
                          gridDelegate:
                              const SliverGridDelegateWithFixedCrossAxisCount(
                                crossAxisCount: 3,
                                mainAxisSpacing: 10,
                                crossAxisSpacing: 10,
                                childAspectRatio: 0.88,
                              ),
                          delegate: SliverChildBuilderDelegate(
                            (context, index) {
                              final item = languages[index];
                              final isSelected =
                                  _viewModel.selectedLanguageId == item.id;

                              return LanguageCard(
                                item: item,
                                isSelected: isSelected,
                                onTap: () => _viewModel.selectLanguage(item.id),
                              );
                            },
                            childCount: languages.length,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                // Sticky Bottom CTA with Gradient Fade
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
                          colors.background.withValues(alpha: 0.9),
                          colors.background,
                        ],
                        stops: const [0.0, 0.4, 1.0],
                      ),
                    ),
                    padding: const EdgeInsets.fromLTRB(20, 24, 20, 28),
                    child: SafeArea(
                      top: false,
                      child: ContinueButton(
                        isEnabled: _viewModel.hasSelection,
                        onPressed: () {
                          final selected = _viewModel.selectedLanguage;
                          if (selected != null) {
                            Navigator.of(context).pushReplacement(
                              MaterialPageRoute<void>(
                                builder: (_) => const PracticeScreen(),
                              ),
                            );
                          }
                        },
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
