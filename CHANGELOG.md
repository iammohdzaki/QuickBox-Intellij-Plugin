<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# QuickBox Changelog

## [Unreleased]

## [1.0.4] - 2026-08-06

### Changed

- Rolled back to stable 1.0.1 codebase structure as 1.0.4 release.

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

[Unreleased]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.4...HEAD
[1.0.4]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.1...v1.0.4
[1.0.1]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/commits/v1.0.0
