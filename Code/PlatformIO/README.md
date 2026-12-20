## Getting started

Open an example from this folder, read its local README and source configuration, select the matching board and port, install the required libraries, and upload using the documented serial settings.

# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

<!-- ditronix-code-index -->
## Example index

**PlatformIO environment** · `esp32c5` (board `esp32-c5-devkitc-1`). Open the example folder containing `platformio.ini`. Build with `pio run -e esp32c5`, then add `-t upload` to upload.

### Getting started

| Example or folder | What it provides |
| --- | --- |
| [WREN ESP32-C5 Basic](WREN%20ESP32-C5%20Basic/) | Check basic board initialization, pin assignments and serial output before testing individual peripherals. |
| [WREN ESP32-C5 SFLAG Test](WREN%20ESP32-C5%20SFLAG%20Test/) | Check WREN SFLAG input behaviour. |
| [WREN ESP32-C5 SFLAG Test using ISR](WREN%20ESP32-C5%20SFLAG%20Test%20using%20ISR/) | Observe WREN SFLAG transitions using an interrupt service routine. |

### Inputs, outputs and I²C peripherals

| Example or folder | What it provides |
| --- | --- |
| [WREN ESP32-C5 Scan I2C Bus](WREN%20ESP32-C5%20Scan%20I2C%20Bus/) | List addresses that acknowledge on the I²C bus. |

### Communications

| Example or folder | What it provides |
| --- | --- |
| [WREN ESP32-C5 RS 485 Comms TX Test](WREN%20ESP32-C5%20RS_485_Comms_TX_Test/) | Send a test message over RS-485 and check it at a receiving device. |
<!-- /ditronix-code-index -->

------------

This folder contains Example Source Code.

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
| [Datasheets and information](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Datasheets%20and%20Information) for hardware documentation | [Issues](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/issues) for bug reports and fixes |
| [Certification](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Certification) for project and component records | [Contact DitroniX](https://ditronix.net/pages/contact) |
| [Project documentation](https://ditronix.github.io/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/documentation.html) · [Product brochure](https://ditronix.github.io/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/) | [Other DitroniX projects](https://github.com/DitroniX?tab=repositories) |

[Hackster](https://www.hackster.io/DitroniX) · [X / Twitter](https://twitter.com/DitroniX) · [LinkedIn](https://www.linkedin.com/in/g8puo/) · [Support the STEM projects](https://www.buymeacoffee.com/DitroniX)

**Dave Williams · Maidstone, UK**

Electronics engineer, software developer, R&D support, RF engineering, product certification and testing, and STEM ambassador.

## STEM

**Supporting [STEM Learning](https://www.stem.org.uk/)**

Life is one long exciting learning curve, help others by setting the seed to knowledge.

<p align="center"><a href="https://www.stem.org.uk/"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Learning.png" alt="DitroniX supporting STEM Learning" width="49%"></a> <img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Ambassadors%20Volunteer.png" alt="STEM Ambassadors Volunteer" width="49%"></p>

## Reference documents

- [Board devices and functions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Board-Devices-and-Functions)
