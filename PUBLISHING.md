# Publishing QuickBox

Follow these steps to publish QuickBox to the JetBrains Marketplace:

## 1. Prepare for Release
1. Update `CHANGELOG.md` with the new version and release notes.
2. Update the `pluginVersion` property in `gradle.properties`.
3. Ensure the project builds successfully and passes all tests:
   ```bash
   ./gradlew buildPlugin
   ```

## 2. Generate a Plugin Artifact
Run the `buildPlugin` Gradle task:
```bash
./gradlew buildPlugin
```
This generates a ZIP file located in `build/distributions/`.

## 3. Upload to JetBrains Marketplace
1. Go to the [JetBrains Marketplace Hub](https://plugins.jetbrains.com/author/me).
2. Click **Upload plugin** and select the ZIP file generated in step 2.
3. Fill in any missing descriptions or tags.
4. Ensure your screenshots are uploaded properly in the marketplace UI.

## 4. Automation (GitHub Actions)
The repository contains a standard GitHub Action that can automatically publish to the marketplace. 
You must set your `PUBLISH_TOKEN` in the repository secrets for this to work upon creating a GitHub Release.
