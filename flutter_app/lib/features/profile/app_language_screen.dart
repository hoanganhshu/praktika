import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';

class LanguageChoice {
  const LanguageChoice({required this.code, required this.name});
  final String code;
  final String name;
}

class AppLanguageViewModel extends ChangeNotifier {
  AppLanguageViewModel({String initial = 'English'})
      : _selected = initial,
        selectedNotifier = ValueNotifier(initial);

  static const languages = [
    LanguageChoice(code: 'en', name: 'English'),
    LanguageChoice(code: 'ja', name: 'Japanese'),
    LanguageChoice(code: 'it', name: 'Italian'),
    LanguageChoice(code: 'ko', name: 'Korean'),
    LanguageChoice(code: 'fr', name: 'French'),
    LanguageChoice(code: 'es', name: 'Spanish'),
    LanguageChoice(code: 'tr', name: 'Turkish'),
    LanguageChoice(code: 'de', name: 'German'),
    LanguageChoice(code: 'pl', name: 'Polish'),
    LanguageChoice(code: 'pt', name: 'Portuguese'),
  ];

  final ValueNotifier<String> selectedNotifier;
  String _selected;
  String get selected => _selected;

  void select(String name) {
    _selected = name;
    selectedNotifier.value = name;
  }

  @override
  void dispose() {
    selectedNotifier.dispose();
    super.dispose();
  }
}

class AppLanguageScreen extends StatefulWidget {
  const AppLanguageScreen({
    this.initialLanguage = 'English',
    this.onSelected,
    super.key,
  });

  final String initialLanguage;
  final ValueChanged<String>? onSelected;

  @override
  State<AppLanguageScreen> createState() => _AppLanguageScreenState();
}

class _AppLanguageScreenState extends State<AppLanguageScreen> {
  late final AppLanguageViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = AppLanguageViewModel(initial: widget.initialLanguage);
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: MeliyaColors.pureBlack,
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 12, 16, 14),
              child: SizedBox(
                height: 44,
                child: Stack(
                  alignment: Alignment.center,
                  children: [
                    Align(
                      alignment: Alignment.centerLeft,
                      child: MeliyaCircleIconButton(
                        icon: Icons.arrow_back_rounded,
                        size: 42,
                        iconSize: 20,
                        backgroundColor: const Color(0xFF1A1A20),
                        onTap: () => Navigator.of(context).pop(),
                      ),
                    ),
                    const Text(
                      'App language',
                      style: TextStyle(
                        fontSize: 19,
                        fontWeight: FontWeight.w800,
                        color: Colors.white,
                      ),
                    ),
                  ],
                ),
              ),
            ),
            Expanded(
              child: ListView.separated(
                padding: const EdgeInsets.fromLTRB(16, 4, 16, 16),
                itemCount: AppLanguageViewModel.languages.length,
                separatorBuilder: (_, _) => const SizedBox(height: 12),
                itemBuilder: (_, index) {
                  final lang = AppLanguageViewModel.languages[index];
                  return StaggeredListItem(
                    index: index,
                    child: SelectiveItemBuilder<String>(
                      value: lang.name,
                      notifier: _viewModel.selectedNotifier,
                      builder: (context, selected) => GestureDetector(
                        onTap: () {
                          _viewModel.select(lang.name);
                          widget.onSelected?.call(lang.name);
                        },
                        child: AnimatedContainer(
                          duration: const Duration(milliseconds: 160),
                          padding: const EdgeInsets.symmetric(
                            horizontal: 18,
                            vertical: 16,
                          ),
                          decoration: BoxDecoration(
                            color: Colors.transparent,
                            borderRadius: BorderRadius.circular(18),
                            border: Border.all(
                              color: selected
                                  ? const Color(0xFF8B5CF6)
                                  : Colors.transparent,
                              width: 1.8,
                            ),
                          ),
                          child: Row(
                            children: [
                              CountryFlagWidget(
                                code: lang.code,
                                width: 44,
                                height: 30,
                                borderRadius: 7,
                              ),
                              const SizedBox(width: 16),
                              Expanded(
                                child: Text(
                                  lang.name,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: const TextStyle(
                                    fontSize: 16.5,
                                    fontWeight: FontWeight.w700,
                                    color: Colors.white,
                                  ),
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
          ],
        ),
      ),
    );
  }
}
