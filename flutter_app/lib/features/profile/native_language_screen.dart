import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'app_language_screen.dart';

class NativeLanguageViewModel extends ChangeNotifier {
  NativeLanguageViewModel({String initial = 'Vietnamese'})
      : _selected = initial,
        selectedNotifier = ValueNotifier(initial);

  final ValueNotifier<String> selectedNotifier;

  static const languages = [
    LanguageChoice(code: 'vi', name: 'Vietnamese'),
    LanguageChoice(code: 'en', name: 'English'),
    LanguageChoice(code: 'it', name: 'Italian'),
    LanguageChoice(code: 'br', name: 'Portuguese (Brazil)'),
    LanguageChoice(code: 'es', name: 'Spanish'),
    LanguageChoice(code: 'ja', name: 'Japanese'),
    LanguageChoice(code: 'ko', name: 'Korean'),
    LanguageChoice(code: 'tr', name: 'Turkish'),
    LanguageChoice(code: 'fr', name: 'French'),
    LanguageChoice(code: 'de', name: 'German'),
    LanguageChoice(code: 'zh', name: 'Chinese'),
  ];

  String _selected;
  String _query = '';

  String get selected => _selected;
  String get query => _query;

  List<LanguageChoice> get filtered => _query.trim().isEmpty
      ? languages
      : languages
            .where((l) => l.name.toLowerCase().contains(_query.toLowerCase()))
            .toList();

  void select(String name) {
    _selected = name;
    selectedNotifier.value = name;
  }

  void updateQuery(String value) {
    _query = value;
    notifyListeners();
  }

  @override
  void dispose() {
    selectedNotifier.dispose();
    super.dispose();
  }
}

class NativeLanguageScreen extends StatefulWidget {
  const NativeLanguageScreen({
    this.initialLanguage = 'Vietnamese',
    this.onSelected,
    super.key,
  });

  final String initialLanguage;
  final ValueChanged<String>? onSelected;

  @override
  State<NativeLanguageScreen> createState() => _NativeLanguageScreenState();
}

class _NativeLanguageScreenState extends State<NativeLanguageScreen> {
  late final NativeLanguageViewModel _viewModel;

  @override
  void initState() {
    super.initState();
    _viewModel = NativeLanguageViewModel(initial: widget.initialLanguage);
  }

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
        final items = _viewModel.filtered;
        return Scaffold(
          backgroundColor: MeliyaColors.pureBlack,
          body: SafeArea(
            child: Column(
              children: [
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 12, 16, 12),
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
                          'Native Language',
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
                // Search Bar matching screen_cbef
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 2, 16, 14),
                  child: Container(
                    height: 48,
                    padding: const EdgeInsets.symmetric(horizontal: 14),
                    decoration: BoxDecoration(
                      color: const Color(0xFF131317),
                      borderRadius: BorderRadius.circular(14),
                      border: Border.all(
                        color: const Color(0xFF22222B),
                        width: 1,
                      ),
                    ),
                    child: Row(
                      children: [
                        const Icon(
                          Icons.search_rounded,
                          size: 20,
                          color: MeliyaColors.textMuted,
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: TextField(
                            onChanged: _viewModel.updateQuery,
                            style: const TextStyle(
                              fontSize: 15,
                              color: Colors.white,
                            ),
                            decoration: const InputDecoration(
                              hintText: 'Search',
                              hintStyle: TextStyle(
                                color: MeliyaColors.textMuted,
                                fontSize: 15,
                              ),
                              border: InputBorder.none,
                              isDense: true,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                Expanded(
                  child: ListView.separated(
                    padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                    itemCount: items.length,
                    separatorBuilder: (_, _) => const SizedBox(height: 12),
                    itemBuilder: (_, index) {
                      final lang = items[index];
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
      },
    );
  }
}
