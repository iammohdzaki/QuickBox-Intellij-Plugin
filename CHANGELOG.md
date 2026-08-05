<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# QuickBox Changelog

## [Unreleased]

## [1.0.3] - 2026-08-05

### Fixed

- Fixed a `java.lang.ExceptionInInitializerError` caused by incorrect Skiko runtime extraction in the IDE by migrating from the standalone Jewel theme to `intellij.platform.jewel.ideLafBridge`.
- Fixed the plugin being marked as unsupported on Android Studio by providing a `config-file` for the optional `com.intellij.modules.compose` dependency, satisfying JetBrains Marketplace checks.

## [1.0.2] - 2026-08-05

### Added

- Added support for other IntelliJ IDEs.

## [1.0.1] - 2026-08-05

### Added

- Auto-sync Gists on startup and add a "Syncing..." loading state to the button.
- Add "Open" buttons to Link cards and rename "Gist" to "Open" on Snippet cards.

### Fixed

- Authenticate raw Gist fetches to prevent rate-limit failures.
- Fix failing UI tests related to TypeFilter.

## [1.0.0] - 2026-08-04

### Added

- Initial release of QuickBox!
- Beautiful, fully-animated Compose Desktop floating window.
- Store snippets and links at either a Project-level or Global scope.
- JetBrains native syntax highlighting for code snippets.
- Interactive hover effects and card filtering (Recent, Oldest, A-Z).
- "Add to QuickBox" Editor Right-Click Context menu action.
- "Open QuickBox" Tool Menu action with `Ctrl+Shift+Space` keyboard shortcut.

[Unreleased]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.3...HEAD
[1.0.3]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.2...v1.0.3
[1.0.2]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.1...v1.0.2
[1.0.1]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/commits/v1.0.0
