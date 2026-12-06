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

![WREN BLE Android App](../WREN%20BLE%20Android%20App.png)

## What to edit

| File | Changes to make there |
| --- | --- |
| [MainActivity.java](app/src/main/java/net/ditronix/wrenbench/MainActivity.java) | Screen text, buttons, colours and layout are created in onCreate and render. The BLE callbacks handle scanning, pairing and live updates. The UUIDs and command values at the top must match the board firmware. |
| [AndroidManifest.xml](app/src/main/AndroidManifest.xml) | Launcher name, activity, and Nearby devices permissions. |
| [wren_logo.png](app/src/main/assets/wren_logo.png) | Image shown at the top of the screen. |
| [app/build.gradle](app/build.gradle) | Android SDK levels, package ID, versionCode and versionName. Keep the package ID for an in-place update. |

## Download the Android app

The [signed APK](WREN%20C5%20BLE%20Demo.apk) installs WREN C5 BLE Demo v1.2612.6 on Android 13 or later.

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
## Bench check

1. Start with the motor loads disconnected. Power the WREN.
2. Open WREN C5 BLE Demo, tap Search for WREN, and allow Nearby devices. Tap the intended board in the search pop-up. Match the short name to the BLE name printed by the board on serial. Each result also shows the Bluetooth address. Enter the shared demo code 000000 if Android prompts for pairing. Older firmware still uses the random code printed at boot.
3. Check the status display. It reports the live SFLAG input, the firmware's latched trip, motor supply and expander faults, and wired control activity. A disconnected phone shows unknown safety status. The footer updates TMP102 temperature and supply voltage every two seconds with the matching firmware. Unavailable sensor readings are marked explicitly.
4. Hold a direction button to request movement. Release it or use Stop app movement to stop remote motion. A direction button turns blue while held on the phone. Green shows that its corresponding wired button is pressed, even if the board is locked out. The Stop button briefly highlights red when tapped. The board retains priority for wired inputs and expires a remote request if the phone stops renewing it.
5. Use **Hold to Close** to retract both motors or **Hold to Open** to extend both motors on supported firmware. Release to stop. The 11-second maximum hold is timed, and the board does not measure actuator position.
6. After a latched trip, the app Alert control flashes. Once SFLAG is low and the board is idle and healthy, hold Alert for one second to clear the software latch. This requires the firmware with BLE acknowledgement support. PROGRAM remains available at the board. Confirm that acknowledging the alert leaves the motors stopped and a fresh press is needed for movement. Test release, loss of Bluetooth, app backgrounding and wired control priority before connecting the motor loads.

The firmware can drive the motors when supplied with motor power. The app reports the command selected by the board, which does not measure physical movement.
