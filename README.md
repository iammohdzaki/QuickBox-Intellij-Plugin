<div align="center">

<img src="src/main/resources/icons/quickBoxIcon.svg" width="128" height="128" alt="QuickBox Logo"/>

# QuickBox for IntelliJ

![Build](https://github.com/iammohdzaki/QuickBox-Intellij-Plugin/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/PLUGIN_ID.svg)](https://plugins.jetbrains.com/plugin/PLUGIN_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/PLUGIN_ID.svg)](https://plugins.jetbrains.com/plugin/PLUGIN_ID)

<br>

<!-- Plugin description -->
<p>QuickBox is an ultra-fast, visually stunning snippet and link manager built directly into your IntelliJ IDE using JetBrains Compose. Stop losing track of important commands, API keys, and reference documentation links. Automatically sync your most important code snippets to GitHub Gists.</p>
<!-- Plugin description end -->

<br>
<img src="images/quickbox.png" alt="QuickBox UI Screenshot" width="800"/>

</div>

<br>

## ✨ Features

- **🐙 GitHub Gist Integration**: Instantly save your local code snippets to remote GitHub Gists with a single click. Keep your code backed up and easily shareable!
- **Blazing Fast UI**: Built with JetBrains Compose Desktop for a fluid, highly animated, staggered grid experience.
- **Project & Global Scopes**: Save snippets to the current project only, or globally to access them across all your projects.
- **Advanced Filtering**: Quickly filter your view between All items, Gists, Local Snippets, and Links.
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
