# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

## Current releases

| Component | <span style="white-space:nowrap">Current version</span> | Released | Status and download |
| --- | --- | --- | --- |
| **Board firmware** | <span style="white-space:nowrap"><strong>1.2612.8</strong></span> | <span style="white-space:nowrap">30 December 2026</span> | **Stable** · [Firmware download](WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/) |
| **Android phone/tablet app** | <span style="white-space:nowrap"><strong>1.2612.8 (70)</strong></span> | <span style="white-space:nowrap">30 December 2026</span> | **Stable APK** · [Android download](WREN%20C5%20Home/WREN%20C5%20Home%20Android/) |
| **Windows app** | <span style="white-space:nowrap"><strong>1.2612.6-beta.1</strong></span> | <span style="white-space:nowrap">29 December 2026</span> | **Community Beta** · [Windows beta page](WREN%20C5%20Home/Community%20Beta/Windows/) |

<!-- ditronix-code-introduction -->
Use this folder to explore the code and firmware for **WREN C5**. The available folders include `Arduino`, `PlatformIO`. Choose an example for your hardware, read its README, and check its dependencies and configuration before building or uploading.
<!-- /ditronix-code-introduction -->

<!-- ditronix-guide-links -->
## Find a guide

[Project overview](https://docs.ditronix.net/projects/wren/) · [Board devices](https://docs.ditronix.net/projects/wren/Board-Devices-and-Functions) · [Home Assistant](https://docs.ditronix.net/projects/wren/Home-Assistant-and-ESPHome) · [FAQ](https://docs.ditronix.net/projects/wren/FAQ) · [Board updates](https://docs.ditronix.net/projects/wren/Updates) · [Discussions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/discussions)
<!-- /ditronix-guide-links -->

<!-- ditronix-code-index -->
## Example index

**[WREN C5 Home Community Beta](WREN%20C5%20Home/Community%20Beta/)** — board firmware, Windows Bluetooth app, Android diagnostic app, USB tools and recorded testing. Located under **Code → WREN C5 Home → Community Beta**.

Read the chosen example’s README, configuration and source header before building or flashing. Match its board or hardware revision, dependencies, upload port and serial settings to your setup.

### Getting started

| Example or folder | What it provides |
| --- | --- |
| [Arduino](Arduino/) | Standalone Arduino sketches. Open a sketch from its own folder and follow its board and library settings. |
| [PlatformIO](PlatformIO/) | PlatformIO projects with a platformio.ini for target board, libraries, upload and serial settings. |

### Integrations and applications

| Example or folder | What it provides |
| --- | --- |
| [WREN C5 BLE Demo](WREN%20C5%20BLE%20Demo/) | WREN BLE development example and companion files. |
| [WREN C5 Home](WREN%20C5%20Home/) | WREN C5 Home binary releases, applications and user guides. |
| [WREN C5 Home → Community Beta](WREN%20C5%20Home/Community%20Beta/) | Diagnostic board firmware, Android and Windows apps, USB tools and test results. |
<!-- /ditronix-code-index -->

## Firmware tree

```text
Code/
├── Arduino/                         Standalone Arduino sketches
│   ├── GetMAC_Serial_Test/          MAC address
│   ├── GPIO_Expected_State_Test/    GPIO expected-state check
│   ├── GPIO_State_Test/             GPIO state check
│   ├── I2C_Port_Scanner_Test/       I²C scanner
│   ├── Inputs_Check_Test/           Input check
│   ├── LED_Blue_Test/               Blue LED
│   ├── RS_485_Comms_TX_Test/        RS-485 transmit
│   ├── TMP102_Test/                 TMP102 temperature
│   ├── User_Button_Test/            User button
│   ├── WiFi_Advanced_Scan_Test/     Advanced Wi-Fi scan
│   ├── WiFi_Scan_Test/              Wi-Fi scan
│   ├── WREN_C5_SDK_Test_SFLAG_2606/ SFLAG test
│   └── WREN_C5_SDK_Test_SFLAG_ISR_2606/ SFLAG ISR test
├── PlatformIO/                      PlatformIO projects
│   ├── WREN ESP32-C5 Basic/         Basic firmware
│   ├── WREN ESP32-C5 RS_485_Comms_TX_Test/ RS-485 transmit
│   ├── WREN ESP32-C5 Scan I2C Bus/  I²C scan
│   ├── WREN ESP32-C5 SFLAG Test/    SFLAG test
│   └── WREN ESP32-C5 SFLAG Test using ISR/ SFLAG ISR test
├── WREN C5 BLE Demo/                BLE demo and companion applications
└── WREN C5 Home/                    WREN C5 Home firmware and tools
    └── Community Beta/             Diagnostic beta: Board, Windows, Android status, Testing
```

Other pages [Home Assistant Dev](https://ditronix.github.io/code/Home-Assistant-Dev/YAML%20Examples/WREN%20C5/)


------------

## WREN C5 firmware and apps

<table>
  <tr>
    <th width="50%" align="center"><a href="WREN%20C5%20BLE%20Demo/">WREN C5 BLE Demo</a></th>
    <th width="50%" align="center"><a href="WREN%20C5%20Home/">WREN C5 Home</a></th>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="WREN%20C5%20BLE%20Demo/"><img src="WREN%20C5%20BLE%20Demo/Images/WREN%20C5%20BLE%20Demo.png" width="400" alt="WREN C5 BLE Demo overview"></a></td>
    <td width="50%" align="center"><a href="WREN%20C5%20Home/"><img src="WREN%20C5%20Home/Images/WREN%20C5%20Home.png" width="400" alt="WREN C5 Home overview"></a></td>
  </tr>
  <tr>
    <td width="50%" align="center">For basic testing, development and board bring-up.<br>Includes example firmware, source code and<br>Bluetooth LE tools for Android and Windows.</td>
    <td width="50%" align="center">The full application for everyday control.<br>Ships preinstalled on new WREN C5 boards, ready to use.<br>Supports the wired handset, Bluetooth LE on Android<br>and Home Assistant via ESPHome.</td>
  </tr>
  <tr>
    <td width="50%" align="center"><h3><a href="WREN%20C5%20BLE%20Demo/Readme.md">Quick Start &amp; Downloads</a></h3><a href="WREN%20C5%20BLE%20Demo/Documents/WREN%20C5%20BLE%20Demo%20Operating%20Guide.pdf">Operating guide (PDF)</a><br>Android APK and Windows installer available.</td>
    <td width="50%" align="center"><h3><a href="WREN%20C5%20Home/README.md">Quick Start &amp; Downloads</a></h3><h3><a href="https://docs.ditronix.net/projects/wren/WREN-C5-Home#android-early-access">Try WREN C5 Home for Android</a></h3><a href="https://ditronix.net/pages/contact">Request early access</a> · <a href="https://play.google.com/apps/testing/net.ditronix.wrenc5home">Opt in on Google Play</a><br><a href="https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home">Install from Google Play after opting in</a><h3><a href="WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/README.md">Board Firmware &amp; Flashing Guide</a></h3>Windows app for Home in development.</td>
  </tr>
</table>


## BLE Demo and Home feature comparison

| Feature | WREN C5 BLE Demo | WREN C5 Home |
| --- | --- | --- |
| Purpose | Board bring-up, basic testing and development | Complete board application, preinstalled on new WREN C5 boards |
| Firmware updates | USB flashing | Automatic checks over Wi-Fi. Select **Update** in Home Assistant. [Update options](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#firmware-update-options) · [View the Home Assistant update screenshot](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-home-firmware-update-available.png) |
| Wired controls | Chair buttons and handset, with priority over app commands | Chair buttons and handset, with priority over remote commands |
| Direct Bluetooth LE control | [Android and Windows demo apps](WREN%20C5%20BLE%20Demo/) | [WREN C5 Home Android app](https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home) |
| Motor controls | Two actuator channels and combined movement | Two actuator channels and combined movement, with a choice of handset icons or text labels in the app |
| Board feedback | Wired button activity, faults and live readings | Wired button activity, motion and faults, with live voltage and temperature in the app |
| Android distribution | Google Play tester track and direct APK | Google Play Android early access |
| Windows app | Demo installer available for matching Demo firmware | Home-compatible Windows app in development |
| Wi-Fi setup | — | Optional board Wi-Fi setup from Android, using a Wi-Fi QR code or manual entry. [Setup guide](https://ditronix.github.io/projects/wren/WREN-C5-Home#quick-start) |
| Home Assistant | — | Appears under **Discovered** as an [ESPHome device](https://ditronix.github.io/projects/wren/WREN-C5-Home#quick-start). Add it for local motor controls, status and diagnostics via Wi-Fi |
| Browser, iPhone and iPad | — | Control via the Home Assistant dashboard in a browser or the Home Assistant app |
| RS485 and DMX | — | Provisional port options. [RS485 wiring and control](https://ditronix.github.io/projects/wren/RS485-Control.html). Off by default |

### Try WREN C5 Home for Android

Anyone is welcome to request early access. Google Play calls this release a closed test because it uses a tester list. [Request access](https://ditronix.net/pages/contact) with the email address you use for Google Play. Once it is added, [opt in to the test](https://play.google.com/apps/testing/net.ditronix.wrenc5home) and [install WREN C5 Home](https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home) with the same account.

## Developer examples

The [Arduino](Arduino/) and [PlatformIO](PlatformIO/) folders contain source examples for board bring-up and development.


  The purpose of the test code is to cycle through the various main functions of the board, as shown below, as part of board bring up testing.

  PlatformIO code will automatically load required libraries and configure board.   See platformio.ini for information,

  Remember!  If ESP32-C5 based:
  - Set the BOARD to ESP32-C5 DEV MODULE (or similar).
  - You may set the BAUD rate to 921600 to speed up flashing.
  - The SDK does NOT need external power to flash and will take Power from the USB 5V.
  
  This test code is OPEN SOURCE and formatted for easier viewing.  Although is is not intended for real world use, it may be freely used, or modified as needed.
  It is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.

[Project README](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation#readme)

## Further information

| Project resources | Community and support |
| --- | --- |
| [Code examples](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code) for firmware and sketches | [Discussions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/discussions) for questions and feedback |
| [Datasheets and information](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Documents) for hardware documentation | [Issues](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/issues) for bug reports and fixes |
| [Certification](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Documents/Certification) for project and component records | [Contact DitroniX](https://ditronix.net/pages/contact) |
| [Project documentation](https://ditronix.github.io/projects/wren/) · [Product brochure](https://ditronix.github.io/projects/wren/brochure/) | [Other DitroniX projects](https://github.com/DitroniX?tab=repositories) |

[Hackster](https://www.hackster.io/DitroniX) · [X / Twitter](https://twitter.com/DitroniX) · [LinkedIn](https://www.linkedin.com/in/g8puo/) · [Support the STEM projects](https://www.buymeacoffee.com/DitroniX)

**Dave Williams · Maidstone, UK**

Electronics engineer, software developer, R&D support, RF engineering, product certification and testing, and STEM ambassador.

## STEM

**Supporting [STEM Learning](https://www.stem.org.uk/)**

Life is one long exciting learning curve, help others by setting the seed to knowledge.

<p align="center"><a href="https://www.stem.org.uk/"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Learning.png" alt="DitroniX supporting STEM Learning" width="49%"></a> <img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Ambassadors%20Volunteer.png" alt="STEM Ambassadors Volunteer" width="49%"></p>

## Reference documents

- [Board devices and functions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Board-Devices-and-Functions)
