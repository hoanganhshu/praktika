enum ProficiencyStage {
  sprout1, // Hoàn toàn mới
  sprout2, // Mới bắt đầu
  sapling, // Sơ trung cấp
  youngTree, // Trung cấp
  fullTree, // Trung cấp trên
  matureTree, // Nâng cao
  appleTree, // Thành thạo
}

class ProficiencyLevel {
  final String id;
  final String title;
  final ProficiencyStage stage;
  final bool isFeatured;

  const ProficiencyLevel({
    required this.id,
    required this.title,
    required this.stage,
    this.isFeatured = false,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is ProficiencyLevel &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
