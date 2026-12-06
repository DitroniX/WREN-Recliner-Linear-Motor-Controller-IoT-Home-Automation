# WREN C5 BLE Demo for Windows

Windows app **v1.2612.6** is a Windows Forms client for the WREN ESP32-C5 BLE Demo firmware. It shares the Android app’s Bluetooth protocol. The main window keeps the controls and telemetry in view in both light and dark themes.

![Windows app connected to a WREN board](../Images/WREN%20Windows%20connected%202026-12-06.png)

## Run the app

Use a PC with Bluetooth Low Energy running Windows 10 version 2004 or later, or Windows 11. The supplied x64 executable uses the .NET 9 Desktop Runtime. Keep the executable and its accompanying files together.

1. Turn on Bluetooth in Windows, then open **WrenBleDemo.exe** from the [release folder](Release%201.2612.6/).
2. Disconnect any Android phone already using the board. Select **Search for WREN**. The first result is preselected and highlighted in light green. Check its Bluetooth name and address or choose another board, then select **Connect**.
3. The PIN field starts with the six-zero demo code. Replace it if your board uses a different PIN. Use **Show PIN** to check the entry. Windows may separately ask you to approve pairing. The app supplies the entered code when Windows asks it for the PIN.
4. Check the green connected address, board status, wired inputs and footer telemetry before moving either motor. The board firmware version is in **About**.

## Controls and readings

- Hold a direction button to extend or retract a motor. Release the button, move the pointer off it, or switch away from the window to end the request. The firmware also expires a request if renewals stop.
- **Hold to Close** retracts both motors and **Hold to Open** extends both motors for up to 11 seconds while held, with compatible firmware. Release to stop. The board has no position feedback. Confirm the chair position visually.
- **Stop app movement** cancels movement requested by this Windows session. The wired controller has priority.
- Motor 1 uses a light-blue button and Motor 2 uses a yellow button when movement is available. A solid green button indicates a wired press. Blue marks a direction held in the app or a direction the board reports during a combined hold. The separate **Board command** line reports the direction applied by firmware.
- The alert shows **Not connected** while disconnected and names the reported fault when connected. If it offers **Hold 1 second to clear**, release the wired controls and hold it once the board is idle and the fault condition has cleared. Firmware v1.2612.5 can also report which output was active at the motor drive trip.
- The footer shows board temperature, supply voltage and copyright. Stale telemetry closes the connection and disables movement.
- Open **About** for the app and board versions, support links, the Android download and the configuration options. **Motor 1 reverse** and **Motor 2 reverse** swap the individual Up and Down controls for the selected board until the Windows app closes. The combined controls still use the board’s retract and extend commands.
- **Android app on GitHub** and the QR code in **About** open the Android code and APK folder on GitHub.
- Use **Dark** to switch the theme. Dark is the default. A theme change ends any held movement request and keeps the BLE connection open. Movement requires a fresh press. **Keep awake** in **About** keeps the display awake while using the app.

## Build and edit

Install the **.NET 9 SDK**. The Windows SDK reference package is restored from NuGet. Visual Studio can open the project with the **.NET desktop development** workload.

From the Windows project folder:

```powershell
dotnet build .\WrenBleDemo.csproj -c Release
dotnet run --project .\WrenBleDemo.csproj
dotnet publish .\WrenBleDemo.csproj -c Release -r win-x64 --self-contained false
```

The publish output is under **bin/Release/net9.0-windows10.0.19041.0/win-x64/publish**. Run the executable from that folder or copy the full output folder. Neither PlatformIO nor the Android SDK is needed to build the Windows client.

| File | What it does |
| --- | --- |
| [Program.cs](Program.cs) | Starts Windows Forms. |
| [DemoForm.cs](DemoForm.cs) | Screen layout, board selection, button handling, colour feedback and command timing. |
| [WrenLink.cs](WrenLink.cs) | Bluetooth discovery, pairing, characteristic notifications, command writes and telemetry decoding. |
| [WrenBleDemo.csproj](WrenBleDemo.csproj) | Windows target and version displayed by the app. |
| [wren_logo.png](wren_logo.png) | The embedded WREN logo. |

If you change the BLE protocol, make matching changes in the clients and firmware. [WREN firmware protocol and build notes](../WREN%20ESP32-C5%20BLE%20Demo/README.md) · [Microsoft Windows GATT client guide](https://learn.microsoft.com/en-us/windows/apps/develop/devices-sensors/gatt-client)

## Bench check

Start with motor loads disconnected. Pair, check the readings, and exercise the wired buttons to verify their states. With motor power present, verify the direction outputs and confirm they stop on release, Stop, loss of focus and disconnect. Check a supported fault and its acknowledgement before connecting the motor loads. If Windows holds an old pairing record after a firmware change, remove it from Windows Bluetooth settings and search again.

Dave Williams, DitroniX 2019–2026. [ditronix.net](https://ditronix.net)
