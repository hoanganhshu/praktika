class PremiumPlanEntity {
  const PremiumPlanEntity({
    required this.id,
    required this.name,
    required this.price,
    required this.billingCycle,
    this.savingsBadge,
    this.isDefault = false,
  });

  final String id;
  final String name;
  final String price;
  final String billingCycle;
  final String? savingsBadge;
  final bool isDefault;
}
