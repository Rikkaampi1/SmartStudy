# Changelog

All notable changes to SmartStudy will be documented in this file.

The format is based on Keep a Changelog, and the project follows Semantic Versioning.

## [Unreleased]

### Planned

- Room database integration.
- Task repository abstraction.
- Persistent task storage.
- Task creation, editing, and deletion.

## [0.1.0-alpha] - 2026-12-21

### Added

- Initial native Android application.
- Jetpack Compose application shell.
- Daily study dashboard.
- Demonstration study tasks.
- Interactive task completion tracking.
- Reactive progress indicators.
- StudyTask data model.
- TodayUiState presentation model.
- TodayViewModel with StateFlow.
- Navigation between Today, Projects, Assistant, and Analytics.
- Centralized dark color scheme and design system.
- Six unit tests for TodayUiState.
- Eight unit tests for TodayViewModel.
- Initial project documentation.

### Changed

- Separated presentation and state management.
- Extracted navigation into dedicated components.
- Organized Kotlin source files according to package declarations.
- Improved repository ignore rules.

### Removed

- Tracked IDE configuration files from the current source tree.

### Verified

- Debug build.
- Unit tests.
- Android Lint.
- Manual testing on a physical Android device.
- State preservation during device rotation.
- Navigation and task completion behavior.

### Known Limitations

- Demonstration data only.
- No persistent task storage.
- No scheduling engine.
- No AI integration.
- No external calendar synchronization.
- Projects, Assistant, and Analytics are placeholder screens.