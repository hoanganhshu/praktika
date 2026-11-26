import 'package:flutter/material.dart';

import '../../core/widgets/meliya_common.dart';
import 'tutor_selection_view_model.dart';

export 'tutor_selection_view_model.dart';

class TutorSelectionScreen extends StatefulWidget {
  const TutorSelectionScreen({
    required this.initialTutor,
    required this.onContinue,
    this.onClose,
    super.key,
  });

  final String initialTutor;
  final ValueChanged<String> onContinue;
  final VoidCallback? onClose;

  @override
  State<TutorSelectionScreen> createState() => _TutorSelectionScreenState();
}

class _TutorSelectionScreenState extends State<TutorSelectionScreen> {
  late final TutorSelectionViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = TutorSelectionViewModel(initialTutor: widget.initialTutor);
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
        final state = _viewModel.state;
        return Scaffold(
          backgroundColor: Colors.black,
          body: SafeArea(
            child: Column(
              children: [
                // Top Navigation matching Stitch screen_a479
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
                  child: SizedBox(
                    height: 44,
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        Align(
                          alignment: Alignment.centerLeft,
                          child: GestureDetector(
                            onTap: widget.onClose ??
                                () => widget.onContinue(state.selectedTutorId),
                            child: Container(
                              width: 40,
                              height: 40,
                              decoration: const BoxDecoration(
                                color: Color(0xFF1C1C1E),
                                shape: BoxShape.circle,
                              ),
                              alignment: Alignment.center,
                              child: const Icon(
                                Icons.close_rounded,
                                color: Colors.white70,
                                size: 20,
                              ),
                            ),
                          ),
                        ),
                        const Text(
                          'Pick your AI tutor',
                          style: TextStyle(
                            fontSize: 17,
                            fontWeight: FontWeight.w600,
                            color: Colors.white,
                            letterSpacing: -0.2,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                // Tutor Selection Display: Centered Hero Card when 1 tutor, 2-Column Grid otherwise
                Expanded(
                  child: state.tutors.length == 1
                      ? Center(
                          child: Padding(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 24,
                              vertical: 12,
                            ),
                            child: AspectRatio(
                              aspectRatio: 3 / 4,
                              child: ConstrainedBox(
                                constraints: const BoxConstraints(
                                  maxWidth: 320,
                                  maxHeight: 430,
                                ),
                                child: SelectiveItemBuilder<String>(
                                  value: state.tutors.first.id,
                                  notifier: _viewModel.selectedTutorNotifier,
                                  builder: (context, selected) => TutorCard(
                                    tutor: state.tutors.first,
                                    selected: selected,
                                    onTap: () {
                                      _viewModel.selectTutor(state.tutors.first.id);
                                    },
                                  ),
                                ),
                              ),
                            ),
                          ),
                        )
                      : GridView.builder(
                          padding: const EdgeInsets.fromLTRB(16, 4, 16, 16),
                          gridDelegate:
                              const SliverGridDelegateWithFixedCrossAxisCount(
                            crossAxisCount: 2,
                            childAspectRatio: 3 / 4,
                            crossAxisSpacing: 14,
                            mainAxisSpacing: 14,
                          ),
                          itemCount: state.tutors.length,
                          itemBuilder: (context, index) {
                            final tutor = state.tutors[index];
                            return SelectiveItemBuilder<String>(
                              value: tutor.id,
                              notifier: _viewModel.selectedTutorNotifier,
                              builder: (context, selected) => TutorCard(
                                tutor: tutor,
                                selected: selected,
                                onTap: () {
                                  if (tutor.isUnlocked) {
                                    _viewModel.selectTutor(tutor.id);
                                    Future.delayed(
                                      const Duration(milliseconds: 200),
                                      () {
                                        if (context.mounted) {
                                          widget.onContinue(tutor.id);
                                        }
                                      },
                                    );
                                  } else {
                                    ScaffoldMessenger.of(context).hideCurrentSnackBar();
                                    ScaffoldMessenger.of(context).showSnackBar(
                                      SnackBar(
                                        content: Text(
                                          'Gia sư ${tutor.name} đang phát triển và sẽ sớm ra mắt!',
                                        ),
                                        duration: const Duration(seconds: 2),
                                        behavior: SnackBarBehavior.floating,
                                        backgroundColor: const Color(0xFF26262E),
                                      ),
                                    );
                                  }
                                },
                              ),
                            );
                          },
                        ),
                ),
                if (state.tutors.length == 1)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(24, 8, 24, 12),
                    child: Container(
                      width: double.infinity,
                      height: 52,
                      decoration: BoxDecoration(
                        gradient: const LinearGradient(
                          colors: [
                            Color(0xFF8B5CF6),
                            Color(0xFF7048E8),
                          ],
                        ),
                        borderRadius: BorderRadius.circular(18),
                        boxShadow: [
                          BoxShadow(
                            color: const Color(0xFF8B5CF6).withValues(alpha: 0.3),
                            blurRadius: 12,
                            offset: const Offset(0, 4),
                          ),
                        ],
                      ),
                      child: ElevatedButton(
                        onPressed: () => widget.onContinue(state.selectedTutorId),
                        style: ElevatedButton.styleFrom(
                          backgroundColor: Colors.transparent,
                          shadowColor: Colors.transparent,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(18),
                          ),
                        ),
                        child: const Text(
                          'Continue',
                          style: TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.w700,
                            color: Colors.white,
                          ),
                        ),
                      ),
                    ),
                  ),
                // iOS style home indicator
                Padding(
                  padding: const EdgeInsets.only(bottom: 8, top: 4),
                  child: Center(
                    child: Container(
                      width: 134,
                      height: 4,
                      decoration: BoxDecoration(
                        color: Colors.white.withValues(alpha: 0.3),
                        borderRadius: BorderRadius.circular(2),
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class TutorCard extends StatelessWidget {
  const TutorCard({
    required this.tutor,
    required this.selected,
    required this.onTap,
    super.key,
  });

  final TutorData tutor;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(24),
          color: const Color(0xFF141416),
          boxShadow: selected
              ? [
                  BoxShadow(
                    color: const Color(0xFF8B5CF6).withValues(alpha: 0.35),
                    blurRadius: 16,
                    spreadRadius: 0,
                  ),
                ]
              : [
                  BoxShadow(
                    color: Colors.black.withValues(alpha: 0.3),
                    blurRadius: 8,
                    offset: const Offset(0, 4),
                  ),
                ],
        ),
        child: Stack(
          fit: StackFit.expand,
          children: [
            // 1. Clipped content (Image + Gradient + Badges + Text)
            Positioned.fill(
              child: ClipRRect(
                borderRadius: BorderRadius.circular(24),
                child: Stack(
                  fit: StackFit.expand,
                  children: [
                    // Tutor 3D Portrait
                    Image.asset(
                      tutor.image,
                      fit: BoxFit.cover,
                      alignment: Alignment.topCenter,
                    ),
                    // Bottom gradient for readability
                    Positioned.fill(
                      child: DecoratedBox(
                        decoration: BoxDecoration(
                          gradient: LinearGradient(
                            begin: Alignment.topCenter,
                            end: Alignment.bottomCenter,
                            stops: const [0.4, 0.72, 1.0],
                            colors: [
                              Colors.transparent,
                              Colors.black.withValues(alpha: 0.35),
                              Colors.black.withValues(alpha: 0.88),
                            ],
                          ),
                        ),
                      ),
                    ),
                    // Optional top-left "New" badge (only if tutor.isNew)
                    if (tutor.isNew)
                      Positioned(
                        top: 12,
                        left: 12,
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 8,
                            vertical: 3,
                          ),
                          decoration: BoxDecoration(
                            color: const Color(0xFFFF3B30),
                            borderRadius: BorderRadius.circular(10),
                          ),
                          child: const Text(
                            'New',
                            style: TextStyle(
                              fontSize: 10,
                              fontWeight: FontWeight.bold,
                              color: Colors.white,
                              letterSpacing: 0.2,
                            ),
                          ),
                        ),
                      ),
                    // Top-right Lock or Checkmark badge
                    Positioned(
                      top: 12,
                      right: 12,
                      child: Container(
                        width: 30,
                        height: 30,
                        decoration: BoxDecoration(
                          shape: BoxShape.circle,
                          color: selected
                              ? const Color(0xFF8B5CF6)
                              : Colors.black.withValues(alpha: 0.4),
                          border: Border.all(
                            color: selected
                                ? Colors.transparent
                                : Colors.white.withValues(alpha: 0.15),
                          ),
                        ),
                        alignment: Alignment.center,
                        child: Icon(
                          selected ? Icons.check_rounded : Icons.lock_rounded,
                          size: selected ? 16 : 13,
                          color: Colors.white,
                        ),
                      ),
                    ),
                    // Bottom Details: Name + Speaker + Accent
                    Positioned(
                      left: 16,
                      right: 16,
                      bottom: 16,
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            tutor.name,
                            style: const TextStyle(
                              fontSize: 20,
                              fontWeight: FontWeight.bold,
                              color: Colors.white,
                              letterSpacing: -0.2,
                              height: 1.15,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Row(
                            children: [
                              Icon(
                                Icons.volume_up_rounded,
                                size: 14,
                                color: Colors.white.withValues(alpha: 0.8),
                              ),
                              const SizedBox(width: 5),
                              Flexible(
                                child: Text(
                                  tutor.accent,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: TextStyle(
                                    fontSize: 13,
                                    color: Colors.white.withValues(alpha: 0.8),
                                    fontWeight: FontWeight.w500,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
            // 2. Stroke Border drawn cleanly ON TOP of everything
            Positioned.fill(
              child: IgnorePointer(
                child: Container(
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(24),
                    border: Border.all(
                      color: selected
                          ? const Color(0xFF8B5CF6)
                          : Colors.white.withValues(alpha: 0.1),
                      width: selected ? 2.5 : 1.0,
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
