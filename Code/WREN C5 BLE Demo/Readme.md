# WREN C5 BLE Demo Operating Guide

Use the WREN C5 BLE Demo app to select a board, operate its two actuators, and see wired button activity, faults and live readings. The Android and Windows apps connect directly over Bluetooth Low Energy. The phone app requires Android 13 or later. For Windows setup and installation, see the [Windows app README](WREN%20C5%20BLE%20Demo%20Windows/README.md).

![WREN C5 BLE Demo integration](WREN%20C5%20BLE%20Demo.png)

## Set up and connect

1. Flash the ESP32-C5 environment from the [WREN PlatformIO project](WREN%20ESP32-C5%20BLE%20Demo). Install the [Android APK](WREN%20C5%20BLE%20Demo%20Android/WREN%20C5%20BLE%20Demo.apk). See the [Android project folder](WREN%20C5%20BLE%20Demo%20Android/) for the source code and build instructions.
2. For the first bench check, disconnect the motor loads and power the board. Open the app, tap **Search for WREN** and allow **Nearby devices**.
3. Select the intended WREN C5 name. Its six-character suffix identifies the board. The app shows the board's Bluetooth address once connected.
4. If Android opens a pairing prompt, enter the shared demo code `000000`. On an idle board with no reported fault, the motor controls become available once pairing and the status check succeed.

[![Eight WREN Android app images showing connection, board discovery, a motor fault, four example applications, and integrations](WREN%20Android%20app%20gallery.png)](WREN%20Android%20app%20gallery.png)

![Windows app connected to a WREN board](WREN%20Windows%20connected%202026-12-06.png)

## Install the Android app

On Android 13 or later, open the [Android APK](WREN%20C5%20BLE%20Demo%20Android/WREN%20C5%20BLE%20Demo.apk) or scan the QR code, then choose **Download raw file**. This APK is version 1.2612.6 and appears as **WREN C5 BLE Demo**.

![QR code for the Android APK](WREN%20Android%20APK%20QR.png)

## Operate and test the demonstration

### Phone and wired controls

Hold a direction button to move. Up extends and Down retracts. Release or tap Stop App Movement to stop remote motion. A request expires after 350 ms without renewals, and disconnecting stops remote motion.

**Hold to Close** retracts both motors. **Hold to Open** extends both motors on compatible firmware. Either command runs while held, for up to 11 seconds. Release to stop. The board does not measure actuator position.

Wired controls take priority over Bluetooth. The app shows each wired button as Pressed, Released or Unknown, including during a lockout. Blue marks a direction held on the phone, green marks a wired press, and Stop briefly flashes red. Board command reports the direction applied by the firmware. Verify chair movement and position visually.

### Board indicators

**Blue heartbeat.** One short flash per second means the board is advertising. Two mean a Bluetooth client is connected. The Android code prompt shows that pairing is in progress.

**Yellow ALERT.** Flashes for a latched SFLAG, supply outside its limits, conflicting wired buttons or an expander fault if the expander is reachable.

**OUT and SFLAG.** OUT follows the direction-output signal. SFLAG follows the live hardware fault signal and may go out when the drive stops while the software latch remains.

### Clear a latched SFLAG event

Release the wired buttons and let the outputs stop. With live SFLAG low, the supply in range and the expander healthy, hold the flashing Alert control in the app or hold PROGRAM on the board for one second. Release it and confirm the alert clears with the motors stopped.

Use a fresh press to move again. After a physical PROGRAM acknowledgement, tap Stop in the app or reconnect if needed. Active faults still need correction. For a latched expander fault, fix the cause and reset the board. Hardware protection remains active during acknowledgement.

### Serial monitor and bench check

At 115200 baud, the PlatformIO monitor shows all four logical wired button states and scaled supply voltage at startup and on input changes. Bluetooth requests, applied outputs and drive faults have separate messages.

With the motor loads disconnected and the motor supply present, check wired and Android directions, release, Stop, Bluetooth loss, wired priority, LEDs and fault clearing. Verify retract directions and end stops on the demo chair before using either combined hold on the chair.

### Telemetry

The footer shows board temperature and supply voltage. The Android About panel and Windows About panel show both the app and board versions when available. Voltage uses the ESPHome GPIO4 scale factor of 44.4444. The app marks unavailable readings. USB power supports Bluetooth and the heartbeat, while motor drive requires roughly 10 to 48 V.

[ditronix.net](https://ditronix.net) · App release 1.2612.6

## Android screen walkthrough

These captures show app v1.2612.5 on WREN firmware v1.2612.5.

**Disconnected.** Open the app and tap Search.

[Disconnected](Android%20screenshots/01%20Disconnected.png)

**Find your WREN.** Choose your board by name and address.

[Find your WREN](Android%20screenshots/02%20Find%20your%20WREN.png)

**Connected in dark theme.** Check board status, wired inputs and live readings.

[Connected in dark theme](Android%20screenshots/03%20Connected%20in%20dark%20theme.png)

**About in dark theme.** About shows versions, support links and configuration.

[About in dark theme](Android%20screenshots/04%20About%20in%20dark%20theme.png)

**Motor drive fault.** The alert names the fault and shows the motor active at the trip.

[Motor drive fault](Android%20screenshots/05%20Motor%20drive%20fault.png)

**Connected in light theme.** Change the theme while keeping the board connected.

[Connected in light theme](Android%20screenshots/06%20Connected%20in%20light%20theme.png)

**About in light theme.** Set motor directions, Keep awake and Dark theme in About.

[About in light theme](Android%20screenshots/07%20About%20in%20light%20theme.png)
