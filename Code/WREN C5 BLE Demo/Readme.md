# WREN C5 BLE Demo Operating Guide

Use the WREN C5 BLE Demo app to select a board, operate its two actuators, and see wired button activity, faults and live readings. The Android and Windows apps connect directly over Bluetooth Low Energy. The phone app requires Android 13 or later. For Windows setup and installation, see the [Windows app README](WREN%20C5%20BLE%20Demo%20Windows/README.md).

![WREN C5 BLE Demo integration](Images/WREN%20C5%20BLE%20Demo.png)

[Operating guide (PDF)](Documents/WREN%20C5%20BLE%20Demo%20Operating%20Guide.pdf) · [Operating guide (Word)](Documents/WREN%20C5%20BLE%20Demo%20Operating%20Guide.docx)

## Set up and connect

1. With the motor loads disconnected, flash the **esp32c5** environment from the [WREN PlatformIO project](WREN%20ESP32-C5%20BLE%20Demo/README.md). The board firmware is **v1.2612.5**. USB power is enough for discovery and pairing. Motor operation requires an in-range motor supply.
2. On Android 13 or later, install [Android v1.2612.6, build 29](WREN%20C5%20BLE%20Demo%20Android/WREN%20C5%20BLE%20Demo.apk). Turn on Bluetooth, tap **Search**, and allow **Nearby devices** if prompted. In **Find your WREN**, select the intended board by its six-character suffix and Bluetooth address. Enter the demo PIN `000000` if Android asks. Wait for **Connected** after the app checks command access.
3. On Windows, use the [Windows x64 v1.2612.6 release](WREN%20C5%20BLE%20Demo%20Windows/Release%201.2612.6/) and the .NET 9 Desktop Runtime. End any existing app connection to the board, open **WrenBleDemo.exe**, and choose **Search for WREN**. The first result is highlighted light green. Check the name and address, then choose **Connect** and approve any Windows pairing prompt. The demo PIN field starts at `000000`.
4. Check the green connected address, board status, wired button states, supply voltage and board temperature. Open **About** to confirm the app and board firmware versions. See the [Android](WREN%20C5%20BLE%20Demo%20Android/README.md) and [Windows](WREN%20C5%20BLE%20Demo%20Windows/README.md) instructions for platform-specific setup.

[![Eight WREN Android app images showing connection, board discovery, a motor fault, four example applications, and integrations](Images/WREN%20Android%20app%20gallery.png)](Images/WREN%20Android%20app%20gallery.png)

![Windows app connected to a WREN board](Images/WREN%20Windows%20connected%202026-12-06.png)

## Install the Android app

On Android 13 or later, open the [Android APK](WREN%20C5%20BLE%20Demo%20Android/WREN%20C5%20BLE%20Demo.apk) or scan the QR code, then choose **Download raw file**. This APK is version 1.2612.6 and appears as **WREN C5 BLE Demo**.

![QR code for the Android APK](Images/WREN%20Android%20APK%20QR.png)

## Operate and test the demonstration

### App and wired controls

- Hold **Motor 1 Up/Down** or **Motor 2 Up/Down** to request movement. Up extends and Down retracts with the default mapping. Release the button or use **Stop App Movement** to end the app request. The board expires a request after 350 ms without renewals and stops app movement on disconnect.
- Hold **Hold to Close** to retract both motors or **Hold to Open** to extend both. Compatible firmware runs either command only while held, for up to 11 seconds. Verify the travel directions and end stops on the bench because the board has no position feedback.
- The wired buttons take priority and remain usable independently of the apps. Light blue and yellow identify the available Motor 1 and Motor 2 controls. Blue shows an app-held direction and solid green shows a wired press. **Board command** reports the applied output. **Wired button states** reports physical button input separately, including during a fault.
- In **About**, change **Motor 1 reverse** or **Motor 2 reverse** while the board is idle and ready. This swaps that motor’s individual app controls. The wired inputs and combined open and close commands keep their normal mapping. Android remembers the mapping per board. Windows keeps it until the app closes.
- Both apps offer light and dark themes, with dark selected by default, and **Keep awake** in **About**. Changing themes keeps the BLE session connected, ends an active hold and requires a fresh press to move again. Windows also ends a hold when the pointer leaves the button or the window loses focus.

### Board indicators

**Blue heartbeat.** One short flash per second means the board is advertising. Two mean a Bluetooth client is connected. The Android code prompt shows that pairing is in progress.

**Yellow ALERT.** Flashes for a latched SFLAG, supply outside its limits, conflicting wired buttons or an expander fault if the expander is reachable.

**OUT and SFLAG.** OUT follows the direction-output signal. SFLAG follows the live hardware fault signal and may go out when the drive stops while the software latch remains.

### Clear a latched SFLAG event

The alert names the reported fault, such as **Motor drive fault**, **Supply voltage low** or **Supply voltage high**. With v1.2612.5 firmware, a drive trip can also show which output was active when SFLAG latched. The shared fault signal does not identify which motor caused it.

