import 'package:flutter/material.dart';

import '../../core/widgets/meliya_common.dart';
import '../profile/native_language_screen.dart';
import 'onboarding_view_model.dart';
import 'onboarding_widgets.dart';

Widget buildOnboardingStepPart1({
  required OnboardingViewModel vm,
  required VoidCallback onNext,
  required VoidCallback? onBack,
}) {
  final s = vm.state;
  switch (s.currentStep) {
    case OnboardingStep.age:
      const ages = [
        ('Tuổi: 18–24', '18–24', 'assets/images/age_6_19.png'),
        ('Tuổi: 25–34', '25–34', 'assets/images/age_20_29.png'),
        ('Tuổi: 35–44', '35–44', 'assets/images/age_30_44.png'),
        ('Tuổi: 45+', '45+', 'assets/images/age_45_plus.png'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Bắt đầu nói ngôn ngữ mới\nvới Sumi',
        subtitle:
            'Nhận kế hoạch học tập cá nhân hóa theo mục tiêu ngôn ngữ của bạn',
        onBack: onBack,
        onContinue: onNext,
        showArrowInCta: true,
        body: GridView.builder(
          padding: const EdgeInsets.fromLTRB(18, 6, 18, 12),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 14,
            mainAxisSpacing: 14,
            childAspectRatio: 0.86,
          ),
          itemCount: ages.length,
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: ages[i].$2,
              notifier: vm.ageNotifier,
              builder: (_, isSelected) => OnboardingArtworkGridCard(
                title: ages[i].$1,
                imageAsset: ages[i].$3,
                selected: isSelected,
                onTap: () => vm.setAgeGroup(ages[i].$2),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.gender:
      const items = [
        ('Nam', '👨'),
        ('Nữ', '👩'),
        ('Khác', '🌈'),
        ('Không muốn tiết lộ', '🤫'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Giới tính của bạn là gì?',
        subtitle: 'Giúp gia sư AI xưng hô và tùy chỉnh hội thoại tự nhiên hơn',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 10, 18, 16),
          itemCount: items.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: items[i].$1,
              notifier: vm.genderNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: items[i].$1,
                emoji: items[i].$2,
                selected: isSelected,
                onTap: () => vm.setGender(items[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.nativeLanguage:
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Ngôn ngữ mẹ đẻ của bạn?',
        subtitle: 'Dùng để giải thích ngữ pháp, nghĩa từ và dịch hội thoại',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 8, 18, 16),
          itemCount: NativeLanguageViewModel.languages.length,
          separatorBuilder: (_, _) => const SizedBox(height: 10),
          itemBuilder: (_, i) {
            final lang = NativeLanguageViewModel.languages[i];
            return StaggeredListItem(
              index: i,
              child: SelectiveItemBuilder<String>(
                value: lang.name,
                notifier: vm.nativeLanguageNotifier,
                builder: (_, isSelected) => GestureDetector(
                  onTap: () => vm.setNativeLanguage(lang.name),
                  child: Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 16,
                      vertical: 14,
                    ),
                    decoration: BoxDecoration(
                      color: Colors.transparent,
                      borderRadius: BorderRadius.circular(18),
                      border: Border.all(
                        color: isSelected
                            ? const Color(0xFF8B5CF6)
                            : Colors.transparent,
                        width: 1.8,
                      ),
                    ),
                    child: Row(
                      children: [
                        CountryFlagWidget(
                          code: lang.code,
                          width: 40,
                          height: 28,
                          borderRadius: 6,
                        ),
                        const SizedBox(width: 14),
                        Expanded(
                          child: Text(
                            lang.name,
                            style: const TextStyle(
                              fontSize: 16,
                              fontWeight: FontWeight.w700,
                              color: Colors.white,
                            ),
                          ),
                        ),
                        if (isSelected)
                          const Icon(Icons.check_rounded, color: Color(0xFFA78BFA)),
                      ],
                    ),
                  ),
                ),
              ),
            );
          },
        ),
      );

    case OnboardingStep.currentLevel:
      const levels = [
        ('Hoàn toàn mới', 'assets/images/level_one_leaf.png'),
        ('Mới bắt đầu', 'assets/images/level_sprout.png'),
        ('Sơ trung cấp', 'assets/images/level_two_leaves.png'),
        ('Trung cấp', 'assets/images/level_young_tree.png'),
        ('Trung cấp trên', 'assets/images/level_leafy_tree.png'),
        ('Nâng cao', 'assets/images/level_mature_tree.png'),
        ('Thành thạo', 'assets/images/level_apple_tree.png'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Trình độ ngôn ngữ hiện tại của bạn là gì?',
        subtitle: 'Chúng tôi sẽ cá nhân hóa giáo trình và bài thực hành hội thoại phù hợp nhất.',
        onBack: onBack,
        onContinue: onNext,
        showArrowInCta: true,
        body: GridView.builder(
          padding: const EdgeInsets.fromLTRB(18, 6, 18, 16),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 12,
            mainAxisSpacing: 12,
            childAspectRatio: 1.05,
          ),
          itemCount: levels.length,
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: levels[i].$1,
              notifier: vm.currentLevelNotifier,
              builder: (_, isSelected) => OnboardingArtworkGridCard(
                title: levels[i].$1,
                imageAsset: levels[i].$2,
                lightImageBg: true,
                selected: isSelected,
                onTap: () => vm.setCurrentLevel(levels[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.targetLevel:
      const targets = [
        (
          'Giao tiếp tự tin',
          'Trò chuyện trôi chảy hàng ngày',
          'assets/images/target_conversation.png',
        ),
        (
          'Công việc & sự nghiệp',
          'Họp hành, phỏng vấn, thuyết trình',
          'assets/images/target_work.png',
        ),
        (
          'Du lịch toàn cầu',
          'Đặt phòng, hỏi đường, gọi món',
          'assets/images/target_globe.png',
        ),
        (
          'Học tập & chứng chỉ',
          'HSK, IELTS, du học',
          'assets/images/target_study.png',
        ),
        (
          'Thành thạo bản xứ',
          'Hiểu sâu văn hóa và thành ngữ',
          'assets/images/target_star.png',
        ),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Mục tiêu trình độ mong muốn của bạn?',
        subtitle: 'Chúng tôi sẽ thiết lập lộ trình đạt mục tiêu nhanh nhất',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 8, 18, 16),
          itemCount: targets.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: targets[i].$1,
              notifier: vm.targetLevelNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: targets[i].$1,
                subtitle: targets[i].$2,
                imageAsset: targets[i].$3,
                selected: isSelected,
                onTap: () => vm.setTargetLevel(targets[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.learningGoal:
      const goals = [
        ('Phát triển sự nghiệp', '💼'),
        ('Du lịch & khám phá', '✈️'),
        ('Kết nối bạn bè quốc tế', '🤝'),
        ('Xem phim, nhạc & văn hóa', '🎬'),
        ('Rèn luyện trí não mỗi ngày', '🧠'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Tại sao bạn muốn học một ngôn ngữ mới?',
        subtitle: 'Chọn tất cả lý do phù hợp với bạn',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 8, 18, 16),
          itemCount: goals.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveMultiItemBuilder<String>(
              value: goals[i].$1,
              notifier: vm.learningGoalsNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: goals[i].$1,
                emoji: goals[i].$2,
                selected: isSelected,
                onTap: () => vm.toggleLearningGoal(goals[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.usageContext:
      const contexts = [
        ('Công sở & đồng nghiệp', '🏢'),
        ('Du lịch nước ngoài', '🌍'),
        ('Trường học & nghiên cứu', '🎓'),
        ('Giao tiếp hàng ngày', '💬'),
        ('Mạng xã hội & trực tuyến', '📱'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Bạn sẽ dùng ngôn ngữ mới ở đâu?',
        subtitle: 'Gia sư AI sẽ mô phỏng đúng các tình huống thực tế này',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 8, 18, 16),
          itemCount: contexts.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveMultiItemBuilder<String>(
              value: contexts[i].$1,
              notifier: vm.usageContextsNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: contexts[i].$1,
                emoji: contexts[i].$2,
                selected: isSelected,
                onTap: () => vm.toggleUsageContext(contexts[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.learningExperience:
      const exps = [
        ('Chưa từng học trước đây', '🌱'),
        ('Tự học qua ứng dụng', '📱'),
        ('Học tại trường / trung tâm', '🏫'),
        ('Đã từng giao tiếp thực tế', '🗣️'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Trải nghiệm học ngôn ngữ trước đây của bạn?',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 10, 18, 16),
          itemCount: exps.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: exps[i].$1,
              notifier: vm.learningExperienceNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: exps[i].$1,
                emoji: exps[i].$2,
                selected: isSelected,
                onTap: () => vm.setLearningExperience(exps[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.studyMethod:
      const methods = [
        ('Ứng dụng di động', '📲'),
        ('Gia sư 1-1', '👩‍🏫'),
        ('Sách & giáo trình', '📚'),
        ('Video & Podcast', '🎧'),
        ('Lớp học nhóm', '👥'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Phương pháp bạn từng thử trước đây?',
        subtitle: 'Chọn một hoặc nhiều phương pháp',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 8, 18, 16),
          itemCount: methods.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveMultiItemBuilder<String>(
              value: methods[i].$1,
              notifier: vm.studyMethodsNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: methods[i].$1,
                emoji: methods[i].$2,
                selected: isSelected,
                onTap: () => vm.toggleStudyMethod(methods[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.lastStudied:
      const hist = [
        ('Chưa từng học', 'Chưa từng', 'assets/images/study_history_never.png'),
        ('Gần đây', 'Gần đây', 'assets/images/study_history_recent.png'),
        (
          'Vài tháng trước',
          'Vài tháng trước',
          'assets/images/study_history_hourglass.png',
        ),
        (
          'Nhiều năm trước',
          'Nhiều năm trước',
          'assets/images/study_history_years.png',
        ),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Lần gần nhất bạn học ngôn ngữ này?',
        onBack: onBack,
        onContinue: onNext,
        body: GridView.builder(
          padding: const EdgeInsets.fromLTRB(18, 10, 18, 16),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 14,
            mainAxisSpacing: 14,
            childAspectRatio: 0.9,
          ),
          itemCount: hist.length,
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: hist[i].$2,
              notifier: vm.lastStudiedNotifier,
              builder: (_, isSelected) => OnboardingArtworkGridCard(
                title: hist[i].$1,
                imageAsset: hist[i].$3,
                selected: isSelected,
                onTap: () => vm.setLastStudied(hist[i].$2),
              ),
            ),
          ),
        ),
      );

    default:
      return const SizedBox.shrink();
  }
}
