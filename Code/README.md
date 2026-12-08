# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

Other pages [Home Assistant Dev](https://github.com/DitroniX/Home-Assistant-Dev/tree/main/YAML%20Examples/WREN%20C5)

[![ESPHome - Home Assistant Integrations](https://github.com/DitroniX/DitroniX/blob/main/Files/Home%20Assistant%20-ESPHome%20Integration.png?raw=true)](https://github.com/DitroniX/Home-Assistant-Dev)

------------

## WREN C5 firmware and apps

| [WREN C5 BLE Demo](WREN%20C5%20BLE%20Demo/) | [WREN C5 Home](WREN%20C5%20Home/) |
| :---: | :---: |
| <a href="WREN%20C5%20BLE%20Demo/"><img src="WREN%20C5%20BLE%20Demo/Images/WREN%20C5%20BLE%20Demo.png" width="460" alt="WREN C5 BLE Demo overview"></a> | <a href="WREN%20C5%20Home/"><img src="WREN%20C5%20Home/Images/WREN%20C5%20Home.png" width="460" alt="WREN C5 Home overview"></a> |
| Bluetooth LE demonstration for Android and Windows, with example firmware and source code. | Home firmware for new WREN C5 boards. Use the wired handset, the Android app over Bluetooth LE, or Home Assistant via ESPHome. |
| [Demo quick start and downloads](WREN%20C5%20BLE%20Demo/Readme.md) · [BLE Demo operating guide (PDF)](WREN%20C5%20BLE%20Demo/Documents/WREN%20C5%20BLE%20Demo%20Operating%20Guide.pdf) | [Home quick start and Android tester links](WREN%20C5%20Home/README.md) · [Home board firmware and flashing guide](WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board/README.md) |
| Android APK and Windows installer available from the Demo page. | Android app available through Google Play closed testing. The revised Windows app is pending. |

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

---

Dave Williams · DitroniX · IoT Home Automation · [ditronix.net](https://ditronix.net/) · 2019 - 2026