Release the wired buttons and let the outputs stop. With live SFLAG low, the supply in range and the expander healthy, hold the alert for one second when it offers **Hold 1 second to clear**, or hold **PROGRAM** on the board for one second. Release it and confirm the alert clears with the motors stopped.

Use a fresh press to move again. After a physical PROGRAM acknowledgement, tap Stop in the app or reconnect if needed. Active faults still need correction. For a latched expander fault, fix the cause and reset the board. Hardware protection remains active during acknowledgement.

### Serial monitor and bench check

At 115200 baud, the PlatformIO monitor shows all four logical wired button states and scaled supply voltage at startup and on input changes. Bluetooth requests, applied outputs and drive faults have separate messages.

With the motor loads disconnected and the motor supply present, check wired and app directions, release, Stop, Bluetooth loss, wired priority, LEDs and fault clearing. Verify retract directions and end stops on the demo chair before using either combined hold on the chair.

### Telemetry

The footer shows board temperature and supply voltage. The Android About panel and Windows About panel show both the app and board versions when available. Voltage uses the ESPHome GPIO4 scale factor of 44.4444. The app marks unavailable readings. USB power supports Bluetooth and the heartbeat, while motor drive requires roughly 10 to 48 V.

[ditronix.net](https://ditronix.net) · App release 1.2612.6

## Android screen walkthrough

The About captures show **Android app v1.2612.5** and **board firmware v1.2612.5**. The current Android download is **v1.2612.6, build 29**. The board firmware remains **v1.2612.5**. Tap a thumbnail to open the full-size screenshot.

<table>
<thead><tr><th scope="col">Screen</th><th scope="col">What to check</th></tr></thead>
<tbody>
<tr><td><a href="Images/Android%20screenshots/01%20Disconnected.png"><img src="Images/Android%20screenshots/01%20Disconnected.png" alt="Disconnected" width="120"></a></td><td><strong>Disconnected</strong><br>Tap Search to find a nearby WREN. The alert banner reads Not connected.</td></tr>
<tr><td><a href="Images/Android%20screenshots/02%20Find%20your%20WREN.png"><img src="Images/Android%20screenshots/02%20Find%20your%20WREN.png" alt="Find your WREN" width="120"></a></td><td><strong>Find your WREN</strong><br>Choose the board by name and Bluetooth address.</td></tr>
<tr><td><a href="Images/Android%20screenshots/03%20Connected%20in%20dark%20theme.png"><img src="Images/Android%20screenshots/03%20Connected%20in%20dark%20theme.png" alt="Connected in dark theme" width="120"></a></td><td><strong>Connected in dark theme</strong><br>Check board status, wired inputs, supply voltage and board temperature.</td></tr>
<tr><td><a href="Images/Android%20screenshots/04%20About%20in%20dark%20theme.png"><img src="Images/Android%20screenshots/04%20About%20in%20dark%20theme.png" alt="About in dark theme" width="120"></a></td><td><strong>About in dark theme</strong><br>Check app and board versions, open support links and view configuration.</td></tr>
<tr><td><a href="Images/Android%20screenshots/05%20Motor%20drive%20fault.png"><img src="Images/Android%20screenshots/05%20Motor%20drive%20fault.png" alt="Motor drive fault" width="120"></a></td><td><strong>Motor drive fault</strong><br>Read the fault and check which motor output was active at the trip.</td></tr>
<tr><td><a href="Images/Android%20screenshots/06%20Connected%20in%20light%20theme.png"><img src="Images/Android%20screenshots/06%20Connected%20in%20light%20theme.png" alt="Connected in light theme" width="120"></a></td><td><strong>Connected in light theme</strong><br>Switch themes while the board stays connected. Use a fresh press to resume movement.</td></tr>
<tr><td><a href="Images/Android%20screenshots/07%20About%20in%20light%20theme.png"><img src="Images/Android%20screenshots/07%20About%20in%20light%20theme.png" alt="About in light theme" width="120"></a></td><td><strong>About in light theme</strong><br>Change the motor mapping, Keep awake and Dark theme options.</td></tr>
</tbody>
</table>

### About and configuration

Tap **About** below the motor controls. It shows the installed **app version** and the connected **board firmware version** when available. It also links to the DitroniX shop, the WREN GitHub project, contact details, and Home Assistant via ESPHome.

| Option | What it does |
| --- | --- |
| **Motor 1 reverse** | Leave unticked for normal direction. Tick to reverse the direction of the Motor 1 Up and Down controls in the app. |
| **Motor 2 reverse** | Leave unticked for normal direction. Tick to reverse the direction of the Motor 2 Up and Down controls in the app. |
| **Keep awake** | Keeps the screen on and prevents automatic locking while the app is in the foreground. |
| **Dark theme** | Tick for the purple dark theme or untick for light theme. The BLE link stays connected. Any held motor request stops and requires a fresh press. |

Android remembers the reverse choices for each board. Reversing swaps the extend and retract commands sent by the app. Change them while the board is connected, idle and ready to move. Wired buttons and **Hold to Close** and **Hold to Open** retain their firmware mapping.
