import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class OnboardingProgressBar extends StatelessWidget {
  const OnboardingProgressBar({
    required this.activeSegment,
    this.totalSegments = 21,
    super.key,
  });

  final int activeSegment;
  final int totalSegments;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: List.generate(totalSegments, (i) {
        final isCompleted = i < activeSegment;
        final isActive = i == activeSegment;
        return Expanded(
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 1.5),
            child: Container(
              height: 4,
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(2),
                color: isCompleted
                    ? const Color(0xFF22C55E)
                    : isActive
                        ? const Color(0xFF8B5CF6)
                        : const Color(0xFF262628),
                boxShadow: isActive
                    ? [
                        BoxShadow(
                          color: const Color(0xFF8B5CF6).withValues(alpha: 0.75),
                          blurRadius: 6,
                          spreadRadius: 1,
                        ),
                      ]
                    : null,
              ),
            ),
          ),
        );
      }),
    );
  }
}

class OnboardingScaffold extends StatelessWidget {
  const OnboardingScaffold({
    required this.activeSegment,
    required this.title,
    required this.body,
    required this.onContinue,
    this.totalSegments = 21,
    this.subtitle,
    this.badgeText,
    this.onBack,
    this.ctaLabel = 'Tiếp tục',
    this.showArrowInCta = false,
    super.key,
  });

