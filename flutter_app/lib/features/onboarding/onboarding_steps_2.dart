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
        subtitle: 'Vui lòng đăng nhập để nhận điểm của bạn',
        onBack: onBack,
        onContinue: onNext,
        body: SingleChildScrollView(
          padding: const EdgeInsets.fromLTRB(20, 4, 20, 16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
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
                    style: TextStyle(fontSize: 15, color: Colors.white),
                    decoration: InputDecoration(
                      hintText: 'Email',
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
              RichText(
                textAlign: TextAlign.left,
                text: const TextSpan(
                  style: TextStyle(
                    fontSize: 12,
                    color: Color(0xFF9E9EA7),
                    height: 1.35,
                  ),
                  children: [
                    TextSpan(text: 'Bằng cách gửi, bạn chấp nhận '),
                    TextSpan(
                      text: 'Điều khoản sử dụng',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        color: Colors.white,
                      ),
                    ),
                    TextSpan(text: ' và '),
                    TextSpan(
                      text: 'Chính sách quyền riêng tư',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        color: Colors.white,
                      ),
                    ),
                    TextSpan(text: ' của Praktika'),
                  ],
                ),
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
                        Container(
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
                        const SizedBox(width: 10),
                        // Discord icon
                        Container(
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
                        const SizedBox(width: 10),
                        // TikTok icon
                        Container(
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
                      ],
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      );

    case OnboardingStep.superiorExperience:
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Praktika mang đến trải nghiệm học tập vượt trội',
        subtitle:
            'Cảm giác như học với một gia sư thật, nhưng thú vị hơn, tiện hơn và chỉ tốn một phần nhỏ chi phí',
        onBack: onBack,
        onContinue: onNext,
        body: Stack(
          alignment: Alignment.bottomCenter,
          clipBehavior: Clip.none,
          children: [
            // Soft purple glow halo behind character
            Positioned(
              bottom: 10,
              child: Container(
                width: 260,
                height: 260,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  color: const Color(0xFF6C33FF).withValues(alpha: 0.25),
                  boxShadow: [
                    BoxShadow(
                      color: const Color(0xFF6C33FF).withValues(alpha: 0.35),
                      blurRadius: 90,
                      spreadRadius: 30,
                    ),
                  ],
                ),
              ),
            ),
            // Character portrait from Stitch with gradient fade at bottom
            Positioned.fill(
              child: ShaderMask(
                shaderCallback: (bounds) {
                  return const LinearGradient(
                    begin: Alignment.topCenter,
                    end: Alignment.bottomCenter,
                    stops: [0.72, 1.0],
                    colors: [Colors.black, Colors.transparent],
                  ).createShader(bounds);
                },
                blendMode: BlendMode.dstIn,
                child: Image.asset(
                  'assets/images/clean_tutor_portrait.png',
                  fit: BoxFit.contain,
                  alignment: Alignment.bottomCenter,
                  errorBuilder: (_, _, _) => const SizedBox(),
                ),
              ),
            ),
          ],
        ),
      );

    case OnboardingStep.appRating:
      const reviews = [
        (
          'Madie VB',
          'Google Play',
          'Ứng dụng làm rất tốt. Mình thích nhiều cách học khác nhau như với gia sư và qua nhiều kiểu trò chơi, nên luyện tập rất vui. Bạn cũng có thể chọn chủ đề muốn luyện ngôn ngữ. Rất tương tác. Hỗ trợ khách hàng phản hồi nhanh và sẵn sàng giúp đỡ. Mình rất hài lòng với ứng dụng này và khuyên dùng mạnh mẽ.',
        ),
        (
          'Muhtesem',
          'App Store',
          'Đây là một ứng dụng tuyệt vời, sửa lỗi của bạn, dạy cách tạo câu, giới thiệu từ vựng mới, và cho bạn thảo luận bất kỳ chủ đề nào bạn muốn hoặc các chủ đề được đặt cho ngày hôm đó. Chắc chắn rất đáng tiền.',
        ),
        (
          'Nabin Khatri',
          'Google Play',
          'Mình đã dùng Praktika vài tuần rồi và nó thật sự giúp mình tự tin hơn khi nói tiếng Anh. Các avatar AI trông rất thật và làm cho cuộc trò chuyện vui, tự nhiên. Mình thích việc có thể chọn nhiều giọng và chủ đề khác nhau, nhất là bài học phỏng vấn xin việc và du lịch.',
        ),
      ];
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Hơn 30 triệu người',
        subtitle: 'đang học với Praktika',
        onBack: onBack,
        onContinue: onNext,
        body: ListView(
          padding: const EdgeInsets.fromLTRB(18, 0, 18, 16),
          children: [
            // Rating Laurel badge
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                CustomPaint(
                  size: const Size(20, 24),
                  painter: const LaurelPainter(color: Color(0xFFC4B5FD)),
                ),
                const SizedBox(width: 8),
                const Text(
                  'Đánh giá ứng dụng: 4.7*',
                  style: TextStyle(
                    fontSize: 15.5,
                    fontWeight: FontWeight.w600,
                    color: Colors.white,
                    letterSpacing: 0.2,
                  ),
                ),
                const SizedBox(width: 8),
                CustomPaint(
                  size: const Size(20, 24),
                  painter: const LaurelPainter(
                    color: Color(0xFFC4B5FD),
                    flip: true,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 6),
            // 5 Gold Stars
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: List.generate(
                5,
                (_) => const Padding(
                  padding: EdgeInsets.symmetric(horizontal: 2),
                  child: Text(
                    '★',
                    style: TextStyle(
                      color: Color(0xFFFFAE1A),
                      fontSize: 22,
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 10),
            // Stacked Overlapping User Avatars
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                _buildStackedAvatar('👨‍💼', const Color(0xFF334155)),
                Transform.translate(
                  offset: const Offset(-8, 0),
                  child: _buildStackedAvatar('🧔', const Color(0xFF047857)),
                ),
                Transform.translate(
                  offset: const Offset(-16, 0),
                  child: Container(
                    width: 36,
                    height: 36,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: const Color(0xFFFFAE1A),
                      border: Border.all(
                        color: const Color(0xFF12101F),
                        width: 2,
                      ),
                    ),
                    alignment: Alignment.center,
                    child: const Text(
                      'JS',
                      style: TextStyle(
                        fontSize: 13,
                        fontWeight: FontWeight.w900,
                        color: Colors.white,
                      ),
                    ),
                  ),
                ),
                Transform.translate(
                  offset: const Offset(-24, 0),
                  child: _buildStackedAvatar('🧑‍🎓', const Color(0xFF4338CA)),
                ),
              ],
            ),
            const SizedBox(height: 16),
            // Testimonials Cards
            ...List.generate(
              reviews.length,
              (i) => Padding(
                padding: const EdgeInsets.only(bottom: 12),
                child: StaggeredListItem(
                  index: i,
                  child: Container(
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      color: const Color(0xFF1C182E),
                      borderRadius: BorderRadius.circular(18),
                      border: Border.all(
                        color: Colors.white.withValues(alpha: 0.08),
                      ),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  reviews[i].$1,
                                  style: const TextStyle(
                                    fontSize: 14,
                                    fontWeight: FontWeight.bold,
                                    color: Colors.white,
                                    letterSpacing: 0.2,
                                  ),
                                ),
                                const SizedBox(height: 2),
                                const Text(
                                  '★★★★★',
                                  style: TextStyle(
                                    color: Color(0xFFFFAE1A),
                                    fontSize: 12,
                                    letterSpacing: 1,
                                  ),
                                ),
                              ],
                            ),
                            Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 9,
                                vertical: 3,
                              ),
                              decoration: BoxDecoration(
                                color: Colors.white.withValues(alpha: 0.06),
                                borderRadius: BorderRadius.circular(12),
                                border: Border.all(
                                  color: Colors.white.withValues(alpha: 0.08),
                                ),
                              ),
                              child: Text(
                                reviews[i].$2,
                                style: TextStyle(
                                  fontSize: 11,
                                  fontWeight: FontWeight.w500,
                                  color: Colors.white.withValues(alpha: 0.6),
                                ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 10),
                        Text(
                          reviews[i].$3,
                          style: const TextStyle(
                            fontSize: 12.5,
                            height: 1.45,
                            color: Color(0xFFD1D5DB),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
          ],
        ),
      );

    case OnboardingStep.tutorSelection:
      final currentTutorId = s.selectedTutorId;
      return OnboardingScaffold(
        activeSegment: s.activeSegment,
        title: 'Chọn gia sư AI của bạn',
        subtitle: 'Chọn người đồng hành phù hợp với mục tiêu của bạn',
        onBack: onBack,
        onContinue: onNext,
        body: GridView.builder(
          padding: const EdgeInsets.fromLTRB(16, 0, 16, 24),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            childAspectRatio: 0.72,
            crossAxisSpacing: 14,
            mainAxisSpacing: 14,
          ),
          itemCount: Tutors.all.length,
          itemBuilder: (_, index) {
            final tutor = Tutors.all[index];
            return StaggeredListItem(
              index: index,
              child: TutorCard(
                tutor: tutor,
                selected: currentTutorId == tutor.id,
                onTap: () {
                  if (tutor.isUnlocked) {
                    vm.setTutor(tutor.id);
                  }
                },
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
        activeSegment: 6,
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



Widget _buildStackedAvatar(String emoji, Color bg) {
  return Container(
    width: 36,
    height: 36,
    decoration: BoxDecoration(
      shape: BoxShape.circle,
      color: bg,
      border: Border.all(color: const Color(0xFF12101F), width: 2),
    ),
    alignment: Alignment.center,
    child: Text(emoji, style: const TextStyle(fontSize: 16)),
  );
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
      ('🤖', '${_tutor.name} đang tải model gia sư AI & giọng nói'),
      ('✅', '${_tutor.name} đang hoàn thiện kế hoạch của bạn'),
    ];

    return OnboardingScaffold(
      activeSegment: widget.activeSegment,
      title: '${_tutor.name} đang xây dựng trải nghiệm riêng cho bạn...',
      subtitle: null,
      onBack: widget.onBack,
      onContinue: widget.onContinue,
      body: ListView(
        padding: const EdgeInsets.fromLTRB(20, 8, 20, 16),
        children: [
          // Circular Avatar with Gradient Ring
          Center(
            child: SizedBox(
              width: 116,
              height: 116,
              child: Stack(
                alignment: Alignment.center,
                children: [
                  // Gradient Ring using CustomPaint
                  CustomPaint(
                    size: const Size(116, 116),
                    painter: _GradientProgressRingPainter(progress: progress),
                  ),
                  // Tutor Avatar
                  ClipOval(
                    child: Image.asset(
                      _tutor.image,
                      width: 92,
                      height: 92,
                      fit: BoxFit.cover,
                      errorBuilder: (_, _, _) => const Icon(Icons.person, size: 60, color: Colors.white54),
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
          // Percentage
          Center(
            child: Text(
              '$percent%',
              style: const TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
                color: Color(0xFFA855F7),
                letterSpacing: 0.3,
              ),
            ),
          ),
          const SizedBox(height: 24),
          // Checklist Items
          ...List.generate(
            checklist.length,
            (i) {
              final isDone = progress >= ((i + 1) * 0.25);
              final inProgress = !isDone && (progress >= i * 0.25);
              return Padding(
                padding: const EdgeInsets.only(bottom: 12),
                child: StaggeredListItem(
                  index: i,
                  child: Container(
                    padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
                    decoration: BoxDecoration(
                      color: const Color(0xFF14131B),
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(
                        color: isDone
                            ? const Color(0xFF10B981).withValues(alpha: 0.3)
                            : inProgress
                                ? const Color(0xFFA855F7).withValues(alpha: 0.3)
                                : const Color(0xFF22212E),
                      ),
                    ),
                    child: Row(
                      children: [
                        Text(checklist[i].$1, style: const TextStyle(fontSize: 17)),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Text(
                            checklist[i].$2,
                            style: TextStyle(
                              fontSize: 14,
                              fontWeight: isDone ? FontWeight.w600 : FontWeight.w500,
                              color: isDone ? Colors.white : const Color(0xFFD4D4D8),
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        if (isDone)
                          Container(
                            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3.5),
                            decoration: BoxDecoration(
                              color: const Color(0xFF10B981).withValues(alpha: 0.16),
                              borderRadius: BorderRadius.circular(8),
                              border: Border.all(
                                color: const Color(0xFF10B981).withValues(alpha: 0.45),
                              ),
                            ),
                            child: const Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(
                                  Icons.check_rounded,
                                  color: Color(0xFF10B981),
                                  size: 13,
                                ),
                                SizedBox(width: 4),
                                Text(
                                  'Done',
                                  style: TextStyle(
                                    fontSize: 11.5,
                                    fontWeight: FontWeight.w700,
                                    color: Color(0xFF10B981),
                                  ),
                                ),
                              ],
                            ),
                          )
                        else if (inProgress)
                          Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              const SizedBox(
                                width: 11,
                                height: 11,
                                child: CircularProgressIndicator(
                                  strokeWidth: 2,
                                  valueColor: AlwaysStoppedAnimation(Color(0xFFA855F7)),
                                ),
                              ),
                              const SizedBox(width: 5),
                              Text(
                                i == 2 && _downloadFraction > 0 && _downloadFraction < 1
                                    ? 'Tải ${(_downloadFraction * 100).toInt()}%'
                                    : 'Đang xử lý...',
                                style: const TextStyle(
                                  fontSize: 12,
                                  color: Color(0xFFA855F7),
                                  fontWeight: FontWeight.w500,
                                ),
                              ),
                            ],
                          )
                        else
                          const Text(
                            'Đang đợi',
                            style: TextStyle(
                              fontSize: 12,
                              color: Color(0xFF71717A),
                            ),
                          ),
                      ],
                    ),
                  ),
                ),
              );
            },
          ),
        ],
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
    final radius = (size.width - 6) / 2;

    // Background track
    final bgPaint = Paint()
      ..color = const Color(0xFF1E1E26)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 4.0;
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
      ..strokeWidth = 4.0
      ..strokeCap = StrokeCap.round;

    final sweepAngle = p * 2 * 3.141592653589793;
    canvas.drawArc(rect, -1.5707963, sweepAngle, false, arcPaint);
  }

  @override
  bool shouldRepaint(covariant _GradientProgressRingPainter oldDelegate) =>
      oldDelegate.progress != progress;
}
