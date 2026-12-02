# WREN BT Demo Operating Guide

Use the WREN C5 Demonstration app to select a board, operate its two actuators, and see wired button activity, faults and live readings. The app connects directly over Bluetooth Low Energy on Android 13 or later.

![WREN C5 BT Demo Integration](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/blob/main/Code/WREN%20BT%20Demo/WREN%20BT%20Demo.png)

## Set up and connect

1. Flash the ESP32-C5 environment from the [WREN PlatformIO project](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20BT%20Demo/WREN%20ESP32-C5%20BLE%20Demo). Install the [supplied WREN Bench APK](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20BT%20Demo/WREN%20BT%20Demo%20Android).
2. For the first bench check, disconnect the motor loads and power the board. Open the app, tap Search for WREN and allow Nearby devices.
3. Select the intended WREN C5 name. Its six-character suffix identifies the board. The app also shows the Bluetooth address and keeps both visible once connected.
4. If Android opens a pairing prompt, enter the shared demo code 000000. On an idle board with no reported fault, the motor controls become available once pairing and the status check succeed.

![Android app connected to a WREN board](WREN%20Demonstration%20Android.png)

![Windows app connected to a WREN board](WREN%20Demonstration%20Windows.png)

## Install the Android app

On Android 13 or later, open the [official WREN Bench APK page](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/blob/main/Code/WREN%20BT%20Demo/WREN%20BT%20Demo%20Android/WREN%20Bench.apk) or scan the QR code, then choose **Download raw file**. Open the downloaded APK and follow Android’s install prompts. If asked, allow installation from the app that opened the file. Then launch **WREN C5 Demonstration**.

![QR code for the WREN Bench APK page on GitHub](WREN%20Android%20APK%20QR.png)

## Operate and test the demonstration

### Phone and wired controls

Hold a direction button to move. Up extends and Down retracts. Release or tap Stop Bluetooth movement to stop remote motion. A request expires after 350 ms without renewals, and disconnecting stops remote motion.

Hold to Return Upright retracts both motors together for up to 11 seconds with the matching demo firmware. Release to stop. The actuators have stops at the end of travel. Confirm the retract directions and final chair position during bench testing.

Wired controls take priority over Bluetooth. The app shows each wired button as Pressed, Released or Unknown, including during a lockout. Blue marks a direction held on the phone, green marks a wired press, and Stop briefly flashes red. Board command reports the direction applied by the firmware. Verify chair movement and position visually.

### Board indicators

**Blue heartbeat. **One short flash per second means the board is advertising. Two mean a Bluetooth client is connected. The Android code prompt shows that pairing is in progress.

**Yellow ALERT. **Flashes for a latched SFLAG, supply outside its limits, conflicting wired buttons or an expander fault if the expander is reachable.

**OUT and SFLAG. **OUT follows the direction-output signal. SFLAG follows the live hardware fault signal and may go out when the drive stops while the software latch remains.

### Clear a latched SFLAG event

Release the wired buttons and let the outputs stop. With live SFLAG low, the supply in range and the expander healthy, hold the flashing Alert control in the app or hold PROGRAM on the board for one second. Release it and confirm the alert clears with the motors stopped.

Use a fresh press to move again. After a physical PROGRAM acknowledgement, tap Stop in the app or reconnect if needed. Active faults still need correction. For a latched expander fault, fix the cause and reset the board. Hardware protection remains active during acknowledgement.

### Serial monitor and bench check

At 115200 baud, the PlatformIO monitor shows all four wired input levels and scaled supply voltage at startup and on input changes. Bluetooth requests, applied outputs and drive faults have separate messages.

With the motor loads disconnected and the motor supply present, check wired and Android directions, release, Stop, Bluetooth loss, wired priority, LEDs and fault clearing. Verify retract directions and end stops on the demo chair before using Return Upright with an occupant.

### Telemetry

The footer shows TMP102 board temperature and supply voltage about every two seconds. Voltage uses the ESPHome GPIO4 scale factor of 44.4444. The app marks unavailable readings. USB power supports Bluetooth and the heartbeat, while motor drive requires roughly 10 to 48 V.

[ditronix.net](https://ditronix.net) · Version 1.2612
