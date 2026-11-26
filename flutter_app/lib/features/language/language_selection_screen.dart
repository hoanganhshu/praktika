import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class TargetLanguageItem {
  const TargetLanguageItem({
    required this.id,
    required this.code,
    required this.nativeName,
    required this.vietnameseName,
    this.available = false,
  });

  final String id;
  final String code;
  final String nativeName;
  final String vietnameseName;
  final bool available;
}

class LanguageSelectionViewModel extends ChangeNotifier {
  LanguageSelectionViewModel({String initialId = 'zh'})
      : _selectedId = initialId,
        selectedIdNotifier = ValueNotifier(initialId);

  final ValueNotifier<String> selectedIdNotifier;
  String _selectedId;
  String get selectedId => _selectedId;

  void select(String id) {
    _selectedId = id;
    selectedIdNotifier.value = id;
  }

  @override
  void dispose() {
    selectedIdNotifier.dispose();
    super.dispose();
  }

  static const languages = [
    TargetLanguageItem(
      id: 'en',
      code: 'en',
      nativeName: 'English',
      vietnameseName: 'Tiếng Anh',
    ),
    TargetLanguageItem(
      id: 'es',
      code: 'es',
      nativeName: 'Español',
      vietnameseName: 'Tây Ban Nha',
    ),
    TargetLanguageItem(
      id: 'ja',
      code: 'ja',
      nativeName: '日本語',
      vietnameseName: 'Tiếng Nhật',
    ),
    TargetLanguageItem(
      id: 'fr',
      code: 'fr',
      nativeName: 'Français',
      vietnameseName: 'Tiếng Pháp',
    ),
    TargetLanguageItem(
      id: 'de',
      code: 'de',
      nativeName: 'Deutsch',
      vietnameseName: 'Tiếng Đức',
    ),
    TargetLanguageItem(
      id: 'ko',
      code: 'ko',
      nativeName: '한국어',
      vietnameseName: 'Tiếng Hàn',
    ),
    TargetLanguageItem(
      id: 'it',
      code: 'it',
      nativeName: 'Italiano',
      vietnameseName: 'Tiếng Ý',
    ),
    TargetLanguageItem(
      id: 'pt',
      code: 'pt',
      nativeName: 'Português',
      vietnameseName: 'Bồ Đào Nha',
    ),
    TargetLanguageItem(
      id: 'br',
      code: 'br',
      nativeName: 'Português',
      vietnameseName: 'Brazil',
    ),
    TargetLanguageItem(
      id: 'zh',
      code: 'zh',
      nativeName: '中文',
      vietnameseName: 'Tiếng Trung',
      available: true,
    ),
    TargetLanguageItem(
      id: 'th',
      code: 'th',
      nativeName: 'ไทย',
      vietnameseName: 'Tiếng Thái',
    ),
  ];
}

class LanguageSelectionScreen extends StatefulWidget {
  const LanguageSelectionScreen({
    this.initialLanguageId = 'zh',
    this.onContinue,
    super.key,
  });

  final String initialLanguageId;
  final ValueChanged<String>? onContinue;

  @override
  State<LanguageSelectionScreen> createState() =>
      _LanguageSelectionScreenState();
}

