// lib/features/premium_subscription/models/subscription_plan_model.dart

/// Model biểu diễn gói đăng ký Praktika Premium
class SubscriptionPlan {
  final String id;
  final String title;
  final String discountBadge;
  final String originalTotal;
  final String discountedTotal;
  final String originalPerDay;
  final String discountedPerDay;
  final bool isPopular;
  final String? popularBadgeText;

  const SubscriptionPlan({
    required this.id,
    required this.title,
    required this.discountBadge,
    required this.originalTotal,
    required this.discountedTotal,
    required this.originalPerDay,
    required this.discountedPerDay,
    this.isPopular = false,
    this.popularBadgeText,
  });

  /// Danh sách 3 gói đăng ký mặc định theo chuẩn thiết kế Stitch
  static const List<SubscriptionPlan> defaultPlans = [
    SubscriptionPlan(
      id: '1month',
      title: '1 tháng',
      discountBadge: 'TIẾT KIỆM 33%',
      originalTotal: '473.999 đ',
      discountedTotal: '316.015 đ',
      originalPerDay: '15.800 đ',
      discountedPerDay: '10.534',
      isPopular: false,
    ),
    SubscriptionPlan(
      id: '1year',
      title: '1 năm',
      discountBadge: 'TIẾT KIỆM 50%',
      originalTotal: '3.158.999 đ',
      discountedTotal: '1.579.499 đ',
      originalPerDay: '8.655 đ',
      discountedPerDay: '4.327',
      isPopular: true,
      popularBadgeText: 'Phổ biến nhất',
    ),
    SubscriptionPlan(
      id: '3months',
      title: '3 tháng',
      discountBadge: 'TIẾT KIỆM 50%',
      originalTotal: '1.263.999 đ',
      discountedTotal: '631.999 đ',
      originalPerDay: '14.044 đ',
      discountedPerDay: '7.022',
      isPopular: false,
    ),
  ];
}
