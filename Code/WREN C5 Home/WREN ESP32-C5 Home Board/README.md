# WREN ESP32-C5 Home board firmware

Board firmware **1.2612.1** for board hardware **1.2611.105**.

1. [Download the factory binary](firmware.factory.bin?raw=true) and compare it with the [SHA-256 checksum](SHA256SUMS.txt).
2. Disconnect the motor loads, connect the board by USB, and select its serial port in an ESP32-C5-compatible flasher.
3. For the first flash on a blank compatible board, select the factory binary and write it at address `0x0`.
4. Restart the board. Follow the [WREN C5 Home quick guide](../Documents/Quick%20Guide.md) for Bluetooth and optional Wi-Fi setup.

The factory image is intended for first installation. Check the board hardware and back up any existing settings before using it on a previously configured board.
