# Project status

## Current status

The project is an initial, buildable Android implementation of MinimalClock.
The settings activity and home-screen widget are implemented. No development
task is currently recorded as in progress. There is no Git repository metadata
in this project folder yet.

## Completed

- Single-module Kotlin Android project with Gradle Wrapper.
- Material 3 Compose settings screen and live clock preview.
- Text and background color selection with palette and custom RGB controls,
  adjustable background-opacity slider, font family and weight selection,
  corner-radius slider, and auto-size toggle.
- Optional high-contrast contour around the clock time, reflected in the live
  preview and home-screen widget.
- Seven selectable built-in font families, with four weight choices.
- Widget tap opens the settings activity.
- Localized date and weekday line with English/Hungarian language, three date
  formats, and adjustable text size; a one-shot midnight alarm keeps the
  displayed date current.
- Shared settings model and persistence with Android `SharedPreferences`.
- Resizable standard Android AppWidget using `RemoteViews` and `TextClock`.
- `HH:mm` display, adjustable-opacity rounded background, and measured automatic
  font sizing.
- Immediate refresh of existing widgets after settings changes.
- Handling for widget updates, widget resize, system time/time-zone changes,
  and boot completion.
- API-specific widget metadata and serif/monospace font-weight resources.
- The included wrapper build and debug APK generation have completed
  successfully in the original development environment. The APK is a build
  output and is not source-controlled.

## Work in progress

None recorded.

## Known issues and limitations

- Unit tests cover date formatting; widget interaction, launcher rendering,
  instrumentation, and UI tests are not covered yet.
- The widget has not been verified on a physical device or across launcher
  implementations; actual spacing and resize behavior can vary.
- The settings preview is a fixed-size approximation, and widget auto-sizing
  measures a sample string against reported minimum widget dimensions.
- Date and weekday text size can be adjusted from 12 to 24 sp; background
  opacity independently controls how much of the selected color is shown.
- API 26–27 do not provide all the serif/monospace font-weight variations
  represented in the settings UI.
- Font availability and weight rendering can vary by Android version and
  device; older Android versions may fall back to available typeface styles.
- No release signing or release distribution setup exists.
- A successful local build does not guarantee that another computer has the
  required SDK components installed; install SDK Platform 36 and Build-Tools
  36.0.0 and accept their licenses.

## Planned features

No product roadmap has been supplied. Possible follow-up work, not yet
committed as requirements:

- Add automated tests and validate widget placement/resizing on real devices
  and several launcher implementations.
- Improve the preview and test automatic sizing across widget aspect ratios.
- Review accessibility and localization.
- Define a release-signing and distribution process if the app is to be
  published.

## Recommended next steps

1. Create a private GitHub repository and publish the source with the Gradle
   Wrapper; keep local SDK files, caches, build outputs, credentials, and
   signing keys out of Git.
2. Clone it on the target computer, open the repository root in Android Studio,
   sync Gradle, and install SDK Platform 36 and Build-Tools 36.0.0 if prompted.
3. Build and run the debug app on an emulator or physical device, then add and
   resize the widget in that device's launcher.
4. Record device/launcher results and prioritize tests or additional behavior
   from observed needs rather than assuming a product roadmap.

## Context for a new Copilot chat

- Read `README.md` and `.github/copilot-instructions.md` before changing code.
- The project is one Android `:app` module, package `com.minimalclock`.
- `SettingsActivity.kt` is the Compose UI; `ClockPreferences.kt` models and
  persists settings; `ClockWidgetProvider.kt` updates the `RemoteViews`
  `TextClock` widget.
- Preferences use `SharedPreferences`; the widget uses framework APIs, not
  Compose. Preserve `updatePeriodMillis="0"` and the system time/time-zone/boot
  update handling.
- Build versions are declared in the Gradle files and wrapper. Current SDK
  requirements are compile/target 36, build-tools 36.0.0, and min SDK 26.
- Automated tests and real-device validation are not present in the current
  baseline. Do not claim either has been done unless it is verified later.
- No GitHub repository URL, release plan, or product roadmap is known yet.
