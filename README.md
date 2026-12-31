# Sleek Launcher Minimal v8.0.0
Full UI redo: Kitsune Sleek dark glass, Poppins Regular, floating glass dock, glance card, search pill (toggleable). Installs over v7.3.2, settings kept.

# Sleek Launcher Minimal v7.3.0 (Dec 30, 2026 overnight audit)
Research: RESEARCH.md (Niagara/Nova/Smart/Lawnchair/Kvaesitso/Olauncher/Ratio/Total/Hyperion/Microsoft).
Fixes: hold-home double-fire guard + layout/drawer quick chips in menu; app menu regrouped 14->11 rows (split/info/force-stop/uninstall last, state labels); settings scroll preserved, dead ? removed, jump menu; A-Z wave rail in grid-glass too + nearest-letter jump; search initials/original/package + empty state; minute clock tick; wallpaper-visible toggle (picker was dead); notifications gesture; system-app uninstall routes to App info; safe grid initials.
Installs over v7.2.0 (same package/cert, 720->730). 
# Sleek Launcher Minimal v5.0.0

By Cali. Vibe coded with Muse.


Package com.sleeklauncher.minimal (fresh identity, installs alongside Sleek Reborn Glow; pick Sleek Launcher as default home)
Original code/art, Mango/Nuage-inspired minimal patterns only.
Features: editable home elements (assign app, label, size, shape, color, opacity, move), drawer search + folder filters + long-press folder/add-to-home, presets Minimal/Chill/Grid/Text-only, settings tabs Layout/Look/Sounds/Chill/Wallpapers/About, grid/icon/label sizing, fonts, icon style, notification dot/badge/none, charging indicator+sound, screen sounds, live animated background, 8 original generated gradient wallpapers (Cali, CC0, applied via WallpaperManager).
Bug fixes vs sleek-reborn-glow v0.5.0: fresh package avoids stuck-update/old-UI issue; no INTERNET permission; app list excludes self; launch failures toast instead of crash; receiver unregistered on destroy; settings persist; element edits persist; drawer search filters live; back returns home.
Testing checklist: default-home+reboot, swipe drawer, search/folders, element edit all controls, presets persist, charging, wallpaper, battery with live bg off, Android 8-14, gesture/button nav, small/large screens.
QA: build.sh apksigner verify v2/v3 true, aapt2 badging package/version checked. Untested on Pixel.

## v2.0.0 Mango/Niagara-inspired redesign
Wallpaper-visible home, favorites text list / icon grid / mosaic toggle, bottom ● button (tap drawer, long-press settings), alphabet scrubber drawer with categories + search + auto-open option, frosted glass, scribble canvas assignable to app, folders, long-press customize (rename/color/hide/favorite/folder), swipe up drawer / down notifications placeholder, themes/presets, organized settings. Original code/art, Phantom Violet.
QA: apksigner v2/v3 verified, versionCode 200 installs over v1 (same package/signing). Untested on Pixel.

## v3.0.0 Mango/Niagara-pattern replacement
Onboarding (theme/favorites/gestures), wallpaper-visible home with widget-stack strip, favorites list/grid/mosaic/physics-pile/pie-wheel modes, bottom Apps pill, continuous drawer with categories/search/auto-open/A-Z wave rail + big-letter toast + Launcher Settings at end, pop-up folder on long-press favorite, edit-favorites screen, widget stack screen, expanded settings (appearance/notifications/gestures/themes/fonts), scribble gesture writing: draw I/T/O/L/U to open matching app, or draw any shape + Assign app to save custom gesture signature and Recognize+open to launch it. Original code/art, Phantom Violet. Untested on Pixel.

## v3.1.0 Gesture drawing / Scribble customization
Researched Mango Scribble: sketchpad widget, draw letter to find/open app, custom drawing shortcuts for apps/websites/system actions. Implemented original: gesture toggle on home/settings/home-menu, open-on-recognize auto after stroke (900ms multi-stroke delay) or manual Recognize, stroke color/width, canvas position top/middle/bottom, canvas height, opacity, recognition sensitivity strict/normal/loose, A-Z template letter recognition, letter->app mapping A-Z (tap assign, long-press clear, unmapped=first matching app), multiple custom drawn gestures assign/edit app/redraw/delete, Mango-style home menu customize home+shortcuts. Installs over v3.0.0.

## v5.0.0 Mad pristine (all minimalist launchers)
Research notes: RESEARCH.md. Polished spacing/typography, fade/slide transitions, drawer Frequent/Recent + expanded categories, focus mindful pause, settings reorganized. Gesture drawing + home menu retained. Installs over v3.1.0.

## Setup / build

Credit: Cali.

Requirements: JDK 17+, `zip`, and the Android SDK with platform
`android-34` and build-tools `34.0.0`. Point the scripts at your SDK with
`ANDROID_HOME` (or `ANDROID_SDK_ROOT`); `JAVA_HOME` is optional if `javac`
is on your `PATH`.

```sh
export ANDROID_HOME="$HOME/Android/Sdk"   # adjust to your SDK location
./setup.sh --check   # verify JDK + Android SDK only
./setup.sh           # verify, then build via build.sh / Gradle if present
```

If the executable bit was not preserved when this repo was pushed/uploaded,
run `chmod +x setup.sh build.sh` first, or invoke them as `bash setup.sh`.

The build is debug-signed with a locally generated debug keystore
(`debug.keystore`, git-ignored — never commit a real signing key). The
resulting APK is written under `build/` (or
`app/build/outputs/apk/debug/` for the manual/Gradle layout).
