import 'package:flutter/foundation.dart';
import '../../core/usecases/usecase.dart';
import '../../domain/entities/lesson_node.dart';
import '../../domain/usecases/get_lesson_roadmap_usecase.dart';

class LessonRoadmapProvider extends ChangeNotifier {
  LessonRoadmapProvider({required this.getRoadmapUseCase}) {
    loadNodes();
  }

  final GetLessonRoadmapUseCase getRoadmapUseCase;
  List<LessonNode> _nodes = [];
  bool _isLoading = false;
  String? _error;
  int _streakDays = 7;

  List<LessonNode> get nodes => _nodes;
  bool get isLoading => _isLoading;
  String? get error => _error;
  int get streakDays => _streakDays;

  void setStreakDays(int days) {
    _streakDays = days;
    notifyListeners();
  }

  Future<void> loadNodes() async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _nodes = await getRoadmapUseCase(const NoParams());
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  LessonNode? get activeNode {
    try {
      return _nodes.firstWhere((n) => n.status == LessonNodeStatus.current);
    } catch (_) {
      return _nodes.isNotEmpty ? _nodes.first : null;
    }
  }
}
