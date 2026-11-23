import 'package:flutter/material.dart';

import '../../core/theme/meliya_theme.dart';
import '../../core/widgets/meliya_common.dart';
import 'single_flashcard_screen.dart';

class DictionaryWordItem {
  const DictionaryWordItem({
    required this.word,
    required this.pinyin,
    required this.meaning,
    required this.level,
  });

  final String word;
  final String pinyin;
  final String meaning;
  final String level;
}

class DictionaryWordViewModel extends ChangeNotifier {
  static const allWords = [
    DictionaryWordItem(
      word: '汽车',
      pinyin: 'qì chē',
      meaning: 'xe ô tô',
      level: 'HSK 1',
    ),
    DictionaryWordItem(
      word: '火车站',
      pinyin: 'huǒ chē zhàn',
      meaning: 'ga tàu; nhà ga',
      level: 'HSK 2',
    ),
    DictionaryWordItem(
      word: '觉得',
      pinyin: 'jué de',
      meaning: 'cảm thấy; cho rằng',
      level: 'HSK 2',
    ),
    DictionaryWordItem(
      word: '锻炼',
      pinyin: 'duàn liàn',
      meaning: 'tập luyện',
      level: 'HSK 3',
    ),
    DictionaryWordItem(
      word: '进',
      pinyin: 'jìn',
      meaning: 'tiến; tiến vào',
      level: 'HSK 2',
    ),
  ];

  String _query = '';
  bool _showEmptyState = true;

  String get query => _query;
  bool get showEmptyState => _showEmptyState && _query.isEmpty;

  List<DictionaryWordItem> get filtered => _query.trim().isEmpty
      ? allWords
      : allWords
            .where(
              (w) =>
                  w.word.contains(_query) ||
                  w.pinyin.toLowerCase().contains(_query.toLowerCase()) ||
                  w.meaning.toLowerCase().contains(_query.toLowerCase()),
            )
            .toList();

  void updateQuery(String q) {
    _query = q;
    if (q.isNotEmpty) _showEmptyState = false;
    notifyListeners();
  }

  void showAllWords() {
    _showEmptyState = false;
    notifyListeners();
  }
}

class DictionaryWordScreen extends StatefulWidget {
  const DictionaryWordScreen({super.key});

  @override
  State<DictionaryWordScreen> createState() => _DictionaryWordScreenState();
}

