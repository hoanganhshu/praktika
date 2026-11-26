import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import '../avatar/avatar_tutor_screen.dart';

class PracticeActivityItem {
  const PracticeActivityItem({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.duration,
    required this.imageAsset,
  });

  final String id;
  final String title;
  final String subtitle;
  final String duration;
  final String imageAsset;
}

class PracticeCollectionData {
  const PracticeCollectionData({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.imageAsset,
    required this.activities,
  });

  final String id;
  final String title;
  final String subtitle;
  final String imageAsset;
  final List<PracticeActivityItem> activities;
}

abstract final class PracticeCollectionsCatalog {
  static const all = [
    PracticeCollectionData(
      id: 'lifestyle',
      title: 'Lifestyle & Dining',
      subtitle: '26 hoạt động thực tế',
      imageAsset: 'assets/images/practice_restaurant.png',
      activities: [
        PracticeActivityItem(
          id: 'r1',
          title: 'Ordering at a Restaurant',
          subtitle: 'Gọi món và yêu cầu khẩu vị',
          duration: '5 phút',
          imageAsset: 'assets/images/practice_restaurant_request.png',
        ),
        PracticeActivityItem(
          id: 'r2',
          title: 'Paying the Bill',
          subtitle: 'Thanh toán và chia hóa đơn',
          duration: '4 phút',
          imageAsset: 'assets/images/practice_restaurant_payment.png',
        ),
        PracticeActivityItem(
          id: 'r3',
          title: 'Shopping & Returning Items',
          subtitle: 'Hỏi kích cỡ và đổi trả hàng',
          duration: '6 phút',
          imageAsset: 'assets/images/practice_shopping_return.png',
        ),
      ],
    ),
    PracticeCollectionData(
      id: 'art',
      title: 'Art & History',
      subtitle: '18 hoạt động thực tế',
      imageAsset: 'assets/images/practice_history_museum.png',
      activities: [
        PracticeActivityItem(
          id: 'a1',
          title: 'Visiting a Museum',
          subtitle: 'Hỏi hướng dẫn viên và bàn luận tác phẩm',
          duration: '6 phút',
          imageAsset: 'assets/images/practice_history_museum.png',
        ),
        PracticeActivityItem(
          id: 'a2',
          title: 'Comparing Historical Eras',
          subtitle: 'So sánh văn hóa xưa và nay',
          duration: '7 phút',
          imageAsset: 'assets/images/practice_history_compare.png',
        ),
      ],
    ),
    PracticeCollectionData(
      id: 'travel',
      title: 'Travel & Commute',
      subtitle: '14 hoạt động thực tế',
      imageAsset: 'assets/images/practice_beach.png',
      activities: [
        PracticeActivityItem(
          id: 't1',
          title: 'Buying a Train Ticket',
          subtitle: 'Đặt vé và hỏi giờ tàu tại ga',
          duration: '5 phút',
          imageAsset: 'assets/images/practice_commute_ticket.png',
        ),
        PracticeActivityItem(
          id: 't2',
          title: 'Beach Resort Check-in',
          subtitle: 'Nhận phòng và hỏi dịch vụ',
          duration: '5 phút',
          imageAsset: 'assets/images/practice_beach_service.png',
        ),
      ],
    ),
  ];
}

class PracticeCollectionsScreen extends StatelessWidget {
  const PracticeCollectionsScreen({
    this.sectionTitle = 'Tất cả chủ đề',
    this.selectedTutor = 'leo',
    super.key,
  });
  final String sectionTitle;
  final String selectedTutor;

