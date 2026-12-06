Dave Williams, DitroniX 2019-2026 (ditronix.net)
WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

Example code for demonstrating and testing the WREN C5 over Bluetooth.

Remember!
- Set the BOARD to Use ESP32C5 Dev Module (or similar).
- You can also set the BAUD rate up to 921600 to speed up flashing.
- The SDK does NOT need external power to flash.  It will take Power from the USB 5V.
- The Serial Monitor is configured for BAUD 115200

The purpose of this test code is to cycle through the various main functions of the board during board bring-up.

This test code is OPEN SOURCE and formatted for easier viewing.  You may use or modify it for bench testing.
It is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.

For board configuration, see:

* github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Arduino-IDE
* github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/PlatformIO-ESP32%E2%80%90C5
* github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Home-Assistant-and-ESPHome
* github.com/DitroniX/Home-Assistant-Dev

Further information, details and examples can be found on our website or github.com/DitroniX

* ditronix.net
* github.com/DitroniX
* github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation
* github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki
* github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/FAQ
* hackster.io/DitroniX/
* hackster.io/DitroniX/wren-esp32-c5-recliner-linear-motor-controller-iot-rs485-e2b397

# WREN C5 BLE Demo for Android

A native Android 13+ bench app for the WREN C5 BLE firmware. The app uses direct Bluetooth and requires no Google Play services, Home Assistant or network connection at runtime.

[![WREN C5 BLE Demo Android screenshot gallery](../Images/WREN%20Android%20app%20gallery.png)](../Images/WREN%20Android%20app%20gallery.png)

## What to edit

| File | Changes to make there |
| --- | --- |
| [MainActivity.java](app/src/main/java/net/ditronix/wrenbench/MainActivity.java) | The screen is built in buildScreen and live states are displayed by render. The BLE callbacks handle scanning, pairing and live updates. The UUIDs and command values at the top must match the board firmware. |
| [AndroidManifest.xml](app/src/main/AndroidManifest.xml) | Launcher name, activity, and Nearby devices permissions. |
| [wren_logo.png](app/src/main/assets/wren_logo.png) | Image shown at the top of the screen. |
| [app/build.gradle](app/build.gradle) | Android SDK levels, package ID, versionCode and versionName. Keep the package ID for an in-place update. |

## Download the Android app

The [signed APK](WREN%20C5%20BLE%20Demo.apk) installs WREN C5 BLE Demo v1.2612.6 (build 29) on Android 13 or later.

## Build a test APK

1. Open the WREN C5 BLE Demo Android directory in Android Studio. In SDK Manager, install **Android SDK Platform 36**. Install **Android SDK Platform-Tools** if you want to deploy using ADB.
2. Use **JDK 17** for Gradle. The project uses **Android Gradle Plugin 8.10.1** and **Gradle 8.11.1**. The project has no Gradle wrapper, so select a local Gradle 8.11.1 distribution if Android Studio asks for one. Sync the project and let it resolve the build dependencies.
3. Build the debug APK in Android Studio or run this from the project root with Gradle 8.11.1 on your PATH:

   ```sh
   gradle :app:assembleDebug
   ```

   The output is **app/build/outputs/apk/debug/app-debug.apk**. Platform 36 is the compile SDK. The phone itself needs **Android 13 or later** because the minimum SDK is 33.

See [Android Gradle Plugin 8.10 compatibility](https://developer.android.com/build/releases/agp-8-10-0-release-notes) and [Android command line builds](https://developer.android.com/build/building-cmdline).

## Install and test on the phone

- **Open an APK on the phone.** Download or copy the APK to the phone and open it. If Android prompts, allow installs from the browser or file manager that opened it. Developer options and USB debugging are unnecessary for this route.
- **Deploy from Android Studio or ADB.** Enable Developer options and USB debugging on the phone, connect with a data cable and approve the computer when prompted. Select the device and click Run in Android Studio, or run the commands below. On Windows, install the phone maker’s USB driver if the device is missing from the list.

   ```sh
   adb devices
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

- **Use a real phone for Bluetooth tests.** Turn on Bluetooth, allow Nearby devices, and pair with the intended WREN. Open Logcat in Android Studio if you need to investigate an app-side connection or permission issue.

See [Android device deployment](https://developer.android.com/studio/run/device) and [Google’s guide to installing apps outside Google Play](https://support.google.com/pixelphone/answer/7391672).

## Update and sign the APK

Increase **versionCode** for each published update and set **versionName** to the version people should see. The About panel displays the installed version name and the connected board firmware version when available. Android checks the application ID and signing certificate when replacing an installed app. A debug APK built on another PC usually has a different certificate from the supplied demo APK. Keep the original signing key if you need to update it in place. If you are switching to a different key, uninstall the existing demo first, which clears its app data.

For a public GitHub release, use Android Studio’s **Generate Signed Bundle / APK** option, choose **APK** and sign the release build with a maintained release key. Back up the keystore privately and reuse the same key for later releases. Keep the keystore and its passwords out of GitHub. Install and test the exact signed APK before attaching it to the release.

See [Android app signing](https://developer.android.com/studio/publish/app-signing).
## Connect and bench test

1. Power the board with the motor loads disconnected. On the phone, turn on Bluetooth, open the app, tap **Search**, and allow **Nearby devices**. Select the name and address in **Find your WREN**. Enter the demo PIN `000000` if prompted. Wait for command access to be verified. If verification fails, follow the in-app reconnect guidance.
2. Check the connected address, board command, wired button states and footer readings. The disconnected alert banner says **Not connected**. The connected banner can name a motor drive, supply voltage, expander or conflicting-input fault. Firmware v1.2612.5 can report the output active at a motor drive trip.
3. Hold an individual Up/Down button or a supported **Hold to Close** or **Hold to Open** control. Release or tap **Stop App Movement** to end the app request. The combined commands retract or extend both motors while held, for up to 11 seconds. Confirm the wired controls take priority and the app request stops when the phone disconnects or the app goes into the background.
4. Open **About** for firmware and app versions, support links, **Keep awake**, **Dark theme**, and the per-board motor reverse options. Change reverse settings only while the board is idle and ready. The options swap individual Up/Down commands and keep the wired and combined commands in their normal directions.
5. Switch between light and dark using the checkbox on the main screen or in **About**. The app keeps its Bluetooth connection and stops any existing app hold. Use a fresh press to move again.
6. If the alert offers **Hold 1 second to clear**, release the wired controls, check that the cause has cleared, and hold for one second. The board must be idle, with SFLAG low, the supply in range and the expander healthy. **PROGRAM** remains available at the board. Confirm that acknowledgement leaves the outputs stopped.

See the [screen walkthrough](../Readme.md#android-screen-walkthrough), [About options](../Readme.md#about-and-configuration) and [board firmware protocol](../WREN%20ESP32-C5%20BLE%20Demo/README.md).
