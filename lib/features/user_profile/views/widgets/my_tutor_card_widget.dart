// lib/features/user_profile/views/widgets/my_tutor_card_widget.dart
import 'dart:io';
import 'dart:typed_data';
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Thẻ Gia sư của mình (My Tutor Card) hiển thị thông tin gia sư AI và ảnh 3D
class MyTutorCardWidget extends StatelessWidget {
  final String tutorName;
  final String tutorType;
  final String imageAsset;
  final Uint8List? imageBytes;
  final VoidCallback? onTap;

  const MyTutorCardWidget({
    super.key,
    required this.tutorName,
    required this.tutorType,
    required this.imageAsset,
    this.imageBytes,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    Widget avatarImage;
    if (imageBytes != null) {
      avatarImage = Image.memory(
        imageBytes!,
        fit: BoxFit.cover,
        alignment: Alignment.topCenter,
      );
    } else if (File(imageAsset).existsSync()) {
      avatarImage = Image.file(
        File(imageAsset),
        fit: BoxFit.cover,
        alignment: Alignment.topCenter,
      );
    } else {
      avatarImage = Image.asset(
        imageAsset,
        fit: BoxFit.cover,
        alignment: Alignment.topCenter,
        errorBuilder: (context, error, stackTrace) => Center(
          child: Icon(
            Icons.person_rounded,
            size: 60,
            color: colors.primary,
          ),
        ),
      );
    }

    return GestureDetector(
      onTap: onTap,
      child: Container(
        margin: const EdgeInsets.symmetric(horizontal: 16),
        height: 148,
        decoration: BoxDecoration(
          color: colors.card,
          borderRadius: BorderRadius.circular(24),
          border: Border.all(
            color: colors.border,
            width: 1,
          ),
          boxShadow: colors.cardShadow,
        ),
        clipBehavior: Clip.antiAlias,
        child: Stack(
          children: [
            // Nội dung văn bản bên trái
            Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  // Hàng tiêu đề + mũi tên
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        'Gia sư của mình',
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 16,
                          fontWeight: FontWeight.w700,
                          color: colors.textPrimary,
                          letterSpacing: -0.3,
                        ),
                      ),
                      const SizedBox(width: 4),
                      Icon(
                        Icons.chevron_right_rounded,
                        size: 20,
                        color: colors.primary,
                      ),
                    ],
                  ),

                  // Tên gia sư & phân hạng
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        tutorName,
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 18,
                          fontWeight: FontWeight.w700,
                          color: colors.textPrimary,
                          letterSpacing: -0.3,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        tutorType,
                        style: TextStyle(
                          fontFamily: 'Segoe UI',
                          fontFamilyFallback: const ['Roboto', 'sans-serif'],
                          fontSize: 12,
                          fontWeight: FontWeight.w500,
                          color: colors.textSecondary,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),

            // Ảnh 3D của Gia sư Tama ở góc phải
            Positioned(
              right: 0,
              bottom: 0,
              top: 4,
              width: 176,
              child: avatarImage,
            ),
          ],
        ),
      ),
    );
  }
}
