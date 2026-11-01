import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

/// Hàng biểu tượng các phương thức thanh toán bảo mật (PayPal, Mastercard, VISA, AMEX, Maestro, Apple Pay, Google Pay)
class PaymentMethodsWidget extends StatelessWidget {
  const PaymentMethodsWidget({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);
    return Wrap(
      alignment: WrapAlignment.center,
      crossAxisAlignment: WrapCrossAlignment.center,
      spacing: 10,
      runSpacing: 6,
      children: [
        // PayPal
        _buildBadgeContainer(
          colors: colors,
          child: RichText(
            text: const TextSpan(
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: ['Roboto', 'sans-serif'],
                fontSize: 11,
                fontStyle: FontStyle.italic,
                fontWeight: FontWeight.w900,
                letterSpacing: -0.5,
              ),
              children: [
                TextSpan(
                  text: 'Pay',
                  style: TextStyle(color: Color(0xFF0079C1)),
                ),
                TextSpan(
                  text: 'Pal',
                  style: TextStyle(color: Color(0xFF00457C)),
                ),
              ],
            ),
          ),
        ),

        // Mastercard
        _buildBadgeContainer(
          colors: colors,
          child: SizedBox(
            width: 18,
            height: 10,
            child: Stack(
              alignment: Alignment.center,
              children: [
                Positioned(
                  left: 0,
                  child: Container(
                    width: 10,
                    height: 10,
                    decoration: const BoxDecoration(
                      color: Color(0xFFEB001B),
                      shape: BoxShape.circle,
                    ),
                  ),
                ),
                Positioned(
                  right: 0,
                  child: Container(
                    width: 10,
                    height: 10,
                    decoration: const BoxDecoration(
                      color: Color(0xFFF79E1B),
                      shape: BoxShape.circle,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),

        // VISA
        _buildBadgeContainer(
          colors: colors,
          child: const Text(
            'VISA',
            style: TextStyle(
              fontFamily: 'Segoe UI',
              fontFamilyFallback: ['Roboto', 'sans-serif'],
              fontSize: 10,
              fontWeight: FontWeight.w900,
              color: Color(0xFF60A5FA),
              letterSpacing: 0.8,
            ),
          ),
        ),

        // AMEX
        Container(
          height: 20,
          padding: const EdgeInsets.symmetric(horizontal: 5),
          decoration: BoxDecoration(
            color: const Color(0xFF007AC1),
            borderRadius: BorderRadius.circular(4),
          ),
          child: const Center(
            child: Text(
              'AMEX',
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: ['Roboto', 'sans-serif'],
                fontSize: 8,
                fontWeight: FontWeight.w900,
                color: Colors.white,
                letterSpacing: -0.2,
              ),
            ),
          ),
        ),

        // Maestro
        _buildBadgeContainer(
          colors: colors,
          child: SizedBox(
            width: 15,
            height: 8,
            child: Stack(
              alignment: Alignment.center,
              children: [
                Positioned(
                  left: 0,
                  child: Container(
                    width: 8,
                    height: 8,
                    decoration: const BoxDecoration(
                      color: Color(0xFFCC0000),
                      shape: BoxShape.circle,
                    ),
                  ),
                ),
                Positioned(
                  right: 0,
                  child: Container(
                    width: 8,
                    height: 8,
                    decoration: const BoxDecoration(
                      color: Color(0xFF0066CC),
                      shape: BoxShape.circle,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),

        // Apple Pay
        Container(
          height: 20,
          padding: const EdgeInsets.symmetric(horizontal: 6),
          decoration: BoxDecoration(
            color: Colors.black,
            borderRadius: BorderRadius.circular(4),
            border: Border.all(
              color: const Color(0x9952525B),
              width: 1,
            ),
          ),
          child: const Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(
                Icons.apple,
                size: 11,
                color: Colors.white,
              ),
              SizedBox(width: 1),
              Text(
                'Pay',
                style: TextStyle(
                  fontFamily: 'Segoe UI',
                  fontFamilyFallback: ['Roboto', 'sans-serif'],
                  fontSize: 9,
                  fontWeight: FontWeight.w600,
                  color: Colors.white,
                ),
              ),
            ],
          ),
        ),

        // Google Pay
        _buildBadgeContainer(
          colors: colors,
          child: RichText(
            text: TextSpan(
              style: TextStyle(
                fontFamily: 'Segoe UI',
                fontFamilyFallback: const ['Roboto', 'sans-serif'],
                fontSize: 9,
                fontWeight: FontWeight.w500,
                color: colors.isDark ? Colors.white : const Color(0xFF171717),
              ),
              children: const [
                TextSpan(
                  text: 'G',
                  style: TextStyle(
                    fontWeight: FontWeight.bold,
                    color: Color(0xFF60A5FA),
                  ),
                ),
                TextSpan(text: ' Pay'),
              ],
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildBadgeContainer({required Widget child, required AppPalette colors}) {
    return Container(
      height: 20,
      padding: const EdgeInsets.symmetric(horizontal: 6),
      decoration: BoxDecoration(
        color: colors.isDark ? const Color(0xFF1F1B2E) : const Color(0xFFFAF8FF),
        borderRadius: BorderRadius.circular(4),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
      ),
      child: Center(child: child),
    );
  }
}
