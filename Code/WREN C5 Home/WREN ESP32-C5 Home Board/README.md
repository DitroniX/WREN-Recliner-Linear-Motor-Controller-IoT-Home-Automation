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

- **Firmware update for existing hardware.** The current **1.2612.8** OTA binary is in `OTA/1.2611.105/`. For the next release, add its new OTA binary to the same hardware folder. Update the existing `manifest.json` with the new firmware version, binary filename and checksum.
- **New hardware revision.** For hardware `1.2611.106`, add `OTA/1.2611.106/` alongside `OTA/1.2611.105/`. Give it its own manifest and compatible OTA binary, and configure firmware for the new board to check that manifest.

```text
Code/WREN C5 Home/OTA/
├── 1.2611.105/
│   ├── manifest.json
│   ├── WREN-C5-Home-fw-1.2612.2-hw-1.2611.105-ota.bin
│   └── WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-ota.bin  (current release)
└── 1.2611.106/                                        (example hardware)
    ├── manifest.json
    └── WREN-C5-Home-fw-NEXT_VERSION-hw-1.2611.106-ota.bin  (template only)
```


### Current OTA manifest — firmware 1.2612.8

This matches the published **1.2612.8** manifest for hardware **1.2611.105**. The checksum is calculated from the released app-only OTA binary.

```json
{
  "name": "WREN C5 Home",
  "version": "1.2612.8",
  "builds": [
    {
      "chipFamily": "ESP32-C5",
      "ota": {
        "md5": "819c51a326f0a0a3400cd0477094cd0a",
        "summary": "Stable diagnostics, USB control, saved voltage history, guarded OTA updates and the read-only dashboard.",
        "release_url": "https://docs.ditronix.net/projects/wren/WREN-C5-Home",
        "path": "WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-ota.bin"
      }
    }
  ]
}
```

For each subsequent release, update the USB factory filename, OTA binary and manifest, checksums, flashing helper's expected image/version, and verification examples together. Keep previous releases labelled as historical downloads.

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
$ota = '.\WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-ota.bin'
py -c "import hashlib,sys; print(hashlib.md5(open(sys.argv[1], 'rb').read()).hexdigest())" $ota
```

Use MD5 in `manifest.json`. The separate [SHA-256 checksum list](SHA256SUMS.txt) is for download verification and has one entry per published binary. Add a SHA-256 entry for each new binary, then publish the OTA binary and its updated manifest together so the manifest points to an available file.


## Before you flash

Choose whether to **keep the existing board settings** or **wipe the board for a fresh installation**. Both USB options install the released **1.2612.8** factory firmware for hardware **1.2611.105**.

| Choice | What happens to saved board settings? | When to use it | Final check |
| --- | --- | --- | --- |
| **Option 1 — Fresh installation: wipe all settings** | **Deleted.** Clears saved board configuration, Wi-Fi credentials, API key and Bluetooth bonds. Erases the whole flash before installing the firmware. | A new board, a deliberate factory reset or a clean start. Set up Wi-Fi and Bluetooth again afterwards. | Reads back **1.2612.8**, checks outputs are stopped and releases the USB serial port. |
| **Option 2 — Update: keep existing settings** | **Retained.** Leaves the compatible board settings partition untouched while installing the firmware. | Updating an existing compatible WREN C5 Home board without repeating setup. Stops before writing if the existing settings layout is incompatible. | Reads back **1.2612.8**, checks outputs are stopped and releases the USB serial port. |

**The difference is whether the board settings are erased. Both options install the same firmware and perform the same version read-back check.** Neither option removes preferences saved separately in the Android app.

Disconnect the motor loads, connect the board with a USB data cable, and close any app using its serial port. In Windows, use **Device Manager → Ports (COM & LPT)** to identify the board's port. USB power is sufficient to check startup and Bluetooth. Motor operation requires an in-range motor supply.

A normal `write-flash` command does **not** erase the entire chip. However, the merged factory image includes the settings region, so omitting `erase-flash` does **not** guarantee that existing settings survive. Use Option 2 when you need to retain them.

### One-time preparation

Save the [current factory binary](WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin?raw=true) in a folder and open PowerShell there. Install esptool once:

```powershell
py -m pip install --upgrade esptool
```

Each flashing option below is a complete command block. Use **Copy code** on your chosen option and change its single `$port = "COM6"` line to the board's port. The blank lines around it make the editable line easy to find. For subsequent boards, repeat the whole chosen block with the appropriate port; you do not need to repeat the installation command.

Download [flash_wren.py](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/flash_wren.py) into the same folder. It provides the keep-settings option and the USB version read-back check for both options.

Check the image against [SHA-256 checksums](SHA256SUMS.txt) before flashing. This command uses Python and does not depend on PowerShell's `Get-FileHash` cmdlet:

```powershell
$image = ".\WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin"
py -c "import hashlib,sys; print(hashlib.sha256(open(sys.argv[1], 'rb').read()).hexdigest())" $image
```

For the **1.2612.8** factory binary, the expected SHA-256 is:

```text
4bc479289c07960cc152987f7d496464bfa6e9c549d729ea8705f53a7a388c55
```

### Option 1 — Fresh installation: wipe all board settings

Use this for a new board, a clean start or a deliberate factory reset. It removes the saved board configuration, Wi-Fi credentials, API key and Bluetooth bonds. It also erases old application slots and other stored flash data.

```powershell
$image = ".\WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin"

