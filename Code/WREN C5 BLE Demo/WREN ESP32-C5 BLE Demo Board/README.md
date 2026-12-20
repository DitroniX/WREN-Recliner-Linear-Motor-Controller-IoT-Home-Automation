# WREN ESP32-C5 BLE Demo Firmware

## Project files

<!-- ditronix-project-tree -->
```text
WREN ESP32-C5 BLE Demo Board/
├── Release 1.2612.5/
│   └── WREN-C5-BLE-Demo-1.2612.5-factory.bin
├── src/
│   └── main.cpp
├── Flash-WREN-C5.ps1
├── platformio.ini
└── README.md
```
<!-- /ditronix-project-tree -->

**PlatformIO environment** · `esp32c5` (board `esp32-c5-devkitc-1`). Use this project’s `platformio.ini`. Build with `pio run -e esp32c5`, then add `-t upload` to upload.

Production WREN C5 boards ship with the BLE Demo firmware already flashed. Power the board and follow the [Android app](../WREN%20C5%20BLE%20Demo%20Android/README.md) or [Windows app](../WREN%20C5%20BLE%20Demo%20Windows/README.md) instructions to connect. Use the flashing instructions below for recovery or development.

- **Firmware** — v1.2612.5 for WREN hardware revision 1.2611.105. It works with Android app v1.2612.6 and Windows app v1.2612.7 and reports BLE status protocol 01.
- **Bench power** — USB power is enough for Bluetooth discovery, pairing and the heartbeat. Motor operation requires an in-range motor supply. Start with the motor loads disconnected. On the WREN C5, you can leave USB and the chair’s rated DC supply connected together during development and bench testing.
- **Board inputs and outputs** — The firmware defines the wired button and motor output mapping. The Arduino WREN_C5_SDK_Test_SFLAG_ISR_2606 sketch is the hardware reference.

## Choose how to update your board

Use the prebuilt image to restore the standard firmware, or use PlatformIO if you want to edit and rebuild it. Both options need a USB data cable and the motor loads disconnected. Close any serial monitor before uploading.

### Option 1 — Flash the ready-made image

#### PowerShell script (flash and monitor)

1. [Download the full WREN C5 firmware image v1.2612.5](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/raw/main/Code/WREN%20C5%20BLE%20Demo/WREN%20ESP32-C5%20BLE%20Demo%20Board/Release%201.2612.5/WREN-C5-BLE-Demo-1.2612.5-factory.bin) and save the `.bin` file.
2. [Download the PowerShell flash script](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Code/WREN%20C5%20BLE%20Demo/WREN%20ESP32-C5%20BLE%20Demo%20Board/Flash-WREN-C5.ps1). **Put both downloaded files in the same folder**, for example `Downloads\WREN Flash`.

   ```text
   Downloads\WREN Flash\
     Flash-WREN-C5.ps1
     WREN-C5-BLE-Demo-1.2612.5-factory.bin
   ```

   Connect the WREN C5 with a USB data cable.
3. Open PowerShell in that folder. Install esptool once, then run the script.

   ```powershell
   py -m pip install esptool
   .\Flash-WREN-C5.ps1
   ```

   The script flashes at **921600 baud** and selects the USB serial port automatically when there is only one. If several are listed, choose the WREN port, or specify it with `-Port COM5`.

4. After a successful flash, the script opens the same port at **115200 baud**. Look for `WREN C5 BLE Demo firmware v1.2612.5` and the advertised **WREN C5** name. If the board booted before the monitor opened, press **RESET** while the monitor is open to replay the startup output. Press **Ctrl+]** to exit the monitor. If an old Bluetooth pairing prevents reconnection, forget that WREN entry on the phone or PC, then pair again.

#### Espressif Flash Download Tool (Windows)

