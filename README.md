# MinimalClock

MinimalClock is a native Android app that lets you configure a clean digital
clock for your home screen. The project includes a Material 3 settings screen
and a resizable Android AppWidget.

## Features

- Resizable home-screen clock widget with a 4-column by 2-row target size on
  Android 12 (API 31) and later; minimum dimensions are also declared for older
  Android versions.
- Local time displayed as `HH:mm`, centered in the widget.
- Tap the widget to open its settings.
- Background color opacity controlled by a slider from 0% (transparent) to
  100% (opaque); the default is fully transparent. Rounded corners are
  adjustable.
- Optional high-contrast contour around the clock time, chosen to contrast
  with the selected text color. It uses a centered, zero-offset soft halo with
  a 4 px radius for smaller clocks and 9 px for larger clocks, keeping the
  contour even around digits in both the settings preview and widget.
- Text and background color selection from a palette or a custom HSV color
  picker with a 2D saturation/brightness palette, hue slider, color swatch,
  and six-digit hex entry. Changes are applied only when confirmed.
- Seven built-in font families and light, regular, medium, or bold weight
  choices.
- A compact date and weekday below the clock, with English or Hungarian
  language, compact, full, or numeric formats, and adjustable 12–24 sp text.
- Automatic text sizing to the widget's available dimensions, or a fixed-size
  option.
- Settings preview that updates as preferences change.
- Saved settings and immediate refresh of already-added widgets when a setting
  changes.
- Time and time-zone change handling and a boot-completed refresh receiver.
- No continuously running service or periodic AppWidget polling.

## Technology

- Kotlin and Android Gradle Plugin
- Android Gradle Plugin 8.13.2, Kotlin plugins 2.2.21
- Gradle Wrapper 8.14.9
- Android compile SDK 36, build tools 36.0.0, target SDK 36, minimum SDK 26
- Jetpack Compose, Material 3, and Activity Compose 1.13.1 for settings
- Android `AppWidgetProvider`, `RemoteViews`, and `TextClock` for the widget
- Android `SharedPreferences` for local settings persistence

## Project structure

```text
.
├── .github/
│   └── copilot-instructions.md
├── .gitignore
├── PROJECT_STATUS.md
├── README.md
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/minimalclock/
│       │   ├── ClockPreferences.kt
│       │   ├── ClockWidgetProvider.kt
│       │   └── SettingsActivity.kt
│       └── res/
│           ├── layout/                 # RemoteViews widget layout
│           ├── drawable/               # Launcher icon foreground
│           ├── mipmap-anydpi*/         # Adaptive launcher icon
│           ├── values*/                # App strings, colors, and widget styles
│           └── xml*/                   # AppWidget provider metadata
├── gradle/wrapper/                     # Checked-in Gradle Wrapper
├── build.gradle.kts                    # Root plugin versions
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## Architecture and design

This is a deliberately small, single-module application; it does not currently
use a multi-layered architecture or dependency injection.

- `SettingsActivity.kt` hosts the Compose Material 3 settings UI and a live
  clock preview.
- `ClockPreferences.kt` defines the `ClockSettings` model, defaults, and
  persistence helpers. The same settings are read by the UI and widget.
- `ClockWidgetProvider.kt` handles AppWidget updates, size changes, and system
  time/time-zone/boot broadcasts, plus a one-shot local-midnight refresh for
  the date line. It creates a rounded background bitmap and chooses a
  predeclared `TextClock` view for the selected typeface.
- `app/src/main/res/layout/clock_widget.xml` uses standard `RemoteViews`
  components. `TextClock` keeps time current without a running service or
  `updatePeriodMillis` polling.
- API-qualified resources provide 4×2 target-cell metadata on API 31+ and
  variable font weights for serif/monospace typefaces on API 28+.

## Development requirements

- Android Studio with support for Android Gradle Plugin 8.13.2 and Android
  SDK 36.
- JDK 17–24. The Gradle Wrapper is included; use Android Studio's configured
  JDK or set `JAVA_HOME`.
- Android SDK Platform 36 and Android SDK Build-Tools 36.0.0, with their
  licenses accepted.
- Internet access for the first Gradle sync/build to download Gradle and
  project dependencies.
- For device installation, Android Platform Tools (`adb`) and a device with
  USB debugging enabled, or Android Studio's Run/device workflow.

The wrapper distribution is pinned in
`gradle/wrapper/gradle-wrapper.properties`; do not rely on a separately
installed Gradle version.

## Open, build, and run

1. Clone the repository and open its root directory in Android Studio.
2. Allow Gradle sync to finish. Install SDK Platform 36 and Build-Tools 36.0.0
   if Android Studio prompts for them.
3. Build the debug APK from a terminal at the project root:

   ```shell
   # macOS / Linux
   ./gradlew :app:assembleDebug

   # Windows Command Prompt
   gradlew.bat :app:assembleDebug
   ```

   The APK is written to
   `app/build/outputs/apk/debug/app-debug.apk`.
4. In Android Studio, select the `app` run configuration and launch it on an
   emulator or connected device to open the settings activity.
5. To add the widget, long-press an empty area of the home screen, open the
   launcher's Widgets picker, find **MinimalClock**, and place/resize it.

## Install on a physical Android device

Enable Developer options and USB debugging on the device, connect it to the
computer, and authorize the computer when prompted. With Android Platform Tools
installed, run this from the project root:

```shell
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The debug APK is signed with the local debug key. If the installed
**MinimalClock** app was signed with a different key, Android will reject an
in-place update; uninstalling first removes the app's saved settings and
widgets.

Open **MinimalClock** from the app launcher to configure it, then add its widget
from the launcher's Widgets picker. Android Studio's Run action can also build,
install, and launch the app on a selected physical device.

## Known limitations

- The home-screen widget has not been validated against a physical launcher in
  this project environment; launcher spacing and resize behavior may differ by
  device.
- Automatic sizing uses a measured sample time (`88:88`) and the widget's
  reported minimum dimensions. The settings preview is a fixed-height
  approximation, not an exact rendering of every launcher size.
- The fixed-size option uses 56 sp. Text appearance and font availability can
  vary by Android version and device.
- The widget contour is a soft text halo rather than a crisp stroke, using the
  shadow rendering available to the standard `RemoteViews` `TextClock`.
- On Android versions before API 28, some font-weight choices are not
  independently representable; the view resources fall back to platform
  typeface styles.
- A 4×2 target cell size is advertised only on API 31+; older launchers use the
  declared minimum dimensions and determine the grid placement themselves.
- Unit tests cover English and Hungarian date formatting. Widget interaction,
  launcher rendering, instrumentation, and UI tests are not yet covered.
- No release build/signing configuration is included.

## Future development

These are suggestions, not implemented features:

- Add widget and settings UI tests, plus validation on multiple Android
  versions and launcher implementations.
- Evaluate whether to add release signing and a documented release workflow.
- Review accessibility, localization, and larger-font behavior on real
  devices.
- Revisit storage or architecture only if the settings model grows beyond the
  current small set of preferences.
