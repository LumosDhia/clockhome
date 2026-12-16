---
name: clockhome
description: Build, install and customize the Clockhome Android app (a fullscreen clock home screen with a looping video wallpaper) on any Android phone. Use when the user wants to install Clock on their phone, set it as the home screen, change the wallpaper video, fix build errors, or adapt it to a different phone, screen size or Android version.
---

# Clockhome: install on any Android phone

Clockhome is a tiny Android app (no Gradle, no Android Studio) in package `dev.clockhome`. It shows a clock over a looping video (`res/raw/wall.mp4`) and registers as a HOME launcher. Requirements on the phone: Android 11 or newer (minSdk 30), any screen size or brand.

## 1. Check the phone

1. Ask the user for the phone's Android version if unknown (Settings > About phone). Below Android 11 the app will not install; say so and stop.
2. Enable Developer options: Settings > About phone > tap "Build number" 7 times.
3. Enable USB debugging (Developer options). Some brands (Xiaomi, Oppo, Vivo, Realme) also need "Install via USB" or "USB debugging (Security settings)".
4. Plug in by USB, accept the "Allow USB debugging" prompt, then run `adb devices`. The phone must show as `device`. If `unauthorized`, re-accept the prompt. If empty, try another cable or USB mode "File transfer".
5. Wireless alternative (Android 11+): Developer options > Wireless debugging > Pair device with pairing code, then `adb pair <ip:port>` and `adb connect <ip:port>`.

## 2. Install

Fastest path, prebuilt APK: `adb install -r out/clockhome.apk` (run from the project root). If `out/clockhome.apk` is missing or the user changed anything, build first (step 3).

If the phone has several devices attached, use `adb -s <serial> install -r out/clockhome.apk`.

Install error hints:
- `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: another build signed with a different key exists. Run `adb uninstall dev.clockhome`, then install again.
- `INSTALL_FAILED_USER_RESTRICTED` (Xiaomi, Oppo): enable "Install via USB" in Developer options.
- `INSTALL_FAILED_OLDER_SDK`: phone is below Android 11.

## 3. Build from source

`build.sh` needs a JDK 17, the Android SDK build-tools 35.0.0 and platform android-35. It hardcodes `JAVA_HOME=$HOME/.jdks/jdk-17.0.20.1+1` and `SDK=$HOME/Android/Sdk`. On another machine, edit those two lines to match, or install the pieces:
- JDK 17 (any vendor).
- `sdkmanager "build-tools;35.0.0" "platforms;android-35"` (command line tools from developer.android.com/studio).
- `adb` from platform-tools.

Then run `./build.sh`. Output is `out/clockhome.apk`, signed with the bundled `debug.keystore` (password `android`). Anyone sharing the APK can reuse it; it is a debug key, not for the Play Store.

## 4. Make it the home screen

After install, press the Home button. Android asks which launcher to use: pick "Clock" and "Always". If no prompt appears: Settings > Apps > Default apps > Home app > Clock (path varies by brand; search "Home app" in Settings). To go back, pick the old launcher in the same place, or `adb uninstall dev.clockhome`.

Quick launch test without changing the default: `adb shell am start -n dev.clockhome/.MainActivity`.

## 5. Customize

- Wallpaper video: replace `res/raw/wall.mp4`, then rebuild. Use H.264 MP4, no audio needed, portrait, about 720x1600 (current file is 720x1606, 15 s). Convert any clip with: `ffmpeg -i in.mp4 -vf "scale=720:1600:force_original_aspect_ratio=increase,crop=720:1600" -an -c:v libx264 -crf 26 -pix_fmt yuv420p res/raw/wall.mp4`. Keep it small (a few MB); `build.sh` stores it uncompressed (`-0 mp4`).
- Clock layout, colors and the dark gradient shade: `src/dev/clockhome/MainActivity.java` (all UI is built in code, no XML layouts).
- App label: `android:label` in `AndroidManifest.xml`.
- Orientation is locked to portrait in the manifest (`screenOrientation`). Remove it for landscape or tablets.
- Different phone shapes: the video fills the screen via SurfaceView. If it looks stretched or cropped on a very different aspect ratio (tablet, foldable), re-encode the video to that aspect ratio using the ffmpeg command with matching width and height.

## 6. Troubleshooting

- Black screen, no video: the video codec is unsupported. Re-encode with the ffmpeg command above (H.264 baseline/main, yuv420p).
- Screen turns off: the app sets keep-screen-on only while visible; check the phone's battery saver and "Keep screen on while charging" in Developer options.
- Brand launchers (MIUI, One UI, ColorOS) may kill or reset the default home app after a reboot: lock the app in recents and allow autostart/unrestricted battery for Clock.
- Build fails on `aapt2` or `d8` not found: build-tools version mismatch; install 35.0.0 or edit `BT=` in `build.sh`.

Always confirm the phone model and Android version with the user before suggesting brand-specific steps, and never run `adb uninstall`, `adb shell pm clear`, or change the default launcher on their phone without asking first.
