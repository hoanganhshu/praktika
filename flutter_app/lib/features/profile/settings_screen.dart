import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import '../lesson/adjust_plan_screen.dart';
import '../premium/premium_screen.dart';
import 'app_language_screen.dart';
import 'native_language_screen.dart';
import 'notification_screen.dart';
import 'settings_view_model.dart';

export 'settings_view_model.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({
    required this.tutorName,
    required this.onChangeTutor,
    this.onSignOut,
    super.key,
  });

  final String tutorName;
  final VoidCallback onChangeTutor;
  final VoidCallback? onSignOut;

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  late final SettingsViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = SettingsViewModel(tutorName: widget.tutorName);
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  void _showNotificationsSheet() {
    Navigator.of(
      context,
    ).push(MaterialPageRoute<void>(builder: (_) => const NotificationScreen()));
  }

  void _openNativeLanguageScreen(String current) {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => NativeLanguageScreen(
          initialLanguage: current,
          onSelected: _viewModel.setNativeLanguage,
        ),
      ),
    );
  }

  void _openAppLanguageScreen(String current) {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => AppLanguageScreen(
          initialLanguage: current,
          onSelected: _viewModel.setAppLanguage,
        ),
      ),
    );
  }

  Future<void> _showEditFieldDialog({
    required String title,
    required String initialValue,
    required ValueChanged<String> onSave,
  }) async {
    final controller = TextEditingController(text: initialValue);
    final result = await showDialog<String>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: const Color(0xFF18181D),
        title: Text(title),
        content: TextField(
          controller: controller,
          autofocus: true,
          style: const TextStyle(color: Colors.white),
          decoration: const InputDecoration(
            border: OutlineInputBorder(),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: const Text('Hủy'),
          ),
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(controller.text),
            child: const Text('Lưu'),
          ),
        ],
      ),
    );
    controller.dispose();
    if (result != null && result.trim().isNotEmpty) {
      onSave(result);
    }
  }

  void _showInfoDialog(String title, String message) {
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: const Color(0xFF18181D),
        title: Text(title),
        content: Text(message),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: const Text('Đóng'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Column(
              children: [
                // Top Bar matching screen_3a89
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 10, 16, 12),
                  child: SizedBox(
                    height: 44,
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        Align(
                          alignment: Alignment.centerLeft,
                          child: MeliyaCircleIconButton(
                            icon: Icons.arrow_back_rounded,
                            size: 42,
                            iconSize: 20,
                            backgroundColor: const Color(0xFF1A1A20),
                            onTap: () => Navigator.of(context).pop(),
                          ),
                        ),
                        const Text(
                          'Settings',
                          style: TextStyle(
                            fontSize: 19,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.fromLTRB(16, 6, 16, 28),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        // Discord Community Banner
                        GestureDetector(
                          onTap: () {
                            Clipboard.setData(
                              const ClipboardData(
                                text: 'https://discord.gg/sumi',
                              ),
                            );
                            ScaffoldMessenger.of(context).hideCurrentSnackBar();
                            ScaffoldMessenger.of(context).showSnackBar(
                              const SnackBar(
                                content: Text(
                                  'Đã sao chép lời mời Discord: discord.gg/sumi',
                                ),
                              ),
                            );
                          },
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 18,
                              vertical: 16,
                            ),
                            decoration: BoxDecoration(
                              gradient: const LinearGradient(
                                colors: [Color(0xFF5865F2), Color(0xFF7289DA)],
                              ),
                              borderRadius: BorderRadius.circular(22),
                            ),
                            child: Row(
                              children: [
                                const Icon(
                                  Icons.discord_rounded,
                                  color: Colors.white,
                                  size: 36,
                                ),
                                const SizedBox(width: 14),
                                const Expanded(
                                  child: Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        'Discord community',
                                        style: TextStyle(
                                          fontSize: 16.5,
                                          fontWeight: FontWeight.w800,
                                          color: Colors.white,
                                        ),
                                      ),
                                      SizedBox(height: 3),
                                      Text(
                                        'Meet, learn and join events',
                                        style: TextStyle(
                                          fontSize: 12.5,
                                          color: Color(0xFFE0E7FF),
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                                Container(
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 18,
                                    vertical: 9,
                                  ),
                                  decoration: BoxDecoration(
                                    color: Colors.white.withValues(alpha: 0.24),
                                    borderRadius: BorderRadius.circular(20),
                                  ),
                                  child: const Text(
                                    'Join',
                                    style: TextStyle(
                                      fontSize: 13.5,
                                      fontWeight: FontWeight.w700,
                                      color: Colors.white,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        const SizedBox(height: 22),
                        const _SectionLabel('PERSONAL'),
                        _SettingsCard(
                          children: [
                            _SettingsRow(
                              icon: Icons.person_outline_rounded,
                              title: 'Name',
                              trailingText: state.name,
                              onTap: () => _showEditFieldDialog(
                                title: 'Đổi tên hiển thị',
                                initialValue: state.name,
                                onSave: _viewModel.setName,
                              ),
                            ),
                            _SettingsRow(
                              icon: Icons.alternate_email_rounded,
                              title: 'Email',
                              trailingWidget: SizedBox(
                                width: 150,
                                child: Text(
                                  state.email,
                                  textAlign: TextAlign.right,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: const TextStyle(
                                    color: MeliyaColors.textSecondary,
                                    fontSize: 13.5,
                                  ),
                                ),
                              ),
                              onTap: () => _showEditFieldDialog(
                                title: 'Cập nhật Email',
                                initialValue: state.email,
                                onSave: _viewModel.setEmail,
                              ),
                            ),
                            _SettingsRow(
                              icon: Icons.language_rounded,
                              title: 'Native Language',
                              trailingWidget: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  const VietnamFlagWidget(size: 18),
                                  const SizedBox(width: 6),
                                  ConstrainedBox(
                                    constraints: const BoxConstraints(
                                      maxWidth: 110,
                                    ),
                                    child: Text(
                                      state.nativeLanguage,
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                      style: const TextStyle(
                                        color: MeliyaColors.textSecondary,
                                        fontSize: 13.5,
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                              onTap: () => _openNativeLanguageScreen(
                                state.nativeLanguage,
                              ),
                            ),
                            _SettingsRow(
                              icon: Icons.public_rounded,
                              title: 'App language',
                              trailingWidget: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  const UkFlagWidget(width: 18, height: 18),
                                  const SizedBox(width: 8),
                                  Text(
                                    state.appLanguage,
                                    style: const TextStyle(
                                      color: MeliyaColors.textSecondary,
                                      fontSize: 14,
                                    ),
                                  ),
                                ],
                              ),
                              onTap: () =>
                                  _openAppLanguageScreen(state.appLanguage),
                            ),
                          ],
                        ),
                        const SizedBox(height: 20),
                        const _SectionLabel('GENERAL'),
                        _SettingsCard(
                          children: [
                            _SettingsRow(
                              icon: Icons.sentiment_satisfied_alt_rounded,
                              title: 'Tutor',
                              trailingText: state.tutorName,
                              onTap: () {
                                Navigator.of(context).pop();
                                widget.onChangeTutor();
                              },
                            ),
                            _SettingsRow(
                              icon: Icons.notifications_none_rounded,
                              title: 'Notifications',
                              onTap: _showNotificationsSheet,
                            ),
                            _SettingsRow(
                              icon: Icons.local_fire_department_outlined,
                              title: 'Streak widget',
                              showChevron: false,
                              trailingWidget: _PurpleChip('Add'),
                              onTap: () => _showInfoDialog(
                                'Thêm Widget Chuỗi ngày',
                                'Nhấn giữ màn hình chính -> chọn Widget -> chọn Sumi để theo dõi chuỗi ngày học.',
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 20),
                        const _SectionLabel('PLAN'),
                        _SettingsCard(
                          children: [
                            _SettingsRow(
                              leadingWidget: const CountryFlagWidget(
                                code: 'zh',
                                width: 22,
                                height: 22,
                              ),
                              title: state.planSummary,
                              showChevron: false,
                              trailingWidget: _PurpleChip('Adjust'),
                              onTap: () => Navigator.of(context).push(
                                MaterialPageRoute<void>(
                                  builder: (_) => const AdjustPlanScreen(),
                                ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 20),
                        const _SectionLabel('CONTACT AND HELP'),
                        _SettingsCard(
                          children: [
                            _SettingsRow(
                              icon: Icons.mail_outline_rounded,
                              title: 'Contact via Email',
                              onTap: () {
                                Clipboard.setData(
                                  const ClipboardData(
                                    text: 'support@sumi.app',
                                  ),
                                );
                                ScaffoldMessenger.of(context)
                                    .hideCurrentSnackBar();
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(
                                    content: Text(
                                      'Đã sao chép email hỗ trợ: support@sumi.app',
                                    ),
                                  ),
                                );
                              },
                            ),
                            _SettingsRow(
                              icon: Icons.tune_rounded,
                              title: 'Manage subscription',
                              onTap: () => Navigator.of(context).push(
                                MaterialPageRoute<void>(
                                  builder: (_) => const PremiumScreen(),
                                ),
                              ),
                            ),
                            _SettingsRow(
                              icon: Icons.description_outlined,
                              title: 'Terms & Conditions',
                              trailingIcon: Icons.north_east_rounded,
                              onTap: () => _showInfoDialog(
                                'Terms & Conditions',
                                'Ứng dụng Sumi cung cấp công cụ luyện nói và từ vựng AI phục vụ mục đích học tập.',
                              ),
                            ),
                            _SettingsRow(
                              icon: Icons.privacy_tip_outlined,
                              title: 'Privacy Policy',
                              trailingIcon: Icons.north_east_rounded,
                              onTap: () => _showInfoDialog(
                                'Privacy Policy',
                                'Dữ liệu học tập và giọng nói của bạn được bảo mật và không chia sẻ cho bên thứ ba.',
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 16),
                        _SettingsCard(
                          children: [
                            _SettingsRow(
                              icon: Icons.logout_rounded,
                              title: 'Sign Out',
                              showChevron: false,
                              onTap: () {
                                Navigator.of(context)
                                    .popUntil((route) => route.isFirst);
                                widget.onSignOut?.call();
                              },
                            ),
                          ],
                        ),
                        const SizedBox(height: 24),
                        // Footer matching screen_3a89
                        Center(
                          child: Column(
                            children: [
                              const Text(
                                'To close your account and delete your data permanently,',
                                textAlign: TextAlign.center,
                                style: TextStyle(
                                  fontSize: 12,
                                  color: MeliyaColors.textMuted,
                                ),
                              ),
                              const SizedBox(height: 2),
                              GestureDetector(
                                onTap: () => showDialog<void>(
                                  context: context,
                                  builder: (ctx) => AlertDialog(
                                    backgroundColor: const Color(0xFF18181D),
                                    title: const Text('Xóa tài khoản'),
                                    content: const Text(
                                      'Bạn có chắc chắn muốn xóa toàn bộ dữ liệu học tập và tài khoản không? Thao tác này không thể hoàn tác.',
                                    ),
                                    actions: [
                                      TextButton(
                                        onPressed: () =>
                                            Navigator.of(ctx).pop(),
                                        child: const Text('Hủy'),
                                      ),
                                      TextButton(
                                        onPressed: () {
                                          Navigator.of(ctx).pop();
                                          Navigator.of(context)
                                              .popUntil((r) => r.isFirst);
                                          widget.onSignOut?.call();
                                        },
                                        child: const Text(
                                          'Xóa',
                                          style: TextStyle(
                                            color: Colors.redAccent,
                                          ),
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                                child: const Text(
                                  'tap here',
                                  style: TextStyle(
                                    fontSize: 12.5,
                                    color: MeliyaColors.textLight,
                                    decoration: TextDecoration.underline,
                                  ),
                                ),
                              ),
                              const SizedBox(height: 20),
                              const Icon(
                                Icons.chat_bubble_rounded,
                                color: Color(0xFF9CA3AF),
                                size: 26,
                              ),
                              const SizedBox(height: 6),
                              const Text(
                                'Sumi',
                                style: TextStyle(
                                  fontSize: 14,
                                  fontWeight: FontWeight.w600,
                                  color: MeliyaColors.textSecondary,
                                ),
                              ),
                              const SizedBox(height: 4),
                              const Text(
                                'Version 4.42.0 (2823)',
                                style: TextStyle(
                                  fontSize: 12,
                                  color: MeliyaColors.textMuted,
                                ),
                              ),
                              const SizedBox(height: 14),
                              Material(
                                color: const Color(0xFF1A1A20),
                                borderRadius: BorderRadius.circular(20),
                                child: InkWell(
                                  borderRadius: BorderRadius.circular(20),
                                  onTap: () {
                                    Clipboard.setData(
                                      ClipboardData(text: state.userId),
                                    );
                                    ScaffoldMessenger.of(context).showSnackBar(
                                      const SnackBar(
                                        content: Text('Copied User ID'),
                                        duration: Duration(seconds: 1),
                                      ),
                                    );
                                  },
                                  child: const Padding(
                                    padding: EdgeInsets.symmetric(
                                      horizontal: 20,
                                      vertical: 10,
                                    ),
                                    child: Text(
                                      'Copy User ID',
                                      style: TextStyle(
                                        fontSize: 13,
                                        fontWeight: FontWeight.w600,
                                        color: Colors.white,
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                const MeliyaHomeIndicator(),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _SectionLabel extends StatelessWidget {
  const _SectionLabel(this.text);
  final String text;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(left: 4, bottom: 8),
      child: Text(
        text,
        style: const TextStyle(
          fontSize: 12,
          fontWeight: FontWeight.w600,
          letterSpacing: 0.7,
          color: MeliyaColors.textSecondary,
        ),
      ),
    );
  }
}

class _SettingsCard extends StatelessWidget {
  const _SettingsCard({required this.children});
  final List<Widget> children;

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: const Color(0xFF141418),
        borderRadius: BorderRadius.circular(20),
        border: Border.all(color: const Color(0xFF23232C), width: 1),
      ),
      clipBehavior: Clip.antiAlias,
      child: Column(
        children: [
          for (var i = 0; i < children.length; i++) ...[
            children[i],
            if (i < children.length - 1)
              const Divider(
                height: 1,
                thickness: 1,
                color: Color(0xFF202028),
                indent: 16,
                endIndent: 16,
              ),
          ],
        ],
      ),
    );
  }
}

class _SettingsRow extends StatelessWidget {
  const _SettingsRow({
    required this.title,
    required this.onTap,
    this.icon,
    this.leadingWidget,
    this.trailingText,
    this.trailingWidget,
    this.trailingIcon = Icons.chevron_right_rounded,
    this.showChevron = true,
  });

  final IconData? icon;
  final Widget? leadingWidget;
  final String title;
  final String? trailingText;
  final Widget? trailingWidget;
  final IconData trailingIcon;
  final bool showChevron;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 15),
        child: Row(
          children: [
            if (leadingWidget != null)
              leadingWidget!
            else if (icon != null)
              Icon(icon, size: 20, color: const Color(0xFFD1D5DB)),
            const SizedBox(width: 14),
            Expanded(
              child: Text(
                title,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: const TextStyle(
                  fontSize: 15,
                  fontWeight: FontWeight.w600,
                  color: Colors.white,
                ),
              ),
            ),
            const SizedBox(width: 8),
            if (trailingWidget != null)
              Flexible(
                flex: 0,
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 165),
                  child: Align(
                    alignment: Alignment.centerRight,
                    widthFactor: 1,
                    child: trailingWidget!,
                  ),
                ),
              )
            else if (trailingText != null)
              ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 165),
                child: Text(
                  trailingText!,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  textAlign: TextAlign.end,
                  style: const TextStyle(
                    fontSize: 14,
                    color: MeliyaColors.textSecondary,
                  ),
                ),
              ),
            if (showChevron) ...[
              const SizedBox(width: 6),
              Icon(trailingIcon, size: 19, color: MeliyaColors.textMuted),
            ],
          ],
        ),
      ),
    );
  }
}

class _PurpleChip extends StatelessWidget {
  const _PurpleChip(this.label);
  final String label;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 6),
      decoration: BoxDecoration(
        color: const Color(0xFF291D47),
        borderRadius: BorderRadius.circular(16),
      ),
      child: Text(
        label,
        style: const TextStyle(
          fontSize: 13,
          fontWeight: FontWeight.w700,
          color: Color(0xFFC4B5FD),
        ),
      ),
    );
  }
}
