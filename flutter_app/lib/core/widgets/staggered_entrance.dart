import 'dart:async';

import 'package:flutter/material.dart';

/// Hiệu ứng animation hiển thị lần lượt từ trên xuống dưới cho các item trong danh sách (Staggered Cascade).
///
/// Đặc điểm:
/// - Chạy tự động lần lượt từ trên xuống dưới (item 0, item 1, item 2...) với độ trễ [delayStepMs].
/// - Animation chỉ chạy 1 lần khi danh sách được tải.
/// - Khi click chọn item, animation không bao giờ bị phát lại, đảm bảo mượt mà tối đa.
class StaggeredListItem extends StatefulWidget {
  const StaggeredListItem({
    required this.index,
    required this.child,
    this.delayStepMs = 40,
    this.durationMs = 280,
    this.slideDistance = 20.0,
    super.key,
  });

  final int index;
  final Widget child;
  final int delayStepMs;
  final int durationMs;
  final double slideDistance;

  @override
  State<StaggeredListItem> createState() => _StaggeredListItemState();
}

class _StaggeredListItemState extends State<StaggeredListItem>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _fadeAnimation;
  late final Animation<Offset> _slideAnimation;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: Duration(milliseconds: widget.durationMs),
    );

    _fadeAnimation = CurvedAnimation(
      parent: _controller,
      curve: Curves.easeOutCubic,
    );

    // Trượt từ trên xuống dưới (-slideDistance -> 0)
    _slideAnimation = Tween<Offset>(
      begin: Offset(0, -widget.slideDistance / 100),
      end: Offset.zero,
    ).animate(CurvedAnimation(
      parent: _controller,
      curve: Curves.easeOutCubic,
    ));

    final delayMs = widget.index.clamp(0, 15) * widget.delayStepMs;
    if (delayMs <= 0) {
      _controller.forward();
    } else {
      _timer = Timer(Duration(milliseconds: delayMs), () {
        if (mounted) {
          _controller.forward();
        }
      });
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return FadeTransition(
      opacity: _fadeAnimation,
      child: SlideTransition(
        position: _slideAnimation,
        child: widget.child,
      ),
    );
  }
}

/// Widget lắng nghe riêng [notifier] để chỉ rebuild duy nhất item được click,
/// không làm rebuild toàn bộ danh sách cha.
class SelectiveItemBuilder<T> extends StatelessWidget {
  const SelectiveItemBuilder({
    required this.value,
    required this.notifier,
    required this.builder,
    super.key,
  });

  final T value;
  final ValueNotifier<T?> notifier;
  final Widget Function(BuildContext context, bool isSelected) builder;

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<T?>(
      valueListenable: notifier,
      builder: (context, current, _) {
        final isSelected = current == value;
        return builder(context, isSelected);
      },
    );
  }
}

/// Widget lắng nghe cho dạng chọn nhiều (Multi-select: `Set<T>`).
class SelectiveMultiItemBuilder<T> extends StatelessWidget {
  const SelectiveMultiItemBuilder({
    required this.value,
    required this.notifier,
    required this.builder,
    super.key,
  });

  final T value;
  final ValueNotifier<Set<T>> notifier;
  final Widget Function(BuildContext context, bool isSelected) builder;

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<Set<T>>(
      valueListenable: notifier,
      builder: (context, set, _) {
        final isSelected = set.contains(value);
        return builder(context, isSelected);
      },
    );
  }
}
