import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class LoginViewModel extends ChangeNotifier {
  String _email = '';
  bool _isLoading = false;

  String get email => _email;
  bool get isLoading => _isLoading;

  void updateEmail(String value) {
    _email = value;
    notifyListeners();
  }

  Future<void> signIn(VoidCallback onSuccess) async {
    _isLoading = true;
    notifyListeners();
    await Future<void>.delayed(const Duration(milliseconds: 200));
    _isLoading = false;
    notifyListeners();
    onSuccess();
  }
}

class LoginScreen extends StatefulWidget {
  const LoginScreen({required this.onAuthenticated, super.key});
  final VoidCallback onAuthenticated;

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final LoginViewModel _viewModel = LoginViewModel();

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(22, 24, 22, 14),
              child: Column(
                children: [
                  const Spacer(),
                  const MeliyaAvatarFace(size: 84),
                  const SizedBox(height: 22),
                  const Text(
                    'Chào mừng đến với Sumi',
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 28,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      letterSpacing: -0.5,
                    ),
                  ),
                  const SizedBox(height: 10),
                  const Text(
                    'Luyện nói ngoại ngữ 1-1 cùng gia sư AI cá nhân hóa mỗi ngày',
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 15,
                      height: 1.45,
                      color: MeliyaColors.textSecondary,
                    ),
                  ),
                  const SizedBox(height: 34),
                  // Email input
                  Container(
                    height: 54,
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    decoration: BoxDecoration(
                      color: const Color(0xFF15151A),
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(color: const Color(0xFF262630)),
                    ),
                    child: Center(
                      child: TextField(
                        onChanged: _viewModel.updateEmail,
                        style: const TextStyle(color: Colors.white),
                        decoration: const InputDecoration(
                          hintText: 'Nhập email của bạn',
                          hintStyle: TextStyle(color: MeliyaColors.textMuted),
                          border: InputBorder.none,
                          icon: Icon(
                            Icons.mail_outline_rounded,
                            color: MeliyaColors.textMuted,
                          ),
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  // Primary Sign In CTA
                  SizedBox(
                    width: double.infinity,
                    height: 54,
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        gradient: const LinearGradient(
                          colors: [Color(0xFF7C4DFF), Color(0xFF8B5CF6)],
                        ),
                        borderRadius: BorderRadius.circular(18),
                      ),
                      child: Material(
                        color: Colors.transparent,
                        child: InkWell(
                          borderRadius: BorderRadius.circular(18),
                          onTap: _viewModel.isLoading
                              ? null
                              : () => _viewModel.signIn(widget.onAuthenticated),
                          child: Center(
                            child: _viewModel.isLoading
                                ? const SizedBox(
                                    width: 22,
                                    height: 22,
                                    child: CircularProgressIndicator(
                                      strokeWidth: 2.5,
                                      color: Colors.white,
                                    ),
                                  )
                                : const Text(
                                    'Tiếp tục với Email',
                                    style: TextStyle(
                                      fontSize: 16,
                                      fontWeight: FontWeight.w700,
                                      color: Colors.white,
                                    ),
                                  ),
                          ),
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 12),
                  // Google Sign In Button
                  SizedBox(
                    width: double.infinity,
                    height: 52,
                    child: OutlinedButton.icon(
                      onPressed: () =>
                          _viewModel.signIn(widget.onAuthenticated),
                      style: OutlinedButton.styleFrom(
                        backgroundColor: const Color(0xFF15151A),
                        foregroundColor: Colors.white,
                        side: const BorderSide(color: Color(0xFF282832)),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(18),
                        ),
                      ),
                      icon: const Icon(Icons.g_mobiledata_rounded, size: 28),
                      label: const Text(
                        'Tiếp tục với Google',
                        style: TextStyle(
                          fontSize: 15,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 10),
                  TextButton(
                    onPressed: widget.onAuthenticated,
                    child: const Text(
                      'Tiếp tục với tư cách Khách',
                      style: TextStyle(
                        color: MeliyaColors.lavender,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                  const Spacer(),
                  const MeliyaHomeIndicator(),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}
