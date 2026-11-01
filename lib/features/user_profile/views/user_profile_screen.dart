// lib/features/user_profile/views/user_profile_screen.dart
import 'package:flutter/material.dart';
import '../../../core/theme/app_theme.dart';
import '../viewmodels/user_profile_viewmodel.dart';
import 'widgets/completed_lessons_card_widget.dart';
import 'widgets/my_tutor_card_widget.dart';
import 'widgets/profile_bottom_nav.dart';
import 'widgets/share_praktika_card_widget.dart';
import 'widgets/streak_card_widget.dart';
import 'widgets/user_header_widget.dart';

/// Màn hình "Hồ sơ người dùng - Praktika Profile Mobile"
/// Hỗ trợ cả 2 theme: "Lavender White" (Light) và "Lavender Dark" (Dark)
class UserProfileScreen extends StatefulWidget {
  final UserProfileViewModel? viewModel;
  final bool showStatusBar;

  const UserProfileScreen({
    super.key,
    this.viewModel,
    this.showStatusBar = true,
  });

  @override
  State<UserProfileScreen> createState() => _UserProfileScreenState();
}

class _UserProfileScreenState extends State<UserProfileScreen> {
  late final UserProfileViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? UserProfileViewModel();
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
                padding: const EdgeInsets.only(bottom: 96),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    // Mock iOS Status Bar
                    if (widget.showStatusBar) _buildStatusBar(colors),

                    // Header người dùng (Avatar + Tên + Nút Cài đặt)
                    UserHeaderWidget(
                      userName: _viewModel.userName,
                      email: _viewModel.email,
                      onSettingsTap: () => _viewModel.onSettingsTap(),
                    ),
                    const SizedBox(height: 10),

                    // Thẻ Đường nét (Streak tracker 7 ngày)
                    StreakCardWidget(
                      weekDays: _viewModel.weekDays,
                      currentStreak: _viewModel.currentStreakDays,
                      bestStreak: _viewModel.bestStreakDays,
                    ),
                    const SizedBox(height: 14),

                    // Thẻ Gia sư của mình (Tama)
                    MyTutorCardWidget(
                      tutorName: _viewModel.tutorName,
                      tutorType: _viewModel.tutorType,
                      imageAsset: _viewModel.tutorImageAsset,
                      imageBytes: _viewModel.tutorImageBytes,
                      onTap: () => _viewModel.onTutorTap(),
                    ),
                    const SizedBox(height: 14),

                    // Thẻ Chia sẻ Praktika (Mời bạn bè)
                    SharePraktikaCardWidget(
                      onInviteFriends: () => _viewModel.onInviteFriendsTap(),
                    ),
                    const SizedBox(height: 14),

                    // Thẻ Buổi học đã hoàn thành
                    CompletedLessonsCardWidget(
                      completedCount: _viewModel.completedLessonsCount,
                      lessons: _viewModel.completedLessons,
                      onHeaderTap: () => _viewModel.onCompletedLessonsTap(),
                    ),
                  ],
                ),
              ),
            ),

            // Thanh Bottom Navigation Bar cố định phía dưới
            Positioned(
              left: 0,
              right: 0,
              bottom: 0,
              child: ProfileBottomNav(
                selectedIndex: _viewModel.selectedNavIndex,
                onTabSelected: (index) => _viewModel.selectTab(index),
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
                  fontSize: 13,
                  fontWeight: FontWeight.w500,
                  letterSpacing: -0.2,
                ),
              ),
              const SizedBox(width: 4),
              Icon(
                Icons.more_horiz_rounded,
                size: 14,
                color: colors.textSecondary,
              ),
            ],
          ),
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              // Biểu tượng Sóng cột
              Icon(Icons.signal_cellular_alt_rounded,
                  size: 14, color: colors.textPrimary),
              const SizedBox(width: 8),
              // Biểu tượng Wifi
              Icon(Icons.wifi, size: 14, color: colors.textPrimary),
              const SizedBox(width: 8),
              // Khối Pin kèm số 63
              Container(
                padding:
                    const EdgeInsets.symmetric(horizontal: 4, vertical: 1),
                decoration: BoxDecoration(
                  border: Border.all(
                    color: colors.border,
                    width: 1,
                  ),
                  borderRadius: BorderRadius.circular(4),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      '63',
                      style: TextStyle(
                        fontSize: 10,
                        fontWeight: FontWeight.w600,
                        color: colors.textPrimary,
                      ),
                    ),
                    const SizedBox(width: 2),
                    Container(
                      width: 10,
                      height: 5,
                      decoration: BoxDecoration(
                        color: const Color(0xFF22C55E),
                        borderRadius: BorderRadius.circular(1),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
