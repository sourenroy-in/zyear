# zyear

An offline Android wallpaper that shows your time as a grid of symbols: past, today and still to come.

> **Status:** test build. It compiles, but it has not been fully tested on devices and is not ready for Google Play.

## Features

- **Calendars:** year, month, goal, life event and life in weeks
- **Themes:** 25 presets, including Default
- **Backdrops:** solid colour, gradient or your own photo with dimming
- **Symbols:** 10 shapes, filled or hollow, custom colours (picker, HEX, RGB) and optional emoji
- **Text:** heading, progress stats, daily quote, fonts, alignment and styles
- **App appearance:** system, dark or light, with six accent colours
- **Wallpaper:** lock screen, home screen or both, plus an optional live wallpaper
- **Reset:** theme, all settings, or the phone's default wallpaper

## Requirements

Android 7.0 (API 24) or newer.

## Install

1. Download the APK.
2. Open it and allow installation from that source.
3. Open zyear, choose your design and tap **Set wallpaper**.

If daily updates stop, set zyear's battery usage to **Unrestricted**.

## Uninstalling

Android gives apps no chance to clean up while being removed.

- **Standard wallpaper:** tap **Settings → Restore default phone wallpaper** before uninstalling.
- **Live wallpaper:** Android removes it when you uninstall the app. Lock screen support varies by phone.

Restoring gives you the system default, not your earlier wallpaper.

## Privacy

zyear has no internet permission, ads or analytics. Settings and your chosen photo stay in the app's private storage, and Android backup is turned off. The wallpaper itself is visible to anyone who can see your screen.

| Permission | Purpose |
|---|---|
| `SET_WALLPAPER` | Set the wallpaper |
| `RECEIVE_BOOT_COMPLETED` | Resume daily updates after a restart |
| `USE_EXACT_ALARM` | Update just after midnight |
| `SCHEDULE_EXACT_ALARM` (Android 12 only) | Same, on Android 12 |

## Build from source

The app is plain Java with no third-party libraries. These steps are for Ubuntu 24.04.

```bash
sudo apt-get install default-jdk-headless aapt zipalign apksigner \
  dalvik-exchange android-sdk-platform-23

J=/usr/lib/android-sdk/platforms/android-23/android.jar
mkdir -p build/gen build/classes

aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I $J
javac -source 8 -target 8 -bootclasspath $J -d build/classes \
  src/app/zyear/*.java $(find build/gen -name R.java)
dalvik-exchange --dex --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -F build/unsigned.apk
(cd build && aapt add unsigned.apk classes.dex)
zipalign -f -p 4 build/unsigned.apk build/aligned.apk

# Create your key once and keep it safe, outside the repository
keytool -genkeypair -keystore ~/zyear.jks -alias zyear -keyalg RSA -validity 9000
apksigner sign --ks ~/zyear.jks --out build/zyear.apk build/aligned.apk
```

Never commit signing keys or passwords. Add `build/`, `*.jks` and `*.ks` to `.gitignore`.

## Project layout

```
AndroidManifest.xml
assets/quotes.tsv     offline quotes
res/                  icons and styles
src/app/zyear/
  Main.java           app screen
  Wall.java           wallpaper drawing and scheduling
  LiveWall.java       live wallpaper service
  Preview.java        live preview
  Picker.java         colour picker
  Quotes.java         daily quote
  Refresh.java        midnight and restart updates
```

## Before a Google Play release

- Target API 36 or newer (currently 34)
- Review the exact alarm permissions
- Move to a Gradle build with a signed App Bundle
- Add a privacy policy and test on real devices

## Credits

Quotes are a filtered selection from [JamesFT/Database-Quotes-JSON](https://github.com/JamesFT/Database-Quotes-JSON). No licence file was found in that repository, and the attributions have not been verified.
