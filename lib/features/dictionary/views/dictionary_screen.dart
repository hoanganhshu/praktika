// lib/features/dictionary/views/dictionary_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/dictionary_viewmodel.dart';
import 'widgets/dictionary_bottom_nav.dart';
import 'widgets/empty_vocabulary_state.dart';
import 'widgets/word_of_the_day_banner.dart';

/// Màn hình "Từ điển - Praktika Mobile"
/// Hỗ trợ cả 2 theme: "Lavender White" (Light) và "Lavender Dark" (Dark)
class DictionaryScreen extends StatefulWidget {
  final DictionaryViewModel? viewModel;
  final bool showStatusBar;

  const DictionaryScreen({
    super.key,
    this.viewModel,
    this.showStatusBar = true,
  });

  @override
  State<DictionaryScreen> createState() => _DictionaryScreenState();
}

class _DictionaryScreenState extends State<DictionaryScreen> {
  late final DictionaryViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? DictionaryViewModel();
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
        child: Column(
          children: [
            // Mock Android/iOS Status Bar
            if (widget.showStatusBar) _buildStatusBar(colors),

            // Header màn hình Từ điển (Tiêu đề + 3 nút hành động)
            _buildHeader(colors),

            // Thẻ "Từ của ngày" (Word of the day banner)
            WordOfTheDayBanner(
              wordOfTheDay: _viewModel.wordOfTheDay,
              onTap: () => _viewModel.onWordOfTheDayTap(),
            ),

            // Trạng thái trống của Từ điển (Empty state)
            Expanded(
              child: Center(
                child: EmptyVocabularyState(
                  onOpenLessons: () => _viewModel.onOpenLessonsTap(),
                ),
              ),
            ),

            // Thanh Bottom Navigation Bar kèm Android System Bar
            DictionaryBottomNav(
              selectedIndex: _viewModel.selectedNavIndex,
              onTabSelected: (index) => _viewModel.selectTab(index),
            ),
          ],
        ),
      ),
    );
  }

  /// Mock Status Bar với giờ 9:45, icon chat bubble, VoLTE R, sóng, wifi và pin 63%
  Widget _buildStatusBar(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(28, 12, 28, 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          // Giờ + Icon chat + Chấm tròn
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                '9:45',
                style: TextStyle(
                  color: colors.textPrimary,
                  fontSize: 15,
                  fontWeight: FontWeight.w600,
                  letterSpacing: -0.2,
                ),
              ),
              const SizedBox(width: 4),
              Icon(
                Icons.chat_bubble_rounded,
                size: 14,
                color: colors.textSecondary,
              ),
              const SizedBox(width: 4),
              CircleAvatar(
                radius: 2,
                backgroundColor: colors.textSecondary,
              ),
            ],
          ),

          // VoLTE R + Sóng + Wifi + Pin 63%
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              // Badge VoLTE R
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 3, vertical: 1),
                decoration: BoxDecoration(
                  border: Border.all(
                    color: colors.border,
                    width: 1,
                  ),
                  borderRadius: BorderRadius.circular(3),
                ),
                child: Text(
                  'R',
                  style: TextStyle(
                    fontSize: 10,
                    fontWeight: FontWeight.w700,
                    color: colors.textPrimary,
                    height: 1,
                  ),
                ),
              ),
              const SizedBox(width: 8),
              // Cột sóng
              Icon(Icons.signal_cellular_alt_rounded,
                  size: 14, color: colors.textPrimary),
              const SizedBox(width: 8),
              // Wifi
              Icon(Icons.wifi, size: 14, color: colors.textPrimary),
              const SizedBox(width: 8),
              // Khối pin với số 63
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 1),
                decoration: BoxDecoration(
                  border: Border.all(
                    color: colors.border,
                    width: 1,
                  ),
                  borderRadius: BorderRadius.circular(4),
                ),
                child: Text(
                  '63',
                  style: TextStyle(
                    fontSize: 10,
                    fontWeight: FontWeight.w700,
                    color: colors.textPrimary,
                    height: 1,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  /// Header màn hình Từ điển với tiêu đề 30px và 3 icon (Sort/Menu, Thêm mới, Tìm kiếm)
  Widget _buildHeader(AppPalette colors) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 16, 24, 16),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          // Tiêu đề: Từ điển
          Text(
            'Từ điển',
            style: TextStyle(
              fontFamily: 'Inter',
              fontFamilyFallback: const ['Segoe UI', 'Roboto', 'sans-serif'],
              fontSize: 30,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              letterSpacing: -0.5,
            ),
          ),

          // 3 Nút hành động: Sort/Menu, Thêm (+), Tìm kiếm
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              // Icon sắp xếp/menu 3 gạch dài ngắn
              GestureDetector(
                onTap: () => _viewModel.onMenuTap(),
                child: Icon(
                  Icons.sort_rounded,
                  size: 26,
                  color: colors.textPrimary,
                ),
              ),
              const SizedBox(width: 20),
              // Icon dấu cộng (+)
              GestureDetector(
                onTap: () => _viewModel.onAddTap(),
                child: Icon(
                  Icons.add_rounded,
                  size: 28,
                  color: colors.textPrimary,
                ),
              ),
              const SizedBox(width: 20),
              // Icon tìm kiếm kính lúp
              GestureDetector(
                onTap: () => _viewModel.onSearchTap(),
                child: Icon(
                  Icons.search_rounded,
                  size: 26,
                  color: colors.textPrimary,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
