import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class SearchInputWidget extends StatefulWidget {
  final ValueChanged<String> onChanged;
  final VoidCallback? onClear;

  const SearchInputWidget({
    super.key,
    required this.onChanged,
    this.onClear,
  });

  @override
  State<SearchInputWidget> createState() => _SearchInputWidgetState();
}

class _SearchInputWidgetState extends State<SearchInputWidget> {
  final TextEditingController _controller = TextEditingController();

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = AppTheme.of(context);

    return Container(
      height: 48,
      decoration: BoxDecoration(
        color: colors.card,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: colors.border,
          width: 1,
        ),
        boxShadow: colors.cardShadow,
      ),
      child: TextField(
        controller: _controller,
        onChanged: widget.onChanged,
        style: TextStyle(
          color: colors.textPrimary,
          fontSize: 14,
        ),
        cursorColor: colors.primaryDark,
        decoration: InputDecoration(
          isDense: true,
          contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 13),
          hintText: 'Tìm kiếm ngôn ngữ...',
          hintStyle: TextStyle(
            color: colors.textSecondary,
            fontSize: 14,
          ),
          prefixIcon: Icon(
            Icons.search,
            color: colors.textSecondary,
            size: 18,
          ),
          prefixIconConstraints: const BoxConstraints(
            minWidth: 40,
            minHeight: 18,
          ),
          suffixIcon: _controller.text.isNotEmpty
              ? GestureDetector(
                  onTap: () {
                    _controller.clear();
                    widget.onChanged('');
                    widget.onClear?.call();
                    setState(() {});
                  },
                  child: Icon(
                    Icons.close,
                    color: colors.textSecondary,
                    size: 18,
                  ),
                )
              : null,
          border: InputBorder.none,
        ),
      ),
    );
  }
}

