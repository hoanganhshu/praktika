import 'package:flutter/foundation.dart';
import '../models/native_language_model.dart';

class NativeLanguageViewModel extends ChangeNotifier {
  final List<NativeLanguageItem> _allLanguages = const [
    NativeLanguageItem(
      id: 'vi',
      title: 'Tiếng\nViệt',
      subtitle: 'Tiếng Việt',
      flagType: NativeFlagType.vietnam,
    ),
    NativeLanguageItem(
      id: 'en',
      title: 'English',
      subtitle: 'Tiếng Anh',
      flagType: NativeFlagType.uk,
    ),
    NativeLanguageItem(
      id: 'it',
      title: 'Italiano',
      subtitle: 'Tiếng Italy',
      flagType: NativeFlagType.italy,
    ),
    NativeLanguageItem(
      id: 'pt-br',
      title: 'Português',
      subtitle: 'Tiếng Bồ Đào Nha (Brazil)',
      flagType: NativeFlagType.brazil,
    ),
    NativeLanguageItem(
      id: 'pt-pt',
      title: 'Português',
      subtitle: 'Bồ Đào Nha',
      flagType: NativeFlagType.portugal,
    ),
    NativeLanguageItem(
      id: 'es',
      title: 'Español',
      subtitle: 'Tây Ban Nha',
      flagType: NativeFlagType.spain,
    ),
    NativeLanguageItem(
      id: 'fr',
      title: 'Français',
      subtitle: 'Tiếng Pháp',
      flagType: NativeFlagType.france,
    ),
    NativeLanguageItem(
      id: 'ja',
      title: '日本語',
      subtitle: 'Tiếng Nhật',
      flagType: NativeFlagType.japan,
    ),
  ];

  String? _selectedLanguageId = 'vi';
  String _searchQuery = '';

  String? get selectedLanguageId => _selectedLanguageId;
  String get searchQuery => _searchQuery;

  NativeLanguageItem? get selectedLanguage {
    if (_selectedLanguageId == null) return null;
    try {
      return _allLanguages.firstWhere((item) => item.id == _selectedLanguageId);
    } catch (_) {
      return null;
    }
  }

  bool get hasSelection => _selectedLanguageId != null;

  List<NativeLanguageItem> get filteredLanguages {
    if (_searchQuery.trim().isEmpty) {
      return _allLanguages;
    }
    final query = _searchQuery.toLowerCase().trim();
    return _allLanguages.where((item) {
      return item.title.toLowerCase().contains(query) ||
          item.subtitle.toLowerCase().contains(query) ||
          item.id.toLowerCase().contains(query);
    }).toList();
  }

  void selectLanguage(String id) {
    if (_selectedLanguageId != id) {
      _selectedLanguageId = id;
      notifyListeners();
    }
  }

  void updateSearch(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void clearSearch() {
    _searchQuery = '';
    notifyListeners();
  }
}
