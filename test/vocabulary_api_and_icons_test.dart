// test/vocabulary_api_and_icons_test.dart
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:praktika/core/services/vocabulary_api_service.dart';
import 'package:praktika/features/vocabulary_survey/models/vocabulary_item_model.dart';
import 'package:praktika/features/vocabulary_survey/models/vocabulary_survey_model.dart';
import 'package:praktika/features/vocabulary_survey/viewmodels/vocabulary_survey_viewmodel.dart';
import 'package:praktika/features/vocabulary_survey/views/widgets/vocabulary_chip_widget.dart';
import 'package:praktika/features/intermediate_vocabulary_survey/models/intermediate_vocab_item.dart';
import 'package:praktika/features/intermediate_vocabulary_survey/models/intermediate_vocab_model.dart';
import 'package:praktika/features/intermediate_vocabulary_survey/viewmodels/intermediate_vocab_viewmodel.dart';
import 'package:praktika/features/intermediate_vocabulary_survey/views/widgets/intermediate_vocab_chip.dart';
import 'package:praktika/features/advanced_vocabulary_survey/models/advanced_vocab_item.dart';
import 'package:praktika/features/advanced_vocabulary_survey/models/advanced_vocab_model.dart';
import 'package:praktika/features/advanced_vocabulary_survey/viewmodels/advanced_vocab_viewmodel.dart';
import 'package:praktika/features/advanced_vocabulary_survey/views/widgets/advanced_vocab_chip.dart';

void main() {
  group('VocabularyApiService Tests', () {
    test('Fallback to hardcoded default words when API fails or offline', () async {
      // Mock client returns 500 error
      final mockClient = MockClient((request) async {
        return http.Response('Server Internal Error', 500);
      });

      final service = VocabularyApiService(
        client: mockClient,
        customBaseUrl: 'https://test-api.praktika.com',
      );

      final basicWords = await service.fetchBasicVocabulary();
      expect(basicWords.length, VocabularySurveyModel.defaultWords.length);
      expect(service.lastFetchFromApi, isFalse);
      expect(service.lastSource, 'hardcoded_fallback');

      final interWords = await service.fetchIntermediateVocabulary();
      expect(interWords.length, IntermediateVocabModel.defaultWords.length);

      final advWords = await service.fetchAdvancedVocabulary();
      expect(advWords.length, AdvancedVocabModel.defaultWords.length);
    });

    test('Successfully parses JSON list from API', () async {
      final mockJson = jsonEncode([
        {'id': 'api_1', 'hanzi': '你好', 'pinyin': 'Nǐ hǎo'},
        {'id': 'api_2', 'hanzi': '谢谢', 'pinyin': 'Xièxie'},
      ]);

      final mockClient = MockClient((request) async {
        return http.Response.bytes(utf8.encode(mockJson), 200);
      });

      final service = VocabularyApiService(
        client: mockClient,
        customBaseUrl: 'https://test-api.praktika.com',
      );

      final words = await service.fetchBasicVocabulary();
      expect(words.length, 2);
      expect(words[0].hanzi, '你好');
      expect(words[1].hanzi, '谢谢');
      expect(service.lastFetchFromApi, isTrue);
      expect(service.lastSource, 'api');
    });

    test('Successfully parses wrapped data object from API', () async {
      final mockJson = jsonEncode({
        'status': 'success',
        'data': [
          {'id': 'wrap_1', 'hanzi': '早上好', 'pinyin': 'Zǎoshang hǎo'},
        ],
      });

      final mockClient = MockClient((request) async {
        return http.Response.bytes(utf8.encode(mockJson), 200);
      });

      final service = VocabularyApiService(
        client: mockClient,
        customBaseUrl: 'https://test-api.praktika.com',
      );

      final words = await service.fetchIntermediateVocabulary();
      expect(words.length, 1);
      expect(words[0].hanzi, '早上好');
      expect(service.lastFetchFromApi, isTrue);
    });
  });

  group('Vocabulary Survey ViewModels API & Fallback Integration', () {
    test('VocabularySurveyViewModel initial fallback and fetch integration', () async {
      final mockJson = jsonEncode([
        {'id': 'api_1', 'hanzi': '苹果', 'pinyin': 'Píngguǒ'},
      ]);
      final mockClient = MockClient((request) async =>
          http.Response.bytes(utf8.encode(mockJson), 200));
      final service = VocabularyApiService(client: mockClient);

      final viewModel = VocabularySurveyViewModel(
        apiService: service,
        autoFetch: false,
      );

      // Ban đầu có danh sách fallback
      expect(viewModel.words.length, VocabularySurveyModel.defaultWords.length);

      // Sau khi fetch từ API thành công
      await viewModel.fetchWords();
      expect(viewModel.words.length, 1);
      expect(viewModel.words.first.hanzi, '苹果');
      expect(viewModel.isLoadedFromApi, isTrue);
    });

    test('Dynamic rows distribution handles any count safely', () {
      final viewModel = VocabularySurveyViewModel(autoFetch: false);
      expect(viewModel.rows.length, 11);

      // Thử toggle selection
      final firstId = viewModel.words.first.id;
      final initialSelection = viewModel.words.first.isSelected;
      viewModel.toggleSelection(firstId);
      expect(viewModel.words.first.isSelected, !initialSelection);
    });
  });

  group('Vocabulary Chips + Icon Widget Tests', () {
    testWidgets('VocabularyChipWidget displays + icon in front of word', (tester) async {
      const item = VocabularyItemModel(
        id: '1',
        hanzi: '水',
        pinyin: '(Shuǐ)',
        isSelected: false,
      );

      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: VocabularyChipWidget(
              item: item,
              onTap: () {},
            ),
          ),
        ),
      );

      // Phải có icon Icons.add_rounded ở trước chữ
      expect(find.byIcon(Icons.add_rounded), findsOneWidget);
      expect(find.text('水'), findsOneWidget);
      expect(find.text('(Shuǐ)'), findsOneWidget);
    });

    testWidgets('IntermediateVocabChip displays + icon in front of word', (tester) async {
      const item = IntermediateVocabItem(
        id: '1',
        hanzi: '未来',
        pinyin: 'Wèilái',
        isSelected: false,
      );

      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: IntermediateVocabChip(
              item: item,
              onTap: () {},
            ),
          ),
        ),
      );

      expect(find.byIcon(Icons.add_rounded), findsOneWidget);
      expect(find.text('未来 (Wèilái)'), findsOneWidget);
    });

    testWidgets('AdvancedVocabChip displays + icon in front of word', (tester) async {
      const item = AdvancedVocabItem(
        id: '1',
        hanzi: '沟通',
        pinyin: 'Gōutōng',
        selectionType: AdvancedVocabSelectionType.none,
      );

      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: AdvancedVocabChip(
              item: item,
              onTap: () {},
            ),
          ),
        ),
      );

      expect(find.byIcon(Icons.add_rounded), findsOneWidget);
      expect(find.text('沟通 (Gōutōng)'), findsOneWidget);
    });
  });
}
