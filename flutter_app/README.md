# Meliya Flutter migration

This directory is the Flutter replacement for the existing Jetpack Compose UI in `../android`.
The Compose application remains the visual and behavioral reference until every screen has
passed side-by-side review.

## Implemented

- Shared dark Meliya theme copied from the Android design tokens.
- Fixed Leo and Stella tutor selection using the original artwork.
- Persistent tutor selection and one-time onboarding behavior.
- Four-tab application shell and the first lesson-roadmap port.

## Validation

```powershell
flutter pub get
flutter analyze
flutter test
flutter run
```

The existing C/C++ avatar engine will be connected through a Flutter platform plugin; it is
not being rewritten in Dart.
