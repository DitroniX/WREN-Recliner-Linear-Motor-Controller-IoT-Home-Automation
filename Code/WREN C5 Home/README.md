# WREN C5 Home

## What is WREN C5 Home?

WREN C5 is a compact controller board for compatible low-voltage linear actuators. New boards ship with WREN C5 Home firmware installed. Use the original wired controls, the WREN C5 Home Android app on a phone or tablet over Bluetooth, or Home Assistant over Wi-Fi.

## Current releases

| Component | <span style="white-space:nowrap">Current version</span> | Released | Status and download |
| --- | --- | --- | --- |
| **Board firmware** | <span style="white-space:nowrap"><strong>1.2612.8</strong></span> | <span style="white-space:nowrap">30 December 2026</span> | **Stable** · [Firmware download](WREN%20ESP32-C5%20Home%20Board/) |
| **Android phone/tablet app** | <span style="white-space:nowrap"><strong>1.2612.8 (70)</strong></span> | <span style="white-space:nowrap">30 December 2026</span> | **Stable APK** · [Android download](WREN%20C5%20Home%20Android/) |
| **Windows app** | <span style="white-space:nowrap"><strong>1.2612.6-beta.1</strong></span> | <span style="white-space:nowrap">29 December 2026</span> | **Community Beta** · [Windows beta page](Community%20Beta/Windows/) |

<!-- ditronix-code-index -->
## Example index

Read the release notes and installation instructions before flashing. Match the image to your board hardware revision and select the correct USB port.

### Integrations and applications

| Example or folder | What it provides |
| --- | --- |
| [Board firmware](WREN%20ESP32-C5%20Home%20Board/) | Stable firmware downloads and USB installation. |
| [Android app (phone/tablet)](WREN%20C5%20Home%20Android/) | Stable Android app, diagnostic reports and voltage traces. |
| [Windows app — Community Beta](Community%20Beta/Windows/) | Active Windows beta, downloads and notes. |

### Firmware and reference

| Example or folder | What it provides |
| --- | --- |
| [Documents](Documents/) | Supporting documents for the parent project. |
| [Images](Images/) | Supporting screenshots or artwork. |
| [OTA](OTA/) | Files related to over-the-air updates. |
<!-- /ditronix-code-index -->

Control a WREN C5 board with the wired handset, the Android app over Bluetooth LE, or Home Assistant via ESPHome.

The wired handset works offline and takes priority.

After adding the board to Home Assistant over Wi-Fi, you can control it from a web browser or the Home Assistant app.

Firmware **1.2612.8** provides a read-only status dashboard at the board’s Wi-Fi IP address. Find the address in **About** in the Android app. [OTA release history](OTA/README.md)

**Android stable APK:** **1.2612.8 (70)** is available in the [Android downloads](WREN%20C5%20Home%20Android/). Google Play distribution is a separate publisher step.

## How WREN C5 Home connects

![WREN C5 connection overview: Android phone or tablet, Windows Bluetooth app and USB tools, Home Assistant and voice control, ESPHome, RS485, motors and original wired handset](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Code/WREN%20C5%20Home/Images/WREN-C5-Home-connections-overview.png)

The Android app runs on a compatible **Android phone or tablet**. It connects directly to the board over Bluetooth.

**ESPHome firmware runs on the WREN board.** Home Assistant communicates with it over your local Wi-Fi network.

ESPHome development tools are optional for building or uploading firmware. Voice control is available through a configured Home Assistant voice assistant.

The original wired handset/buttons retain local priority, and RS485 provides a wired bus to an external controller or linked boards.

## Community diagnostic beta

Board and Android beta testing is **closed**. Use the stable **1.2612.8** downloads above. [Windows remains an active Community Beta](Community%20Beta/Windows/). [Historical beta records and measurements](Community%20Beta/).

## WREN C5 Home comes pre-installed

All new WREN C5 boards ship with WREN C5 Home firmware already installed.

Use the wired handset, or connect directly over Bluetooth LE with the WREN C5 Home app on a compatible Android phone or tablet.

For control from a web browser, iPhone or iPad, connect the board to Wi-Fi and add it to Home Assistant via ESPHome.

## Quick start

| Board firmware | Android Bluetooth app | Windows Bluetooth app |
| :---: | :---: | :---: |
| **1. Power up your WREN C5.** Use a board running WREN C5 Home firmware. | **2. Try the Android early release.** Requires Android 13 or later and Bluetooth LE. | **3. Try the Windows community beta.** Bluetooth control, configuration and diagnostics. |
| **[Download 1.2612.8 factory binary](WREN%20ESP32-C5%20Home%20Board/WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin?raw=true)**<div align="center">Hardware&nbsp;1.2611.105<br>Released&nbsp;30&nbsp;December&nbsp;2026</div>[USB flashing instructions](WREN%20ESP32-C5%20Home%20Board/README.md#before-you-flash) | <a href="WREN%20C5%20Home%20Android/">Download stable Android 1.2612.8 (70)</a><br><br><a href="https://play.google.com/apps/testing/net.ditronix.wrenc5home"><img align="left" src="Images/WREN%20C5%20Home%20Android%20tester%20QR.png" alt="Scan to opt in to WREN C5 Home Android early access" width="105"></a><a href="https://ditronix.net/pages/contact">Request early access</a><br><a href="https://play.google.com/apps/testing/net.ditronix.wrenc5home">Opt in on Google Play</a><br><a href="https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home">Open in Google Play on Android</a> | [Windows beta download and notes](Community%20Beta/Windows/) |

With OTA-enabled firmware and Wi-Fi, the board checks for updates automatically. To install an available release, select **Update** under **WREN C5 Home Firmware** in Home Assistant while the motors are stopped. [Firmware update options](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#firmware-update-options) · [View the Home Assistant update screenshot](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-home-firmware-update-available.png) · [OTA firmware release history](OTA/README.md)

Anyone is welcome to request early access. Google Play calls this release a closed test because it uses a tester list. [Request access](https://ditronix.net/pages/contact) with the email address you use for Google Play. Once it is added, [opt in to the test](https://play.google.com/apps/testing/net.ditronix.wrenc5home) and [install WREN C5 Home](https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home) with the same account.

Open the app, tap **Search**, and select the board by name or short ID.

[Compare BLE Demo and Home features](../README.md#ble-demo-and-home-feature-comparison)

## Operating guide

[WREN C5 BLE Demo operating guide (PDF)](../WREN%20C5%20BLE%20Demo/Documents/WREN%20C5%20BLE%20Demo%20Operating%20Guide.pdf) is the interim reference for general board operation. Use the [WREN C5 Home quick guide](Documents/Quick%20Guide.md) for Home-specific setup and controls.

![WREN C5 Home controller, controls and example applications](Images/WREN%20C5%20Home.png)

## Further information

- **Home Assistant setup.** In the Android app, open **Configuration**, then **Wi-Fi setup for Home Assistant**. Once the board joins Wi-Fi, add it under **Discovered** in Home Assistant. [WREN C5 Home setup guide](https://ditronix.github.io/projects/wren/WREN-C5-Home) · [ESPHome integration guide](https://www.home-assistant.io/integrations/esphome/)

---

Dave Williams · DitroniX · IoT Home Automation · [ditronix.net](https://ditronix.net/) · 2019 - 2026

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

## Publication policy

Home Android, firmware and Windows implementation sources are maintained privately. Public Home downloads contain approved compiled releases and end-user materials. [Maintainer publication checklist](PUBLICATION-CHECKLIST.md). BLE Demo community source remains available separately.
