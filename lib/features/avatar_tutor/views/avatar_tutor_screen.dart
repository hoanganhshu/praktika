import 'package:flutter/material.dart';
import 'package:video_player/video_player.dart';
import '../../../core/theme/app_theme.dart';

import '../viewmodels/avatar_tutor_viewmodel.dart';

/// Lesson surface for a LiteAvatar/GenAvatar response.
class AvatarTutorScreen extends StatefulWidget {
  const AvatarTutorScreen({super.key, this.viewModel});

  final AvatarTutorViewModel? viewModel;

  @override
  State<AvatarTutorScreen> createState() => _AvatarTutorScreenState();
}

class _AvatarTutorScreenState extends State<AvatarTutorScreen> {
  late final AvatarTutorViewModel _viewModel;
  final _textController = TextEditingController(
    text: 'Chào bạn! Hôm nay chúng ta cùng luyện một câu tiếng Anh nhé.',
  );
  VideoPlayerController? _player;
  String? _playerSource;

  @override
  void initState() {
    super.initState();
    _viewModel = widget.viewModel ?? AvatarTutorViewModel();
    _viewModel.addListener(_syncPlayer);
  }

  @override
  void dispose() {
    _viewModel.removeListener(_syncPlayer);
    if (widget.viewModel == null) _viewModel.dispose();
    _textController.dispose();
    _player?.dispose();
    super.dispose();
  }

  Future<void> _syncPlayer() async {
    if (_viewModel.status != AvatarTutorStatus.ready) return;
    final source = _viewModel.videoUrl?.toString();
    if (source == null) return;
    if (source == _playerSource) return;
    final oldPlayer = _player;
    final next = VideoPlayerController.networkUrl(Uri.parse(source));
    _playerSource = source;
    setState(() => _player = next);
    await oldPlayer?.dispose();
    try {
      await next.initialize();
      await next.setLooping(false);
      await next.play();
      if (mounted && identical(_player, next)) setState(() {});
    } catch (_) {
      if (mounted && identical(_player, next)) {
        setState(() {});
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    final isGenerating = _viewModel.status == AvatarTutorStatus.generating;
    return Scaffold(
      backgroundColor: colors.background,
      appBar: AppBar(
        backgroundColor: colors.background,
        foregroundColor: colors.textPrimary,
        elevation: 0,
        title: Text(
          'Gia sư AI',
          style: TextStyle(
            color: colors.textPrimary,
            fontWeight: FontWeight.bold,
          ),
        ),
      ),
      body: SafeArea(
        child: AnimatedBuilder(
          animation: _viewModel,
          builder: (context, _) => Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              children: [
                Expanded(child: _buildVideo(colors)),
                const SizedBox(height: 16),
                if (_viewModel.error != null)
                  _Notice(
                    text: _viewModel.error!,
                    isError: _viewModel.status == AvatarTutorStatus.error,
                  ),
                const SizedBox(height: 12),
                TextField(
                  controller: _textController,
                  minLines: 2,
                  maxLines: 4,
                  enabled: !isGenerating,
                  style: TextStyle(color: colors.textPrimary),
                  decoration: InputDecoration(
                    hintText: 'Nhập câu để gia sư nói',
                    hintStyle: TextStyle(color: colors.textSecondary),
                    filled: true,
                    fillColor: colors.isDark ? const Color(0xFF1A1C27) : colors.card,
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(16),
                      borderSide: BorderSide(color: colors.border),
                    ),
                    enabledBorder: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(16),
                      borderSide: BorderSide(color: colors.border),
                    ),
                    focusedBorder: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(16),
                      borderSide: BorderSide(color: colors.primaryDark, width: 1.5),
                    ),
                  ),
                ),
                const SizedBox(height: 12),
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
                      borderRadius: BorderRadius.circular(16),
                      onTap: isGenerating
                          ? null
                          : () => _viewModel.speak(_textController.text),
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          if (isGenerating)
                            const SizedBox(
                              width: 20,
                              height: 20,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                color: Colors.white,
                              ),
                            )
                          else
                            const Icon(
                              Icons.record_voice_over_rounded,
                              color: Colors.white,
                            ),
                          const SizedBox(width: 8),
                          Text(
                            isGenerating ? 'Đang tạo video...' : 'Tạo video gia sư',
                            style: const TextStyle(
                              color: Colors.white,
                              fontWeight: FontWeight.w600,
                              fontSize: 16,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildVideo(AppPalette colors) {
    final player = _player;
    if (_viewModel.status == AvatarTutorStatus.generating) {
      return _AvatarPlaceholder(
        label: 'Đang tạo giọng nói và đồng bộ môi...',
        colors: colors,
      );
    }
    if (player == null || !player.value.isInitialized) {
      return _AvatarPlaceholder(
        label: 'Nhập một câu để bắt đầu',
        colors: colors,
      );
    }
    return ClipRRect(
      borderRadius: BorderRadius.circular(24),
      child: Container(
        decoration: BoxDecoration(
          color: colors.isDark ? const Color(0xFF171925) : colors.card,
          borderRadius: BorderRadius.circular(24),
          border: Border.all(color: colors.border),
        ),
        child: Center(
          child: AspectRatio(
            aspectRatio: player.value.aspectRatio,
            child: VideoPlayer(player),
          ),
        ),
      ),
    );
  }
}

class _AvatarPlaceholder extends StatelessWidget {
  const _AvatarPlaceholder({required this.label, required this.colors});
  final String label;
  final AppPalette colors;

  @override
  Widget build(BuildContext context) => Container(
    width: double.infinity,
    decoration: BoxDecoration(
      color: colors.isDark ? const Color(0xFF171925) : colors.card,
      borderRadius: BorderRadius.circular(24),
      border: Border.all(color: colors.border),
    ),
    child: Center(
      child: Text(
        label,
        textAlign: TextAlign.center,
        style: TextStyle(
          color: colors.textSecondary,
          fontSize: 16,
        ),
      ),
    ),
  );
}

class _Notice extends StatelessWidget {
  const _Notice({required this.text, required this.isError});
  final String text;
  final bool isError;
  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: isError
            ? const Color(0xFF422127)
            : (colors.isDark ? const Color(0xFF202C45) : const Color(0xFFF1E8FF)),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(
          color: isError ? Colors.red.withValues(alpha: 0.3) : colors.border,
        ),
      ),
      child: Text(
        text,
        style: TextStyle(
          color: isError ? Colors.white : colors.textPrimary,
        ),
      ),
    );
  }
}
