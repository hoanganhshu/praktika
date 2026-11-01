enum NativeFlagType {
  vietnam,
  uk,
  italy,
  brazil,
  portugal,
  spain,
  france,
  japan,
}

class NativeLanguageItem {
  final String id;
  final String title;
  final String subtitle;
  final NativeFlagType flagType;

  const NativeLanguageItem({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.flagType,
  });

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is NativeLanguageItem &&
          runtimeType == other.runtimeType &&
          id == other.id;

  @override
  int get hashCode => id.hashCode;
}
