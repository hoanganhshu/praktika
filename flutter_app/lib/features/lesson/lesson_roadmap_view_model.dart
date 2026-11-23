import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

import 'dart:convert';

import '../../core/network/sumi_backend_api.dart';

enum LessonNodeState { completed, active, locked }

enum LessonNodeKind {
  vocabularyDumbbell,
  presentationBoard,
  azFlashcard,
  trophy,
}

class RoadmapNode {
  const RoadmapNode({
    required this.id,
    required this.title,
    required this.kind,
    required this.state,
    required this.xOffsetFactor,
    this.lessonId,
    this.description = '',
    this.lessonCount = 0,
    this.estimatedMinutes = 0,
    this.iconKey = 'school',
  });

  final String id;
  final String title;
  final LessonNodeKind kind;
  final LessonNodeState state;

  /// Horizontal offset relative to center (-1.0 left .. 0.0 center .. +1.0 right)
  final double xOffsetFactor;
  final String? lessonId;
  final String description;
  final int lessonCount;
  final int estimatedMinutes;
  final String iconKey;
}

class LessonRoadmapUiState {
  const LessonRoadmapUiState({
    this.language = 'Tiếng Trung',
    this.streakCount = 0,
    this.unitSubtitle = 'HSK 1 · 150 từ vựng nền tảng',
    this.unitTitle = 'Luyện nói tiếng Trung HSK 1',
    this.sectionHeading = '15 chủ đề giao tiếp HSK 1',
    this.sectionPill = '15 chặng học',
    this.nodes = const [],
    this.activeNodeId,
    this.isLoading = true,
    this.error,
  });

  final String language;
  final int streakCount;
  final String unitSubtitle;
  final String unitTitle;
  final String sectionHeading;
  final String sectionPill;
  final List<RoadmapNode> nodes;
  final String? activeNodeId;
  final bool isLoading;
  final String? error;

  LessonRoadmapUiState copyWith({
    int? streakCount,
    String? activeNodeId,
    List<RoadmapNode>? nodes,
    String? unitTitle,
    String? unitSubtitle,
    String? sectionHeading,
    String? sectionPill,
    bool? isLoading,
    String? error,
    bool clearError = false,
  }) => LessonRoadmapUiState(
    language: language,
    streakCount: streakCount ?? this.streakCount,
    unitSubtitle: unitSubtitle ?? this.unitSubtitle,
    unitTitle: unitTitle ?? this.unitTitle,
    sectionHeading: sectionHeading ?? this.sectionHeading,
    sectionPill: sectionPill ?? this.sectionPill,
    nodes: nodes ?? this.nodes,
    activeNodeId: activeNodeId ?? this.activeNodeId,
    isLoading: isLoading ?? this.isLoading,
    error: clearError ? null : (error ?? this.error),
  );
}

class LessonRoadmapViewModel extends ChangeNotifier {
  static const _hsk1RoadmapCourseId = '90000000-0000-4000-8000-000000000001';

  LessonRoadmapViewModel({LessonRoadmapUiState? initial})
    : _state = initial ?? const LessonRoadmapUiState();

  LessonRoadmapUiState _state;
  LessonRoadmapUiState get state => _state;

  Future<void> load() async {
    _state = _state.copyWith(isLoading: true, clearError: true);
    notifyListeners();
    try {
      final treeResponse = await http
          .get(
            Uri.parse(
              '${SumiApiConfig.baseUrl}/api/v1/learning/courses/$_hsk1RoadmapCourseId/roadmap',
            ),
          )
          .timeout(const Duration(seconds: 12));
      if (treeResponse.statusCode != 200) {
        throw StateError(
          'Không tải được lộ trình HSK 1 (${treeResponse.statusCode}).',
        );
      }
      final tree = jsonDecode(treeResponse.body) as Map<String, dynamic>;
      final nodes = <RoadmapNode>[];
      final rawNodes = tree['nodes'] as List<dynamic>? ?? const [];
      for (final rawNode in rawNodes) {
        final data = rawNode as Map<String, dynamic>;
        final index = nodes.length;
        nodes.add(
          RoadmapNode(
            id: data['id'] as String,
            title: data['title'] as String,
            description: data['description'] as String? ?? '',
            lessonCount: (data['lesson_count'] as num?)?.toInt() ?? 0,
            estimatedMinutes: (data['estimated_minutes'] as num?)?.toInt() ?? 0,
            iconKey: data['icon_url'] as String? ?? 'school',
            kind: LessonNodeKind.vocabularyDumbbell,
            state: data['status'] == 'AVAILABLE'
                ? LessonNodeState.active
                : LessonNodeState.locked,
            xOffsetFactor: index.isEven ? 0.42 : -0.42,
          ),
        );
      }
      if (nodes.isEmpty) {
        throw StateError('Backend chưa trả node nào cho HSK 1.');
      }
      _state = _state.copyWith(
        nodes: nodes,
        activeNodeId: nodes.isEmpty ? null : nodes.first.id,
        unitTitle: tree['title'] as String? ?? _state.unitTitle,
        unitSubtitle: tree['description'] as String? ?? _state.unitSubtitle,
        sectionHeading: tree['title'] as String? ?? _state.sectionHeading,
        sectionPill: '${nodes.length} chặng học',
        isLoading: false,
      );
    } catch (_) {
      // The course must remain usable when DNS/backend is unavailable. Keep
      // this fallback in sync with the authored HSK 1 seed on the server.
      _state = _state.copyWith(
        nodes: _offlineNodes,
        activeNodeId: _offlineNodes.first.id,
        unitTitle: 'Luyện nói tiếng Trung HSK 1',
        unitSubtitle: 'HSK 1 · 150 từ vựng nền tảng',
        sectionHeading: '15 chủ đề giao tiếp HSK 1',
        sectionPill: '15 chặng học',
        isLoading: false,
        clearError: true,
      );
    }
    notifyListeners();
  }

