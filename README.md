# Blue Glass Launcher — starter 0.1

A landscape-first Android launcher prototype using Kotlin + Jetpack Compose.

## Build on a tablet without a PC
1. Create a GitHub repository named `BlueGlassLauncher`.
2. Upload the contents of this folder, preserving folder paths.
3. Open the repository's Actions tab.
4. Run **Build Blue Glass APK** (or push to `main`).
5. Download the `BlueGlass-debug` artifact from the completed workflow.
6. Extract the ZIP and install `app-debug.apk` on your tablet.
7. In Android Settings, choose Apps > Default apps > Home app and select Blue Glass.

## Notes
- This is an early prototype: it has an app grid, search, basic dock, and Settings shortcut.
- App icons are placeholders (initial letters); icon rendering, widgets, Control Centre, and drag/drop are later milestones.
- The project uses Android Gradle Plugin 8.7.3, Gradle 8.9, Kotlin 2.0.21, and compile SDK 35.
- A debug APK is for testing, not Play Store release.
