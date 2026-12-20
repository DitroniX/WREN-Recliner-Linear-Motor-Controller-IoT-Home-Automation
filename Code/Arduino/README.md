## Getting started

Open an example from this folder, read its local README and source configuration, select the matching board and port, install the required libraries, and upload using the documented serial settings.

# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

<!-- ditronix-code-index -->
## Example index

**Arduino IDE board** · Select **ESP32C5 Dev Module** under **Tools → Board → ESP32 Arduino**. Open the example sketch and select the connected port.

### Getting started

| Example or folder | What it provides |
| --- | --- |
| [GetMAC Serial Test](GetMAC_Serial_Test/) | Print the Wi-Fi MAC address and ESP chip identifier on the serial console. |
| [WREN C5 SDK Test SFLAG 2606](WREN_C5_SDK_Test_SFLAG_2606/) | Check WREN SFLAG input behaviour. |
| [WREN C5 SDK Test SFLAG ISR 2606](WREN_C5_SDK_Test_SFLAG_ISR_2606/) | Observe WREN SFLAG transitions using an interrupt service routine. |

### Inputs, outputs and I²C peripherals

| Example or folder | What it provides |
| --- | --- |
| [GPIO Expected State Test](GPIO_Expected_State_Test/) | Read and report input states against the test setup. |
| [GPIO State Test](GPIO_State_Test/) | Read and report input states against the test setup. |
| [I2C Port Scanner Test](I2C_Port_Scanner_Test/) | List addresses that acknowledge on the I²C bus. |
| [Inputs Check Test](Inputs_Check_Test/) | Read and report input states against the test setup. |
| [LED Blue Test](LED_Blue_Test/) | Exercise the named onboard indicator LED. |
| [TMP102 Test](TMP102_Test/) | Read temperature from the TMP102 sensor. |
| [User Button Test](User_Button_Test/) | Observe the user-button input and its reported state. |

### Communications

| Example or folder | What it provides |
| --- | --- |
| [RS 485 Comms TX Test](RS_485_Comms_TX_Test/) | Send a test message over RS-485 and check it at a receiving device. |
| [WiFi Advanced Scan Test](WiFi_Advanced_Scan_Test/) | Run the expanded Wi-Fi scan and report nearby networks. |
| [WiFi Scan Test](WiFi_Scan_Test/) | Scan for nearby Wi-Fi networks and report them to serial. |
<!-- /ditronix-code-index -->

------------

This folder contains Example Source Code.

  The purpose of the test code is to cycle through the various main functions of the board, as shown below, as part of board bring up testing.

  PlatformIO code will automatically load required libraries and configure board.   See platformio.ini for information,

  Remember!  If ESP32-C5 based:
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