$port = "COM6"

py -m esptool --chip esp32c5 --port $port erase-flash
if ($LASTEXITCODE -eq 0) {
    py -m esptool --chip esp32c5 --port $port --baud 921600 write-flash 0x0 $image
    if ($LASTEXITCODE -eq 0) {
        py .\flash_wren.py --port $port --verify-only
    }
}
```

The write runs only if the full-chip erase succeeds. Wait for esptool to verify the write. The read-back check then asks the running board for its firmware version and stopped state. This erase-and-write sequence was checked on a USB-powered WREN C5 board with the released image.

The reset affects the board. It does not remove preferences already saved in the Android app. If the phone retains an old Bluetooth pairing, forget that WREN entry and pair again.

If the connection is unreliable, retry at **460800 baud**. If the writer cannot enter the bootloader automatically, hold **BOOT**, tap **RESET**, and release **BOOT** before retrying. Full-chip erase uses esptool's RAM helper; do not add `--no-stub` to `erase-flash` on ESP32-C5.

### Option 2 — Update: keep existing board settings

For an existing, compatible WREN C5 Home installation:

```powershell
$image = ".\WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin"

$port = "COM6"

py .\flash_wren.py --port $port --image $image --keep-settings
```

The helper checks the released image checksum and the existing settings-partition layout before writing. It installs the bootloader, partition table and application while leaving the board's settings partition untouched. Saved board configuration, Wi-Fi credentials, API key and Bluetooth bonds remain in that partition. No settings backup file is created.

If the board has an incompatible or blank partition layout, the helper stops before writing firmware. Choose the fresh-installation option instead, or use an available OTA update. Keeping stored settings does not convert settings from unrelated firmware.

Boards already running OTA-enabled Home firmware can also use the [Home Assistant update route](#update-through-home-assistant), which retains board settings.

### Alternative fresh installation — Espressif Flash Download Tool

1. Open the [Espressif Flash Download Tool](https://www.espressif.com/en/support/download/all) and select **ESP32-C5**, **Develop**, and **UART**.
2. Select the downloaded factory binary in the first row and enable that row. Set the address to **0x0** and enable **DoNotChgBin** to retain the image settings.
3. Select the WREN COM port and **921600 baud**. Use **ERASE** for a complete wipe, then **START** to write the factory image. Wait for **FINISH**. Retry at **460800 baud** if needed.
4. Close the tool to release the COM port, then reset the board.

Use the PowerShell helper in Option 2 when retaining settings. Writing the merged image with the graphical tool is a fresh installation, even if a full-chip erase is omitted.

## After flashing

**USB-only power:** the yellow **Alert** indicator is expected to flash when no motor supply is connected. This indicates the low motor-supply voltage; it does not mean the firmware flash failed. USB power is sufficient for startup, USB communication and Bluetooth setup. Connect an in-range motor supply before testing motor movement.

- Both PowerShell options finish with a USB read-back check. A successful check prints **PASS: board reports firmware 1.2612.8; outputs stopped; serial port released.** An unexpected version, missing reply or active output fails the check. It sends only read-only `OTASTAT` and `STATUS` commands and closes the serial port on success or failure.
- The separate version-check block below repeats only the read-back check. It does not erase or flash the board.
- Open a serial monitor on the board port at **115200 baud**. Press **RESET** if the monitor missed the startup output.
- Search in the WREN C5 Home Android app. Select the board by its name or short ID and open **About**. Check that the reported firmware version matches the [download table](#firmware-downloads) entry for the binary you flashed and that the reported hardware version matches the revision marked on your board. Verify that motion reports **Stopped** before reconnecting the loads. If an old Bluetooth bond prevents pairing, forget the WREN device in Android Bluetooth settings and pair again.
- For Home Assistant, provision Wi-Fi under **Configuration → Wi-Fi setup for Home Assistant**, then add WREN under **Discovered** in Home Assistant.

### Check the running version without flashing

Change the port line below, then copy and run the whole block:

```powershell
$port = "COM6"

py .\flash_wren.py --port $port --verify-only
```

### Example — successful write and firmware read-back

This excerpt from a successful USB flashing run shows the two checks: esptool verifies the written data, then the helper reads the running firmware version. Board-address lines are omitted. Transfer speed and timing vary between PCs.

```text
Wrote 1712208 bytes (1045007 compressed) at 0x00000000 in 13.1 seconds (1041.8 kbit/s).
Hash of data verified.

Hard resetting via RTS pin...
PASS: board reports firmware 1.2612.8; outputs stopped; serial port released.
```

Look for both **Hash of data verified** and the final **PASS** line. If the read-back check fails, the script reports an error instead of confirming success.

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
