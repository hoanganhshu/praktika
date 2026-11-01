// lib/features/practice/viewmodels/practice_viewmodel.dart
import 'dart:io';
import 'dart:math' as math;
import 'dart:typed_data';
import 'package:flutter/material.dart';
import '../models/practice_model.dart';
import '../views/widgets/practice_scenario_icon.dart';

/// ViewModel quản lý dữ liệu và logic tương tác cho màn hình Thực hành
/// Tuân thủ kiến trúc MVVM
class PracticeViewModel extends ChangeNotifier {
  PracticeState _state;

  PracticeViewModel({PracticeState? initialState})
      : _state = initialState ?? _buildDefaultState();

  PracticeState get state => _state;
  int get streakCount => _state.streakCount;
  int get selectedNavIndex => _state.selectedNavIndex;
  List<PracticeModality> get modalities => _state.modalities;
  List<List<QuickScenario>> get scenarioRows => _state.scenarioRows;
  List<TopicCardItem> get topicCards => _state.topicCards;

  static PracticeState _buildDefaultState() {
    return PracticeState(
      streakCount: 0,
      selectedNavIndex: 1, // "Luyện tập" đang được chọn
      modalities: [
        // 1. Thảo luận
        const PracticeModality(
          id: 'discussion',
          title: 'Thảo luận',
          iconWidget: Icon(
            Icons.chat_bubble_rounded,
            size: 30,
            color: Color(0xFFA855F7),
          ),
          backgroundColor: Color(0xFF2E2045),
          borderColor: Color(0x33A855F7),
        ),
        // 2. Nhập vai
        const PracticeModality(
          id: 'roleplay',
          title: 'Nhập vai',
          iconWidget: PracticeScenarioIcon(
            type: 'roleplay_masks',
            baseColor: Color(0xFFF59E0B),
          ),
          backgroundColor: Color(0xFF3D2813),
          borderColor: Color(0x33F59E0B),
        ),
        // 3. Tranh luận
        PracticeModality(
          id: 'debate',
          title: 'Tranh luận',
          iconWidget: Transform.rotate(
            angle: -12 * math.pi / 180,
            child: const Icon(
              Icons.gavel_rounded,
              size: 28,
              color: Color(0xFFF87171),
            ),
          ),
          backgroundColor: const Color(0xFF3B191E),
          borderColor: const Color(0x33EF4444),
        ),
        // 4. Phỏng vấn
        PracticeModality(
          id: 'interview',
          title: 'Phỏng vấn',
          iconWidget: Transform.rotate(
            angle: 6 * math.pi / 180,
            child: Container(
              width: 28,
              height: 32,
              decoration: BoxDecoration(
                color: const Color(0xFF38BDF8),
                borderRadius: BorderRadius.circular(6),
                boxShadow: const [
                  BoxShadow(
                    color: Color(0x33000000),
                    blurRadius: 4,
                    offset: Offset(0, 2),
                  ),
                ],
              ),
              child: const Center(
                child: Text(
                  '?',
                  style: TextStyle(
                    fontFamily: 'Segoe UI',
                    fontFamilyFallback: ['Roboto', 'sans-serif'],
                    color: Color(0xFF082F49),
                    fontWeight: FontWeight.w900,
                    fontSize: 18,
                  ),
                ),
              ),
            ),
          ),
          backgroundColor: const Color(0xFF143247),
          borderColor: const Color(0x330EA5E9),
        ),
      ],
      scenarioRows: const [
        // Hàng 1
        [
          QuickScenario(
            id: 'visa',
            title: 'Visa Application Questions',
            iconWidget: PracticeScenarioIcon(
              type: 'visa',
              baseColor: Color(0xFF2563EB),
            ),
          ),
          QuickScenario(
            id: 'document',
            title: 'Document',
            iconWidget: PracticeScenarioIcon(
              type: 'document',
              baseColor: Color(0xFF8B5CF6),
            ),
          ),
        ],
        // Hàng 2
        [
          QuickScenario(
            id: 'booking_test',
            title: 'Booking a Language Test',
            iconWidget: PracticeScenarioIcon(
              type: 'booking_test',
              baseColor: Color(0xFF10B981),
            ),
          ),
          QuickScenario(
            id: 'job_interview',
            title: 'Job Interview',
            iconWidget: PracticeScenarioIcon(
              type: 'job_interview',
              baseColor: Color(0xFFF59E0B),
            ),
          ),
        ],
      ],
      topicCards: [
        TopicCardItem(
          id: 'lifestyle_restaurant',
          category: 'Lifestyle',
          title: 'Restaurant',
          activityCount: 26,
          imageAsset: 'assets/images/restaurant_lifestyle.png',
          imageBytes: _loadAssetBytes('assets/images/restaurant_lifestyle.png'),
        ),
        const TopicCardItem(
          id: 'art_teaser',
          category: 'Art',
          title: '',
          isTeaserOnly: true,
        ),
      ],
    );
  }

  static Uint8List? _loadAssetBytes(String path) {
    try {
      final file = File(path);
      if (file.existsSync()) {
        return file.readAsBytesSync();
      }
    } catch (_) {}
    return null;
  }

  void selectTab(int index) {
    if (_state.selectedNavIndex != index) {
      _state = _state.copyWith(selectedNavIndex: index);
      notifyListeners();
    }
  }

  void onSelectModality(PracticeModality modality, {void Function(String id)? callback}) {
    if (callback != null) {
      callback(modality.id);
    }
  }

  void onSelectScenario(QuickScenario scenario, {void Function(String id)? callback}) {
    if (callback != null) {
      callback(scenario.id);
    }
  }

  void onStartFreeConversation({VoidCallback? callback}) {
    if (callback != null) {
      callback();
    }
  }
}
