import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class CompletedLessonEntry {
  const CompletedLessonEntry({
    required this.id,
    required this.title,
    required this.category,
    required this.dateLabel,
    required this.xpEarned,
    required this.flagCode,
  });

  final String id;
  final String title;
  final String category;
  final String dateLabel;
  final int xpEarned;
  final String flagCode;
}

class CompletedLessonsViewModel extends ChangeNotifier {
  static const entries = [
    CompletedLessonEntry(
      id: 'c1',
      title: 'Khởi động: chào hỏi cơ bản',
      category: 'Tiếng Trung · HSK 1',
      dateLabel: 'Chưa học',
      xpEarned: 0,
      flagCode: 'zh',
    ),
    CompletedLessonEntry(
      id: 'c2',
      title: 'Từ vựng: giới thiệu bản thân',
      category: 'Tiếng Trung · HSK 1',
      dateLabel: 'Chưa học',
      xpEarned: 0,
      flagCode: 'zh',
    ),
    CompletedLessonEntry(
      id: 'c3',
      title: 'Luyện phát âm: 进 (jìn)',
      category: 'Phát âm',
      dateLabel: '3 Mar 2024',
      xpEarned: 25,
      flagCode: 'zh',
    ),
    CompletedLessonEntry(
      id: 'c4',
      title: 'Tập viết chữ Hán cơ bản',
      category: 'Tập viết',
      dateLabel: '2 Mar 2024',
      xpEarned: 30,
      flagCode: 'zh',
    ),
  ];

  int get totalXp => entries.fold(0, (sum, e) => sum + e.xpEarned);
}

class CompletedLessonsScreen extends StatelessWidget {
  const CompletedLessonsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final vm = CompletedLessonsViewModel();
    return Scaffold(
      backgroundColor: MeliyaColors.pureBlack,
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 10, 16, 14),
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
                    const Padding(
                      padding: EdgeInsets.symmetric(horizontal: 50),
                      child: Text(
                        'Buổi học đã hoàn thành',
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.w800,
                          color: Colors.white,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
            // Summary banner
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: Container(
                padding: const EdgeInsets.all(18),
                decoration: BoxDecoration(
                  gradient: const LinearGradient(
                    colors: [Color(0xFF281B47), Color(0xFF191529)],
                  ),
                  borderRadius: BorderRadius.circular(20),
                  border: Border.all(color: const Color(0xFF4C2E96)),
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceAround,
                  children: [
                    Column(
                      children: [
                        Text(
                          '${CompletedLessonsViewModel.entries.length}',
                          style: const TextStyle(
                            fontSize: 26,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                        const SizedBox(height: 4),
                        const Text(
                          'Buổi học',
                          style: TextStyle(
                            fontSize: 12.5,
                            color: MeliyaColors.textSecondary,
                          ),
                        ),
                      ],
                    ),
                    Container(
                      width: 1,
                      height: 36,
                      color: const Color(0xFF392964),
                    ),
                    Column(
                      children: [
                        Text(
                          '+${vm.totalXp} XP',
                          style: const TextStyle(
                            fontSize: 26,
                            fontWeight: FontWeight.w800,
                            color: MeliyaColors.lavender,
                          ),
                        ),
                        const SizedBox(height: 4),
                        const Text(
                          'Tổng điểm kinh nghiệm',
                          style: TextStyle(
                            fontSize: 12.5,
                            color: MeliyaColors.textSecondary,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            Expanded(
              child: ListView.separated(
                padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                itemCount: CompletedLessonsViewModel.entries.length,
                separatorBuilder: (_, _) => const SizedBox(height: 12),
                itemBuilder: (_, index) {
                  final item = CompletedLessonsViewModel.entries[index];
                  return StaggeredListItem(
                    index: index,
                    child: Container(
                      padding: const EdgeInsets.all(16),
                      decoration: BoxDecoration(
                        color: const Color(0xFF141419),
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(color: const Color(0xFF23232C)),
                      ),
                      child: Row(
                        children: [
                          Stack(
                            clipBehavior: Clip.none,
                            children: [
                              Container(
                                width: 48,
                                height: 48,
                                decoration: BoxDecoration(
                                  color: const Color(0xFF26203C),
                                  borderRadius: BorderRadius.circular(14),
                                ),
                                child: Icon(
                                  item.xpEarned > 0
                                      ? Icons.check_circle_rounded
                                      : Icons.schedule_rounded,
                                  color: item.xpEarned > 0
                                      ? MeliyaColors.green
                                      : MeliyaColors.textSecondary,
                                  size: 24,
                                ),
                              ),
                              Positioned(
                                right: -4,
                                bottom: -4,
                                child: CountryFlagWidget(
                                  code: item.flagCode,
                                  width: 20,
                                  height: 14,
                                  borderRadius: 4,
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(width: 14),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  item.title,
                                  style: const TextStyle(
                                    fontSize: 15.5,
                                    fontWeight: FontWeight.w700,
                                    color: Colors.white,
                                  ),
                                ),
                                const SizedBox(height: 4),
                                Text(
                                  '${item.category} · +${item.xpEarned} XP',
                                  style: const TextStyle(
                                    fontSize: 12.5,
                                    color: MeliyaColors.textSecondary,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          Text(
                            item.dateLabel,
                            style: const TextStyle(
                              fontSize: 12.5,
                              color: MeliyaColors.textSecondary,
                            ),
                          ),
                        ],
                      ),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}
