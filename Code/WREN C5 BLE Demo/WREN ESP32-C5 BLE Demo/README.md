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

# WREN ESP32-C5 BLE Bench

PlatformIO bench firmware for WREN revision 1.2611.105. The firmware uses the Arduino WREN_C5_SDK_Test_SFLAG_ISR_2606 sketch as a hardware reference. The demo firmware defines the wired button and motor output mapping. Start with the motor loads disconnected. The updated firmware can drive the motors when the supply is in range.

## Indicators and inputs

- Blue GPIO27 pulses once per second while advertising and twice per second while a BLE client is connected. It continues pulsing during faults.
- Yellow ALERT on expander P7 flashes for a latched SFLAG, out-of-range motor supply, conflicting wired inputs, or an expander write fault while the expander can still be reached.
- OUT follows the board's direction-output circuitry. The SFLAG LED follows the hardware SFLAG circuit, so it can go out when the direction outputs are cleared even though the firmware still reports the latched event.
- Wired buttons work independently of Bluetooth and take priority. The wired controller accepts one direction at a time. A conflict requires releasing all wired buttons before they can request motion again.
- Motor drive requires roughly 10 to 48 V as measured by the board's ADC. USB-only operation still provides BLE status and heartbeat. To acknowledge a software SFLAG latch, release the wired controls and hold PROGRAM for one second, then release. The board must see SFLAG low, motor supply in range, and a healthy expander. This does not reset the hardware safety circuit. An expander fault still requires correcting the underlying issue and resetting the board. A low SFLAG signal by itself only reports the pin level.

## What to edit

- [src/main.cpp](src/main.cpp) contains the board pin map, motor timing, fault handling, LED patterns, serial output and BLE definitions. Look near the top for the timing constants and the BLE command values. Keep the hardware pin assignments tied to the board schematic.
- [platformio.ini](platformio.ini) selects the esp32c5 environment, the ESP32-C5 DevKitC-1 board definition and Arduino framework for the WREN. Edit it for build or upload settings, such as a fixed serial port. The upload speed is 921600 and the monitor is 115200 baud.
- If you change the BLE service or characteristic UUIDs, command bytes, status flags or payload formats, update the Android and Windows clients and test them with the matching firmware. Changes to labels or logging alone can usually stay in one project.

## Build, upload and monitor

Open the WREN ESP32-C5 BLE Demo folder in VS Code with PlatformIO installed. Build the **esp32c5** environment first. Connect the WREN over USB with the motor loads disconnected, then select Upload. Close any serial monitor using the port before uploading and reopen it afterwards.

From the project folder in a PlatformIO terminal, use:

```sh
pio run -e esp32c5
pio run -e esp32c5 -t upload
pio device monitor --baud 115200
```

If PlatformIO selects the wrong port, add **--upload-port PORT** to the upload command and **--port PORT** to the monitor command, replacing PORT with the board’s device name. At startup, check the firmware version, BLE name and status in the monitor. Update firmwareVersion near the top of src/main.cpp when making a new firmware release. The BLE status packet has its own protocol version. With the loads still disconnected, check each output, stopping on release or disconnect, wired priority, and the fault indication and acknowledgement.
## BLE protocol

Enter the shared demo pairing code 000000 if Android prompts for it. The serial monitor remains available at 115200 baud for boot status and diagnostics. Search for WREN C5 followed by its six-character Bluetooth ID. The firmware prints the exact advertised name at boot. The command characteristic requires authenticated pairing.

| GATT item | UUID | Access |
| --- | --- | --- |
| WREN bench service | ca3a5000-830c-47ea-9415-a09d6072f241 | Advertised |
| Motor command | ca3a5001-830c-47ea-9415-a09d6072f241 | Authenticated write with response |
| Board status | ca3a5002-830c-47ea-9415-a09d6072f241 | Read and notify |
| Telemetry | ca3a5003-830c-47ea-9415-a09d6072f241 | Read and notify every two seconds |
| Wired inputs | ca3a5004-830c-47ea-9415-a09d6072f241 | Read and notify on change |
| Firmware version | ca3a5005-830c-47ea-9415-a09d6072f241 | Read the firmware version as ASCII |

The BLE scan response also includes the firmware version after the board name. Apps can use this value if the version characteristic is unavailable.

Wired inputs are reported separately from the applied motor command. Bits 0 through 3 of the input byte represent Motor 1 Up, Motor 1 Down, Motor 2 Up and Motor 2 Down, respectively. Updates are sent when the input mask changes, including during faults. Bit 7 advertises support for command 06.

Telemetry is little-endian. The first four bytes are supply millivolts, scaled from GPIO4 by 44.4444 as in ESPHome. The final two bytes are the signed TMP102 temperature in sixteenths of a degree Celsius. The value -32768 marks an unavailable sensor.

Write one byte. Use 00 for Stop, 01 for Motor 1 Up, 02 for Motor 1 Down, 03 for Motor 2 Up, 04 for Motor 2 Down, 05 to acknowledge a latched SFLAG, 06 to return upright, and 07 to extend both motors. Commands 06 and 07 drive both motors in the specified direction for up to 11 seconds while the client renews the command. These are timed commands with no position feedback. Acknowledgement requires SFLAG low, supply in range, a healthy expander, idle outputs, and released wired controls. Renew a held command about every 100 ms. The firmware clears the BLE command on disconnect, an invalid write, a wired input, a fault, or 350 ms without renewal.

Status is three bytes. Byte 0 is protocol version 01. Byte 1 contains the flags below. Byte 2 reports the applied command. Values 00 through 04 indicate Stop or an individual motor direction. Values 06 and 07 indicate both motors retracting and extending, respectively. It does not confirm physical movement. Read status on connection and subscribe to changes. After PROGRAM clears an SFLAG latch, an already connected phone must send Stop or reconnect before it can request another movement.

| Bit | Meaning |
| --- | --- |
| 0 | Live SFLAG high |
| 1 | SFLAG latch active |
| 2 | Motor supply outside limits |
| 3 | Expander error latched |
| 4 | Wired input active |
| 5 | Conflicting wired inputs |
| 6 | Authenticated BLE fault acknowledgement supported |
| 7 | Set only on the older simulator firmware |

On the bench, check the LED patterns, verify each wired and Bluetooth output with the loads disconnected and the motor supply present, then check release, input arbitration, disconnect and the supported hardware fault stimulus.

At 115200 baud, the serial monitor reports the four logical wired button states at startup and whenever any input changes. Bluetooth movement requests and actual output changes have separate messages. An SFLAG latch is reported as a motor drive fault. Repeated Bluetooth renewals do not repeat the request line.

On firmware 1.2612.4, the wired-input byte retains bits 0–3 for the buttons and bit 7 for Return Upright support. Bit 6 signals Extend Both support. Bits 4 and 5 indicate low and high supply voltage, respectively. Clients should use these voltage details only while the supply fault status flag is active.

Firmware 1.2612.5 adds an optional read/notify characteristic (suffix 5006). Its single byte contains the last confirmed applied command captured on the first SFLAG edge of a latched trip. Zero means unknown or no active output was captured. It is cleared with the latch. Read it alongside the latch flag to identify the active output at the time of the trip. The shared SFLAG cannot identify which motor caused the fault.
