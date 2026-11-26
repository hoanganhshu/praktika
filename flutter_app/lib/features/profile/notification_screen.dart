import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class NotificationUiState {
  const NotificationUiState({
    this.streakReminder = true,
    this.dailyReminder = false,
    this.smartReminder = false,
    this.wordOfDayReminder = false,
  });

  final bool streakReminder;
  final bool dailyReminder;
  final bool smartReminder;
  final bool wordOfDayReminder;

  NotificationUiState copyWith({
    bool? streakReminder,
    bool? dailyReminder,
    bool? smartReminder,
    bool? wordOfDayReminder,
  }) => NotificationUiState(
    streakReminder: streakReminder ?? this.streakReminder,
    dailyReminder: dailyReminder ?? this.dailyReminder,
    smartReminder: smartReminder ?? this.smartReminder,
    wordOfDayReminder: wordOfDayReminder ?? this.wordOfDayReminder,
  );
}

class NotificationViewModel extends ChangeNotifier {
  NotificationUiState _state = const NotificationUiState();
  NotificationUiState get state => _state;

  void toggleStreak() {
    _state = _state.copyWith(streakReminder: !_state.streakReminder);
    notifyListeners();
  }

  void toggleDaily() {
    _state = _state.copyWith(dailyReminder: !_state.dailyReminder);
    notifyListeners();
  }

  void toggleSmart() {
    _state = _state.copyWith(smartReminder: !_state.smartReminder);
    notifyListeners();
  }

  void toggleWordOfDay() {
    _state = _state.copyWith(wordOfDayReminder: !_state.wordOfDayReminder);
    notifyListeners();
  }
}

class NotificationScreen extends StatefulWidget {
  const NotificationScreen({super.key});

  @override
  State<NotificationScreen> createState() => _NotificationScreenState();
}

class _NotificationScreenState extends State<NotificationScreen> {
  final NotificationViewModel _viewModel = NotificationViewModel();
  TimeOfDay _dailyTime = const TimeOfDay(hour: 20, minute: 0);

  Future<void> _pickDailyTime() async {
    final picked = await showTimePicker(
      context: context,
      initialTime: _dailyTime,
    );
    if (picked != null && mounted) {
      setState(() => _dailyTime = picked);
    }
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final s = _viewModel.state;
        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Column(
              children: [
                // Header matching screen_3b16
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 12, 16, 18),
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
                          'Notifications',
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
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        _NotificationCardRow(
                          icon: Icons.local_fire_department_outlined,
                          title: 'Nhắc nhở giữ chuỗi',
                          caption: 'Khi chuỗi ngày học của bạn sắp bị ngắt',
                          enabled: s.streakReminder,
                          onTap: _viewModel.toggleStreak,
                        ),
                        _NotificationCardRow(
                          icon: Icons.calendar_today_outlined,
                          title: 'Nhắc nhở hàng ngày',
                          caption:
                              'Lúc ${_dailyTime.hour.toString().padLeft(2, '0')}:${_dailyTime.minute.toString().padLeft(2, '0')} (chạm để đổi giờ)',
                          enabled: s.dailyReminder,
                          onTap: () {
                            _viewModel.toggleDaily();
                            if (_viewModel.state.dailyReminder) {
                              _pickDailyTime();
                            }
                          },
                        ),
                        _NotificationCardRow(
                          icon: Icons.access_time_rounded,
                          title: 'Nhắc nhở thông minh',
                          caption: 'Vào cùng khung giờ buổi học gần nhất',
                          enabled: s.smartReminder,
                          onTap: _viewModel.toggleSmart,
                        ),
                        _NotificationCardRow(
                          icon: Icons.translate_rounded,
                          title: 'Nhắc nhở Từ mới mỗi ngày',
                          caption: 'Khi có từ mới được cập nhật hôm nay',
                          enabled: s.wordOfDayReminder,
                          onTap: _viewModel.toggleWordOfDay,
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

class _NotificationCardRow extends StatelessWidget {
  const _NotificationCardRow({
    required this.icon,
    required this.title,
    required this.caption,
    required this.enabled,
    required this.onTap,
  });

  final IconData icon;
  final String title;
  final String caption;
  final bool enabled;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 22),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          GestureDetector(
            onTap: onTap,
            child: Container(
              padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 16),
              decoration: BoxDecoration(
                color: const Color(0xFF151519),
                borderRadius: BorderRadius.circular(20),
              ),
              child: Row(
                children: [
                  Icon(icon, size: 22, color: Colors.white),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Text(
                      title,
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.w700,
                        color: Colors.white,
                      ),
                    ),
                  ),
                  AnimatedContainer(
                    duration: const Duration(milliseconds: 180),
                    width: 50,
                    height: 30,
                    padding: const EdgeInsets.all(3),
                    decoration: BoxDecoration(
                      color: enabled
                          ? MeliyaColors.purple
                          : const Color(0xFF33333C),
                      borderRadius: BorderRadius.circular(20),
                    ),
                    alignment: enabled
                        ? Alignment.centerRight
                        : Alignment.centerLeft,
                    child: Container(
                      width: 24,
                      height: 24,
                      decoration: const BoxDecoration(
                        shape: BoxShape.circle,
                        color: Colors.white,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 8),
          Padding(
            padding: const EdgeInsets.only(left: 14),
            child: Text(
              caption,
              style: const TextStyle(
                fontSize: 13.5,
                color: MeliyaColors.textSecondary,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
