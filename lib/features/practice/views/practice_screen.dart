// lib/features/practice/views/practice_screen.dart
import 'package:flutter/material.dart';

import '../../../core/theme/app_theme.dart';
import '../viewmodels/practice_viewmodel.dart';
import 'widgets/practice_bottom_nav.dart';
import 'widgets/practice_modalities_grid.dart';
import 'widgets/quick_scenarios_section.dart';
import 'widgets/topic_card_widget.dart';
import '../../avatar_tutor/views/avatar_tutor_screen.dart';

/// Màn hình "Thực hành - Praktika English" (Practice Screen)
/// Hỗ trợ cả 2 theme: "Lavender White" (Light) và "Lavender Dark" (Dark)
class PracticeScreen extends StatefulWidget {
  final PracticeViewModel? viewModel;
  final VoidCallback? onStartConversation;
  final bool showStatusBar;

  const PracticeScreen({
    super.key,
    this.viewModel,
    this.onStartConversation,
    this.showStatusBar = true,
  });

  @override
  State<PracticeScreen> createState() => _PracticeScreenState();
}

class _PracticeScreenState extends State<PracticeScreen> {
  late final PracticeViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? PracticeViewModel();
    _viewModel.addListener(_onViewModelUpdate);
  }

  @override
  void dispose() {
    if (widget.viewModel == null) {
      _viewModel.dispose();
    } else {
      _viewModel.removeListener(_onViewModelUpdate);
    }
    super.dispose();
  }

  void _onViewModelUpdate() {
    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Scaffold(
      backgroundColor: colors.background,
      body: SafeArea(
        child: Stack(
          children: [
            // Khối nội dung cuộn chính
            Positioned.fill(
              child: SingleChildScrollView(
                physics: const ClampingScrollPhysics(),
                padding: const EdgeInsets.only(
                  bottom: 140,
                ), // chừa khoảng trống cho FAB và Bottom Nav
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    // Mock iOS Status Bar
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Tiêu đề trang + Nút Streak
                    _buildMainHeader(colors),

                    // 4 Hình thức luyện tập cốt lõi
                    PracticeModalitiesGrid(
                      modalities: _viewModel.modalities,
                      onSelect: (modality) =>
                          _viewModel.onSelectModality(modality),
                    ),

                    // Tình huống nhanh (2 hàng)
                    QuickScenariosSection(
                      scenarioRows: _viewModel.scenarioRows,
                      onSelect: (scenario) =>
                          _viewModel.onSelectScenario(scenario),
                    ),

                    // Danh sách thẻ chủ đề (Lifestyle & Art)
                    for (final topic in _viewModel.topicCards)
                      TopicCardWidget(topic: topic),
                  ],
                ),
              ),
            ),

            // Nút bấm nổi: Bắt đầu trò chuyện tự do
            Positioned(
              left: 24,
              right: 24,
              bottom: 76,
              child: _buildFloatingActionButton(colors),
            ),

            // Thanh điều hướng Bottom Navigation Bar
            Positioned(
              left: 0,
              right: 0,
              bottom: 0,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  PracticeBottomNav(
                    selectedIndex: _viewModel.selectedNavIndex,
                    onTabSelected: (index) => _viewModel.selectTab(index),
                  ),
                  _buildHomeIndicator(colors),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// Mock iOS Status Bar với giờ 9:45, icon sóng và phần trăm pin 63%
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 12, 24, 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                '9:45',
                style: TextStyle(
                  color: colors.textPrimary,
                  fontSize: 14,
                  fontWeight: FontWeight.w600,
                  letterSpacing: -0.2,
                ),
              ),
              const SizedBox(width: 6),
              Icon(
                Icons.location_on_rounded,
                size: 13,
                color: colors.textSecondary,
              ),
            ],
          ),
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              // Biểu tượng Wifi
              Icon(Icons.wifi, size: 14, color: colors.textPrimary),
              const SizedBox(width: 8),
              // Biểu tượng Sóng
              Icon(
                Icons.signal_cellular_alt_rounded,
                size: 14,
                color: colors.textPrimary,
              ),
              const SizedBox(width: 8),
              // Khối Pin kèm số 63
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 4,
                  vertical: 0.5,
                ),
                decoration: BoxDecoration(
                  border: Border.all(color: colors.border, width: 1),
                  borderRadius: BorderRadius.circular(4),
                ),
                child: Text(
                  '63',
                  style: TextStyle(
                    fontSize: 10,
                    fontWeight: FontWeight.w600,
                    color: colors.textPrimary,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  /// Tiêu đề chính "Thực hành" và nút đếm chuỗi streak giọt nước
  Widget _buildMainHeader(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 16),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Text(
            'Thực hành',
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 30,
              fontWeight: FontWeight.w900,
              color: colors.textPrimary,
              letterSpacing: -0.6,
            ),
          ),
          // Nút Streak
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
            decoration: BoxDecoration(
              color: colors.secondaryBackground,
              borderRadius: BorderRadius.circular(999),
              border: Border.all(color: colors.border, width: 1),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                const Text('💧', style: TextStyle(fontSize: 14)),
                const SizedBox(width: 6),
                Text(
                  '${_viewModel.streakCount}',
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: const ['Roboto', 'sans-serif'],
                    fontSize: 14,
                    fontWeight: FontWeight.w700,
                    color: colors.textPrimary,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  /// Nút nổi "Bắt đầu trò chuyện tự do" màu tím glow và gradient 135 độ
  Widget _buildFloatingActionButton(AppPalette colors) {
    return Center(
      child: Container(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(999),
          boxShadow: colors.glowShadow,
        ),
        child: Container(
          decoration: BoxDecoration(
            gradient: colors.ctaGradient,
            borderRadius: BorderRadius.circular(999),
          ),
          child: Material(
            color: Colors.transparent,
            borderRadius: BorderRadius.circular(999),
            child: InkWell(
              borderRadius: BorderRadius.circular(999),
              onTap: () {
                _viewModel.onStartFreeConversation(
                  callback:
                      widget.onStartConversation ??
                      () => Navigator.of(context).push(
                        MaterialPageRoute<void>(
                          builder: (_) => const AvatarTutorScreen(),
                        ),
                      ),
                );
              },
              child: const Padding(
                padding: EdgeInsets.symmetric(horizontal: 24, vertical: 14),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(Icons.mic_rounded, size: 20, color: Colors.white),
                    SizedBox(width: 10),
                    Text(
                      'Bắt đầu trò chuyện tự do',
                      style: TextStyle(
                        fontFamily: 'Segoe UI',
                        fontFamilyFallback: ['Roboto', 'sans-serif'],
                        color: Colors.white,
                        fontSize: 15,
                        fontWeight: FontWeight.w600,
                        letterSpacing: -0.2,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }

  /// iOS Home Indicator
  Widget _buildHomeIndicator(AppPalette colors) {
    return Container(
      color: colors.navBackground,
      padding: const EdgeInsets.only(bottom: 6),
      child: Center(
        child: Container(
          width: 128,
          height: 4,
          decoration: BoxDecoration(
            color: colors.homeIndicator,
            borderRadius: BorderRadius.circular(2),
          ),
        ),
      ),
    );
  }
}
