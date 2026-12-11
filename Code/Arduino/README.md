# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

<!-- ditronix-code-index -->
## Example index

Open the selected sketch from its own folder in Arduino IDE. Use the board, libraries and serial settings specified in the sketch or its own README, then select the board and port before uploading.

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
  - Set the BOARD to ESP32-C5 DEV MODULE (or similar).
  - You may set the BAUD rate to 921600 to speed up flashing.
  - The SDK does NOT need external power to flash and will take Power from the USB 5V.
  
  This test code is OPEN SOURCE and formatted for easier viewing.  Although is is not intended for real world use, it may be freely used, or modified as needed.
  It is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.

## **Further Information**

Additional information, and other technical details on this project, may be found in the related repository pages.

**Repository Folders**

 - **Code** *(Code examples for Arduino  IDE, Raspberry Pi and PlatformIO)*
 -  **Datasheets and Information** *(Component Datasheets, Schematics, Board Layouts, Photos, Technical Documentation)*
 - **Certification** *(Related Repository Project or Part, Certification Information)*

**Repository Tabs**

 - **Wiki** *(Related Repository Wiki pages and Technical User Information)*
 - **Discussions** *(Related Repository User Discussion Forum)*
 - **Issues** *(Related Repository Technical Issues and Fixes)*

***

We value our Customers, Users of our designs and STEM Communities, all over the World . Should you have any other questions, or feedback to share to others, please feel free to:

* Visit the related [Project](https://github.com/DitroniX?tab=repositories) *plus the related* **Discussions** and **Wiki** Pages.  See tab in each separate repository.
* **Project Community Information** can be found at https://www.hackster.io/DitroniX
* [DitroniX.net Website - Contact Us](https://ditronix.net/contact/)
* **Twitter**: [https://twitter.com/DitroniX](https://twitter.com/DitroniX)
* [Supporting the STEM Projects - BuyMeACoffee](https://www.buymeacoffee.com/DitroniX)
*  **LinkedIN**: [https://www.linkedin.com/in/g8puo/](https://www.linkedin.com/in/g8puo/)

***Dave Williams, Maidstone, UK.***

Electronics Engineer | Software Developer | R&D Support | RF Engineering | Product Certification and Testing | STEM Ambassador

## STEM

**Supporting [STEM Learning](https://www.stem.org.uk/)**

Life is one long exciting learning curve, help others by setting the seed to knowledge.

![DitroniX Supporting STEM](https://hackster.imgix.net/uploads/attachments/1606838/stem_ambassador_-_100_volunteer_badge_edxfxlrfbc1_bjdqharfoe1_xbqi2KUcri.png?auto=compress%2Cformat&w=540&fit=max)
