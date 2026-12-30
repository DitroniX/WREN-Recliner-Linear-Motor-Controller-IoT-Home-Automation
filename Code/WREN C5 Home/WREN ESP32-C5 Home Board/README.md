# WREN ESP32-C5 Home board firmware

Use this firmware to set up a compatible WREN C5 for wired operation, direct Bluetooth control with the WREN C5 Home Android app, and optional Home Assistant control through ESPHome.

- **Latest board firmware:** 1.2612.8
- **Board hardware:** 1.2611.105 with the ESP32-C5-WROOM-1-N8R8 module

[Release verification](../WREN%20C5%20Home%20Android/RELEASE-VERIFICATION.md) · [Qualified source](Source/1.2612.8/)

## Start here

**[Download firmware 1.2612.8 for USB flashing](WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin?raw=true)**

**Released 30 December 2026.**

Use this factory binary for a fresh USB flash or the one-time upgrade from firmware `1.2612.1` on hardware `1.2611.105`. Follow the [USB flashing instructions](#before-you-flash).

The archived diagnostic beta **1.2612.6** has no OTA updater. Use the **1.2612.8 USB factory image** once to move from that beta to stable firmware. Record settings before flashing and reconfigure if needed.

The app-only `-ota.bin` is for Wi-Fi updates. If your board already runs OTA-enabled firmware, install the offered update through Home Assistant or a compatible WREN C5 Home Android app. The board needs Wi-Fi and internet access for either route.


## Firmware downloads

| <span style="white-space:nowrap">Board hardware</span> | <span style="white-space:nowrap">Firmware</span> | Image | Changes | Download |
| --- | --- | --- | --- | --- |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap"><strong>1.2612.8</strong></span> | USB factory | Stable diagnostics, USB control, voltage history and guarded OTA updates. | [Factory binary](WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin?raw=true) |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap"><strong>1.2612.8</strong></span> | App-only OTA | Current stable HTTPS update. | [OTA binary](../OTA/1.2611.105/WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-ota.bin?raw=true) |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap">1.2612.4</span> | USB factory | Previous stable USB image. Adds a read-only browser dashboard and reports Home Assistant connection status to Android. | [Factory binary](WREN-C5-Home-fw-1.2612.4-hw-1.2611.105-factory.bin?raw=true) |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap">1.2612.4</span> | App-only OTA | Previous stable OTA image. | [OTA binary](../OTA/1.2611.105/WREN-C5-Home-fw-1.2612.4-hw-1.2611.105-ota.bin?raw=true) |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap">1.2612.2</span> | USB factory and OTA bootstrap | Adds the Home Assistant firmware update entity, the GitHub HTTPS feed, and a rollback-capable bootloader. | [Factory binary](WREN-C5-Home-fw-1.2612.2-hw-1.2611.105-factory.bin?raw=true) |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap">1.2612.2</span> | App-only OTA | Firmware image for the HTTPS update feed. | [OTA binary](../OTA/1.2611.105/WREN-C5-Home-fw-1.2612.2-hw-1.2611.105-ota.bin?raw=true) |
| <span style="white-space:nowrap">1.2611.105</span> | <span style="white-space:nowrap">1.2612.1</span> | USB factory | Initial WREN C5 Home release. | [Factory binary](WREN-C5-Home-fw-1.2612.1-hw-1.2611.105-factory.bin?raw=true) |

[SHA-256 checksums](SHA256SUMS.txt) · [GitHub HTTPS update manifest](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Code/WREN%20C5%20Home/OTA/1.2611.105/manifest.json)

## Update through Home Assistant

Boards on 1.2612.1 need the current USB factory image once. It installs both the OTA-enabled application and the rollback-capable bootloader. Record existing settings before using the merged factory image so you can reconfigure the board if needed.

Once connected to Wi-Fi, the board checks for firmware updates automatically. To install an available release, open the WREN device in Home Assistant and select **Update** under **WREN C5 Home Firmware** while the motors are stopped. The board downloads the app image over Wi-Fi and restarts. Check that Home Assistant reconnects and reports the new version.

[Compare Home Assistant OTA and USB update options](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#firmware-update-options) · [View the Home Assistant update screenshot](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-home-firmware-update-available.png)

[View the OTA firmware release history](../OTA/README.md)

### OTA folders by hardware revision

Each board checks the OTA manifest for its hardware revision. The folder name is the hardware revision, and the manifest identifies the firmware release offered to that revision.

- **Firmware update for existing hardware.** To offer firmware `1.2612.5` to boards with hardware `1.2611.105`, add the new OTA binary to `OTA/1.2611.105/`. Update that folder's existing `manifest.json` with the new firmware version, binary filename and checksum.
- **New hardware revision.** For hardware `1.2611.106`, add `OTA/1.2611.106/` alongside `OTA/1.2611.105/`. Give it its own manifest and compatible OTA binary, and configure firmware for the new board to check that manifest.

```text
Code/WREN C5 Home/OTA/
├── 1.2611.105/
│   ├── manifest.json
│   ├── WREN-C5-Home-fw-1.2612.2-hw-1.2611.105-ota.bin
│   └── WREN-C5-Home-fw-1.2612.5-hw-1.2611.105-ota.bin  (example update)
└── 1.2611.106/                                        (example hardware)
    ├── manifest.json
    └── WREN-C5-Home-fw-1.2612.5-hw-1.2611.106-ota.bin  (example binary)
```


### Example OTA manifest

This draft shows how a future `1.2612.5` release for hardware `1.2611.105` would be described in `OTA/1.2611.105/manifest.json`. Replace the checksum placeholder before publishing.

```json
{
  "name": "WREN C5 Home",
  "version": "1.2612.5",
  "builds": [
    {
      "chipFamily": "ESP32-C5",
      "ota": {
        "path": "WREN-C5-Home-fw-1.2612.5-hw-1.2611.105-ota.bin",
        "md5": "<replace with the 32-character MD5 of the OTA binary>",
        "summary": "Describe what changed in firmware 1.2612.5.",
        "release_url": "https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board#firmware-downloads"
      }
    }
  ]
}
```

| Field | What to do for the next firmware release |
| --- | --- |
| `version` | Set it to the firmware version built into the new OTA binary. |
| `builds[0].ota.path` | Enter the exact filename of the new app-only OTA binary in the same folder as the manifest. |
| `builds[0].ota.md5` | Calculate a new MD5 from the final OTA binary and paste the 32 hexadecimal characters. |
| `builds[0].ota.summary` | Describe what changed in this release. |
| `builds[0].ota.release_url` | Update it if the release notes move or get a version-specific page. |
| `name` and `builds[0].chipFamily` | Keep these values for WREN C5 Home on ESP32-C5. |

From the folder containing the final OTA binary, run this in PowerShell:

```powershell
$ota = '.\WREN-C5-Home-fw-1.2612.5-hw-1.2611.105-ota.bin'
(Get-FileHash -LiteralPath $ota -Algorithm MD5).Hash.ToLowerInvariant()
```

Use MD5 in `manifest.json`. The separate [SHA-256 checksum list](SHA256SUMS.txt) is for download verification and has one entry per published binary. Add a SHA-256 entry for each new binary, then publish the OTA binary and its updated manifest together so the manifest points to an available file.


## Before you flash

Use the merged factory image for a blank compatible board or a planned fresh installation. It contains the bootloader, partition table and application, and is written at **0x0**. Record any existing board settings before a fresh installation and leave full-chip erase off unless you intend to clear the device.

Disconnect the motor loads, connect the board with a USB data cable, and close any app using its serial port. In Windows, use **Device Manager → Ports (COM & LPT)** to identify the WREN COM port. USB power is sufficient to check startup and Bluetooth. Motor operation requires an in-range motor supply.

## Option 1 - Flash with PowerShell and esptool

Save the binary to a folder on your PC and open PowerShell in that folder. Substitute your WREN serial port for **COM5**.

```powershell
Get-FileHash .\WREN-C5-Home-fw-1.2612.4-hw-1.2611.105-factory.bin -Algorithm SHA256
py -m pip install --upgrade esptool
py -m esptool --chip esp32c5 --port COM5 --baud 921600 write-flash 0x0 .\WREN-C5-Home-fw-1.2612.4-hw-1.2611.105-factory.bin
```

Compare the hash with the supplied checksum before flashing. Wait for esptool to verify the write. If the connection is unreliable, retry at **460800 baud**. If the writer cannot enter the bootloader automatically, hold **BOOT**, tap **RESET**, and release **BOOT** before retrying.

## Option 2 - Espressif Flash Download Tool for Windows

1. Open the [Espressif Flash Download Tool](https://www.espressif.com/en/support/download/all) and select **ESP32-C5**, **Develop**, and **UART**.
2. Select the downloaded factory binary in the first row and enable that row. Set the address to **0x0** and enable **DoNotChgBin** to retain the image settings.
3. Select the WREN COM port and **921600 baud**, then click **START**. Wait for **FINISH**. Retry at **460800 baud** if needed.
4. Close the tool to release the COM port, then reset the board.

## After flashing

- Open a serial monitor on the board port at **115200 baud**. Press **RESET** if the monitor missed the startup output.
- Search in the WREN C5 Home Android app. Select the board by its name or short ID and open **About**. Check that the reported firmware version matches the [download table](#firmware-downloads) entry for the binary you flashed and that the reported hardware version matches the revision marked on your board. Verify that motion reports **Stopped** before reconnecting the loads. If an old Bluetooth bond prevents pairing, forget the WREN device in Android Bluetooth settings and pair again.
- For Home Assistant, provision Wi-Fi under **Configuration → Wi-Fi setup for Home Assistant**, then add WREN under **Discovered** in Home Assistant.

### Fresh installation defaults

**On a freshly provisioned board**

- **Port:** ◉ Off (selected) · ○ RS485 (disabled) · ○ DMX (disabled).
- **RS485 address:** Unassigned.
- ☑ **Wired timed-close shortcuts** (ticked).

**On a fresh Android app install with no saved settings**

- ☐ **Motor 1 reverse** (unticked).
- ☐ **Motor 2 reverse** (unticked).
- ☑ **Keep awake** (ticked).
- ☑ **Dark theme** (ticked).
- ☑ **Auto-connect on open** (ticked).
- ☑ **Show handset icons** (ticked).


The app can retain its previous settings when only the board is reflashed.

[WREN C5 Home](../README.md) · [Quick guide](../Documents/Quick%20Guide.md) · [Windows app status](../WREN%20C5%20Home%20Windows/README.md)
