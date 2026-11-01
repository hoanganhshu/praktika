// lib/features/user_name_input/views/widgets/user_name_text_field.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Ô nhập tên người dùng hỗ trợ Lavender White & Dark
class UserNameTextField extends StatelessWidget {
  final TextEditingController controller;
  final String placeholder;
  final ValueChanged<String>? onChanged;
  final VoidCallback? onSubmitted;

  const UserNameTextField({
    super.key,
    required this.controller,
    this.placeholder = 'Tên của bạn',
    this.onChanged,
    this.onSubmitted,
  });

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      height: 56,
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: colors.border,
          width: 1.2,
        ),
        boxShadow: colors.cardShadow,
      ),
      child: TextField(
        controller: controller,
        onChanged: onChanged,
        onSubmitted: (_) => onSubmitted?.call(),
        textInputAction: TextInputAction.done,
        style: TextStyle(
          fontFamily: 'Segoe UI',
          fontFamilyFallback: const ['Roboto', 'sans-serif'],
          color: colors.textPrimary,
          fontSize: 16,
          fontWeight: FontWeight.w400,
        ),
        cursorColor: colors.primaryDark,
        decoration: InputDecoration(
          hintText: placeholder,
          hintStyle: TextStyle(
            fontFamily: 'Segoe UI',
            fontFamilyFallback: const ['Roboto', 'sans-serif'],
            color: colors.textSecondary,
            fontSize: 16,
            fontWeight: FontWeight.w400,
          ),
          contentPadding: const EdgeInsets.symmetric(
            horizontal: 20,
            vertical: 16,
          ),
          border: OutlineInputBorder(
            borderRadius: BorderRadius.circular(16),
            borderSide: BorderSide.none,
          ),
          enabledBorder: OutlineInputBorder(
            borderRadius: BorderRadius.circular(16),
            borderSide: BorderSide.none,
          ),
          focusedBorder: OutlineInputBorder(
            borderRadius: BorderRadius.circular(16),
            borderSide: BorderSide(
              color: colors.primaryDark,
              width: 1.5,
            ),
          ),
        ),
      ),
    );
  }
}