  static const _offlineTopics = <(String, String, String)>[
    (
      'Làm quen và tự giới thiệu',
      'Chào hỏi, nói tên và thông tin cá nhân cơ bản.',
      'handshake',
    ),
    (
      'Gia đình và người thân',
      'Nói về các thành viên gia đình, nhà ở và bạn bè.',
      'family',
    ),
    (
      'Thời gian và lịch hẹn',
      'Nói hôm nay, ngày mai và các buổi trong ngày.',
      'calendar',
    ),
    (
      'Ăn uống ở quán',
      'Gọi món, đồ uống và thực phẩm quen thuộc.',
      'restaurant',
    ),
    (
      'Địa điểm quanh bạn',
      'Chỉ nơi chốn, vị trí và địa điểm công cộng.',
      'map',
    ),
    (
      'Di chuyển cơ bản',
      'Hỏi đường, nói phương tiện và điểm đến.',
      'directions',
    ),
    (
      'Mua sắm và giá tiền',
      'Hỏi giá, số lượng và chọn đồ vật.',
      'shopping_bag',
    ),
    (
      'Trường học và công việc',
      'Nói việc học, lớp học và công việc.',
      'school',
    ),
    (
      'Sức khỏe và thời tiết',
      'Hỏi thăm sức khỏe, thời tiết và phản hồi lịch sự.',
      'health',
    ),
    (
      'Sở thích và giải trí',
      'Nói điều yêu thích, xem, nghe và mong muốn.',
      'favorite',
    ),
    (
      'Điện thoại và câu hỏi',
      'Gọi điện, hỏi thông tin và trả lời ngắn gọn.',
      'phone',
    ),
    (
      'Số đếm và tuổi',
      'Dùng các số cơ bản để nói tuổi và số lượng.',
      'numbers',
    ),
    ('Đồ vật quen thuộc', 'Mô tả đồ vật, kích thước và vị trí.', 'objects'),
    (
      'Sinh hoạt và xã giao',
      'Luyện các lời đáp thường dùng hằng ngày.',
      'chat',
    ),
    (
      'Ôn tập qua tình huống',
      'Kết hợp 150 từ HSK 1 trong hội thoại.',
      'repeat',
    ),
  ];

  static final List<RoadmapNode> _offlineNodes = List<RoadmapNode>.generate(
    _offlineTopics.length,
    (index) {
      final topic = _offlineTopics[index];
      final number = (index + 1).toString().padLeft(2, '0');
      return RoadmapNode(
        id: '91000000-0000-4000-8000-0000000000$number',
        title: topic.$1,
        description: topic.$2,
        iconKey: topic.$3,
        lessonCount: 10,
        estimatedMinutes: 10,
        kind: LessonNodeKind.vocabularyDumbbell,
        // The offline journey mirrors the normal progression: only the
        // first lesson is available until it is completed.  Marking every
        // fallback node active made the whole path glow like it was unlocked.
        state: index == 0 ? LessonNodeState.active : LessonNodeState.locked,
        xOffsetFactor: index.isEven ? 0.42 : -0.42,
      );
    },
    growable: false,
  );

  void selectNode(String nodeId) {
    _state = _state.copyWith(activeNodeId: nodeId);
    notifyListeners();
  }
}
