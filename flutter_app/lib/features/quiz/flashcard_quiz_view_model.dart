import 'package:flutter/foundation.dart';

class QuizOption {
  const QuizOption({
    required this.id,
    required this.meaning,
    required this.word,
    required this.imageAsset,
  });

  final String id;
  final String meaning;
  final String word;
  final String imageAsset;
}

class QuizQuestion {
  const QuizQuestion({
    required this.id,
    required this.targetWord,
    required this.isNew,
    required this.options,
    required this.correctOptionId,
  });

  final String id;
  final String targetWord;
  final bool isNew;
  final List<QuizOption> options;
  final String correctOptionId;
}

class FlashcardQuizUiState {
  const FlashcardQuizUiState({
    this.questionIndex = 0,
    this.progress = 0.24,
    this.question = defaultQuestion1,
    this.selectedOptionId,
    this.isChecked = false,
    this.isCorrect,
    this.feedbackMessage,
    this.correctCount = 0,
    this.isCompleted = false,
  });

  final int questionIndex;
  final double progress;
  final QuizQuestion question;
  final String? selectedOptionId;
  final bool isChecked;
  final bool? isCorrect;
  final String? feedbackMessage;
  final int correctCount;
  final bool isCompleted;

  static const defaultQuestion1 = QuizQuestion(
    id: 'q1',
    targetWord: '火车站',
    isNew: true,
    correctOptionId: 'opt_train',
    options: [
      QuizOption(
        id: 'opt_bicycle',
        meaning: 'xe đạp; thiết mã',
        word: '自行车',
        imageAsset: 'assets/images/quiz_bicycle.png',
      ),
      QuizOption(
        id: 'opt_idea',
        meaning: 'thú vị; ý nghĩa',
        word: '有意思',
        imageAsset: 'assets/images/quiz_lightbulb.png',
      ),
      QuizOption(
        id: 'opt_soccer',
        meaning: 'đá bóng; chơi\nbóng đá',
        word: '踢足球',
        imageAsset: 'assets/images/quiz_soccer.png',
      ),
      QuizOption(
        id: 'opt_train',
        meaning: 'ga tàu; nhà ga',
        word: '火车站',
        imageAsset: 'assets/images/quiz_train.png',
      ),
    ],
  );

  static const defaultQuestion2 = QuizQuestion(
    id: 'q2',
    targetWord: '自行车',
    isNew: false,
    correctOptionId: 'opt_bicycle',
    options: [
      QuizOption(
        id: 'opt_bicycle',
        meaning: 'xe đạp; thiết mã',
        word: '自行车',
        imageAsset: 'assets/images/quiz_bicycle.png',
      ),
      QuizOption(
        id: 'opt_train',
        meaning: 'ga tàu; nhà ga',
        word: '火车站',
        imageAsset: 'assets/images/quiz_train.png',
      ),
      QuizOption(
        id: 'opt_soccer',
        meaning: 'đá bóng; chơi\nbóng đá',
        word: '踢足球',
        imageAsset: 'assets/images/quiz_soccer.png',
      ),
      QuizOption(
        id: 'opt_idea',
        meaning: 'thú vị; ý nghĩa',
        word: '有意思',
        imageAsset: 'assets/images/quiz_lightbulb.png',
      ),
    ],
  );

  static const allQuestions = [defaultQuestion1, defaultQuestion2];

  FlashcardQuizUiState copyWith({
    int? questionIndex,
    double? progress,
    QuizQuestion? question,
    String? selectedOptionId,
    bool clearSelection = false,
    bool? isChecked,
    bool? isCorrect,
    bool clearResult = false,
    String? feedbackMessage,
    int? correctCount,
    bool? isCompleted,
  }) => FlashcardQuizUiState(
    questionIndex: questionIndex ?? this.questionIndex,
    progress: progress ?? this.progress,
    question: question ?? this.question,
    selectedOptionId: clearSelection
        ? null
        : (selectedOptionId ?? this.selectedOptionId),
    isChecked: isChecked ?? this.isChecked,
    isCorrect: clearResult ? null : (isCorrect ?? this.isCorrect),
    feedbackMessage: clearResult
        ? null
        : (feedbackMessage ?? this.feedbackMessage),
    correctCount: correctCount ?? this.correctCount,
    isCompleted: isCompleted ?? this.isCompleted,
  );
}

class FlashcardQuizViewModel extends ChangeNotifier {
  FlashcardQuizUiState _state = const FlashcardQuizUiState();
  FlashcardQuizUiState get state => _state;

  void selectOption(String optionId) {
    if (_state.isChecked || _state.isCompleted) return;
    _state = _state.copyWith(selectedOptionId: optionId);
    notifyListeners();
  }

  void checkAnswer() {
    final selected = _state.selectedOptionId;
    if (selected == null) return;
    final ok = selected == _state.question.correctOptionId;
    final correctOpt = _state.question.options.firstWhere(
      (o) => o.id == _state.question.correctOptionId,
    );
    final meaning = correctOpt.meaning.replaceAll('\n', ' ');
    _state = _state.copyWith(
      isChecked: true,
      isCorrect: ok,
      correctCount: ok ? _state.correctCount + 1 : _state.correctCount,
      feedbackMessage: ok
          ? 'Chính xác! ${_state.question.targetWord} có nghĩa là "$meaning"'
          : 'Chưa đúng. ${_state.question.targetWord} có nghĩa là "$meaning"',
    );
    notifyListeners();
  }

  void nextQuestion() {
    final total = FlashcardQuizUiState.allQuestions.length;
    if (_state.questionIndex + 1 >= total) {
      _state = _state.copyWith(progress: 1.0, isCompleted: true);
      notifyListeners();
      return;
    }
    final nextIdx = _state.questionIndex + 1;
    final nextQ = FlashcardQuizUiState.allQuestions[nextIdx];
    final nextProgress = (nextIdx + 1) / total;
    _state = _state.copyWith(
      questionIndex: nextIdx,
      progress: nextProgress,
      question: nextQ,
      clearSelection: true,
      isChecked: false,
      clearResult: true,
    );
    notifyListeners();
  }

  void restart() {
    _state = const FlashcardQuizUiState();
    notifyListeners();
  }
}
