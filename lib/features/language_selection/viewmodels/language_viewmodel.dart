import 'package:flutter/foundation.dart';
import '../models/language_model.dart';

class LanguageViewModel extends ChangeNotifier {
  // 11 languages matching Stitch design reference layout (Row 4 has China, empty space, Thailand)
  final List<LanguageItem> _allLanguages = const [
    LanguageItem(
      id: 'en',
      title: 'English',
      subtitle: 'Tiếng Anh',
      flagType: FlagType.uk,
    ),
    LanguageItem(
      id: 'es',
      title: 'Español',
      subtitle: 'Tây Ban Nha',
      flagType: FlagType.spain,
    ),
    LanguageItem(
      id: 'ja',
      title: '日本語',
      subtitle: 'Tiếng Nhật',
      flagType: FlagType.japan,
    ),
    LanguageItem(
      id: 'fr',
      title: 'Français',
      subtitle: 'Tiếng Pháp',
      flagType: FlagType.france,
    ),
    LanguageItem(
      id: 'de',
      title: 'Deutsch',
      subtitle: 'Tiếng Đức',
      flagType: FlagType.germany,
    ),
    LanguageItem(
      id: 'ko',
      title: '한국어',
      subtitle: 'Tiếng Hàn',
      flagType: FlagType.southKorea,
    ),
    LanguageItem(
      id: 'it',
      title: 'Italiano',
      subtitle: 'Tiếng Ý',
      flagType: FlagType.italy,
    ),
    LanguageItem(
      id: 'pt-pt',
      title: 'Português',
      subtitle: 'Bồ Đào Nha',
      flagType: FlagType.portugal,
    ),
    LanguageItem(
      id: 'pt-br',
      title: 'Português',
      subtitle: 'Brazil',
      flagType: FlagType.brazil,
    ),
    LanguageItem(
      id: 'zh',
      title: '中文',
      subtitle: 'Tiếng Trung',
      flagType: FlagType.china,
    ),
    LanguageItem(
      id: 'placeholder',
      title: '',
      subtitle: '',
      flagType: FlagType.china,
      isEmptySlot: true,
    ),
    LanguageItem(
      id: 'th',
      title: 'ไทย',
      subtitle: 'Tiếng Thái',
      flagType: FlagType.thailand,
    ),
  ];

  // Selected language ID (defaults to 'th' to match Stitch reference screenshot)
  String? _selectedLanguageId = 'th';
  String _searchQuery = '';

  // Getters
  String? get selectedLanguageId => _selectedLanguageId;
  String get searchQuery => _searchQuery;

  LanguageItem? get selectedLanguage {
    if (_selectedLanguageId == null) return null;
    try {
      return _allLanguages.firstWhere((item) => item.id == _selectedLanguageId && !item.isEmptySlot);
    } catch (_) {
      return null;
    }
  }

  bool get hasSelection => _selectedLanguageId != null;

  List<LanguageItem> get filteredLanguages {
    if (_searchQuery.trim().isEmpty) {
      return _allLanguages;
    }
    final query = _searchQuery.toLowerCase().trim();
    return _allLanguages.where((item) {
      if (item.isEmptySlot) return false;
      return item.title.toLowerCase().contains(query) ||
          item.subtitle.toLowerCase().contains(query) ||
          item.id.toLowerCase().contains(query);
    }).toList();
  }

  // Actions
  void selectLanguage(String id) {
    if (id == 'placeholder') return;
    if (_selectedLanguageId != id) {
      _selectedLanguageId = id;
      notifyListeners();
    }
  }

  void updateSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void clearSearch() {
    _searchQuery = '';
    notifyListeners();
  }
}