class _LanguageSelectionScreenState extends State<LanguageSelectionScreen> {
  late final LanguageSelectionViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = LanguageSelectionViewModel(
      initialId: widget.initialLanguageId,
    );
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFF0A0A0D),
      body: SafeArea(
        child: Column(
          children: [
            const Padding(
              padding: EdgeInsets.fromLTRB(24, 16, 24, 6),
              child: Column(
                children: [
                  Text(
                    'Bạn muốn học ngôn ngữ nào?',
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 24,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      letterSpacing: -0.4,
                    ),
                  ),
                  SizedBox(height: 8),
                  Text(
                    'Chọn ngôn ngữ bạn muốn bắt đầu chinh phục ngay hôm nay',
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 14,
                      height: 1.35,
                      color: MeliyaColors.textSecondary,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 8),
            Expanded(
              child: GridView.builder(
                padding: const EdgeInsets.fromLTRB(20, 4, 20, 12),
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 3,
                  mainAxisSpacing: 10,
                  crossAxisSpacing: 14,
                  childAspectRatio: 0.78,
                ),
                itemCount: LanguageSelectionViewModel.languages.length,
                itemBuilder: (_, index) {
                  final lang = LanguageSelectionViewModel.languages[index];
                  return StaggeredListItem(
                    index: index,
                    child: SelectiveItemBuilder<String>(
                      value: lang.id,
                      notifier: _viewModel.selectedIdNotifier,
                      builder: (context, selected) => GestureDetector(
                        onTap: () {
                          if (!lang.available) {
                            ScaffoldMessenger.of(context).hideCurrentSnackBar();
                            ScaffoldMessenger.of(context).showSnackBar(
                              SnackBar(
                                content: Text(
                                  'Khóa học ${lang.vietnameseName} sắp ra mắt! Hiện tại bạn có thể trải nghiệm Tiếng Trung.',
                                ),
                                duration: const Duration(seconds: 2),
                                behavior: SnackBarBehavior.floating,
                              ),
                            );
                            return;
                          }
                          _viewModel.select(lang.id);
                        },
                        child: Opacity(
                          opacity: lang.available ? 1.0 : 0.65,
                          child: Column(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Stack(
                                clipBehavior: Clip.none,
                                children: [
                                  Container(
                                    padding: const EdgeInsets.all(2),
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      border: selected
                                          ? Border.all(
                                              color: MeliyaColors.purple,
                                              width: 2.5,
                                            )
                                          : null,
                                    ),
                                    child: CountryFlagWidget(
                                      code: lang.code,
                                      width: 60,
                                      height: 60,
                                    ),
                                  ),
                                  if (selected)
                                    Positioned(
                                      right: -6,
                                      top: -6,
                                      child: Container(
                                        width: 24,
                                        height: 24,
                                        decoration: const BoxDecoration(
                                          shape: BoxShape.circle,
                                          color: MeliyaColors.purple,
                                        ),
                                        child: const Icon(
                                          Icons.check_rounded,
                                          size: 14,
                                          color: Colors.white,
                                        ),
                                      ),
                                    )
                                  else if (!lang.available)
                                    Positioned(
                                      right: -8,
                                      bottom: -4,
                                      child: Container(
                                        padding: const EdgeInsets.symmetric(
                                          horizontal: 6,
                                          vertical: 2,
                                        ),
                                        decoration: BoxDecoration(
                                          color: const Color(0xFF1F2937),
                                          borderRadius:
                                              BorderRadius.circular(8),
                                          border: Border.all(
                                            color: Colors.white24,
                                            width: 0.8,
                                          ),
                                        ),
                                        child: const Text(
                                          'Sắp có',
                                          style: TextStyle(
                                            fontSize: 9,
                                            fontWeight: FontWeight.w600,
                                            color: Colors.white70,
                                          ),
                                        ),
                                      ),
                                    ),
                                ],
                              ),
                              const SizedBox(height: 10),
                              Text(
                                lang.nativeName,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: const TextStyle(
                                  fontSize: 14,
                                  fontWeight: FontWeight.w700,
                                  color: Colors.white,
                                ),
                              ),
                              const SizedBox(height: 2),
                              Text(
                                lang.vietnameseName,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: const TextStyle(
                                  fontSize: 12,
                                  color: MeliyaColors.textSecondary,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  );
                },
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 6, 18, 16),
              child: SizedBox(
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
                      onTap: () {
                        if (widget.onContinue != null) {
                          widget.onContinue!(_viewModel.selectedId);
                        } else {
                          Navigator.of(context).pop(_viewModel.selectedId);
                        }
                      },
                      child: const Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Text(
                            'Tiếp tục',
                            style: TextStyle(
                              fontSize: 16.5,
                              fontWeight: FontWeight.w700,
                              color: Colors.white,
                            ),
                          ),
                          SizedBox(width: 8),
                          Icon(
                            Icons.arrow_forward_rounded,
                            color: Colors.white,
                            size: 20,
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
