import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class PrivacyNoteWidget extends StatelessWidget {
  const PrivacyNoteWidget({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Row(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        Icon(
          Icons.lock_outline,
          color: colors.primaryDark,
          size: 14,
        ),
        const SizedBox(width: 6),
        Text(
          'Bạn có thể thay đổi cách xưng hô này bất kỳ lúc nào',
          style: TextStyle(
            color: colors.textSecondary,
            fontSize: 12,
            fontWeight: FontWeight.w400,
          ),
        ),
      ],
    );
  }
}

