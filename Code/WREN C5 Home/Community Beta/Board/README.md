# WREN C5 Home board diagnostic beta 1.2612.6

**Board firmware:** final beta <span style="white-space:nowrap">1.2612.6</span> → stable <span style="white-space:nowrap">1.2612.8</span> (**30 December 2026**).

> **Board and Android beta closed — 30 December 2026.** Their diagnostic features are now released in stable **1.2612.8**. The archived board and Android beta versions are **unsupported**; use their stable replacements. Windows remains an active Community Beta.
>
> [Stable board firmware](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board) · [Stable Android APK](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20C5%20Home%20Android)

USB-only community diagnostic firmware for **WREN C5 hardware 1.2611.105**, ESP32-C5 with 8 MB flash and 8 MB PSRAM.

[Download the USB factory image](WREN-C5-Home-fw-1.2612.6-hw-1.2611.105-community-beta-factory.bin?raw=true) · [SHA-256 checksums](../SHA256SUMS.txt)

## Changes

- USB serial motor requests at 115200 baud: individual motors, both motors and explicit STOP. Renewable 750 ms requests expire if the host stops renewing.
- `STATUS` reports applied output, safety flags, supply and temperature. `CLEARFAULT` requests explicit guarded latch acknowledgement; it does not restart motion. `HISTCLEAR` resets the diagnostic snapshot separately.
- Approximately ten seconds of rolling voltage measurements, up to 500 samples, with a retained fault snapshot and a board-uptime trigger marker. Software test events are explicitly labelled.
- Paged USB CSV export includes raw ADC values, nominal-divider supply volts and event/scaling metadata. Current-history reads retain the saved fault capture.
- Authenticated Bluetooth history readout for the Windows beta, with short pages and command priority in the client.
- Corrected nominal voltage-divider scaling for hardware 1.2611.105; board temperature is monitored separately. This is not an exact meter calibration.
- Avoids duplicate timestamps when a regular voltage sample and fault capture occur in the same loop.

Existing wired controls, motor fault protection, direction dead time and Bluetooth command expiry remain active. No motor-driver fault threshold was loosened.

## Install by USB

The merged factory image replaces the application/bootloader/partition image and clears configuration in that region, including saved Wi-Fi and Bluetooth bonding. Record any settings needed for reconfiguration. Match hardware revision before flashing and keep outputs stopped during installation.

The validated command used esptool 5.6.0. Replace `SERIAL_PORT` with the USB serial port assigned to the board on the host computer:

```text
python -m esptool --chip esp32c5 --port SERIAL_PORT --baud 460800 write-flash 0x0 WREN-C5-Home-fw-1.2612.6-hw-1.2611.105-community-beta-factory.bin
```

Reconnect through C5 Home over Bluetooth. A previous Windows/phone bond may need removing and pairing again after a factory install. The initial passkey is the normal Home default, `000000`. Check live supply/temperature and a healthy stopped status before testing movement.

The image contains no private bench network credentials. An unconfigured placeholder network is built in; configure your own network through **Configuration → Board Wi-Fi setup** in a compatible Home app. Reconfigure Home Assistant if needed after a factory installation. Wi-Fi setup qualification and remaining Easy Connect checks appear in the [matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology).

This branch has no OTA updater or browser dashboard and does not expose RS485 address commissioning. To return to stable firmware, use the [stable USB factory image](../../WREN%20ESP32-C5%20Home%20Board/README.md) and reconfigure it as needed. Do not put this binary in a stable OTA feed.

## USB control and diagnostics

[Complete command reference](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Home-USB-Control) · [USB connection-test utility](USB%20Port%20Test/) · [Physical fault results](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Obstruction-Fault-Testing)

Only one serial program can hold the USB port at a time. Capture before clearing history. A clear acknowledgement is not a repair; a remaining obstruction can produce another fault on the next movement request.
