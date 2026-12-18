# Widget Hub

Normal Android app (not a launcher) that adds widgets to your home screen widget picker.
This is v0.1: the app shell and the widget framework. The three widgets are placeholders.

## What's in it

- 3 widget types in the picker: Small (2x2), Wide (4x2), Big (4x4), all resizable
- "Add to home screen" buttons in the app (pin widget)
- Config screen on add and on edit: theme (Dark, Light, AMOLED, Accent), accent colour,
  corner radius, background opacity, title on/off, live preview
- Default style for all widgets, plus a custom style per widget
- Refresh button on every widget, auto refresh every 30 min
- Tap a widget to open the app

## Build the APK (GitHub Actions)

1. Make a repo, upload everything in this folder (keep `.github/workflows/build.yml`).
2. Open the Actions tab, run "Build APK" (or just push).
3. Download the `widget-hub-apk` artifact, unzip, install `app-debug.apk`.

## Adding a real widget later

1. `Providers.kt`: add `class MyProvider : BaseProvider()`
2. `res/xml/widget_my_info.xml`: copy `widget_small_info.xml`, change size and description
3. `AndroidManifest.xml`: copy a `<receiver>` block, point it at the new class and xml
4. `WidgetTypes.kt`: add a `WidgetType(...)`. Its last argument returns a `Content(title, sub, footer)`.
   For a fully custom look, add a new layout and build the `RemoteViews` in `Render.build`.
