# Copilot instructions for MinimalClock

## Read project context first

Before proposing or making a change, read `README.md` and `PROJECT_STATUS.md`,
then inspect the relevant Kotlin files, resources, and manifest. Treat source
and resource declarations as authoritative if documentation and implementation
ever disagree; update the documentation when behavior changes.

## Project scope and architecture

- This is a single-module native Android app in Kotlin. Keep changes focused
  and consistent with the existing small architecture; do not introduce extra
  layers, frameworks, or dependencies without a concrete need.
- `SettingsActivity.kt` owns the Compose Material 3 settings screen and
  preview.
- `ClockPreferences.kt` owns the `ClockSettings` data model, defaults, and
  `SharedPreferences` read/write helpers.
- `ClockWidgetProvider.kt` owns AppWidget rendering and time, time-zone, boot,
  and widget-size update handling.
- `app/src/main/res/layout/clock_widget.xml` and
  `app/src/main/res/xml*/clock_widget_info.xml` define the `RemoteViews` widget
  and its API-specific provider metadata.

## Conventions

- Use Kotlin, official Kotlin formatting, descriptive names, and the existing
  package `com.minimalclock`.
- Keep Android resource names lowercase with underscores and place resources
  in the existing type/qualifier directories.
- Keep UI state and Compose UI in the existing settings screen; keep widget
  operations in the provider and persistence in the settings model/helper.
- Prefer existing Android, Compose, and Material 3 APIs/dependencies. Avoid
  adding a dependency for functionality available in the current stack.
- Keep the app's minimum SDK at API 26 unless a requested and documented
  requirement justifies changing it.

## Important implementation details

- The widget uses standard `AppWidgetProvider`/`RemoteViews` with predeclared
  `TextClock` views. Do not replace these with arbitrary custom views that
  cannot be rendered by `RemoteViews`.
- `TextClock` displays `HH:mm` and updates time itself. Keep
  `updatePeriodMillis` at zero; do not add a continuously running service or
  minute-by-minute AppWidget polling.
- The widget's 4×2 target-cell attributes belong in `res/xml-v31`; keep the
  base `res/xml` metadata compatible with API 26.
- Serif and monospace weight metadata is API-qualified in `values-v28`.
  Account for the fallback behavior on API 26–27 when changing typefaces.
- The manifest declares the time, time-zone, boot, and AppWidget update
  actions, plus `RECEIVE_BOOT_COMPLETED`. Preserve the system update paths.
- `ClockSettings` is shared by the settings UI and widget. When adding or
  changing a preference, update its default, load/save handling, UI control,
  preview if applicable, and widget rendering as one coherent change.
- Settings changes save preferences and call `ClockWidgetProvider.refreshAll`.
  Preserve that immediate widget-refresh behavior.
- `local.properties`, SDK paths, Gradle/IDE caches, build outputs, credentials,
  and signing material are local-only and must not be committed.
- The current project has no test sources. Add focused tests when introducing
  behavior that can be tested reliably; at minimum run the relevant Gradle
  build and lint tasks for code/resource changes.

## Extending the application

For a new setting, first trace the full flow from `ClockSettings` through
`SettingsActivity` to `ClockWidgetProvider` and the relevant XML resources.
Keep the preview representative, persist the value using the existing
preferences helper, and refresh widgets after saving. For widget changes,
consider `RemoteViews` restrictions, API-qualified resources, resizing, and
the system's time-change delivery before editing the manifest or provider.

## Preserve existing behavior

Do not silently remove or alter the `HH:mm` display, default white/light
sans-serif styling, transparent default background, resizable widget, automatic
sizing, saved settings, immediate refresh, time/time-zone correction, or boot
refresh. Do not add a service or periodic widget polling unless the product
requirements change and the battery impact is justified. Keep the launcher
activity and app-widget metadata intact.
