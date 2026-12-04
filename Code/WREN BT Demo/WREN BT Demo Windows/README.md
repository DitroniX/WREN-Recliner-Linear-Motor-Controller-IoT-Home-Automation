# WREN BT Demo for Windows

A Windows Forms client for the WREN ESP32-C5 BLE Demo firmware. It shares the Android app's Bluetooth protocol and runs as a separate desktop application.

## Run the app

Use a PC with Bluetooth Low Energy running Windows 10 version 2004 or later, or Windows 11. The supplied x64 executable uses the .NET 9 Desktop Runtime. Keep the executable and its accompanying files together.

1. Turn on Bluetooth in Windows, then open **WrenBtDemo.exe** from the [release folder](Release%201.26.12.2/).
2. Disconnect any Android phone already using the board. Select **Search for WREN**. The first result is preselected. Check its Bluetooth name and address or choose another board, then select **Connect**.
3. The PIN field starts with the six-zero demo code. Replace it if your board uses a different PIN. Use **Show PIN** to check the entry. Windows may separately ask you to approve pairing. The app supplies the entered code when Windows asks it for the PIN.
4. Check that the board reports status, wired inputs and telemetry before moving either motor.

## Controls and readings

- Hold a direction button to extend or retract a motor. Release the button, move the pointer off it, or switch away from the window to end the request. The firmware also expires a request if renewals stop.
- **Hold to return upright** asks the board to retract both motors together for up to 11 seconds with matching firmware. Release to stop. Confirm the chair position visually.
- **Stop Bluetooth movement** cancels movement requested by this Windows session. The wired controller has priority.
- A green outline marks an enabled motor button. A solid green button indicates a wired press. Blue marks a direction held in the app or a direction the board reports during Return Upright. The separate **Board command** line reports the direction applied by firmware.
- Hold **Alert** for one second when it offers fault acknowledgement. The firmware decides whether the software latch can clear.
- The footer shows TMP102 temperature, supply voltage, the board firmware version and the Windows app version. Older firmware may display “Board version unavailable”. Stale telemetry closes the connection and disables movement.

## Build and edit

Install the **.NET 9 SDK**. The Windows SDK reference package is restored from NuGet. Visual Studio can open the project with the **.NET desktop development** workload.

From the Windows project folder:

```powershell
dotnet build .\WrenBtDemo.csproj -c Release
dotnet run --project .\WrenBtDemo.csproj
dotnet publish .\WrenBtDemo.csproj -c Release -r win-x64 --self-contained false
```

The publish output is under **bin/Release/net9.0-windows10.0.19041.0/win-x64/publish**. Run the executable from that folder or copy the full output folder. Neither PlatformIO nor the Android SDK is needed to build the Windows client.

| File | What it does |
| --- | --- |
| [Program.cs](Program.cs) | Starts Windows Forms. |
| [DemoForm.cs](DemoForm.cs) | Screen layout, board selection, button handling, colour feedback and command timing. |
| [WrenLink.cs](WrenLink.cs) | Bluetooth discovery, pairing, characteristic notifications, command writes and telemetry decoding. |
| [WrenBtDemo.csproj](WrenBtDemo.csproj) | Windows target and version displayed by the app. |
| [wren_logo.png](wren_logo.png) | The embedded WREN logo. |

If you change the BLE protocol, make matching changes in the clients and firmware. [WREN firmware protocol and build notes](../WREN%20ESP32-C5%20BLE%20Demo/README.md) · [Microsoft Windows GATT client guide](https://learn.microsoft.com/en-us/windows/apps/develop/devices-sensors/gatt-client)

## Bench check

Start with motor loads disconnected. Pair, check the readings, and exercise the wired buttons to verify their states. With motor power present, verify the direction outputs and confirm they stop on release, Stop, loss of focus and disconnect. Check a supported fault and its acknowledgement before connecting the motor loads. If Windows holds an old pairing record after a firmware change, remove it from Windows Bluetooth settings and search again.

Dave Williams, DitroniX 2019–2026. [ditronix.net](https://ditronix.net)