class _DictionaryWordScreenState extends State<DictionaryWordScreen> {
  final DictionaryWordViewModel _viewModel = DictionaryWordViewModel();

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
                // Header matching screen_dc27
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 12, 12, 12),
                  child: Row(
                    children: [
                      MeliyaCircleIconButton(
                        icon: Icons.arrow_back_rounded,
                        size: 38,
                        iconSize: 19,
                        backgroundColor: const Color(0xFF1A1A20),
                        onTap: () => Navigator.of(context).pop(),
                      ),
                      const SizedBox(width: 12),
                      const Expanded(
                        child: Text(
                          'Từ điển',
                          style: TextStyle(
                            fontSize: 26,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                      ),
                      IconButton(
                        onPressed: _viewModel.showAllWords,
                        icon: const Icon(
                          Icons.sort_rounded,
                          color: Colors.white,
                        ),
                      ),
                      IconButton(
                        onPressed: _viewModel.showAllWords,
                        icon: const Icon(
                          Icons.add_rounded,
                          color: Colors.white,
                        ),
                      ),
                    ],
                  ),
                ),
                // Word of day banner matching screen_dc27
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  child: GestureDetector(
                    onTap: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(
                        builder: (_) => const SingleFlashcardScreen(
                          word: '汽车',
                          pinyin: 'qì chē',
                          meaning: 'xe ô tô',
                          deckTitle: 'Từ hôm nay',
                        ),
                      ),
                    ),
                    child: Container(
                      height: 102,
                      padding: const EdgeInsets.symmetric(horizontal: 20),
                      decoration: BoxDecoration(
                        gradient: const LinearGradient(
                          colors: [Color(0xFF7B4DFF), Color(0xFFA975FF)],
                        ),
                        borderRadius: BorderRadius.circular(22),
                      ),
                      child: Row(
                        children: [
                          const Expanded(
                            child: Column(
                              mainAxisAlignment: MainAxisAlignment.center,
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  'Từ của ngày',
                                  style: TextStyle(
                                    fontSize: 13.5,
                                    color: Color(0xFFE9D5FF),
                                  ),
                                ),
                                SizedBox(height: 6),
                                Text(
                                  'cook · 汽车',
                                  style: TextStyle(
                                    fontSize: 26,
                                    fontWeight: FontWeight.w800,
                                    color: Colors.white,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          Container(
                            width: 38,
                            height: 38,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              color: Colors.white.withValues(alpha: 0.2),
                            ),
                            child: const Icon(
                              Icons.chevron_right_rounded,
                              color: Colors.white,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 16),
                // Body: Either Stitch empty state (screen_dc27) or searchable dictionary list
                Expanded(
                  child: _viewModel.showEmptyState
                      ? Center(
                          child: Padding(
                            padding: const EdgeInsets.symmetric(horizontal: 32),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                const Icon(
                                  Icons.translate_rounded,
                                  size: 56,
                                  color: Colors.white,
                                ),
                                const SizedBox(height: 18),
                                const Text(
                                  'Xây dựng vốn từ vựng của bạn',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    fontSize: 20,
                                    fontWeight: FontWeight.w800,
                                    color: Colors.white,
                                  ),
                                ),
                                const SizedBox(height: 10),
                                const Text(
                                  'Hoàn thành một bài học để bắt đầu thu thập từ và cụm từ',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    fontSize: 14.5,
                                    height: 1.45,
                                    color: MeliyaColors.textSecondary,
                                  ),
                                ),
                                const SizedBox(height: 24),
                                ElevatedButton(
                                  onPressed: _viewModel.showAllWords,
                                  style: ElevatedButton.styleFrom(
                                    backgroundColor: const Color(0xFF1D1D24),
                                    foregroundColor: Colors.white,
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 30,
                                      vertical: 15,
                                    ),
                                    shape: RoundedRectangleBorder(
                                      borderRadius: BorderRadius.circular(28),
                                    ),
                                  ),
                                  child: const Text(
                                    'Mở bài học',
                                    style: TextStyle(
                                      fontSize: 15.5,
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        )
                      : Column(
                          children: [
                            Padding(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 16,
                              ),
                              child: Container(
                                height: 46,
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 14,
                                ),
                                decoration: BoxDecoration(
                                  color: const Color(0xFF16161C),
                                  borderRadius: BorderRadius.circular(14),
                                  border: Border.all(
                                    color: const Color(0xFF24242E),
                                  ),
                                ),
                                child: TextField(
                                  onChanged: _viewModel.updateQuery,
                                  style: const TextStyle(color: Colors.white),
                                  decoration: const InputDecoration(
                                    hintText: 'Tìm từ vựng...',
                                    hintStyle: TextStyle(
                                      color: MeliyaColors.textMuted,
                                    ),
                                    border: InputBorder.none,
                                    icon: Icon(
                                      Icons.search_rounded,
                                      color: MeliyaColors.textMuted,
                                    ),
                                  ),
                                ),
                              ),
                            ),
                            const SizedBox(height: 12),
                            Expanded(
                              child: ListView.separated(
                                padding: const EdgeInsets.fromLTRB(
                                  16,
                                  0,
                                  16,
                                  16,
                                ),
                                itemCount: items.length,
                                separatorBuilder: (_, _) =>
                                    const SizedBox(height: 10),
                                itemBuilder: (_, index) {
                                  final w = items[index];
                                  return StaggeredListItem(
                                    index: index,
                                    child: Container(
                                      padding: const EdgeInsets.all(16),
                                      decoration: BoxDecoration(
                                        color: const Color(0xFF141419),
                                        borderRadius: BorderRadius.circular(18),
                                        border: Border.all(
                                          color: const Color(0xFF23232C),
                                        ),
                                      ),
                                      child: Row(
                                        children: [
                                          Expanded(
                                            child: Column(
                                              crossAxisAlignment:
                                                  CrossAxisAlignment.start,
                                              children: [
                                                Text(
                                                  '${w.word}  [${w.pinyin}]',
                                                  style: const TextStyle(
                                                    fontSize: 17,
                                                    fontWeight: FontWeight.w700,
                                                    color: Colors.white,
                                                  ),
                                                ),
                                                const SizedBox(height: 4),
                                                Text(
                                                  w.meaning,
                                                  style: const TextStyle(
                                                    fontSize: 14,
                                                    color: MeliyaColors
                                                        .textSecondary,
                                                  ),
                                                ),
                                              ],
                                            ),
                                          ),
                                          Container(
                                            padding: const EdgeInsets.symmetric(
                                              horizontal: 10,
                                              vertical: 4,
                                            ),
                                            decoration: BoxDecoration(
                                              color: const Color(0xFF1A3452),
                                              borderRadius: BorderRadius.circular(
                                                8,
                                              ),
                                            ),
                                            child: Text(
                                              w.level,
                                              style: const TextStyle(
                                                fontSize: 11.5,
                                                fontWeight: FontWeight.w700,
                                                color: Color(0xFF60A5FA),
                                              ),
                                            ),
                                          ),
                                        ],
                                      ),
                                    ),
                                  );
                                },
                              ),
                            ),
                          ],
                        ),
                ),
                const MeliyaHomeIndicator(),
              ],
            ),
          ),
        );
      },
    );
  }
}
