# WREN C5 Home OTA firmware releases

Board and Android diagnostic beta testing concluded on 30 December 2026. Their features are included in stable **1.2612.8**. [Windows remains a Community Beta](../Community%20Beta/Windows/).


This page lists the app-only binaries for **Home Assistant** firmware updates over Wi-Fi. The board checks its hardware-specific manifest automatically. To install an available release, select **Update** under **WREN C5 Home Firmware** in Home Assistant while the motors are stopped. [Update guide and screenshot](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#find-the-firmware-update)

## Hardware 1.2611.105

| Firmware | Released | Status | Changes | Download |
| --- | --- | --- | --- | --- |
| **1.2612.8** | 30 December 2026 | Current | Stable diagnostics, USB control, voltage history and guarded updates. | [OTA binary](1.2611.105/WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-ota.bin?raw=true) |
| **1.2612.4** | 8 December 2026 | Previous | Adds the read-only browser dashboard and Home Assistant connection status in the Android app. | [OTA binary](1.2611.105/WREN-C5-Home-fw-1.2612.4-hw-1.2611.105-ota.bin?raw=true) |
| **1.2612.2** | 8 December 2026 | Previous | Adds Home Assistant firmware updates over Wi-Fi. | [OTA binary](1.2611.105/WREN-C5-Home-fw-1.2612.2-hw-1.2611.105-ota.bin?raw=true) |

[Current manifest](1.2611.105/manifest.json) · [SHA-256 checksums](../WREN%20ESP32-C5%20Home%20Board/SHA256SUMS.txt)

For a fresh board, USB recovery, or the one-time upgrade from **1.2612.1**, use the [factory download and USB flashing guide](../WREN%20ESP32-C5%20Home%20Board/README.md#start-here).

Add future releases under their hardware revision, newest first. Each hardware revision has its own folder and manifest. This table records release history, and the manifest determines which version the board is offered. [Folder layout and manifest example](../WREN%20ESP32-C5%20Home%20Board/README.md#ota-folders-by-hardware-revision)
