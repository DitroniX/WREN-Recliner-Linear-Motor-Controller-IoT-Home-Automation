# WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation
**Supporting STEM Electronic Internet of Things & Home Automation Technology for Smart Energy Monitoring**

## Welcome to WREN

<a href="https://ditronix.net/products/wren-kit-esp32-c5-recliner-linear-motor-controller-iot-home-automation-rs485-dmx"><img align="right" src="Datasheets%20and%20Information/wren-c5-recliner-rounded.svg" alt="Shop the WREN kit. A cheerful wren using a remote in an electric recliner, with a purple WREN C5 controller board in the foreground" width="320"></a>
<p><a href="https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki"><img src="https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/blob/main/Datasheets%20and%20Information/GitHub%20WiKi.png?raw=true" alt="Wiki help and tutorials" width="480"></a></p>
<p><a href="https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/FAQ"><img src="https://github.com/DitroniX/DitroniX/blob/main/Files/GitHub%20WiKi%20FAQ.png?raw=true" alt="Frequently asked questions" width="480"></a></p>
<p><a href="https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/discussions"><img src="https://github.com/DitroniX/DitroniX/blob/main/Files/GitHub%20Discussions.png?raw=true" alt="Community discussions" width="480"></a></p>
<p><a href="https://github.com/DitroniX/Home-Assistant-Dev"><img src="https://github.com/DitroniX/DitroniX/blob/main/Files/Home%20Assistant%20-ESPHome%20Integration.png?raw=true" alt="Home Assistant and ESPHome integrations" width="480"></a></p>

