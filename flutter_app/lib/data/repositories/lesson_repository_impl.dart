import '../../domain/entities/lesson_node.dart';
import '../../domain/repositories/lesson_repository.dart';

class LessonRepositoryImpl implements LessonRepository {
  @override
  Future<List<LessonNode>> getRoadmapNodes() async {
    return const [
      LessonNode(
        id: 'node_01',
        title: 'Giới thiệu bản thân',
        subtitle: 'Làm quen với gia sư AI và học các câu chào hỏi căn bản',
        status: LessonNodeStatus.completed,
        estimatedMinutes: 15,
        isMilestone: true,
      ),
      LessonNode(
        id: 'node_02',
        title: 'Hỏi về công việc',
        subtitle: 'Nói về nghề nghiệp và môi trường làm việc',
        status: LessonNodeStatus.current,
        estimatedMinutes: 15,
      ),
      LessonNode(
        id: 'node_03',
        title: 'Đặt món tại nhà hàng',
        subtitle: 'Cách gọi món, hỏi giá và thanh toán tiện lợi',
        status: LessonNodeStatus.locked,
        estimatedMinutes: 20,
      ),
      LessonNode(
        id: 'node_04',
        title: 'Mua sắm & Mặc cả',
        subtitle: 'Hỏi kích cỡ, màu sắc và cách trả giá thông minh',
        status: LessonNodeStatus.locked,
        estimatedMinutes: 15,
      ),
      LessonNode(
        id: 'node_05',
        title: 'Hỏi đường & Di chuyển',
        subtitle: 'Sử dụng phương tiện công cộng và tìm kiếm địa điểm',
        status: LessonNodeStatus.locked,
        estimatedMinutes: 15,
        isMilestone: true,
      ),
    ];
  }

  @override
  Future<void> completeNode(String nodeId) async {}

  @override
  Future<int> getStreakDays() async => 7;
}
