## WREN 12S (Recliner Linear Motor Controller) SDK

> [!IMPORTANT]
> **[Go to the current WREN C5 project →](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation)**
>
> **Original WREN 12S (ESP8266)**
> If your board is marked **WREN 12S**, use the original SDK examples, wiring information and documentation in this repository.
>
> For the NEW **WREN C5 (ESP32-C5)**, visit the project for its firmware examples, hardware documentation and [setup guides](https://ditronix.github.io/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/documentation.html).

DitroniX WREN, is an IoT Linear Motor Controller SDK.  It was initially designed to easily, and safely, retrofit (plug and play), to industry standard Electric Reclining Chairs, with continued use of existing push buttons (or remote hand controller), through isolated input and outputs, whilst also allowing simultaneous electrical control from Smart Home Automation.

## Origins

DitroniX launched the original ESP8266-based WREN in 2020 to add home automation to electric recliners while retaining their existing controls. A national furniture retailer also explored using it for electric recliners and home cinema seats. That project ended when the retailer went into administration in 2020.

The WREN 12S followed in 2021 with an upgraded electronic safety lockout and a revised board layout to fit the enclosure. Development later moved to the [ESP32-C5](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation), adding dual-band Wi-Fi and RS-485 for linking controllers in installations such as home cinemas.

## WREN 12S SDK examples

The WREN 12S SDK V2  example code may be used for Board Bring Up and Test Input / Output Ports, or used as a baseline for your custom code.

This Arduino IDE example (Settings. Board: ESP8266 12S Dev Module), basically exercises the RGB LED, Temperature Sensor, Voltage Sensor, Safety Circuit, Inputs and DC Motor Outputs.

You can also refer to Wiki for ESP-12S GPIO and I2C GPIO Expander (MCP23017). for control and monitor of the board functionality.   WREN 12S SDK Connections

![Display-Type-B](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/blob/main/Datasheets%20and%20Information/WREN%2012S%20SDK%20V2%20Component%20Overview.jpg?raw=true)

Example UART Output
~~~c++

DitroniX WREN 12S SDK 2.0 Initialized

Scanning I2C	Found Devices:  (0x18)	 (0x20)	Found 2 Device(s).
Connected to Digital Temperature Sensor MCP9808	Test PCB Temp: 28.3750°C
Test RGB LEDs White Blue Green Red
Motor 1 Cycle Check, Motor 2 Cycle Check
Waiting for Controller Input

WREN Motor Driver 1A High
PCB Temp: 28.3750°C	ADC Raw Value: 535	 DC Input Voltage: 24.28 V

WREN Motor Driver 1B High
PCB Temp: 28.6250°C	ADC Raw Value: 536	 DC Input Voltage: 24.37 V

WREN Motor Driver 2A High
PCB Temp: 28.6875°C	ADC Raw Value: 535	 DC Input Voltage: 24.28 V

WREN Motor Driver 2B High
PCB Temp: 28.7500°C	ADC Raw Value: 536	 DC Input Voltage: 24.37 V


DitroniX WREN 12S SDK 2.0 Initialized

Scanning I2C	Found Devices:  (0x18)	 (0x20)	Found 2 Device(s).
Connected to Digital Temperature Sensor MCP9808	Test PCB Temp: 30.7500°C
Test RGB LEDs White Blue Green Red
Motor 1 Cycle Check, Motor 2 Cycle Check
Waiting for Controller Input

WREN Motor Driver Safety Fault Condition - DC Input (Low or High) or Back EMF Surge Voltage: 7.14 V
> RESTARTING ESP


DitroniX WREN 12S SDK 2.0 Initialized

Scanning I2C	Found Devices:  (0x18)	 (0x20)	Found 2 Device(s).
Connected to Digital Temperature Sensor MCP9808	Test PCB Temp: 30.8125°C
Test RGB LEDs White Blue Green Red
Motor 1 Cycle Check, Motor 2 Cycle Check
Waiting for Controller Input

Main DC Power Fail or Safety Fuse Blown.  Shutting Down ESP. Reset device to Wake Up
~~~

Tags: Accessibility, Amazon Alexa, DC Motor Controller, Designed and Made in Great Britain, Developer Community, DitroniX, Electric Recliner, Espressif, ESP-12S, ESP8266, Google Home, Hacker Projects, Home Automation, Home Cinema, IoT, Linear DC Motor Controller, Mobility, Mobility Chair Controller, MQTT, Open Source, Riser Recliner, SDK, SDK Developer Community, Smart Device, Smart Recliner, STEM, Voice Commands, Voice Controlled Switch, Wifi Remote Control, Wireless Remote Control, WREN


## Purchase

Check the DitroniX website for WREN 12S boards, kit options and compatible accessories. Check the eBay store for current listings.

<p align="center"><a href="https://ditronix.net/"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/DitroniX%20Shop.png" alt="DitroniX Shop" width="49%"></a> <a href="https://www.ebay.co.uk/usr/ditronixuk"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/eBay%20Shop.png" alt="DitroniX eBay Store" width="49%"></a></p>

## Further information

| Project resources | Community and support |
| --- | --- |
| [Code examples](Code/) for firmware and sketches | [Discussions](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/discussions) for questions and feedback |
| [Datasheets and information](Datasheets%20and%20Information/) for hardware documentation | [Issues](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/issues) for bug reports and fixes |
| [Certification](Certification/) for project and component records | [Contact DitroniX](https://ditronix.net/contact/) |
| [Project wiki](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/wiki) for setup and technical guidance | [Other DitroniX projects](https://github.com/DitroniX?tab=repositories) |

[Hackster](https://www.hackster.io/DitroniX) · [X / Twitter](https://twitter.com/DitroniX) · [LinkedIn](https://www.linkedin.com/in/g8puo/) · [Support the STEM projects](https://www.buymeacoffee.com/DitroniX)

**Dave Williams · Maidstone, UK**

Electronics engineer, software developer, R&D support, RF engineering, product certification and testing, and STEM ambassador.

Dave Williams | G8PUO | DitroniX 1981-2024 | ditronix.net

## STEM

**Supporting [STEM Learning](https://www.stem.org.uk/)**

Life is one long exciting learning curve, help others by setting the seed to knowledge.

<p align="center"><a href="https://www.stem.org.uk/"><img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Learning.png" alt="DitroniX supporting STEM Learning" width="49%"></a> <img src="https://raw.githubusercontent.com/DitroniX/DitroniX/main/Files/STEM%20Ambassadors%20Volunteer.png" alt="STEM Ambassadors Volunteer" width="49%"></p>
