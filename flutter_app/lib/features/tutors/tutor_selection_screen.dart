import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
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
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Column(
              children: [
                // Header matching screen_a479: Left close X circle + centered title
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 12, 16, 12),
                  child: SizedBox(
                    height: 44,
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        Align(
                          alignment: Alignment.centerLeft,
                          child: MeliyaCircleIconButton(
                            icon: Icons.close_rounded,
                            size: 40,
                            iconSize: 20,
                            backgroundColor: const Color(0xFF1F1F24),
                            onTap:
                                widget.onClose ??
                                () => widget.onContinue(_viewModel.state.selectedTutorId),
                          ),
                        ),
                        const Text(
                          'Pick your AI tutor',
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w700,
                            color: Colors.white,
                            letterSpacing: -0.2,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                // 2-Column Tutor Grid
                Expanded(
                  child: GridView.builder(
                    padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
                    gridDelegate:
                        const SliverGridDelegateWithFixedCrossAxisCount(
                          crossAxisCount: 2,
                          childAspectRatio: 0.72,
                          crossAxisSpacing: 14,
                          mainAxisSpacing: 14,
                        ),
                    itemCount: state.tutors.length,
                    itemBuilder: (_, index) {
                      final tutor = state.tutors[index];
                      return StaggeredListItem(
                        index: index,
                        child: SelectiveItemBuilder<String>(
                          value: tutor.id,
                          notifier: _viewModel.selectedTutorNotifier,
                          builder: (context, selected) => TutorCard(
                            tutor: tutor,
                            selected: selected,
                            onTap: () => _viewModel.selectTutor(tutor.id),
                          ),
                        ),
                      );
                    },
                  ),
                ),
              ],
            ),
          ),
          bottomNavigationBar: SafeArea(
            top: false,
            child: Padding(
              padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (state.downloadError != null) ...[
                    Text(
                      'Không tải được model: ${state.downloadError}',
                      textAlign: TextAlign.center,
                      style: const TextStyle(color: Color(0xFFFFB4AB), fontSize: 12),
                    ),
                    const SizedBox(height: 8),
                  ],
                  Container(
                    height: 54,
                    decoration: BoxDecoration(
                      gradient: const LinearGradient(
                        colors: [Color(0xFF7C4DFF), Color(0xFF9368FF), Color(0xFFB388FF)],
                      ),
                      borderRadius: BorderRadius.circular(18),
                      boxShadow: [
                        BoxShadow(
                          color: MeliyaColors.purple.withValues(alpha: 0.35),
                          blurRadius: 18,
                          offset: const Offset(0, 6),
                        ),
                      ],
                    ),
                    child: Material(
                      color: Colors.transparent,
                      child: InkWell(
                        borderRadius: BorderRadius.circular(18),
                        onTap: () => widget.onContinue(_viewModel.state.selectedTutorId),
                        child: Center(
                          child: Text(
                                  'Continue',
                                  style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700, color: Colors.white),
                                ),
                        ),
                      ),
                    ),
                  ),
                ],
              ),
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
          border: Border.all(
            color: selected ? MeliyaColors.purple : Colors.transparent,
            width: 2.5,
          ),
          boxShadow: selected
              ? [
                  BoxShadow(
                    color: MeliyaColors.purple.withValues(alpha: 0.32),
                    blurRadius: 18,
                    spreadRadius: 1,
                  ),
                ]
              : null,
        ),
        clipBehavior: Clip.antiAlias,
        child: Stack(
          fit: StackFit.expand,
          children: [
            Image.asset(
              tutor.image,
              fit: BoxFit.cover,
              alignment: Alignment.topCenter,
            ),
            const DecoratedBox(
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  begin: Alignment.topCenter,
                  end: Alignment.bottomCenter,
                  stops: [0.0, 0.55, 1.0],
                  colors: [
                    Colors.transparent,
                    Color(0x1A000000),
                    Color(0xE6000000),
                  ],
                ),
              ),
            ),
            // Optional red "New" pill badge top-left
            if (tutor.isNew)
              Positioned(
                top: 12,
                left: 12,
                child: Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: const Color(0xFFEF4444),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: const Text(
                    'New',
                    style: TextStyle(
                      fontSize: 11,
                      fontWeight: FontWeight.w700,
                      color: Colors.white,
                    ),
                  ),
                ),
              ),
            // Top-right check/lock circular badge
            Positioned(
              top: 12,
              right: 12,
              child: Container(
                width: 30,
                height: 30,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  color: selected
                      ? MeliyaColors.purple
                      : Colors.black.withValues(alpha: 0.48),
                ),
                child: Icon(
                  selected
                      ? Icons.check_rounded
                      : (tutor.isUnlocked
                            ? Icons.lock_open_rounded
                            : Icons.lock_rounded),
                  size: 15,
                  color: Colors.white,
                ),
              ),
            ),
            // Bottom-left Name + Speaker + Accent
            Positioned(
              left: 14,
              right: 14,
              bottom: 14,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    tutor.name,
                    style: const TextStyle(
                      fontSize: 19,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      height: 1.15,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Row(
                    children: [
                      const Icon(
                        Icons.volume_up_rounded,
                        size: 14,
                        color: Color(0xFFB4B4BE),
                      ),
                      const SizedBox(width: 5),
                      Flexible(
                        child: Text(
                          tutor.accent,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(
                            fontSize: 12.5,
                            color: Color(0xFFB4B4BE),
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
    );
  }
}
