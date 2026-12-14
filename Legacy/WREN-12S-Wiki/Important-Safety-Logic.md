The WREN 2 Safety logic is an important design feature which is designed to trigger upon:

- Thermal Shutdown
- Non-dissipative over-current protection
- Cross Conduction Protection
- Under Voltage Lockout

![](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller/blob/main/Datasheets%20and%20Information/WREN%2012S%20SDK%202.0%20Safety%20Logic.jpg)

SFLAG is a hardware logic controlled Alert Flag, normally Low, unless of a (non-hardware latched), Safety Alert. This is monitoring both Driver
inputs and sensing the ENx internal collectors of the Overcurrent and Thermal Protection transistors, to implement over current protection.

SFLAG would benefit on an interrupt, in a working environment. Simply check for a high pulse to trigger an alert event.

SFLAG is presented to GPIO 16 on the ESP12S/ESP8266 

**A basic working example is in the Bring Up Code, which will STOP the Linear Motor upon a SFLAG event and shutdown the ESP8266.  It is important to include this safety in your own code.**