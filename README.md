# Arez - made by ares.b

An original Android/Quest ADB tool: pair with Wireless Debugging (port + code), connect,
then use a floating overlay of sliders and shell tools.

## Build
1. Open this folder in Android Studio (Hedgehog or newer). It creates the Gradle wrapper and syncs.
2. Build > Build APK(s). Install with `adb install app/build/outputs/apk/debug/app-debug.apk`.

## Use
1. Headset: Settings > Developer > Wireless debugging ON, then "Pair device with pairing code".
2. In Arez: enter the pairing port + 6-digit code > Pair. Then enter the connect port from the
   Wireless debugging screen (or leave blank to auto-discover) > Connect.
3. Grant the overlay permission > Start overlay.

## Notes
- Prediction (ALVR-style): head ms, controller ms and prediction frames sliders. Each runs an editable command template (`{v}` = value). Defaults are placeholders - edit them to the commands your setup uses.
- Arm reach / long arms use the `debug.oculus.headlock*` properties; values need tuning on your device.
- Not compiled or tested by the author of this zip; if JitPack can't find libadb-android 3.1.1,
  check the repo's releases for the newest tag and update app/build.gradle.