  final int activeSegment;
  final int totalSegments;
  final String title;
  final String? subtitle;
  final String? badgeText;
  final Widget body;
  final VoidCallback? onBack;
  final VoidCallback onContinue;
  final String ctaLabel;
  final bool showArrowInCta;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFF0C0B12),
      body: SafeArea(
        child: Column(
          children: [
            // Top Navigation & Segmented Progress Bar matching Stitch
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 10, 16, 4),
              child: Row(
                children: [
                  if (onBack != null) ...[
                    GestureDetector(
                      onTap: onBack,
                      child: Container(
                        width: 34,
                        height: 34,
                        decoration: BoxDecoration(
                          color: const Color(0xFF262626).withValues(alpha: 0.8),
                          shape: BoxShape.circle,
                        ),
                        alignment: Alignment.center,
                        child: const Icon(
                          Icons.chevron_left_rounded,
                          color: Colors.white,
                          size: 22,
                        ),
                      ),
                    ),
                    const SizedBox(width: 12),
                  ],
                  // Dynamic step progress indicator
                  Expanded(
                    child: OnboardingProgressBar(
                      activeSegment: activeSegment,
                      totalSegments: totalSegments,
                    ),
                  ),
                ],
              ),
            ),
            // Title + Subtitle
            Padding(
              padding: const EdgeInsets.fromLTRB(22, 20, 22, 12),
              child: Column(
                children: [
                  Text(
                    title,
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      fontSize: 25,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      height: 1.2,
                      letterSpacing: -0.4,
                    ),
                  ),
                  if (subtitle != null) ...[
                    const SizedBox(height: 10),
                    Text(
                      subtitle!,
                      textAlign: TextAlign.center,
                      style: const TextStyle(
                        fontSize: 14.5,
                        height: 1.4,
                        color: MeliyaColors.textSecondary,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            Expanded(child: body),
            // Sticky Purple CTA Button
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 10, 18, 16),
              child: SizedBox(
                width: double.infinity,
                height: 54,
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    gradient: const LinearGradient(
                      colors: [Color(0xFF7C3AED), Color(0xFF8B5CF6)],
                    ),
                    borderRadius: BorderRadius.circular(28),
                    boxShadow: [
                      BoxShadow(
                        color: MeliyaColors.purple.withValues(alpha: 0.42),
                        blurRadius: 20,
                        offset: const Offset(0, 6),
                      ),
                    ],
                  ),
                  child: Material(
                    color: Colors.transparent,
                    child: InkWell(
                      borderRadius: BorderRadius.circular(28),
                      onTap: onContinue,
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Text(
                            ctaLabel,
                            style: const TextStyle(
                              fontSize: 16.5,
                              fontWeight: FontWeight.w700,
                              color: Colors.white,
                            ),
                          ),
                          if (showArrowInCta) ...[
                            const SizedBox(width: 8),
                            const Icon(
                              Icons.arrow_forward_rounded,
                              size: 20,
                              color: Colors.white,
                            ),
                          ],
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class OnboardingOptionRow extends StatelessWidget {
  const OnboardingOptionRow({
    required this.title,
    required this.selected,
    required this.onTap,
    this.emoji,
    this.icon,
    this.subtitle,
    this.imageAsset,
    super.key,
  });

  final String title;
  final String? subtitle;
  final String? emoji;
  final IconData? icon;
  final String? imageAsset;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 160),
        padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 16),
        decoration: BoxDecoration(
          color: Colors.transparent,
          borderRadius: BorderRadius.circular(18),
          border: Border.all(
            color: selected ? const Color(0xFF8B5CF6) : Colors.transparent,
            width: 1.8,
          ),
        ),
        child: Row(
          children: [
            if (imageAsset != null) ...[
              ClipRRect(
                borderRadius: BorderRadius.circular(10),
                child: Image.asset(
                  imageAsset!,
                  width: 36,
                  height: 36,
                  fit: BoxFit.cover,
                ),
              ),
              const SizedBox(width: 14),
            ] else if (emoji != null) ...[
              Text(emoji!, style: const TextStyle(fontSize: 22)),
              const SizedBox(width: 14),
            ] else if (icon != null) ...[
              Icon(
                icon,
                size: 22,
                color: selected ? MeliyaColors.lavender : Colors.white70,
              ),
              const SizedBox(width: 14),
            ],
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: const TextStyle(
                      fontSize: 16,
                      fontWeight: FontWeight.w700,
                      color: Colors.white,
                    ),
                  ),
                  if (subtitle != null) ...[
                    const SizedBox(height: 3),
                    Text(
                      subtitle!,
                      style: const TextStyle(
                        fontSize: 13,
                        color: MeliyaColors.textSecondary,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (selected)
              const Icon(
                Icons.check_rounded,
                color: MeliyaColors.lavender,
                size: 22,
              ),
          ],
        ),
      ),
    );
  }
}

class OnboardingArtworkGridCard extends StatelessWidget {
  const OnboardingArtworkGridCard({
    required this.title,
    required this.imageAsset,
    required this.selected,
    required this.onTap,
    this.lightImageBg = false,
    super.key,
  });

  final String title;
  final String imageAsset;
  final bool selected;
  final VoidCallback onTap;
  final bool lightImageBg;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 160),
        padding: const EdgeInsets.all(10),
        decoration: BoxDecoration(
          color: Colors.transparent,
          borderRadius: BorderRadius.circular(20),
          border: Border.all(
            color: selected ? const Color(0xFF8B5CF6) : Colors.transparent,
            width: 2,
          ),
        ),
        child: Column(
          children: [
            Expanded(
              child: Stack(
                fit: StackFit.expand,
                children: [
                  Container(
                    decoration: BoxDecoration(
                      color: Colors.transparent,
                      borderRadius: BorderRadius.circular(14),
                    ),
                    clipBehavior: Clip.antiAlias,
                    child: Image.asset(
                      imageAsset,
                      fit: BoxFit.contain,
                    ),
                  ),
                  if (selected)
                    Positioned(
                      top: 6,
                      right: 6,
                      child: Container(
                        width: 24,
                        height: 24,
                        decoration: const BoxDecoration(
                          shape: BoxShape.circle,
                          color: MeliyaColors.purple,
                        ),
                        child: const Icon(
                          Icons.check_rounded,
                          size: 14,
                          color: Colors.white,
                        ),
                      ),
                    ),
                ],
              ),
            ),
            const SizedBox(height: 10),
            Text(
              title,
              textAlign: TextAlign.center,
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(
                fontSize: 14,
                fontWeight: FontWeight.w700,
                color: selected ? MeliyaColors.lavender : Colors.white,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class OnboardingWordPillWrap extends StatelessWidget {
  const OnboardingWordPillWrap({
    required this.words,
    required this.notifier,
    required this.onToggle,
    super.key,
  });

  final List<String> words;
  final ValueNotifier<Set<String>> notifier;
  final ValueChanged<String> onToggle;

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
      child: Center(
        child: Wrap(
          spacing: 10,
          runSpacing: 12,
          alignment: WrapAlignment.center,
          children: [
            for (var i = 0; i < words.length; i++)
              StaggeredListItem(
                index: i,
                delayStepMs: 25,
                child: SelectiveMultiItemBuilder<String>(
                  value: words[i],
                  notifier: notifier,
                  builder: (_, isSelected) => GestureDetector(
                    onTap: () => onToggle(words[i]),
                    child: AnimatedContainer(
                      duration: const Duration(milliseconds: 160),
                      padding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 12,
                      ),
                      decoration: BoxDecoration(
                        color: Colors.transparent,
                        borderRadius: BorderRadius.circular(24),
                        border: Border.all(
                          color: isSelected
                              ? const Color(0xFF8B5CF6)
                              : Colors.transparent,
                          width: 1.8,
                        ),
                      ),
                      child: Text(
                        words[i],
                        style: TextStyle(
                          fontSize: 14.5,
                          fontWeight:
                              isSelected ? FontWeight.w800 : FontWeight.w600,
                          color: isSelected
                              ? Colors.white
                              : const Color(0xFFE5E7EB),
                        ),
                      ),
                    ),
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class PersonalizedGrowthChart extends StatefulWidget {
  const PersonalizedGrowthChart({super.key});

  @override
  State<PersonalizedGrowthChart> createState() => _PersonalizedGrowthChartState();
}

class _PersonalizedGrowthChartState extends State<PersonalizedGrowthChart>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _animation;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 2400),
    );
    _animation = CurvedAnimation(
      parent: _controller,
      curve: Curves.easeInOutCubic,
    );
    _controller.forward();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: _animation,
      builder: (context, _) {
        final progress = _animation.value;
        final currentWeek = (progress * 4).floor().clamp(0, 4);

        final badgeT = ((progress - 0.70) / 0.30).clamp(0.0, 1.0);
        final badgeScale = Curves.easeOutBack.transform(badgeT);
        final badgeOpacity = badgeT;

        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            SizedBox(
              height: 220,
              width: double.infinity,
              child: Stack(
                clipBehavior: Clip.none,
                children: [
                  Positioned.fill(
                    child: CustomPaint(
                      painter: _GrowthChartPainter(progress: progress),
                    ),
                  ),
                  // Purple Sumi badge (pops up as purple ray reaches end)
                  Positioned(
                    right: 14,
                    top: 8,
                    child: Opacity(
                      opacity: badgeOpacity,
                      child: Transform.scale(
                        scale: badgeScale,
                        alignment: Alignment.center,
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 14,
                            vertical: 8,
                          ),
                          decoration: BoxDecoration(
                            color: MeliyaColors.purple,
                            borderRadius: BorderRadius.circular(20),
                            boxShadow: [
                              BoxShadow(
                                color: MeliyaColors.purple.withValues(alpha: 0.4),
                                blurRadius: 12,
                                offset: const Offset(0, 4),
                              ),
                            ],
                          ),
                          child: const Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Icon(
                                Icons.chat_bubble_rounded,
                                size: 14,
                                color: Colors.white,
                              ),
                              SizedBox(width: 6),
                              Text(
                                'Sumi',
                                style: TextStyle(
                                  fontSize: 13.5,
                                  fontWeight: FontWeight.w800,
                                  color: Colors.white,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                  // Red "App khác" badge (pops up as red ray reaches end)
                  Positioned(
                    right: 18,
                    top: 98,
                    child: Opacity(
                      opacity: badgeOpacity,
                      child: Transform.scale(
                        scale: badgeScale,
                        alignment: Alignment.center,
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 14,
                            vertical: 7,
                          ),
                          decoration: BoxDecoration(
                            color: const Color(0xFFEF4444),
                            borderRadius: BorderRadius.circular(18),
                            boxShadow: [
                              BoxShadow(
                                color: const Color(0xFFEF4444).withValues(alpha: 0.35),
                                blurRadius: 10,
                                offset: const Offset(0, 3),
                              ),
                            ],
                          ),
                          child: const Text(
                            'App khác',
                            style: TextStyle(
                              fontSize: 13,
                              fontWeight: FontWeight.w800,
                              color: Colors.white,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                  const Positioned(
                    left: 8,
                    bottom: 58,
                    child: Text(
                      'Trình độ của\nbạn',
                      style: TextStyle(
                        fontSize: 13.5,
                        fontWeight: FontWeight.w700,
                        color: MeliyaColors.lavender,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 12),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text(
                    'Hôm nay',
                    style: TextStyle(
                      fontSize: 13.5,
                      color: MeliyaColors.textSecondary,
                    ),
                  ),
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                    decoration: BoxDecoration(
                      color: const Color(0xFF1E1E26),
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: Text(
                      'Tuần $currentWeek',
                      style: TextStyle(
                        fontSize: 12,
                        fontWeight: FontWeight.w700,
                        color: currentWeek == 4 ? const Color(0xFFA855F7) : const Color(0xFFC4B5FD),
                      ),
                    ),
                  ),
                  const Text(
                    'Tuần 4',
                    style: TextStyle(
                      fontSize: 13.5,
                      color: MeliyaColors.textSecondary,
                    ),
                  ),
                ],
              ),
            ),
          ],
        );
      },
    );
  }
}

class _GrowthChartPainter extends CustomPainter {
  const _GrowthChartPainter({required this.progress});

  final double progress;

  @override
  void paint(Canvas canvas, Size size) {
    final dashPaint = Paint()
      ..color = const Color(0xFF2B2B38)
      ..strokeWidth = 1.5;

    for (final factor in [0.22, 0.45, 0.68, 0.9]) {
      final y = size.height * factor;
      for (var x = 8.0; x < size.width - 8; x += 12) {
        canvas.drawLine(Offset(x, y), Offset(x + 6, y), dashPaint);
      }
    }

    final start = Offset(size.width * 0.14, size.height * 0.90);
    final redEnd = Offset(size.width * 0.86, size.height * 0.68);
    final purpleEnd = Offset(size.width * 0.86, size.height * 0.24);

    // Red flat curve ("App khác")
    final redPath = Path()
      ..moveTo(start.dx, start.dy)
      ..cubicTo(
        size.width * 0.42,
        size.height * 0.76,
        size.width * 0.62,
        size.height * 0.72,
        redEnd.dx,
        redEnd.dy,
      );

    // Purple steep curve ("Sumi")
    final purplePath = Path()
      ..moveTo(start.dx, start.dy)
      ..cubicTo(
        size.width * 0.44,
        size.height * 0.82,
        size.width * 0.56,
        size.height * 0.30,
        purpleEnd.dx,
        purpleEnd.dy,
      );

    final p = progress.clamp(0.0, 1.0);
    Offset? redTip;
    Offset? purpleTip;

    // Draw animated red ray
    final redMetrics = redPath.computeMetrics().toList();
    if (redMetrics.isNotEmpty && p > 0) {
      final rm = redMetrics.first;
      final currentLen = rm.length * p;
      final subPath = rm.extractPath(0.0, currentLen);
      canvas.drawPath(
        subPath,
        Paint()
          ..color = const Color(0xFFEF4444)
          ..strokeWidth = 4
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke,
      );
      final tangent = rm.getTangentForOffset(currentLen);
      redTip = tangent?.position ?? start;
    }

    // Draw animated purple ray
    final purpleMetrics = purplePath.computeMetrics().toList();
    if (purpleMetrics.isNotEmpty && p > 0) {
      final pm = purpleMetrics.first;
      final currentLen = pm.length * p;
      final subPath = pm.extractPath(0.0, currentLen);
      canvas.drawPath(
        subPath,
        Paint()
          ..color = const Color(0xFF8B5CF6)
          ..strokeWidth = 4.5
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke,
      );
      final tangent = pm.getTangentForOffset(currentLen);
      purpleTip = tangent?.position ?? start;
    }

    // Always draw origin point at 'Hôm nay'
    canvas.drawCircle(start, 9, Paint()..color = const Color(0xFF8B5CF6).withValues(alpha: 0.3));
    canvas.drawCircle(start, 7, Paint()..color = const Color(0xFF8B5CF6));
    canvas.drawCircle(start, 3.5, Paint()..color = Colors.white);

    // Draw traveling glowing head of red ray
    if (redTip != null && p > 0.02 && p < 0.98) {
      canvas.drawCircle(redTip, 10, Paint()..color = const Color(0xFFEF4444).withValues(alpha: 0.3));
      canvas.drawCircle(redTip, 6, Paint()..color = const Color(0xFFEF4444));
      canvas.drawCircle(redTip, 3, Paint()..color = Colors.white);
    }

    // Draw traveling glowing head of purple ray
    if (purpleTip != null && p > 0.02 && p < 0.98) {
      canvas.drawCircle(purpleTip, 12, Paint()..color = const Color(0xFF8B5CF6).withValues(alpha: 0.35));
      canvas.drawCircle(purpleTip, 7.5, Paint()..color = const Color(0xFF8B5CF6));
      canvas.drawCircle(purpleTip, 3.5, Paint()..color = Colors.white);
    }

    // Final destination endpoints when rays arrive
    if (p >= 0.95) {
      final endOpacity = ((p - 0.95) / 0.05).clamp(0.0, 1.0);
      final whitePaint = Paint()..color = Colors.white.withValues(alpha: endOpacity);
      final redPaint = Paint()..color = const Color(0xFFEF4444).withValues(alpha: endOpacity);
      final purplePaint = Paint()..color = const Color(0xFF8B5CF6).withValues(alpha: endOpacity);

      canvas.drawCircle(redEnd, 10, whitePaint);
      canvas.drawCircle(redEnd, 7, redPaint);

      canvas.drawCircle(purpleEnd, 11, Paint()..color = const Color(0xFF8B5CF6).withValues(alpha: 0.35 * endOpacity));
      canvas.drawCircle(purpleEnd, 9, purplePaint);
      canvas.drawCircle(purpleEnd, 4.5, whitePaint);
    }
  }

  @override
  bool shouldRepaint(covariant _GrowthChartPainter oldDelegate) =>
      oldDelegate.progress != progress;
}
