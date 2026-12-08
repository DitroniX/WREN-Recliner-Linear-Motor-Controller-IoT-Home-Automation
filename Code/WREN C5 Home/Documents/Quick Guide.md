# WREN C5 Home - Quick Guide

> **Provisional document** · Local draft for review.

[WREN C5 Home](../README.md) · [Board firmware](../WREN%20ESP32-C5%20Home%20Board/README.md)

## Use the wired handset

If your WREN C5 Home board is already fitted, use your handset as usual. It works without a phone or Wi-Fi.

## Connect the Android app

1. Turn on the board and open **WREN C5 Home**. Allow **Nearby devices** if Android asks.
2. Tap **Search** and choose your WREN C5. If two boards share a name, match the short ID shown underneath.
3. Follow Android’s pairing prompt and wait for **Connected**.
4. Hold a movement button to move and release it to stop. **Stop app movement** stops remote movement. The wired handset takes priority.

To give the board a name, open **Configuration**, enter a **Device name** such as Chair 1, then tap **Update device name**. Wait for **Name Saved**.

## Add Home Assistant if you use it

1. In the app, open **Configuration → Wi-Fi setup for Home Assistant**.
2. Choose **Scan Wi-Fi QR code** or **Enter Wi-Fi details**. You can also try **Use my phone’s Wi-Fi** on a phone that supports Easy Connect.
3. Wait for the board’s network name and IP address to appear. Home Assistant must be able to reach that network.
4. In Home Assistant, go to **Settings → Devices & services**. Under **Discovered**, find your WREN and choose **Add**. The tested discovery flow set up encryption automatically.
5. Open the device page and confirm it shows the correct board and live status. [ESPHome integration help](https://www.home-assistant.io/integrations/esphome/)

If the board is missing from **Discovered**, check its Wi-Fi status in the app. If it is connected, you can try **Add integration → ESPHome** using the board IP shown in the app. If Home Assistant still asks for a key, check that you selected the correct board and that the entry is current.

## Update the board firmware

With OTA-enabled firmware and Wi-Fi, the board checks for updates automatically. To install an available release, select **Update** under **WREN C5 Home Firmware** in Home Assistant while the motors are stopped. [Firmware update options](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Home-Assistant-and-ESPHome#firmware-update-options)

## Optional handset shortcuts

If **Wired timed-close shortcuts** is enabled, hold both direction buttons for one motor together, then release both to start its timed close. To stop using the combined controls, hold both combined buttons for about a second. Keep holding for ten seconds only if you intend to restart the board. The combined Stop and restart gesture should be checked against the final firmware before publication.

## Find device information

Open **About** to see the device name, Bluetooth address, Wi-Fi IP and separate hardware, firmware and app versions. If Bluetooth drops and the app offers **Search**, use it to pick the board again.