1. Download and extract the [Espressif Flash Download Tool](https://www.espressif.com/en/support/download/all). Open its `.exe` and select **ESP32-C5**, **Develop**, and **UART**.
2. Connect the WREN C5 with a USB data cable. Under **Ports (COM & LPT)** in Windows Device Manager, find the board’s COM port.
3. Browse to the downloaded `WREN-C5-BLE-Demo-1.2612.5-factory.bin` in the first row. Tick that row, set its address to **`0x0`**, and tick **DoNotChgBin** to retain the image’s flash settings.
4. Select the board’s COM port, choose **921600 baud**, and click **START**. Wait for **FINISH**. If flashing is unreliable at this speed, retry at **460800 baud**.
5. Close the flash tool to free the COM port. Open a serial monitor at **115200 baud** and press **RESET** on the board to see the firmware version and advertised BLE name.

[Espressif’s ESP32-C5 Windows flashing instructions](https://docs.espressif.com/projects/esp-at/en/latest/esp32c5/Get_Started/Downloading_guide.html#windows)

The merged image includes the bootloader, partition table, OTA boot data and application. It can reset stored board settings and BLE bonds in the flash range it replaces. Use flash address **0x0** for this merged image. [Espressif flashing commands](https://docs.espressif.com/projects/esptool/en/latest/esp32c5/esptool/basic-commands.html)

SHA-256 `aa1f001ff51eecf46a789c993c9b8cbe7d2d6dd8cbac0d24989252aed1ddaa8c`

### Option 2 — Edit and flash in PlatformIO

1. Open this firmware folder in VS Code with PlatformIO installed. Select the **esp32c5** environment in [platformio.ini](platformio.ini).
2. Edit [src/main.cpp](src/main.cpp) as needed. Select **Build** and **Upload**, or use the commands below in a PlatformIO terminal.
3. After uploading, open the monitor and check the firmware version and advertised name.

   ```sh
   pio run -e esp32c5
   pio run -e esp32c5 -t upload
   pio device monitor --baud 115200
   ```

If PlatformIO chooses the wrong port, use `--upload-port COM5` for Upload and `--port COM5` for Monitor, substituting your board’s port. Update `firmwareVersion` when publishing a new firmware version. With the loads disconnected, verify wired priority, output directions, Stop, disconnect and fault acknowledgement before reconnecting the loads.

## Indicators and inputs

- Blue GPIO27 pulses once per second while advertising and twice per second while a BLE client is connected. It continues pulsing during faults.
- Yellow ALERT on expander P7 flashes for a latched SFLAG, out-of-range motor supply, conflicting wired inputs, or an expander write fault while the expander can still be reached.
- OUT follows the board's direction-output circuitry. The SFLAG LED follows the hardware SFLAG circuit, so it can go out when the direction outputs are cleared even though the firmware still reports the latched event.
- Wired buttons work independently of Bluetooth and take priority. The wired controller accepts one direction at a time. A conflict requires releasing all wired buttons before they can request motion again.
- Motor drive requires roughly 10 to 48 V as measured by the board's ADC. USB-only operation still provides BLE status and heartbeat. To acknowledge a software SFLAG latch, release the wired controls and hold PROGRAM for one second, then release. The board must see SFLAG low, motor supply in range, and a healthy expander. This does not reset the hardware safety circuit. An expander fault still requires correcting the underlying issue and resetting the board. A low SFLAG signal by itself only reports the pin level. After an acknowledgement, confirm the outputs remain stopped before starting a fresh command.

## What to edit

- [src/main.cpp](src/main.cpp) contains the board pin map, motor timing, fault handling, LED patterns, serial output and BLE definitions. Look near the top for the timing constants and the BLE command values. Keep the hardware pin assignments tied to the board schematic.
- [platformio.ini](platformio.ini) selects the esp32c5 environment, the ESP32-C5 DevKitC-1 board definition and Arduino framework for the WREN. Edit it for build or upload settings, such as a fixed serial port. The upload speed is 921600 and the monitor is 115200 baud.
- If you change the BLE service or characteristic UUIDs, command bytes, status flags or payload formats, update the Android and Windows clients and test them with the matching firmware. Changes to labels or logging alone can usually stay in one project.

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
| Output active at drive trip | ca3a5006-830c-47ea-9415-a09d6072f241 | Read and notify |

The BLE scan response also includes the firmware version after the board name. Apps can use this value if the version characteristic is unavailable.

Wired inputs are reported separately from the applied motor command. Bits 0 through 3 of the input byte represent Motor 1 Up, Motor 1 Down, Motor 2 Up and Motor 2 Down, respectively. Bits 4 and 5 indicate low and high motor supply. Interpret them only while the supply fault status flag is active. Bits 6 and 7 advertise support for commands 07 and 06 respectively. The board notifies clients when the input status byte changes, including during faults.

Telemetry is little-endian. The first four bytes are supply millivolts, scaled from GPIO4 by 44.4444 as in ESPHome. The final two bytes are the signed TMP102 temperature in sixteenths of a degree Celsius. The value -32768 marks an unavailable sensor.

Write one byte. Use 00 for Stop, 01 for Motor 1 Up, 02 for Motor 1 Down, 03 for Motor 2 Up, 04 for Motor 2 Down, 05 to acknowledge a latched SFLAG, 06 to retract both motors (**Hold to Close**), and 07 to extend both motors (**Hold to Open**). Commands 06 and 07 drive both motors in the specified direction for up to 11 seconds while the client renews the command. These are timed commands with no position feedback. Acknowledgement requires SFLAG low, supply in range, a healthy expander, idle outputs, and released wired controls. Renew a held command about every 100 ms. The firmware clears the BLE command on disconnect, an invalid write, a wired input, a fault, or 350 ms without renewal.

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

Firmware v1.2612.5 reports the output active at the first SFLAG edge of a latched trip through characteristic 5006. The single byte uses the applied command values from status. Zero means no active output was captured or the active output is unknown. The value clears with the latch. A shared SFLAG identifies a drive trip. The recorded output identifies which motor or motors were active at that instant.

[BLE Demo quick start](../Readme.md) · [Android app](../WREN%20C5%20BLE%20Demo%20Android/README.md) · [Windows app](../WREN%20C5%20BLE%20Demo%20Windows/README.md)

---

Dave Williams · DitroniX · IoT Home Automation · [ditronix.net](https://ditronix.net/) · 2019 - 2026

## Reference documents

- [Board devices and functions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Board-Devices-and-Functions)
