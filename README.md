# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

**30 December 2026 — stable 1.2612.8:** [Board firmware](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board) and [Android phone/tablet APK](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20C5%20Home%20Android) released. Board/Android beta testing is closed; Windows remains Community Beta.

<!-- ditronix-project-overview -->
WREN C5 controls one or two compatible low-voltage DC linear actuators, adding connected control while retaining the original buttons and wired handsets on compatible equipment.
<!-- /ditronix-project-overview -->

<!-- ditronix-guide-links -->
## Find a guide

[Project overview](https://docs.ditronix.net/projects/wren/) · [Code docs](https://docs.ditronix.net/code/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/) · [Home Assistant](https://docs.ditronix.net/projects/wren/Home-Assistant-and-ESPHome) · [FAQ](https://docs.ditronix.net/projects/wren/FAQ) · [Board updates](https://docs.ditronix.net/projects/wren/Updates) · [Discussions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/discussions)
<!-- /ditronix-guide-links -->

<!-- ditronix-project-at-a-glance -->
## Board at a glance

| What it offers | Details |
| --- | --- |
| Controller | ESP32-C5 with wireless connectivity. |
| Motor outputs | Two independently reversing motor-output stages. |
| Local control | Connections for compatible existing handset and button controls. |
| Monitoring | Hardware safety monitor and alert, plus board and supply monitoring. |
| Integration | Bluetooth control examples, Home Assistant/ESPHome and RS-485. |
<!-- /ditronix-project-at-a-glance -->

## Welcome to WREN C5

[Read the WREN C5 documentation website](https://ditronix.github.io/projects/wren/brochure/)

[Product Overview — WREN C5](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Product-Overview) · [Download the A4 brochure (PDF)](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/raw/refs/heads/main/Documents/Guides/WREN-C5-Product-Overview.pdf)

WREN C5 controls one or two compatible low-voltage DC linear actuators in electric recliners, adjustable beds, greenhouse vents, tilting solar panels, and other projects. On compatible electric recliners and adjustable beds, the original buttons and wired handsets still work.

<p><a href="#add-smart-control-to-a-single-recliner"><img src="Images/powered-recliner.jpg" width="20%" alt="Powered recliner" title="Powered recliner"></a><a href="#add-smart-control-to-an-electric-adjustable-bed"><img src="Images/adjustable-bed.jpg" width="20%" alt="Adjustable bed" title="Adjustable bed"></a><a href="#connect-a-row-of-home-cinema-recliners"><img src="Images/home-cinema.jpg" width="20%" alt="Home cinema" title="Home cinema"></a><a href="#automate-greenhouse-roof-vents"><img src="Images/greenhouse.jpg" width="20%" alt="Greenhouse vent" title="Greenhouse vent"></a><a href="#adjust-solar-panel-tilt"><img src="Images/solar-panels.jpg" width="20%" alt="Solar panel tilt" title="Solar panel tilt"></a></p>

The WREN C5 Home app gives you direct Bluetooth control from a compatible Android phone or tablet. With Home Assistant set up, you can also control WREN from a web browser or the Home Assistant app, and add voice control or compatible assistive controls.

<a href="https://ditronix.net/collections/all?filter.v.price.lte=&amp;product_search=wren"><img align="right" src="Images/wren-c5-recliner-rounded.svg" alt="Shop the WREN kit. A cheerful wren using a remote in an electric recliner, with a purple WREN C5 controller board in the foreground" width="30%"></a>

**Examples**

- [One recliner](https://ditronix.github.io/projects/wren/Electric-Recliner-Chair-Connector) — Add smart control to one chair.
- [Multiple recliners](https://ditronix.github.io/projects/wren/RS485-Control#connect-two-or-more-wren-c5-boards) — Connect several chairs to one setup.
- [Home cinema](https://ditronix.github.io/projects/wren/RS485-Control#control-a-row-of-home-cinema-recliners) — Control a row and keep the controls at each seat.
- [Electrically adjustable beds](https://ditronix.github.io/projects/wren/Electrically-Adjustable-Bed) — Keep the handset and check the connector.

**Help and setup**

- [Setup guides and tutorials](https://ditronix.github.io/projects/wren/)
- [FAQs](https://ditronix.github.io/projects/wren/FAQ)
- [Code examples](Code/)
- [Home Assistant and ESPHome integrations](https://ditronix.github.io/projects/home-assistant/)
- [Project updates](#updates)

## What does WREN control?

WREN C5 controls compatible DC linear actuators in electric recliners, adjustable beds and greenhouse vents.

**Mains and battery power.** WREN C5 can control compatible electric recliners powered by a mains adapter or a rechargeable battery pack. In either setup, WREN connects to the low-voltage DC side of the recliner.

If the chair has battery backup, it can still recline when unplugged or during a power cut, provided the battery supplies the same DC connection used by WREN.

Before fitting, check the supply voltage, available motor current and connector pinout.

### Under the hood

WREN C5 drives two low-voltage DC actuators independently, such as a backrest and footrest. Connect directly over Bluetooth LE with the [WREN C5 Home Android app](Code/WREN%20C5%20Home/), or use dual-band Wi-Fi to add WREN to Home Assistant through [ESPHome](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome.html).

Use wired [RS-485](https://ditronix.github.io/projects/wren/RS485-Control) to link multiple boards. The same port supports a provisional [DMX512 control mode](https://ditronix.github.io/projects/wren/DMX-Control) for compatible audio and lighting equipment with DMX output.

## WREN C5 Home

WREN C5 is a compact ESP32-C5 controller board for compatible low-voltage linear actuators. New boards ship with WREN C5 Home firmware installed. Use the existing wired controls or connect directly over Bluetooth LE with the WREN C5 Home Android app.

### Board firmware download

**[Download the WREN C5 Home 1.2612.4 factory binary](Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/WREN-C5-Home-fw-1.2612.4-hw-1.2611.105-factory.bin?raw=true)** for hardware **1.2611.105**. Released **8 December 2026**. [USB flashing instructions](Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/README.md#before-you-flash)


With OTA-enabled firmware and Wi-Fi, the board checks for updates automatically. To install an available release, select **Update** under **WREN C5 Home Firmware** in Home Assistant while the motors are stopped. [Firmware update options](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#firmware-update-options) · [OTA firmware release history](Code/WREN%20C5%20Home/OTA/README.md) · [View the Home Assistant update screenshot](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-home-firmware-update-available.png)

### Board status in a browser

Firmware **1.2612.4** adds a read-only dashboard. On the same network, enter the board’s Wi-Fi IP address in a browser. Find the address in **About** in the Android app. The dashboard shows motor output state, motion source, supply voltage, temperature, board details and connection status. It refreshes about every three seconds.

The Android app now reports the board’s Home Assistant connection status. [OTA firmware release history](Code/WREN%20C5%20Home/OTA/README.md)

### Home Assistant integration

Connect the board to Wi-Fi and add it under **Discovered** in Home Assistant. WREN C5 Home appears as an **ESPHome device**, with local motor controls, motion status, and board diagnostics. Use the Home Assistant dashboard in a web browser or the Home Assistant app on Android, iPhone, or iPad. [Home Assistant and ESPHome setup](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome)

### Board, cable and enclosure

For a compatible recliner, WREN fits inline using a **5-pin DIN plug and socket**. The cable has **six conductors** for DC positive, DC negative, and four control signals. The board can be fitted in an optional enclosure with cable glands. The complete kit includes the board, cable, and enclosure. [Recliner connector and fitting guide](https://ditronix.github.io/projects/wren/Electric-Recliner-Chair-Connector)

[WREN C5 board](https://ditronix.net/products/wren-esp32-c5-recliner-linear-motor-controller-iot-home-automation-rs485-dmx) · [5-pin DIN cable](https://ditronix.net/products/wren-cable-din-5-pin-power-recliner-chair-six-wires) · [Optional enclosure](https://ditronix.net/products/enclosure-abs-ip65-bmc-70020-with-glands) · [Complete WREN C5 kit](https://ditronix.net/products/wren-kit-esp32-c5-recliner-linear-motor-controller-iot-home-automation-rs485-dmx)

[![WREN C5 Home overview](Code/WREN%20C5%20Home/Images/WREN%20C5%20Home.png)](Code/WREN%20C5%20Home/)

<h3 align="center"><a href="https://docs.ditronix.net/projects/wren/WREN-C5-Home#android-early-access">Try WREN C5 Home for Android</a></h3>

Anyone is welcome to request early access. Google Play calls this release a closed test because it uses a tester list. [Request access](https://ditronix.net/pages/contact) with the email address you use for Google Play. Once it is added, [opt in to the test](https://play.google.com/apps/testing/net.ditronix.wrenc5home) and [install WREN C5 Home](https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home) with the same account.

<p align="center"><a href="https://play.google.com/apps/testing/net.ditronix.wrenc5home"><img src="Code/WREN%20C5%20Home/Images/WREN%20C5%20Home%20Android%20tester%20QR.png" alt="Scan to opt in to WREN C5 Home Android early access" width="220"></a><br><a href="https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home">Install from Google Play after opting in</a></p>

[Home Quick Start](https://ditronix.github.io/projects/wren/WREN-C5-Home) · [Board Firmware & Flashing Guide](Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/README.md)

## Development

[Arduino IDE](https://ditronix.github.io/projects/wren/Arduino-IDE) · [PlatformIO](https://ditronix.github.io/projects/wren/PlatformIO-ESP32-C5) · [GPIO pin matrix](https://ditronix.github.io/projects/wren/GPIO-Pin-Matrix) · [Schematic diagrams](https://ditronix.github.io/projects/wren/Schematic-Diagrams)

### WREN C5 BLE Demo

Use the BLE Demo for basic testing, development and board bring-up. It includes example firmware and Bluetooth tools for Android and Windows.

[![WREN C5 BLE Demo integration](Code/WREN%20C5%20BLE%20Demo/Images/WREN%20C5%20BLE%20Demo.png)](Code/WREN%20C5%20BLE%20Demo/)

[![WREN C5 BLE Demo Android app gallery](Code/WREN%20C5%20BLE%20Demo/Images/WREN%20Android%20app%20gallery.png)](Code/WREN%20C5%20BLE%20Demo/)

<p><a href="Code/WREN%20C5%20BLE%20Demo/WREN%20C5%20BLE%20Demo%20Windows/README.md"><img align="left" src="Code/WREN%20C5%20BLE%20Demo/Images/WREN%20Windows%20connected%202026-12-06.png" alt="WREN C5 BLE Demo for Windows connected to a board" width="350"></a></p>

<p align="center">
  <strong>Download WREN C5 BLE Demo</strong><br>
  <a href="https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/raw/main/Code/WREN%20C5%20BLE%20Demo/WREN%20C5%20BLE%20Demo%20Windows/Release%201.2612.7/WREN%20C5%20BLE%20Demo%201.2612.7%20Setup%20x64.msi">Windows installer (.msi)</a><br>
  <a href="https://play.google.com/apps/testing/net.ditronix.wrenc5bledemo">Join the BLE Demo Android test</a><br>
  <a href="https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/raw/main/Code/WREN%20C5%20BLE%20Demo/WREN%20C5%20BLE%20Demo%20Android/WREN%20C5%20BLE%20Demo.apk">Direct Android APK</a><br><br>
  <a href="https://play.google.com/apps/testing/net.ditronix.wrenc5bledemo"><img src="Code/WREN%20C5%20BLE%20Demo/Images/WREN%20Android%20APK%20QR.png" alt="Scan to join the WREN C5 BLE Demo Android test" width="288"></a>
</p>

<br clear="all">

[![WREN Board](Images/WREN%20-%20Board.png)](https://ditronix.net/collections/all?filter.v.price.lte=&product_search=wren)

## BLE Demo and Home feature comparison

| Feature | WREN C5 BLE Demo | WREN C5 Home |
| --- | --- | --- |
| Purpose | Board bring-up, basic testing and development | Complete board application, preinstalled on new WREN C5 boards |
| Firmware updates | USB flashing | Automatic checks over Wi-Fi. Select **Update** in Home Assistant. [Update options](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#firmware-update-options) |
| Wired controls | Chair buttons and handset, with priority over app commands | Chair buttons and handset, with priority over remote commands |
| Direct Bluetooth LE control | [Android and Windows demo apps](Code/WREN%20C5%20BLE%20Demo/) | [WREN C5 Home Android app](https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home) |
| Motor controls | Two actuator channels and combined movement | Two actuator channels and combined movement, with a choice of handset icons or text labels in the app |
| Board feedback | Wired button activity, faults and live readings | Wired button activity, motion and faults, with live voltage and temperature in the app |
| Android distribution | Google Play tester track and direct APK | Google Play Android early access |
| Windows app | Demo installer available for matching Demo firmware | Home-compatible Windows app in development |
| Wi-Fi setup | — | Optional board Wi-Fi setup from Android, using a Wi-Fi QR code or manual entry. [Setup guide](https://ditronix.github.io/projects/wren/WREN-C5-Home#quick-start) |
| Home Assistant | — | Appears under **Discovered** as an [ESPHome device](https://ditronix.github.io/projects/wren/WREN-C5-Home#quick-start). Add it for local motor controls, status and diagnostics via Wi-Fi |
| Board-hosted browser status | — | Read-only dashboard at the board’s Wi-Fi IP address, with live motor output and board diagnostics |
| Browser, iPhone and iPad | — | Control via the Home Assistant dashboard in a browser or the Home Assistant app |
| [RS485](https://ditronix.github.io/projects/wren/RS485-Control) and [DMX](https://ditronix.github.io/projects/wren/DMX-Control) | — | Provisional port options. [RS485 wiring and control](https://ditronix.github.io/projects/wren/RS485-Control.html). Off by default |

## Device control (recliners, beds and vents)

WREN C5 adds control options for compatible electric recliners, adjustable beds and greenhouse vents. The examples below show how it fits each setup.

<a name="assistive-technology-and-chair-controls"></a>
### Accessible recliner controls

WREN C5 can add another way to adjust a compatible electric recliner if reaching the side buttons or holding the handset is difficult. The existing controls remain available.

- **Original buttons or wired handset.** Use the controls already fitted to the chair.
- **Phone, tablet or computer.** With Home Assistant and ESPHome configured, a dashboard can present clearly labelled controls for the actions the chair supports, such as raising the footrest or adjusting the backrest. [Home Assistant dashboards](https://www.home-assistant.io/dashboards/)
- **Voice control.** A configured voice assistant can give hands-free access to chair controls that you choose to make available. [Home Assistant Assist](https://www.home-assistant.io/voice_control/)
- **Adaptive switches or other input devices.** A compatible switch can operate an accessible dashboard through the accessibility features of a phone, tablet or computer. For example, an iPad can use Switch Control to select an on-screen chair control. [Apple Switch Control](https://support.apple.com/en-in/119835)
- **Bluetooth.** The WREN demo apps for Android and Windows can test motor movement over Bluetooth with the matching demo firmware. [WREN Bluetooth demo](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20BLE%20Demo)

Choose controls the person can activate deliberately and make sure they can stop movement easily. Test the chosen controls with the chair in view before relying on them.

### Add smart control to a single recliner

[Electric recliner connector and fitting guide](https://ditronix.github.io/projects/wren/Electric-Recliner-Chair-Connector)

WREN C5 plugs in line with a compatible electric recliner. Keep using the original wired controls and add phone or voice control through a Home Assistant and ESPHome setup.

![Before and after: a wired recliner control, with WREN C5 added inline for phone and voice control](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-c5-plug-and-play-rounded.svg)

### Connect a row of home cinema recliners

For a home cinema, fit one WREN C5 per compatible seat. Link the controllers over RS-485 to bring the row into your automation setup while keeping the original controls at each seat.

![Three home cinema recliners, each with its own WREN C5 controller, linked over RS-485](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-c5-home-cinema-rounded.svg)

### Add smart control to an electric adjustable bed

[Electrically adjustable bed connector and compatibility guide](https://ditronix.github.io/projects/wren/Electrically-Adjustable-Bed)

On a compatible electric adjustable bed, WREN C5 can add control through Home Assistant and ESPHome, including voice control through a configured voice assistant. The original handset continues to work as before.

Before connecting, confirm the number and types of low-voltage DC motors, verify that the control interface uses low-voltage DC only, and check the connector and pinout. The bed may use a 5-pin DIN, an 8-pin DIN, or another connector.

![WREN C5 electric bed control with the original handset, Home Assistant, ESPHome, voice control, and a compatibility checklist](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-c5-electric-bed-compatibility-rounded.svg)

### Automate greenhouse roof vents

For a home or farm greenhouse, WREN C5 can drive a compatible low-voltage DC linear actuator to open and close a roof vent. With a temperature sensor and a configured Home Assistant and ESPHome setup, the vent can open as the greenhouse warms and close when it cools. You can also operate the vent from your phone or through a configured voice assistant.

For multiple vents, use a WREN C5 at each vent. Link the controllers over RS-485 for a wired installation, or connect them over 2.4 GHz or 5 GHz Wi-Fi and coordinate them through Home Assistant.

Before installation, check that the actuator voltage and current suit the controller and that its stroke and force suit the vent.

[Linear motor applications and actuator selection](https://ditronix.github.io/projects/wren/Linear-Motors)

![A WREN C5 and linear actuator open a greenhouse roof vent, with automatic, phone and voice control](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-c5-greenhouse-ventilation-rounded.svg)

### Adjust solar-panel tilt

WREN C5 can control a compatible low-voltage DC linear actuator to adjust the angle of a hinged solar-panel frame. A configured Home Assistant and ESPHome setup can provide scheduled tilt adjustments, phone control and voice commands. Multiple controllers can communicate over RS-485 or be coordinated through Home Assistant over 2.4 GHz or 5 GHz Wi-Fi.

The illustration shows two actuators lifting the free edge of one rigid panel frame, with the fixed hinges on the opposite edge. A two-actuator mechanism needs suitable position feedback and coordinated motion to keep the frame aligned. This application requires an appropriate control design and configuration.

Check the actuator voltage, current, stroke and force against the controller and mounting system. The frame, hinges and fixings must suit the panels and expected wind loads, with suitable travel limits and a defined safe position.

[Linear motor applications and actuator selection](https://ditronix.github.io/projects/wren/Linear-Motors)

![WREN C5 solar-panel tilting concept with two linear actuators lifting a rigid frame about fixed front hinges](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Images/wren-c5-solar-panel-tilting-rounded.svg)


## Top Level Features

The **WREN C5 SDK board**:

 - Is designed to fit inline with compatible DC-powered electric reclining chairs.
 - Allows continued use of any existing push buttons, or remote hand controller, through isolated input and outputs.
 - Enables simultaneous electrical control from Smart Home Automation.
 - Includes electronic [Hardware Safety Lockout](https://ditronix.github.io/projects/wren/Bench-Safety-Circuit-Testing) and Shutdown.
 - Designed for standard 5 Pin DIN connections, typically used for Electric Recliners
 - Although most chairs operate at 24 V DC, **WREN** could be used on systems from 9V to 48V DC.
 - The **WREN** Dual Linear Motors Controller can be internally linked to provide increased single motor current control - heavy duty.
 - RS485 Interface for chaining controllers, such as Home Cinemas.
 
### Dual Control

WREN C5 can control two DC linear motors independently. In a two-motor recliner, this lets you move the backrest and footrest separately. In a single-motor chair, use one channel. The existing side buttons or wired handset continue to work.

With the appropriate firmware, you can also control the motors over Bluetooth from an Android phone or Windows computer using the [WREN Bluetooth demo apps](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20BLE%20Demo). For smart home control, WREN C5 can integrate with [Home Assistant through ESPHome](https://ditronix.github.io/projects/home-assistant/).

## Typical Uses

 **WREN** was primarily designed for Electric Reclining Chairs but not limited to just these.

The standard Electric Reclining Chairs, have a Single Linear Motor, which allows for the expected reclining functions.

### Mobility

More advanced Electric Reclining Chairs, have Dual Linear Motors, often called 'Lift and Recline'.  These are typically used to aid mobility.

This additional Linear Motor may be used to;

 - Tilt Forward, to aid mobility to get out of the chair
 - Back Rests or Foot Rests to move independently.
 - Massage Options

### Other Uses
 - Can be used to control a range of Linear Motors:
	 - Electric Recliner Chair
	 - Home Cinema Recliner
	 - Electric Recliner Bed
	 - Greenhouse Vent Windows
	 - Solar Panels, Tilting and Sun Tracking
	 - Stage Automation
	 - Animal Flaps
	 - Optical Tracking
	 - Robotics
 - Can be adapted for use on 8 Pin DIN connections, typically used for Electric Beds

## Physical Control

Electric Recliners typically have buttons on the side of the chair.   In addition, some have extension cables which attach a remote hand control, to aid mobility and easy of use.

**WREN** is designed to easily and transparently interface to either option.

When integrated with Home Automation with Voice Control, this could be used to control **WREN**, just like turning on and off lights, or opening and closing curtains.

## Power

Power is taken from the [existing 5 Pin DIN connector](https://ditronix.github.io/projects/wren/Electric-Recliner-Chair-Connector.html).  This typically is 24V DC.

**WREN** could be used on systems from 9V to 48V DC.

## Connections

Installation of a **WREN** is normally simply by placing the **WREN** inline with an existing 5 Pin DIN connector, under the chair. for the majority of chairs, this can be mostly 'plug and play' approach.

Example connections are [shown here](https://ditronix.github.io/projects/wren/WREN-DIN-Connections)

## WREN C5

The latest release of **WREN** includes:

 - ESP32-C5 (2.4 GHz and 5 GHz Wi-Fi)
 - RS-485 for linking multiple controllers, with DMX512 support through suitable firmware
 - USB-C UART for firmware flashing and serial diagnostics
 - Increased on-board Voltage Power Supply to facilitate up to 52V Linear Motors.

Looking for the original ESP8266 board? See the [WREN 12S project](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller).

## Purchase

Shop for the WREN C5 board, kit and compatible recliner cables directly from DitroniX. Check the eBay store for current listings.

<p align="center"><a href="https://ditronix.net/"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/DitroniX%20Shop.png" alt="DitroniX Shop" width="49%"></a> <a href="https://www.ebay.co.uk/usr/ditronixuk"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/eBay%20Shop.png" alt="DitroniX eBay Store" width="49%"></a></p>

## Updates

-   26-12-08 - Submitted **WREN C5 Home for Android 1.2612.4 (build 63)** to Google Play closed testing. About now groups live supply voltage, board temperature and device details. The app and Play listing link to the dedicated DitroniX App Privacy page. The update will reach eligible testers after Play approval. [Try the Android early release](https://play.google.com/apps/testing/net.ditronix.wrenc5home) · [DitroniX App Privacy](https://ditronix.net/pages/app-privacy)

-   26-12-08 - Released **WREN C5 Home 1.2612.4** for hardware **1.2611.105**. Adds the read-only browser dashboard and Home Assistant connection status in the Android app. [OTA release history](Code/WREN%20C5%20Home/OTA/README.md) · [USB factory download and flashing guide](Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/README.md#start-here)

-   26-12-08 - Added over-the-air firmware updates in Home Assistant with **WREN C5 Home 1.2612.2**. The board checks automatically over Wi-Fi. Select **Update** under **WREN C5 Home Firmware** to install a release. [Update guide and screenshot](https://ditronix.github.io/projects/wren/Home-Assistant-and-ESPHome#firmware-update-options)
-   26-12-08 - Released the complete [WREN C5 Home board firmware](Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/) and made the WREN C5 Home Android app available for [Android early access](https://play.google.com/apps/testing/net.ditronix.wrenc5home).
-   26-12-01 - Released the WREN C5 BLE Demo for Android and Windows. The current [Android APK is v1.2612.6 (build 29)](Code/WREN%20C5%20BLE%20Demo/WREN%20C5%20BLE%20Demo%20Android/README.md). The current [Windows x64 installer is v1.2612.7](Code/WREN%20C5%20BLE%20Demo/WREN%20C5%20BLE%20Demo%20Windows/README.md).
-   26-06-18 - ESPHome YAML Dev Code released, together with Arduino and Platform IO examples.
-   26-06-17 - WREN Board in stock, more on the way.
-   26-06-06 - Boards in Pre-Production.  Estimated availability end of June.
-   26-05-30 - Slight delay in finalising the proto testing due to other projects in line.  Now expected early June.  Production End June.
-   26-May - WREN C5 Proto board now in full test, in preparation for production end of month.
-   26-Apr - WREN C5 Prototyping and Testing
-   26-Mar - WREN C5 Research & Development, Design
-   21-Sep - WREN 12S V2.03 Released
-   21-Jun - WREN 12S (V2) Released
-   21-Apr - WREN 12S (V2) Development and Testing
-   20-May- Harvey's Version Released
-   20-Mar- WREN V1 Released
-   20-Feb - Prototyping and Testing
-   19-Nov  - Preview Design Released
-   19-Oct  - Concept Research & Development

## Further information

| Project resources | Community and support |
| --- | --- |
| [Code examples](Code/) for firmware and sketches | [Discussions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/discussions) for questions and feedback |
| [Documents](Documents/) for hardware documentation | [Issues](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/issues) for bug reports and fixes |
| [Certification](Documents/Certification/) for project and component records | [Contact DitroniX](https://ditronix.net/contact/) |
| [Project wiki](https://ditronix.github.io/projects/wren/) for setup and technical guidance | [Other DitroniX projects](https://github.com/DitroniX?tab=repositories) |

[Hackster](https://www.hackster.io/DitroniX) · [X / Twitter](https://twitter.com/DitroniX) · [LinkedIn](https://www.linkedin.com/in/g8puo/) · [Support the STEM projects](https://www.buymeacoffee.com/DitroniX)

**Dave Williams · Maidstone, UK**

Electronics engineer, software developer, R&D support, RF engineering, product certification and testing, and STEM ambassador.

Tags, 2.4 GHz, 5 GHz, 5 Pin DIN, 8 Pin DIN, Animal Flaps, DIN Connection, Electric Chair, Electric Recliner, Electric Recliner Bed, Electric Recliner Chair, ESP32-C5, Greenhouse Vent Windows, Home Automation, Home Cinema, IoT, Linear Motor, Linear Motor Controller, Optical Tracking, Recliner, Robotics, Solar Panels, Solar Panels Tilting, Stage Automation, Sun Tracking, Thread, Tilting, Wi-Fi, WREN, Zigbee

---

Dave Williams · DitroniX · IoT Home Automation · [ditronix.net](https://ditronix.net/) · 2019 - 2026

## STEM

**Supporting [STEM Learning](https://www.stem.org.uk/)**

Life is one long exciting learning curve, help others by setting the seed to knowledge.

<p align="center"><a href="https://www.stem.org.uk/"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Learning.png" alt="DitroniX supporting STEM Learning" width="49%"></a> <img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Ambassadors%20Volunteer.png" alt="STEM Ambassadors Volunteer" width="49%"></p>

## Repository layout

- [Documents](Documents/): schematics, datasheets, diagrams, guides and certification.
- [Images](Images/): canonical photographs, application images and logos used by the Wiki and website.
- [Code](Code/): WREN C5 firmware and applications.
- [Documents/Brochure](Documents/Brochure/): brochure text and stylesheet consumed by the shared documentation build.
- [Historical WREN ESP8266 repository](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller) and [historical Wiki](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/wiki): preserved at their original archived sources, separate from current C5 hardware guidance.

The documentation website is built by [ditronix.github.io](https://github.com/DitroniX/ditronix.github.io) using the shared project templates. Brochure content remains in Documents/Brochure/; graphics are maintained in Images/ and technical documents in Documents/. The earlier WREN-only renderer is retired.
