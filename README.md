<div align="center">

<img src="src/main/resources/icons/quickBoxIcon.svg" width="128" height="128" alt="QuickBox Logo"/>

# QuickBox for IntelliJ

![Build](https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/PLUGIN_ID.svg)](https://plugins.jetbrains.com/plugin/PLUGIN_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/PLUGIN_ID.svg)](https://plugins.jetbrains.com/plugin/PLUGIN_ID)

<br>

<!-- Plugin description -->
<p>QuickBox is an ultra-fast, visually stunning snippet and link manager built directly into your IntelliJ IDE using JetBrains Compose. Stop losing track of important commands, API keys, and reference documentation links.</p>
<!-- Plugin description end -->

</div>

<br>

## ✨ Features

- **Blazing Fast UI**: Built with JetBrains Compose Desktop for a fluid, highly animated experience.
- **Project & Global Scopes**: Save snippets to the current project only, or globally to access them across all your projects.
- **Native Syntax Highlighting**: Snippets are beautifully highlighted using your current IDE color scheme.
- **One-Click Copy & Edit**: Hover over any card to instantly copy its contents or edit it inline.
- **Context Menu Integration**: Highlight any code in your editor, right-click, and select "Add to QuickBox".
- **Keyboard Shortcut**: Press `Ctrl+Shift+Space` to instantly summon your QuickBox.

## 🚀 Installation

- **Using IDE built-in plugin system:**
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "QuickBox"</kbd> > <kbd>Install Plugin</kbd>

- **Manually:**
  Download the [latest release](https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/releases) and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

## 🛠️ Development Setup

Clone the repository and run the plugin directly from Gradle:
```bash
./gradlew runIde
```

To build the distributable zip file:
```bash
./gradlew buildPlugin
```

## 🤝 Contributing

See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for community guidelines. Pull requests are welcome!

## 📄 License
MIT License. See [LICENSE](LICENSE) for details.