  @override
  Widget build(BuildContext context) {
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
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 52),
                      child: Text(
                        sectionTitle,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        textAlign: TextAlign.center,
                        style: const TextStyle(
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
            Expanded(
              child: ListView.separated(
                padding: const EdgeInsets.fromLTRB(16, 4, 16, 20),
                itemCount: PracticeCollectionsCatalog.all.length,
                separatorBuilder: (_, _) => const SizedBox(height: 16),
                itemBuilder: (_, index) {
                  final col = PracticeCollectionsCatalog.all[index];
                  return StaggeredListItem(
                    index: index,
                    child: GestureDetector(
                      onTap: () => Navigator.of(context).push(
                        MaterialPageRoute<void>(
                          builder: (_) => PracticeCollectionDetailsScreen(
                            collection: col,
                            selectedTutor: selectedTutor,
                          ),
                        ),
                      ),
                      child: Container(
                        height: 196,
                        decoration: BoxDecoration(
                          borderRadius: BorderRadius.circular(22),
                          border: Border.all(color: const Color(0xFF24242E)),
                        ),
                        clipBehavior: Clip.antiAlias,
                        child: Stack(
                          fit: StackFit.expand,
                          children: [
                            Image.asset(col.imageAsset, fit: BoxFit.cover),
                            const DecoratedBox(
                              decoration: BoxDecoration(
                                gradient: LinearGradient(
                                  begin: Alignment.topCenter,
                                  end: Alignment.bottomCenter,
                                  colors: [Color(0x1A000000), Color(0xE6000000)],
                                ),
                              ),
                            ),
                            Positioned(
                              left: 18,
                              right: 18,
                              bottom: 18,
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                children: [
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Text(
                                          col.subtitle,
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                          style: const TextStyle(
                                            fontSize: 13,
                                            color: Color(0xFFD1D5DB),
                                          ),
                                        ),
                                        const SizedBox(height: 4),
                                        Text(
                                          col.title,
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                          style: const TextStyle(
                                            fontSize: 22,
                                            fontWeight: FontWeight.w800,
                                            color: Colors.white,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                  const SizedBox(width: 12),
                                  Container(
                                    width: 38,
                                    height: 38,
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      color: Colors.white.withValues(alpha: 0.2),
                                    ),
                                    child: const Icon(
                                      Icons.chevron_right_rounded,
                                      color: Colors.white,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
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

class PracticeCollectionDetailsScreen extends StatelessWidget {
  const PracticeCollectionDetailsScreen({
    required this.collection,
    this.selectedTutor = 'leo',
    super.key,
  });
  final PracticeCollectionData collection;
  final String selectedTutor;

  @override
  Widget build(BuildContext context) {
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
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 52),
                      child: Text(
                        collection.title,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        textAlign: TextAlign.center,
                        style: const TextStyle(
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
            Expanded(
              child: ListView.separated(
                padding: const EdgeInsets.fromLTRB(16, 4, 16, 20),
                itemCount: collection.activities.length,
                separatorBuilder: (_, _) => const SizedBox(height: 12),
                itemBuilder: (_, index) {
                  final act = collection.activities[index];
                  return StaggeredListItem(
                    index: index,
                    child: GestureDetector(
                      onTap: () => Navigator.of(context).push(
                        MaterialPageRoute<void>(
                          builder: (_) =>
                              AvatarTutorScreen(tutorId: selectedTutor),
                        ),
                      ),
                      child: Container(
                        padding: const EdgeInsets.all(12),
                        decoration: BoxDecoration(
                          color: const Color(0xFF141419),
                          borderRadius: BorderRadius.circular(20),
                          border: Border.all(color: const Color(0xFF23232C)),
                        ),
                        child: Row(
                          children: [
                            ClipRRect(
                              borderRadius: BorderRadius.circular(14),
                              child: Image.asset(
                                act.imageAsset,
                                width: 72,
                                height: 72,
                                fit: BoxFit.cover,
                              ),
                            ),
                            const SizedBox(width: 14),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    act.title,
                                    style: const TextStyle(
                                      fontSize: 15.5,
                                      fontWeight: FontWeight.w700,
                                      color: Colors.white,
                                    ),
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    act.subtitle,
                                    style: const TextStyle(
                                      fontSize: 13,
                                      color: MeliyaColors.textSecondary,
                                    ),
                                  ),
                                  const SizedBox(height: 6),
                                  Text(
                                    act.duration,
                                    style: const TextStyle(
                                      fontSize: 12,
                                      fontWeight: FontWeight.w600,
                                      color: MeliyaColors.lavender,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                            const Icon(
                              Icons.play_circle_fill_rounded,
                              color: MeliyaColors.purple,
                              size: 32,
                            ),
                          ],
                        ),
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
