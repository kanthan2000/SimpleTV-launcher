# SimpleTV Launcher

A lightweight Android TV home screen with shortcuts to installed YouTube and JioHotstar apps.

## Build

Open this project in Android Studio and build the `app` debug variant, or run:

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

This is a debug build signed with Android's debug key, intended for personal sideloading. The project uses min SDK 23 (Android 6.0) and is designed for Android TV 8–11. Verify the target TV's firmware and available app versions on the device.

## Install with ADB

1. On the TV, enable Developer options and USB debugging (or network debugging, if the firmware offers it).
2. Connect the TV to the computer with USB. For network ADB, connect to the TV's IP address using the pairing/connection steps shown by its Android version.
3. From this project directory, confirm the TV is listed and install the APK:

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

4. On the TV, open **Settings → Apps → Default apps → Home app** (wording varies) and select **SimpleTV Launcher**. Press Home to check the result.

To remove the app later, run `adb uninstall com.kanthan.tvlauncher`. Keep the manufacturer's launcher installed and enabled.

## Select as the Home app

The launcher registers Android's `MAIN` + `HOME` intent and remains available in the app drawer through `MAIN` + `LAUNCHER`. Install it, then use the TV's system settings to choose **SimpleTV Launcher** as the Home app/default launcher. The settings path varies by Android version and manufacturer; it is commonly under **Settings → Apps → Default apps → Home app**. If Android shows a chooser when pressing Home, select SimpleTV Launcher and choose **Always**.

The app does not disable, remove, or modify Xiaomi's original launcher. If the TV offers no Home-app setting or chooser, its firmware may restrict third-party HOME handlers. Keep the stock launcher available so it can be selected again in system settings.

## Boot and standby

Android normally routes Home to the selected HOME handler. This intent filter does not guarantee that a particular Xiaomi firmware starts a third-party launcher after power-on, restores it after standby, or keeps it in front of its own TV/patch-wall interface. Behavior varies by model and firmware. After selecting the default, verify the Home button, a standby/wake cycle, and a full reboot on the TV. If the stock screen returns, restore SimpleTV Launcher through the TV's default Home-app setting if available. No boot receiver, root access, or system-package changes are used.

## Current device verification

The debug build, HOME registration, default app selection, Home button, D-pad navigation, YouTube launch, and missing-JioHotstar state are verified on an Android emulator. The emulator is a Pixel phone image, not an Android TV image. Xiaomi TV selection, app availability, reboot, and standby behavior still need to be checked on the target TV.

## Compatibility checklist

- [ ] Install on the target Xiaomi TV with ADB; confirm the TV accepts the APK and reports no parse/install error.
- [ ] Open the app and check card sizing, readable text, and focus visibility on the TV's resolution.
- [ ] Navigate with the physical remote: YouTube should be focused initially; Left/Right should switch cards; Up/Down should keep focus on the cards; OK should open the focused installed app.
- [ ] Confirm installed YouTube and JioHotstar show their device-provided names and icons and open successfully.
- [ ] If either app is missing, confirm its card says **Not installed** and OK shows a helpful message without closing the launcher.
- [ ] Select SimpleTV Launcher as Home, press the remote's Home button, and verify Android returns to it.
- [ ] Test standby/wake and a full TV reboot. Record whether the TV returns to SimpleTV Launcher or Xiaomi's screen; restore the preferred Home app in system settings if needed.
- [ ] Confirm the original Xiaomi launcher remains installed and can be selected again.