[**For Latest Project Updates - Click Here**](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/blob/main/README.md#updates)

<br clear="all">
<br clear="all">

**WREN**, is a compact, Linear Motor Controller Board which can be easily integrated into IoT Home or Industrial Automation systems, via Dual Band 2.4 GHz, 5 GHz Wi-Fi and RS485/DMX/DMX-512 automation.

 - Home or Industrial Automation, IOT control, could be local, or cloud based, to suite the user needs.

 - The on-board powerful ESP32-C5 enables use of Standard Arduino Code, Platform IO, ESPHome etc.

 - Full Electronic Control, with Safety Hardware Lockouts (not using Relays).

 - The original WREN design is in operation around the World and is straight forward to install.  This WREN C5 is the new design.

 - Built In Industry Standard RS-485 Interface.  This can be also be used for DMX / DMX512 Lighting and Audio Automation Control.

[![WREN C5 BT Integration](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/blob/main/Code/WREN%20BT%20Demo/WREN%20BT%20Demo.png?raw=true)](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20BT%20Demo)

![WREN Board](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/blob/main/Datasheets%20and%20Information/WREN%20-%20Board.png)



### What does WREN Control?

**WREN** controls Linear Motors, which are typically used to raise/lower, Electric Recliners and Beds, or open/close Window Vents on Greenhouses.

Example Linear Motors can be [found here](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Linear-Motor-Kit)

### Add smart control to a single recliner

WREN C5 plugs in line with a compatible electric recliner. Keep using the original wired controls and add phone or voice control through a Home Assistant and ESPHome setup.

![Before and after: a wired recliner control, with WREN C5 added inline for phone and voice control](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Datasheets%20and%20Information/wren-c5-plug-and-play-rounded.svg)

### Connect a row of home cinema recliners

For a home cinema, fit one WREN C5 per compatible seat. Link the controllers over RS-485 to bring the row into your automation setup while keeping the original controls at each seat.

![Three home cinema recliners, each with its own WREN C5 controller, linked over RS-485](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Datasheets%20and%20Information/wren-c5-home-cinema-rounded.svg)

### Add smart control to an electric adjustable bed

On a compatible electric adjustable bed, WREN C5 can add control through Home Assistant and ESPHome, including voice control through a configured voice assistant. The original handset continues to work as before.

Before connecting, confirm the number and types of low-voltage DC motors, verify that the control interface uses low-voltage DC only, and check the connector and pinout. The bed may use a 5-pin DIN, an 8-pin DIN, or another connector.

![WREN C5 electric bed control with the original handset, Home Assistant, ESPHome, voice control, and a compatibility checklist](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Datasheets%20and%20Information/wren-c5-electric-bed-compatibility-rounded.svg)

### Automate greenhouse roof vents

For a home or farm greenhouse, WREN C5 can drive a compatible low-voltage DC linear actuator to open and close a roof vent. With a temperature sensor and a configured Home Assistant and ESPHome setup, the vent can open as the greenhouse warms and close when it cools. You can also operate the vent from your phone or through a configured voice assistant.

For multiple vents, use a WREN C5 at each vent. Link the controllers over RS-485 for a wired installation, or connect them over 2.4 GHz or 5 GHz Wi-Fi and coordinate them through Home Assistant.

Before installation, check that the actuator voltage and current suit the controller and that its stroke and force suit the vent.

![A WREN C5 and linear actuator open a greenhouse roof vent, with automatic, phone and voice control](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Datasheets%20and%20Information/wren-c5-greenhouse-ventilation-rounded.svg)

### Adjust solar-panel tilt

WREN C5 can control a compatible low-voltage DC linear actuator to adjust the angle of a hinged solar-panel frame. A configured Home Assistant and ESPHome setup can provide scheduled tilt adjustments, phone control and voice commands. Multiple controllers can communicate over RS-485 or be coordinated through Home Assistant over 2.4 GHz or 5 GHz Wi-Fi.

The illustration shows two actuators lifting the free edge of one rigid panel frame, with the fixed hinges on the opposite edge. A two-actuator mechanism needs suitable position feedback and coordinated motion to keep the frame aligned. This application requires an appropriate control design and configuration.

Check the actuator voltage, current, stroke and force against the controller and mounting system. The frame, hinges and fixings must suit the panels and expected wind loads, with suitable travel limits and a defined safe position.

![WREN C5 solar-panel tilting concept with two linear actuators lifting a rigid frame about fixed front hinges](https://raw.githubusercontent.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/main/Datasheets%20and%20Information/wren-c5-solar-panel-tilting-rounded.svg)


## Top Level Features

The **WREN** SDK board:

 - Is designed to easily, and safely, retrofit (plug and play), to industry standard Electric Reclining Chairs.
 - Allows continued use of any existing push buttons, or remote hand controller, through isolated input and outputs.
 - Enables simultaneous electrical control from Smart Home Automation.
 - Includes electronic [Hardware Safety Lockout](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Bench-Safety-Circuit-Testing) and Shutdown.
 - Designed for standard 5 Pin DIN connections, typically used for Electric Recliners
 - Although most chairs operate at 24 V DC, **WREN** could be used on systems from 9V to 48V DC.
 - The **WREN** Dual Linear Motors Controller can be internally linked to provide increased single motor current control - heavy duty.
 - RS485 Interface for chaining controllers, such as Home Cinemas.
 
### Dual Control

**WREN** provides two independent Linear Motor fully electronic controllers, all on one board and via one cable.

Depending on how many linear motors are fitted to the Electric Reclining Chair, the dual control option is able to facilitate both options.

## Typical Uses

 **WREN** was primarily designed for Electric Reclining Chairs but not limited to just these.

The standard Electric Reclining Chairs, have a Single Linear Motor, which allows for the expected reclining functions.

### Mobility

More advanced Electric Reclining Chairs, have Dual Linear Motors, often called 'Lift and Recline'.  These are typically used to aid mobility.

This additional Linear Motor maybe used to;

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

Power is taken from the [existing 5 Pin DIN connector](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Electric-Recliner-Chair-Connector).  This typically is 24V DC.

**WREN** could be used on systems from 9V to 48V DC.

## Connections

Installation of a **WREN** is normally simply by placing the **WREN** inline with an existing 5 Pin DIN connector, under the chair. for the majority of chairs, this can be mostly 'plug and play' approach.

Example connections are [shown here](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-DIN-Connections)

## WREN C5

The latest release of **WREN** includes:

 - ESP32-C5 (2.4 GHz and 5 GHz Wi-Fi)
 - RS485 Interface (Allowing Groups of Chairs to Communicate)
 - USB Type C UART Interface (Easier Code Development and Firmware Flashing)
 - Increased on-board Voltage Power Supply to facilitate up to 52V Linear Motors.

## Origins

The original **WREN**, launched back in 2020, was ESP8266 based and is in use around the World.

A national furniture store was also looking at the **WREN** with a view to adding the much needed Home Automation to i's Electric Recliners and Home Cinema Chairs.  This concept faded with the company's administration, back in 2020.

In 2021, the **WREN** 12S was released, which included an upgraded hardware electronic safety lockout and new board layout for fitting into the enclosure.

The **WREN** project was updated to an ESP32 but this stayed in R&D, whilst awaiting the new ESP32-C5, with the much anticipated dual band 2.4 GHz and 5 GHz Wi-Fi.   In addition, RS485 integration would allow multiple **WREN**'s to directly communicate in installations like Home Cinemas, so offering a great user experience.  **Welcome to WREN C5.**

Original WREN 12S SDK V2

![Display-Type-B](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/blob/main/Datasheets%20and%20Information/WREN%2012S%20SDK%20V2%20Component%20Overview.jpg?raw=true)


## Updates

-   26-12-01 - BT Integration full working demo released for Android, Windows.
-   26-06-18 - ESPHome YAML Dev Code released, together with Arduino and Platform IO examples.
-   26-06-17 - WREN Board in stock, more in the way.
-   26-06-06 - Boards in Pre-Production.  Estimated availability end of June.
-   26-05-30 - Slight delay in finalising the proto testing due to other projects in line.  Now expected early June.  Production End June.
-   26-May - WREN C5 Proto board now in full test, in preperation for production end of month.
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



## **Further Information**

Additional information, and other technical details on this project, maybe found in the related repository pages.

**Repository Folders**

 - **Code** *(Code examples for Arduino  IDE and PlatformIO)*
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
Dave Williams | G8PUO | DitroniX 1981-2024 | ditronix.net

Tags, 2.4 GHz, 5 GHz, 5 Pin DIN, 8 Pin DIN, Animal Flaps, DIN Connection, Electric Chair, Electric Recliner, Electric Recliner Bed, Electric Recliner Chair, ESP32-C5, Greenhouse Vent Windows, Home Automation, Home Cinema, IoT, Linear Motor, Linear Motor Controller, Optical Tracking, Recliner, Robotics, Solar Panels, Solar Panels Tilting, Stage Automation, Sun Tracking, Thread, Tilting, Wi-Fi, WREN, Zigbee
