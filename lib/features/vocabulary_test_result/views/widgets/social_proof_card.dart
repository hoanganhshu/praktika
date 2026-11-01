import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thẻ minh chứng xã hội (Social Proof Banner) gồm 30M+ người dùng, 5 sao đánh giá và biểu tượng mạng xã hội
class SocialProofCard extends StatelessWidget {
  final String globalUsersCount;
  final String reviewsCount;
  final String bannerTitle;

  const SocialProofCard({
    super.key,
    required this.globalUsersCount,
    required this.reviewsCount,
    required this.bannerTitle,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 14),
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
        boxShadow: colors.isDark ? null : colors.cardShadow,
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          // Hàng số liệu: 30M+ bên trái & 5 sao review bên phải
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              // Cụm 1: 30M+ Người dùng toàn cầu
              Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  _buildLaurel(isMirrored: false),
                  const SizedBox(width: 3),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        globalUsersCount,
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 19,
                          fontWeight: FontWeight.w700,
                          color: colors.textPrimary,
                          height: 1.0,
                          letterSpacing: -0.5,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        'Người dùng toàn cầu',
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 9.5,
                          color: colors.textSecondary,
                          height: 1.1,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(width: 3),
                  _buildLaurel(isMirrored: true),
                ],
              ),

              // Cụm 2: 5 Sao + Hơn 1M review
              Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  _buildLaurel(isMirrored: false),
                  const SizedBox(width: 3),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.center,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      // 5 sao vàng
                      const Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(Icons.star,
                              size: 10.5, color: Color(0xFFF59E0B)),
                          Icon(Icons.star,
                              size: 10.5, color: Color(0xFFF59E0B)),
                          Icon(Icons.star,
                              size: 10.5, color: Color(0xFFF59E0B)),
                          Icon(Icons.star,
                              size: 10.5, color: Color(0xFFF59E0B)),
                          Icon(Icons.star,
                              size: 10.5, color: Color(0xFFF59E0B)),
                        ],
                      ),
                      const SizedBox(height: 2),
                      Text(
                        reviewsCount,
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 11.5,
                          fontWeight: FontWeight.w600,
                          color: colors.textPrimary,
                          height: 1.0,
                        ),
                      ),
                      const SizedBox(height: 1),
                      Text(
                        'trên App Store và Google Play',
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 8.5,
                          color: colors.textSecondary,
                          height: 1.1,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(width: 3),
                  _buildLaurel(isMirrored: true),
                ],
              ),
            ],
          ),

          const SizedBox(height: 12),

          // Dòng tiêu đề: Tham gia cùng hơn 30M+ học viên
          Text(
            bannerTitle,
            textAlign: TextAlign.center,
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: const ['Roboto', 'sans-serif'],
              fontSize: 15,
              fontWeight: FontWeight.w700,
              color: colors.textPrimary,
              letterSpacing: -0.2,
            ),
          ),

          const SizedBox(height: 10),

          // Hàng 3 biểu tượng mạng xã hội (Instagram, Discord, TikTok)
          Row(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              _buildInstagramIcon(),
              const SizedBox(width: 10),
              _buildDiscordIcon(),
              const SizedBox(width: 10),
              _buildTikTokIcon(),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildLaurel({required bool isMirrored}) {
    return Transform.scale(
      scaleX: isMirrored ? -1 : 1,
      child: const SizedBox(
        width: 12,
        height: 32,
        child: CustomPaint(
          painter: _GoldLaurelPathPainter(),
        ),
      ),
    );
  }

  Widget _buildInstagramIcon() {
    return Container(
      width: 24,
      height: 24,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(6),
        gradient: const LinearGradient(
          begin: Alignment.bottomLeft,
          end: Alignment.topRight,
          colors: [
            Color(0xFFF09433),
            Color(0xFFDC2743),
            Color(0xFFBC1888),
          ],
        ),
      ),
      child: const Center(
        child: Icon(
          Icons.camera_alt_outlined,
          size: 14,
          color: Colors.white,
        ),
      ),
    );
  }

  Widget _buildDiscordIcon() {
    return Container(
      width: 24,
      height: 24,
      decoration: BoxDecoration(
        color: const Color(0xFF5865F2),
        borderRadius: BorderRadius.circular(6),
      ),
      child: const Center(
        child: Icon(
          Icons.sports_esports_rounded,
          size: 14,
          color: Colors.white,
        ),
      ),
    );
  }

  Widget _buildTikTokIcon() {
    return Container(
      width: 24,
      height: 24,
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(6),
      ),
      child: const Center(
        child: Icon(
          Icons.music_note,
          size: 15,
          color: Colors.black,
        ),
      ),
    );
  }
}

/// Painter vẽ chính xác hình cánh nguyệt quế vàng theo SVG spec của Stitch
class _GoldLaurelPathPainter extends CustomPainter {
  const _GoldLaurelPathPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = const Color(0xFFD4AF37)
      ..style = PaintingStyle.fill;

    final scaleX = size.width / 24.0;
    final scaleY = size.height / 60.0;

    final path = Path()
      ..moveTo(18 * scaleX, 4 * scaleY)
      ..cubicTo(
          14 * scaleX, 12 * scaleY, 6 * scaleX, 22 * scaleY, 2 * scaleX, 34 * scaleY)
      ..cubicTo(
          7 * scaleX, 31 * scaleY, 14 * scaleX, 29 * scaleY, 16 * scaleX, 24 * scaleY)
      ..cubicTo(
          13 * scaleX, 30 * scaleY, 8 * scaleX, 40 * scaleY, 2 * scaleX, 50 * scaleY)
      ..cubicTo(
          10 * scaleX, 46 * scaleY, 16 * scaleX, 40 * scaleY, 18 * scaleX, 30 * scaleY)
      ..close();

    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
