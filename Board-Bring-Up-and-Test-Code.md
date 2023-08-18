The  **WREN 12S ME SDK** example code below is used for Board Bring Up and Test Input/Output Ports.

This Arduino IDE example (Settings. Board: ESP8266 12S Dev Module), basically exercises the RGB LED, Temperature Sensor, Voltage Sensor, Inputs and DC Motor Outputs.

_Requires: [Adafruit_MCP9808.h](https://learn.adafruit.com/adafruit-mcp9808-precision-i2c-temperature-sensor-guide)  and  [Adafruit_MCP23017.h](https://github.com/adafruit/Adafruit-MCP23017-Arduino-Library)_

Example UART Output

	DitroniX WREN 12S SDK 1.1 Initialized

	Scanning I2C	Found Devices:  (0x18)	 (0x20)	Found 2 Device(s).
	Connected to Digital Temperature Sensor MCP9808	Test PCB Temp: 28.0625°C
	Connected to I2C IO Expander MCP23017	
	Test RGB LEDs White Blue Green Red
	Motor 1 Cycle Check
	Motor 2 Cycle Check
	PCB Temp: 28.3125°C	ADC Raw Value: 1024	 DC Input Voltage: 30 V

	Waiting for Controller Input

	WREN Motor Driver 1A High
	PCB Temp: 28.5000°C	ADC Raw Value: 1024	 DC Input Voltage: 30 V

	WREN Motor Driver 1B High
	PCB Temp: 28.5000°C	ADC Raw Value: 1024	 DC Input Voltage: 30 V