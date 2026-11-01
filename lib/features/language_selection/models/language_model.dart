enum FlagType {
  uk,
  spain,
  japan,
  france,
  germany,
  southKorea,
  italy,
  portugal,
  brazil,
  china,
  russia,
  thailand,
}

class LanguageItem {
  final String id;
  final String title;
  final String subtitle;
  final FlagType flagType;
  final bool isEmptySlot;

  const LanguageItem({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.flagType,
    this.isEmptySlot = false,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is LanguageItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
