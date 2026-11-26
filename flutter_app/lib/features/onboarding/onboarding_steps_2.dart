import 'dart:async';
import 'package:flutter/material.dart';

import '../../core/avatar/avatar_model_cache.dart';
import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import '../tutors/tutor_selection_screen.dart';
import 'onboarding_view_model.dart';
import 'onboarding_widgets.dart';

Widget buildOnboardingStepPart2({
  required OnboardingViewModel vm,
  required VoidCallback onNext,
  required VoidCallback? onBack,
}) {
  final s = vm.state;
  switch (s.currentStep) {
    case OnboardingStep.upcomingEvent:
      const events = [
        ('Du lịch', '✈️'),
        ('Phỏng vấn xin việc', '💼'),
        ('Kỳ thi chứng chỉ', '📝'),
        ('Chuyển đến nước ngoài', '🏡'),
        ('Không có sự kiện cụ thể', '✨'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Bạn có sự kiện quan trọng nào sắp tới không?',
        subtitle: 'Chúng tôi sẽ ưu tiên bài học sát thời hạn của bạn',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 10, 18, 16),
          itemCount: events.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: events[i].$1,
              notifier: vm.upcomingEventNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: events[i].$1,
                emoji: events[i].$2,
                selected: isSelected,
                onTap: () => vm.setUpcomingEvent(events[i].$1),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.eventDate:
      const dates = [
        'Trong 1 tháng tới',
        'Tháng 12, 2026',
        'Tháng 1, 2027',
        'Trong 3–6 tháng tới',
        'Chưa xác định ngày',
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Khi nào sự kiện diễn ra?',
        subtitle: 'Sumi sẽ tự động phân bổ cường độ học hàng ngày',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(18, 10, 18, 16),
          itemCount: dates.length,
          separatorBuilder: (_, _) => const SizedBox(height: 12),
          itemBuilder: (_, i) => StaggeredListItem(
            index: i,
            child: SelectiveItemBuilder<String>(
              value: dates[i],
              notifier: vm.eventDateNotifier,
              builder: (_, isSelected) => OnboardingOptionRow(
                title: dates[i],
                icon: Icons.calendar_month_rounded,
                selected: isSelected,
                onTap: () => vm.setEventMonth(dates[i]),
              ),
            ),
          ),
        ),
      );

    case OnboardingStep.interests:
      const lifestyle = [
        ('Mua sắm', '🛍️'),
        ('Nấu ăn', '👨‍🍳'),
        ('Thể dục', '🏋️'),
        ('Thời trang', '👗'),
        ('Yoga', '🧘'),
        ('Làm vườn', '🧑‍🌾'),
      ];
      const culture = [
        ('Âm nhạc', '🎹'),
        ('Lịch sử', '🏛️'),
        ('Điện ảnh', '🎬'),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Sở thích cá nhân của bạn là gì?',
        subtitle: 'Chọn chủ đề để thảo luận với gia sư của bạn',
        onBack: onBack,
        onContinue: onNext,
        body: SingleChildScrollView(
          padding: const EdgeInsets.fromLTRB(18, 4, 18, 16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Padding(
                padding: EdgeInsets.only(left: 4, bottom: 10),
                child: Text(
                  'PHONG CÁCH SỐNG',
                  style: TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w700,
                    letterSpacing: 0.7,
                    color: MeliyaColors.textSecondary,
                  ),
                ),
              ),
              ...List.generate(
                lifestyle.length,
                (i) => Padding(
                  padding: const EdgeInsets.only(bottom: 10),
                  child: StaggeredListItem(
                    index: i,
                    child: SelectiveMultiItemBuilder<String>(
                      value: lifestyle[i].$1,
                      notifier: vm.interestsNotifier,
                      builder: (_, isSelected) => OnboardingOptionRow(
                        title: lifestyle[i].$1,
                        emoji: lifestyle[i].$2,
                        selected: isSelected,
                        onTap: () => vm.toggleInterest(lifestyle[i].$1),
                      ),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 14),
              const Padding(
                padding: EdgeInsets.only(left: 4, bottom: 10),
                child: Text(
                  'NGHỆ THUẬT & VĂN HÓA',
                  style: TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w700,
                    letterSpacing: 0.7,
                    color: MeliyaColors.textSecondary,
                  ),
                ),
              ),
              ...List.generate(
                culture.length,
                (i) => Padding(
                  padding: const EdgeInsets.only(bottom: 10),
                  child: StaggeredListItem(
                    index: lifestyle.length + i,
                    child: SelectiveMultiItemBuilder<String>(
                      value: culture[i].$1,
                      notifier: vm.interestsNotifier,
                      builder: (_, isSelected) => OnboardingOptionRow(
                        title: culture[i].$1,
                        emoji: culture[i].$2,
                        selected: isSelected,
                        onTap: () => vm.toggleInterest(culture[i].$1),
                      ),
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      );

    case OnboardingStep.learnerName:
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Bạn muốn gia sư gọi bạn là gì?',
        subtitle: 'Gia sư AI sẽ chào và trò chuyện thân thiện bằng tên này',
        onBack: onBack,
        onContinue: onNext,
        body: Padding(
          padding: const EdgeInsets.fromLTRB(22, 24, 22, 16),
          child: Column(
            children: [
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 18,
                  vertical: 6,
                ),
                decoration: BoxDecoration(
                  color: const Color(0xFF16161E),
                  borderRadius: BorderRadius.circular(18),
                  border: Border.all(
                    color: const Color(0xFF8B5CF6),
                    width: 1.5,
                  ),
                ),
                child: TextFormField(
                  initialValue: s.learnerName,
                  onChanged: vm.setLearnerName,
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    fontSize: 20,
                    fontWeight: FontWeight.w700,
                    color: Colors.white,
                  ),
                  decoration: const InputDecoration(
                    hintText: 'Nhập tên của bạn',
                    hintStyle: TextStyle(color: MeliyaColors.textMuted),
                    border: InputBorder.none,
                  ),
                ),
              ),
            ],
          ),
        ),
      );

    case OnboardingStep.vocabularyA1:
      const wordsA1 = [
        '水 (Shuǐ)',
        '朋友 (Péngyou)',
        '年 (Nián)',
        '吃 (Chī)',
        '便宜 (Piányi)',
        '白色 (Báisè)',
        '路 (Lù)',
        '车 (Chē)',
        '喝 (Hē)',
        '早上 (Zǎoshang)',
        '医生 (Yīshēng)',
        '睡觉 (Shuìjiào)',
        '大 (Dà)',
        '家人 (Jiārén)',
        '猫 (Māo)',
        '孩子 (Háizi)',
        '晚上 (Wǎnshang)',
        '快 (Kuài)',
        '雨 (Yǔ)',
        '工作 (Gōngzuò)',
        '红色 (Hóngsè)',
        '小 (Xiǎo)',
        '去 (Qù)',
        '书 (Shū)',
        '手 (Shǒu)',
        '妈妈 (Māma)',
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Hãy chọn tất cả các từ bạn biết:',
        subtitle: 'Trình độ A1–A2 sơ cấp',
        onBack: onBack,
        onContinue: onNext,
        body: OnboardingWordPillWrap(
          words: wordsA1,
          notifier: vm.knownA1Notifier,
          onToggle: vm.toggleA1Word,
        ),
      );

    case OnboardingStep.vocabularyB1:
      const wordsB1 = [
        '经验 (Jīngyàn)',
        '环境 (Huánjìng)',
        '决定 (Juédìng)',
        '影响 (Yǐngxiǎng)',
        '文化 (Wénhuà)',
        '机会 (Jīhuì)',
        '准备 (Zhǔnbèi)',
        '发展 (Fāzhǎn)',
        '交流 (Jiāoliú)',
        '健康 (Jiànkāng)',
        '习惯 (Xíguàn)',
        '成功 (Chénggōng)',
        '解决 (Jiějué)',
        '认真 (Rènzhēn)',
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Chọn tất cả từ bạn biết:',
        subtitle: 'Trình độ B1–B2 trung cấp',
        onBack: onBack,
        onContinue: onNext,
        body: OnboardingWordPillWrap(
          words: wordsB1,
          notifier: vm.knownB1Notifier,
          onToggle: vm.toggleB1Word,
        ),
      );

    case OnboardingStep.vocabularyC1:
      const wordsC1 = [
        '妥协 (Tuǒxié)',
        '逻辑 (Luójí)',
        '效率 (Xiàolǜ)',
        '辩论 (Biànlùn)',
        '洞察 (Dòngchá)',
        '卓越 (Zhuóyuè)',
        '平衡 (Pínghéng)',
        '启发 (Qǐfā)',
        '谦虚 (Qiānxū)',
        '坚持 (Jiānchí)',
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Chọn tất cả từ bạn biết:',
        subtitle: 'Trình độ C1–C2 nâng cao',
        onBack: onBack,
        onContinue: onNext,
        body: OnboardingWordPillWrap(
          words: wordsC1,
          notifier: vm.knownC1Notifier,
          onToggle: vm.toggleC1Word,
        ),
      );

    case OnboardingStep.vocabularyResult:
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Sẵn sàng xem kết quả test từ vựng?',
        subtitle: 'Trình độ dự kiến của bạn: ${s.estimatedCefr} (${s.totalKnownWords} từ đã biết)',
        onBack: onBack,
        onContinue: onNext,
        body: Builder(
          builder: (context) => SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(20, 4, 20, 16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 12,
                  ),
                  margin: const EdgeInsets.only(bottom: 12),
                  decoration: BoxDecoration(
                    color: const Color(0xFF1A1626),
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(
                      color: MeliyaColors.purple.withValues(alpha: 0.45),
                    ),
                  ),
                  child: Row(
                    children: [
                      Container(
                        width: 42,
                        height: 42,
                        decoration: const BoxDecoration(
                          shape: BoxShape.circle,
                          color: MeliyaColors.purple,
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          s.estimatedCefr,
                          style: const TextStyle(
                            fontSize: 15,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              'Đã nhận diện ${s.totalKnownWords} từ vựng',
                              style: const TextStyle(
                                fontSize: 14,
                                fontWeight: FontWeight.w700,
                                color: Colors.white,
                              ),
                            ),
                            const SizedBox(height: 2),
                            const Text(
                              'Nhập email để lưu lộ trình học cá nhân hóa',
                              style: TextStyle(
                                fontSize: 12,
                                color: Color(0xFF9E9EA7),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
                // Email input card
                Container(
                  height: 52,
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  decoration: BoxDecoration(
                    color: const Color(0xFF1C1C1F),
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(color: const Color(0xFF2B2B32)),
                  ),
                  child: const Center(
                    child: TextField(
                      keyboardType: TextInputType.emailAddress,
                      style: TextStyle(fontSize: 15, color: Colors.white),
                      decoration: InputDecoration(
                        hintText: 'Email (không bắt buộc)',
                        hintStyle: TextStyle(
                          fontSize: 15,
                          color: Color(0xFF9E9EA7),
                        ),
                        border: InputBorder.none,
                        isDense: true,
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 10),
                // Legal / Terms Notice
                Wrap(
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    const Text(
                      'Bằng cách gửi, bạn chấp nhận ',
                      style: TextStyle(fontSize: 12, color: Color(0xFF9E9EA7)),
                    ),
                    GestureDetector(
                      onTap: () => showDialog<void>(
                        context: context,
                        builder: (ctx) => AlertDialog(
                          backgroundColor: const Color(0xFF18181D),
                          title: const Text('Điều khoản sử dụng'),
                          content: const Text(
                            'Ứng dụng Sumi cung cấp nội dung luyện nói và từ vựng cá nhân hóa phục vụ học tập hàng ngày.',
                          ),
                          actions: [
                            TextButton(
                              onPressed: () => Navigator.of(ctx).pop(),
                              child: const Text('Đóng'),
                            ),
                          ],
                        ),
                      ),
                      child: const Text(
                        'Điều khoản sử dụng',
                        style: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.bold,
                          color: Colors.white,
                          decoration: TextDecoration.underline,
                        ),
                      ),
                    ),
                    const Text(
                      ' và ',
                      style: TextStyle(fontSize: 12, color: Color(0xFF9E9EA7)),
                    ),
                    GestureDetector(
                      onTap: () => showDialog<void>(
                        context: context,
                        builder: (ctx) => AlertDialog(
                          backgroundColor: const Color(0xFF18181D),
                          title: const Text('Chính sách quyền riêng tư'),
                          content: const Text(
                            'Dữ liệu học tập và giọng nói của bạn chỉ được sử dụng để đánh giá phát âm và tối ưu lộ trình học.',
                          ),
                          actions: [
                            TextButton(
                              onPressed: () => Navigator.of(ctx).pop(),
                              child: const Text('Đóng'),
                            ),
                          ],
                        ),
                      ),
                      child: const Text(
                        'Chính sách quyền riêng tư',
                        style: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.bold,
                          color: Colors.white,
                          decoration: TextDecoration.underline,
                        ),
                      ),
                    ),
                    const Text(
                      ' của Sumi',
                      style: TextStyle(fontSize: 12, color: Color(0xFF9E9EA7)),
                    ),
                  ],
                ),
              const SizedBox(height: 18),
              // Social Proof Banner Card
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 16),
                decoration: BoxDecoration(
                  color: const Color(0xE816161A),
                  borderRadius: BorderRadius.circular(20),
                  border: Border.all(color: const Color(0xFF2C2C34)),
                  boxShadow: [
                    BoxShadow(
                      color: Colors.black.withValues(alpha: 0.35),
                      blurRadius: 16,
                      offset: const Offset(0, 6),
                    ),
                  ],
                ),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceAround,
                      children: [
                        // Metric 1: 30M+ with Laurels
                        Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            CustomPaint(
                              size: const Size(16, 36),
                              painter: const LaurelPainter(color: Color(0xFFD4AF37)),
                            ),
                            const SizedBox(width: 8),
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: const [
                                Text(
                                  '30M+',
                                  style: TextStyle(
                                    fontSize: 20,
                                    fontWeight: FontWeight.w900,
                                    color: Colors.white,
                                    height: 1.1,
                                  ),
                                ),
                                SizedBox(height: 3),
                                Text(
                                  'Người dùng toàn cầu',
                                  style: TextStyle(
                                    fontSize: 10,
                                    color: Color(0xFF9E9EA7),
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(width: 8),
                            CustomPaint(
                              size: const Size(16, 36),
                              painter: const LaurelPainter(
                                color: Color(0xFFD4AF37),
                                flip: true,
                              ),
                            ),
                          ],
                        ),
                        // Metric 2: 5 Stars + 1M reviews with Laurels
                        Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            CustomPaint(
                              size: const Size(16, 36),
                              painter: const LaurelPainter(color: Color(0xFFD4AF37)),
                            ),
                            const SizedBox(width: 6),
                            Column(
                              children: [
                                Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: List.generate(
                                    5,
                                    (_) => const Icon(
                                      Icons.star_rounded,
                                      color: Color(0xFFF59E0B),
                                      size: 14,
                                    ),
                                  ),
                                ),
                                const SizedBox(height: 3),
                                const Text(
                                  'Hơn 1M review',
                                  style: TextStyle(
                                    fontSize: 12,
                                    fontWeight: FontWeight.bold,
                                    color: Colors.white,
                                    height: 1.1,
                                  ),
                                ),
                                const SizedBox(height: 2),
                                const Text(
                                  'trên App Store và Google Play',
                                  style: TextStyle(
                                    fontSize: 9,
                                    color: Color(0xFF9E9EA7),
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(width: 6),
                            CustomPaint(
                              size: const Size(16, 36),
                              painter: const LaurelPainter(
                                color: Color(0xFFD4AF37),
                                flip: true,
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
                    const SizedBox(height: 14),
                    const Text(
                      'Tham gia cùng hơn 30M+ học viên',
                      style: TextStyle(
                        fontSize: 15,
                        fontWeight: FontWeight.bold,
                        color: Colors.white,
                        letterSpacing: -0.2,
                      ),
                    ),
                    const SizedBox(height: 12),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        // Instagram icon
                        GestureDetector(
                          onTap: () => ScaffoldMessenger.of(context).showSnackBar(
                            const SnackBar(
                              content: Text('Cộng đồng Sumi trên Instagram (@sumi.ai)'),
                              duration: Duration(seconds: 2),
                            ),
                          ),
                          child: Container(
                            width: 28,
                            height: 28,
                            decoration: BoxDecoration(
                              borderRadius: BorderRadius.circular(8),
                              gradient: const LinearGradient(
                                colors: [
                                  Color(0xFFF09433),
                                  Color(0xFFDC2743),
                                  Color(0xFFBC1888),
                                ],
                              ),
                            ),
                            child: const Icon(
                              Icons.camera_alt_rounded,
                              color: Colors.white,
                              size: 16,
                            ),
                          ),
                        ),
                        const SizedBox(width: 10),
                        // Discord icon
                        GestureDetector(
                          onTap: () => ScaffoldMessenger.of(context).showSnackBar(
                            const SnackBar(
                              content: Text('Cộng đồng Sumi trên Discord (discord.gg/sumi)'),
                              duration: Duration(seconds: 2),
                            ),
                          ),
                          child: Container(
                            width: 28,
                            height: 28,
                            decoration: BoxDecoration(
                              borderRadius: BorderRadius.circular(8),
                              color: const Color(0xFF5865F2),
                            ),
                            child: const Icon(
                              Icons.forum_rounded,
                              color: Colors.white,
                              size: 16,
                            ),
                          ),
                        ),
                        const SizedBox(width: 10),
                        // TikTok icon
                        GestureDetector(
                          onTap: () => ScaffoldMessenger.of(context).showSnackBar(
                            const SnackBar(
                              content: Text('Cộng đồng Sumi trên TikTok (@sumi.lang)'),
                              duration: Duration(seconds: 2),
                            ),
                          ),
                          child: Container(
                            width: 28,
                            height: 28,
                            decoration: BoxDecoration(
                              borderRadius: BorderRadius.circular(8),
                              color: Colors.white,
                            ),
                            child: const Icon(
                              Icons.music_note_rounded,
                              color: Colors.black,
                              size: 17,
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
      );

    case OnboardingStep.tutorSelection:
      final currentTutorId = s.selectedTutorId;
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Chọn gia sư của bạn',
        subtitle: 'Bạn có thể đổi gia sư bất cứ lúc nào',
        onBack: onBack,
        onContinue: onNext,
        body: ListView.separated(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
          itemCount: Tutors.unlocked.length,
          separatorBuilder: (_, _) => const SizedBox(height: 14),
          itemBuilder: (_, index) {
            final tutor = Tutors.unlocked[index];
            final isSelected = currentTutorId == tutor.id;
            return StaggeredListItem(
              index: index,
              child: GestureDetector(
                onTap: () {
                  if (tutor.isUnlocked) {
                    vm.setTutor(tutor.id);
                  }
                },
                child: AnimatedContainer(
                  duration: const Duration(milliseconds: 200),
                  decoration: BoxDecoration(
                    color: isSelected
                        ? const Color(0xFF1E1E28)
                        : const Color(0xFF18191F),
                    borderRadius: BorderRadius.circular(20),
                    border: Border.all(
                      color: isSelected
                          ? const Color(0xFF7C3AED)
                          : Colors.transparent,
                      width: 2,
                    ),
                    boxShadow: isSelected
                        ? [
                            BoxShadow(
                              color: const Color(0xFF7C3AED).withValues(alpha: 0.32),
                              blurRadius: 18,
                              offset: const Offset(0, 4),
                            ),
                          ]
                        : null,
                  ),
                  padding: const EdgeInsets.all(14),
                  child: Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      // Tutor Avatar (80x80)
                      Container(
                        width: 80,
                        height: 80,
                        decoration: BoxDecoration(
                          borderRadius: BorderRadius.circular(16),
                          border: Border.all(
                            color: Colors.white.withValues(alpha: 0.08),
                          ),
                          color: const Color(0xFF262626),
                        ),
                        clipBehavior: Clip.antiAlias,
                        child: Image.asset(
                          tutor.image,
                          fit: BoxFit.cover,
                          alignment: Alignment.topCenter,
                        ),
                      ),
                      const SizedBox(width: 14),
                      // Tutor Details
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Row(
                              children: [
                                Text(
                                  tutor.name,
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 17,
                                    fontWeight: FontWeight.w700,
                                    letterSpacing: -0.2,
                                  ),
                                ),
                                const Spacer(),
                                if (tutor.isNew)
                                  Container(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 8,
                                      vertical: 2.5,
                                    ),
                                    decoration: BoxDecoration(
                                      color: const Color(0xFFEF4444),
                                      borderRadius: BorderRadius.circular(12),
                                    ),
                                    child: const Text(
                                      'Mới',
                                      style: TextStyle(
                                        color: Colors.white,
                                        fontSize: 10.5,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                  ),
                              ],
                            ),
                            const SizedBox(height: 5),
                            Row(
                              children: [
                                const Icon(
                                  Icons.volume_up_rounded,
                                  size: 14,
                                  color: Color(0xFF9CA3AF),
                                ),
                                const SizedBox(width: 5),
                                Text(
                                  tutor.accent,
                                  style: const TextStyle(
                                    color: Color(0xFFD1D5DB),
                                    fontSize: 12,
                                    fontWeight: FontWeight.w500,
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(height: 8),
                            Wrap(
                              spacing: 6,
                              runSpacing: 4,
                              children: [
                                for (final tag in const [
                                  'Nhiệt tình',
                                  'Hiện đại',
                                  'Chuẩn giọng',
                                ])
                                  Container(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 8,
                                      vertical: 3,
                                    ),
                                    decoration: BoxDecoration(
                                      color: const Color(0xFF252830),
                                      borderRadius: BorderRadius.circular(6),
                                    ),
                                    child: Text(
                                      tag,
                                      style: const TextStyle(
                                        color: Color(0xFFD1D5DB),
                                        fontSize: 11,
                                        fontWeight: FontWeight.w500,
                                      ),
                                    ),
                                  ),
                              ],
                            ),
                            const SizedBox(height: 8),
                            Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 10,
                                vertical: 3.5,
                              ),
                              decoration: BoxDecoration(
                                color: const Color(0xFF23262F),
                                borderRadius: BorderRadius.circular(12),
                                border: Border.all(
                                  color: const Color(0xFF374151).withValues(
                                    alpha: 0.6,
                                  ),
                                ),
                              ),
                              child: const Text(
                                'Dạy bằng ngôn ngữ mẹ đẻ của bạn',
                                style: TextStyle(
                                  color: Color(0xFF9CA3AF),
                                  fontSize: 10.5,
                                  fontWeight: FontWeight.w500,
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
            );
          },
        ),
      );

    case OnboardingStep.buildingExperience:
      return BuildingExperienceStep(
        tutorId: s.selectedTutorId,
        activeSegment: s.activeSegment,
        onBack: onBack,
        onContinue: onNext,
      );

    case OnboardingStep.personalizedPlan:
      final name = s.learnerName.trim().isEmpty ? 'Bạn' : s.learnerName.trim();
      return OnboardingScaffold(
        activeSegment: OnboardingUiState.totalSurveySteps,
        title: '$name, kế hoạch cá nhân hóa của bạn đã sẵn sàng!',
        subtitle: 'Chúng tôi đã xây dựng một chiến lược phát triển cá nhân phù hợp với mục tiêu của bạn',
        onBack: onBack,
        onContinue: onNext,
        body: const Center(
          child: Padding(
            padding: EdgeInsets.symmetric(horizontal: 20),
            child: PersonalizedGrowthChart(),
          ),
        ),
      );

    default:
      return const SizedBox.shrink();
  }
}





class LaurelPainter extends CustomPainter {
  const LaurelPainter({this.color = const Color(0xFFD4AF37), this.flip = false});
  final Color color;
  final bool flip;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.6
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;

    canvas.save();
    if (flip) {
      canvas.translate(size.width, 0);
      canvas.scale(-1, 1);
    }
    final sx = size.width / 24.0;
    final sy = size.height / 24.0;
    canvas.scale(sx, sy);

    final path = Path()
      ..moveTo(8.25, 4.5)
      ..arcToPoint(const Offset(4.5, 8.25), radius: const Radius.circular(3.75))
      ..lineTo(4.5, 9.0)
      ..arcToPoint(const Offset(8.25, 12.75), radius: const Radius.circular(3.75))
      ..moveTo(4.5, 9.0)
      ..lineTo(13.5, 9.0)
      ..moveTo(4.5, 15.0)
      ..arcToPoint(const Offset(8.25, 18.75), radius: const Radius.circular(3.75))
      ..lineTo(8.25, 19.5)
      ..arcToPoint(const Offset(4.5, 15.75), radius: const Radius.circular(3.75))
      ..moveTo(4.5, 15.0)
      ..lineTo(13.5, 15.0);

    canvas.drawPath(path, paint);
    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class BuildingExperienceStep extends StatefulWidget {
  const BuildingExperienceStep({
    required this.tutorId,
    required this.activeSegment,
    required this.onBack,
    required this.onContinue,
    super.key,
  });

  final String tutorId;
  final int activeSegment;
  final VoidCallback? onBack;
  final VoidCallback onContinue;

  @override
  State<BuildingExperienceStep> createState() => _BuildingExperienceStepState();
}

class _BuildingExperienceStepState extends State<BuildingExperienceStep>
    with SingleTickerProviderStateMixin {
  late final AnimationController _animController;
  late final TutorData _tutor;
  final AvatarModelCache _cache = AvatarModelCache();

  double _downloadFraction = 0.0;
  bool _isDownloadComplete = false;
  Timer? _autoAdvanceTimer;

  @override
  void initState() {
    super.initState();
    _tutor = Tutors.byId(widget.tutorId);

    // 3.5 seconds ensures smooth, pleasing circular stroke progress animation
    _animController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 3500),
    )..addListener(() {
      setState(() {});
    })..addStatusListener((status) {
      if (status == AnimationStatus.completed && _isDownloadComplete) {
        _scheduleAutoAdvance();
      }
    });

    _animController.forward();
    _startRealModelDownload();
  }

  Future<void> _startRealModelDownload() async {
    try {
      final files = await _cache.ensureReady(
        _tutor.id,
        onProgress: (p) {
          if (!mounted) return;
          setState(() {
            _downloadFraction = p.fraction;
          });
        },
      );
      if (!mounted) return;
      setState(() {
        _downloadFraction = 1.0;
        _isDownloadComplete = true;
      });
      if (_animController.isCompleted) {
        _scheduleAutoAdvance();
      }
      try {
        await _cache.selectForDevice(_tutor.id, files);
      } catch (_) {}
    } catch (e) {
      debugPrint('Real model download error: $e');
      if (mounted) {
        setState(() {
          _downloadFraction = 1.0;
          _isDownloadComplete = true;
        });
        if (_animController.isCompleted) {
          _scheduleAutoAdvance();
        }
      }
    }
  }

  void _scheduleAutoAdvance() {
    _autoAdvanceTimer?.cancel();
    _autoAdvanceTimer = Timer(const Duration(milliseconds: 1200), () {
      if (mounted) widget.onContinue();
    });
  }

  @override
  void dispose() {
    _autoAdvanceTimer?.cancel();
    _animController.dispose();
    super.dispose();
  }

  double get _effectiveProgress {
    final anim = _animController.value;
    if (_isDownloadComplete) {
      return anim.clamp(0.0, 1.0);
    }
    return (anim * 0.85).clamp(0.0, 0.85) + (_downloadFraction * 0.15);
  }

  @override
  Widget build(BuildContext context) {
    final progress = _effectiveProgress;
    final percent = (progress * 100).toInt().clamp(0, 100);

    final checklist = [
      ('✨', '${_tutor.name} đang chọn chủ đề bạn sẽ thích'),
      ('💬', '${_tutor.name} đang chuẩn bị các hội thoại đầu tiên'),
      ('📊', '${_tutor.name} đang tối ưu lộ trình học của bạn'),
      ('✅', '${_tutor.name} đang hoàn thiện kế hoạch của bạn'),
    ];

    return Scaffold(
      backgroundColor: const Color(0xFF0D0D11),
      body: SafeArea(
        child: Column(
          children: [
            // Top Segmented Progress Bar + optional Back button
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 12, 20, 8),
              child: Row(
                children: [
                  if (widget.onBack != null) ...[
                    MeliyaCircleIconButton(
                      icon: Icons.chevron_left_rounded,
                      size: 36,
                      iconSize: 22,
                      backgroundColor: const Color(0xFF1F1F26),
                      onTap: widget.onBack!,
                    ),
                    const SizedBox(width: 10),
                  ],
                  Expanded(
                    child: OnboardingProgressBar(
                      activeSegment: widget.activeSegment,
                      totalSegments: 21,
                    ),
                  ),
                ],
              ),
            ),
            // Content
            Expanded(
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(24, 16, 24, 16),
                child: Column(
                  children: [
                    // Avatar with Circular Gradient Progress Ring
                    SizedBox(
                      width: 108,
                      height: 108,
                      child: Stack(
                        alignment: Alignment.center,
                        children: [
                          CustomPaint(
                            size: const Size(108, 108),
                            painter: _GradientProgressRingPainter(progress: progress),
                          ),
                          Container(
                            width: 84,
                            height: 84,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              border: Border.all(
                                color: Colors.black.withValues(alpha: 0.4),
                                width: 2,
                              ),
                            ),
                            child: ClipOval(
                              child: Image.asset(
                                _tutor.image,
                                width: 84,
                                height: 84,
                                fit: BoxFit.cover,
                                errorBuilder: (_, _, _) => const Icon(
                                  Icons.person,
                                  size: 50,
                                  color: Colors.white54,
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 10),
                    // Percentage text below avatar
                    Text(
                      '$percent%',
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                        color: Color(0xFFA855F7),
                        letterSpacing: 0.3,
                      ),
                    ),
                    const SizedBox(height: 16),
                    // Heading Title
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 8),
                      child: Text(
                        '${_tutor.name} đang xây dựng trải nghiệm riêng cho bạn...',
                        textAlign: TextAlign.center,
                        style: const TextStyle(
                          fontSize: 23,
                          fontWeight: FontWeight.bold,
                          color: Colors.white,
                          height: 1.25,
                          letterSpacing: -0.3,
                        ),
                      ),
                    ),
                    const SizedBox(height: 24),
                    // Checklist Items (matching Stitch screen_8af3)
                    ...List.generate(checklist.length, (i) {
                      final isDone = progress >= ((i + 1) * 0.25);
                      final inProgress = !isDone && (progress >= i * 0.25);
                      return Padding(
                        padding: const EdgeInsets.symmetric(vertical: 8),
                        child: Row(
                          children: [
                            Text(checklist[i].$1, style: const TextStyle(fontSize: 18)),
                            const SizedBox(width: 14),
                            Expanded(
                              child: Text(
                                checklist[i].$2,
                                style: const TextStyle(
                                  fontSize: 14.5,
                                  fontWeight: FontWeight.w500,
                                  color: Color(0xFFF4F4F5),
                                  letterSpacing: -0.2,
                                ),
                              ),
                            ),
                            const SizedBox(width: 8),
                            if (isDone)
                              const Text(
                                'Xong',
                                style: TextStyle(
                                  fontSize: 12.5,
                                  fontWeight: FontWeight.bold,
                                  color: Color(0xFF10B981),
                                ),
                              )
                            else if (inProgress)
                              Text(
                                i == 2 && _downloadFraction > 0 && _downloadFraction < 1
                                    ? 'Tải ${(_downloadFraction * 100).toInt()}%'
                                    : 'Đang tải',
                                style: const TextStyle(
                                  fontSize: 12,
                                  fontWeight: FontWeight.w500,
                                  color: Color(0xFFA855F7),
                                ),
                              )
                            else
                              const Text(
                                'Đang tải',
                                style: TextStyle(
                                  fontSize: 12,
                                  color: Color(0xFF71717A),
                                ),
                              ),
                          ],
                        ),
                      );
                    }),
                    const SizedBox(height: 26),
                    // Testimonial Card matching Stitch screen_8af3
                    Container(
                      width: double.infinity,
                      padding: const EdgeInsets.fromLTRB(20, 20, 20, 18),
                      decoration: BoxDecoration(
                        color: const Color(0xFF18181D).withValues(alpha: 0.95),
                        borderRadius: BorderRadius.circular(24),
                        border: Border.all(color: const Color(0xFF26262E)),
                        boxShadow: [
                          BoxShadow(
                            color: Colors.black.withValues(alpha: 0.4),
                            blurRadius: 16,
                            offset: const Offset(0, 4),
                          ),
                        ],
                      ),
                      child: Column(
                        children: [
                          const Text(
                            'Trải nghiệm Sumi được cá nhân hóa rất đúng với tôi. Cảm giác như có một gia sư riêng trong túi vậy.',
                            textAlign: TextAlign.center,
                            style: TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.w400,
                              color: Color(0xFFD4D4D8),
                              height: 1.45,
                            ),
                          ),
                          const SizedBox(height: 14),
                          Container(
                            padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                            decoration: BoxDecoration(
                              color: const Color(0xFF23232A),
                              borderRadius: BorderRadius.circular(16),
                              border: Border.all(
                                color: const Color(0xFF3F3F46).withValues(alpha: 0.6),
                              ),
                            ),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Container(
                                  width: 32,
                                  height: 32,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: const Color(0xFF374151),
                                    border: Border.all(color: const Color(0xFF4B5563)),
                                  ),
                                  alignment: Alignment.center,
                                  child: const Text(
                                    'SG',
                                    style: TextStyle(
                                      fontSize: 11,
                                      fontWeight: FontWeight.bold,
                                      color: Colors.white70,
                                    ),
                                  ),
                                ),
                                const SizedBox(width: 10),
                                const Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Text(
                                      'Samuel Goldstone',
                                      style: TextStyle(
                                        fontSize: 12,
                                        fontWeight: FontWeight.bold,
                                        color: Colors.white,
                                      ),
                                    ),
                                    Text(
                                      'Đánh giá trên App Store',
                                      style: TextStyle(
                                        fontSize: 10,
                                        color: Color(0xFFA1A1AA),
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
                    const SizedBox(height: 16),
                  ],
                ),
              ),
            ),
            // iOS style home indicator
            Container(
              margin: const EdgeInsets.only(bottom: 8),
              width: 140,
              height: 4,
              decoration: BoxDecoration(
                color: Colors.white.withValues(alpha: 0.3),
                borderRadius: BorderRadius.circular(2),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _GradientProgressRingPainter extends CustomPainter {
  const _GradientProgressRingPainter({required this.progress});

  final double progress;

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = (size.width - 5) / 2;

    // Background track
    final bgPaint = Paint()
      ..color = const Color(0xFF1E1E26)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3.5;
    canvas.drawCircle(center, radius, bgPaint);

    final p = progress.clamp(0.0, 1.0);
    if (p <= 0) return;

    // Active gradient progress arc
    final rect = Rect.fromCircle(center: center, radius: radius);
    const gradient = SweepGradient(
      startAngle: -1.5707963,
      endAngle: 4.712389,
      colors: [Color(0xFF06B6D4), Color(0xFF8B5CF6), Color(0xFFC084FC)],
    );

    final arcPaint = Paint()
      ..shader = gradient.createShader(rect)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3.5
      ..strokeCap = StrokeCap.round;

    final sweepAngle = p * 2 * 3.141592653589793;
    canvas.drawArc(rect, -1.5707963, sweepAngle, false, arcPaint);
  }

  @override
  bool shouldRepaint(covariant _GradientProgressRingPainter oldDelegate) =>
      oldDelegate.progress != progress;
}
