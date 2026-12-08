# WREN C5 BLE Demo for Windows

Windows app **v1.2612.7** is a Windows Forms client for the WREN ESP32-C5 BLE Demo firmware. It shares the Android app’s Bluetooth protocol. The main window keeps the controls and telemetry in view in both light and dark themes. The app version is shown below the theme checkbox.

Use the [BLE Demo quick start](../Readme.md) if you still need to set up the board.

![Windows app connected to a WREN board](../Images/WREN%20Windows%20connected%202026-12-06.png)

## Windows downloads

| App version | Status | Windows x64 installer | Portable files |
| --- | --- | --- | --- |
| **1.2612.7** | Current | [Download MSI](Release%201.2612.7/WREN%20C5%20BLE%20Demo%201.2612.7%20Setup%20x64.msi?raw=true) | [Release folder](Release%201.2612.7/) |
| 1.2612.6 | Archived | [Download MSI](Archive/Release%201.2612.6/WREN%20C5%20BLE%20Demo%201.2612.6%20Setup%20x64.msi?raw=true) | [Release folder](Archive/Release%201.2612.6/) |
| 1.2612.5 | Archived | — | [Release folder](Archive/Release%201.2612.5/) |


## Install the Windows app

Use an x64 PC with Bluetooth Low Energy running Windows 10 version 2004 or later, or Windows 11.

1. Download and open the [Windows x64 installer (.msi)](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/raw/main/Code/WREN%20C5%20BLE%20Demo/WREN%20C5%20BLE%20Demo%20Windows/Release%201.2612.7/WREN%20C5%20BLE%20Demo%201.2612.7%20Setup%20x64.msi). It installs v1.2612.7 with the required .NET runtime and adds **WREN C5 BLE Demo** to Start.
2. Follow the installer prompts. Installation requires administrator approval.
3. Open **WREN C5 BLE Demo** from Start or use the desktop shortcut with the round purple WREN icon.

### If Windows SmartScreen appears

The v1.2612.7 MSI is unsigned. Follow these steps if you downloaded it from the official GitHub link above. Select any screenshot to view it full size. The screenshots show an earlier installer.

<table>
  <tr>
    <td><a href="../Images/WREN-Windows-SmartScreen-More-info.png"><img src="../Images/WREN-Windows-SmartScreen-More-info.png" width="200" alt="SmartScreen warning showing the More info link"></a></td>
    <td><strong>1. Select More info.</strong> Windows will show the installer name and publisher.</td>
  </tr>
  <tr>
    <td><a href="../Images/WREN-Windows-SmartScreen-Run-anyway.png"><img src="../Images/WREN-Windows-SmartScreen-Run-anyway.png" width="200" alt="SmartScreen showing the WREN MSI and Run anyway button"></a></td>
    <td><strong>2. Select Run anyway.</strong> First check that the application shown is <strong>WREN C5 BLE Demo 1.2612.7 Setup x64.msi</strong>. Windows shows <strong>Unknown publisher</strong> for this build.</td>
  </tr>
  <tr>
    <td><a href="../Images/WREN-Windows-UAC.png"><img src="../Images/WREN-Windows-UAC.png" width="200" alt="Windows User Account Control prompt for the WREN installer, with the local username redacted"></a></td>
    <td><strong>3. Approve User Account Control.</strong> Windows may ask for administrator permission. If the prompt names the WREN MSI you downloaded from the official link, select <strong>Yes</strong> to continue installing.</td>
  </tr>
</table>

For a portable setup, download all files in the [release folder](Release%201.2612.7/) except the MSI, keep them together, and run **WrenBleDemo.exe**. The portable files require the [.NET 9 Desktop Runtime](https://dotnet.microsoft.com/en-us/download/dotnet/9.0).

[Archived Windows builds](Archive/) are kept for reference. For a new installation, use the current installer above.

## Connect to WREN

1. Turn on Bluetooth in Windows and start WREN C5 BLE Demo.
2. Disconnect any Android phone already using the board. Select **Search for WREN**. The first result is preselected and highlighted in light green. Check its Bluetooth name and address or choose another board, then select **Connect**.
3. The PIN field starts with the six-zero demo code. Replace it if your board uses a different PIN. Use **Show PIN** to check the entry. Windows may separately ask you to approve pairing. The app supplies the entered code when Windows asks it for the PIN.
4. Check the green connected address, board status, wired inputs and footer telemetry before moving either motor. The board firmware version is in **About**.

## Controls and readings

- Hold a direction button to extend or retract a motor. Release the button, move the pointer off it, or switch away from the window to end the request. The firmware stops app movement on disconnect or after 350 ms without a renewal.
- **Hold to Close** retracts both motors and **Hold to Open** extends both motors for up to 11 seconds while held, with compatible firmware. Release to stop. The board has no position feedback. Check the travel directions and end stops before connecting the load.
- **Stop app movement** cancels movement requested by this Windows session. The wired controller has priority.
- Motor 1 uses a light-blue button and Motor 2 uses a yellow button when movement is available. A solid green button indicates a wired press. Blue marks a direction held in the app or a direction the board reports during a combined hold. The separate **Board command** line reports the direction applied by firmware.
- The alert shows **Not connected** while disconnected and names the reported fault when connected. If it offers **Hold 1 second to clear**, release the wired controls and hold it once the board is idle and the fault condition has cleared. Firmware v1.2612.5 can also report which output was active at the motor drive trip.
- The footer shows board temperature, supply voltage and copyright. Stale telemetry closes the connection and disables movement.
- Open **About** for the app and board versions, support links, the Android download and the configuration options. **Motor 1 reverse** and **Motor 2 reverse** swap the individual Up and Down controls for the selected board until the Windows app closes. The combined controls still use the board’s retract and extend commands.
- The QR code in **About** opens [Google Play Alpha](https://play.google.com/apps/testing/net.ditronix.wrenc5bledemo). Use **Direct APK on GitHub** for manual installation. **Android app on GitHub** on the main screen opens the Android project folder.
- Use **Dark** to switch the theme. Dark is the default. A theme change ends any held movement request and keeps the BLE connection open. Movement requires a fresh press. **Keep awake** in **About** keeps the display awake while using the app.

## Bench check

1. Start with motor loads disconnected. Pair, check the readings and exercise the wired buttons. Check that **Board command** and the wired button display report the applied command and physical inputs separately.
2. With motor power present, verify each direction output and both combined commands. Confirm app movement stops on release, **Stop App Movement**, loss of focus, a theme change and disconnect. Check wired priority.
3. If the board reports a latched motor drive fault, correct the cause and release the wired controls. Clear it only when the board is idle and healthy and the alert offers acknowledgement. You can also hold **PROGRAM** on the board for one second. Confirm the outputs remain stopped and use a fresh press to move again. Tap **Stop App Movement** or reconnect after a physical acknowledgement if needed.
4. If Windows holds an old pairing record after a firmware change, remove it in Windows Bluetooth settings and search again.

## Build and edit

Install the **.NET 9 SDK**. The Windows SDK reference package is restored from NuGet. Visual Studio can open the project with the **.NET desktop development** workload.

Open the [Source folder](Source/) and run:

```powershell
dotnet build .\WrenBleDemo.csproj -c Release
dotnet run --project .\WrenBleDemo.csproj
dotnet publish .\WrenBleDemo.csproj -c Release -r win-x64 --self-contained false
```

The publish output is under **bin/Release/net9.0-windows10.0.19041.0/win-x64/publish**. Run the executable from that folder or copy the full output folder. Neither PlatformIO nor the Android SDK is needed to build the Windows client.

To rebuild the MSI, install the [WiX 5.0.2 CLI](https://www.nuget.org/packages/wix/5.0.2) and run these commands from the Source folder. The [installer definition](Source/Installer/Package.wxs) packages the self-contained x64 output.

```powershell
dotnet publish .\WrenBleDemo.csproj -c Release -r win-x64 --self-contained true -o .\bin\installer-payload
$payload = (Resolve-Path .\bin\installer-payload).Path
wix build .\Installer\Package.wxs -arch x64 -d "Payload=$payload" -d "AppIcon=./wren_demo.ico" -o ".\bin\WREN C5 BLE Demo 1.2612.7 Setup x64.msi"
```

| File | What it does |
| --- | --- |
| [Program.cs](Source/Program.cs) | Starts Windows Forms. |
| [DemoForm.cs](Source/DemoForm.cs) | Screen layout, board selection, button handling, colour feedback and command timing. |
| [WrenLink.cs](Source/WrenLink.cs) | Bluetooth discovery, pairing, characteristic notifications, command writes and telemetry decoding. |
| [WrenBleDemo.csproj](Source/WrenBleDemo.csproj) | Windows target and version displayed by the app. |
| [wren_logo.png](Source/Images/wren_logo.png) | The embedded WREN logo. |

If you change the BLE protocol, make matching changes in the clients and firmware. [WREN firmware protocol and build notes](../WREN%20ESP32-C5%20BLE%20Demo%20Board/README.md) · [Microsoft Windows GATT client guide](https://learn.microsoft.com/en-us/windows/apps/develop/devices-sensors/gatt-client)

---

Dave Williams · DitroniX · IoT Home Automation · [ditronix.net](https://ditronix.net/) · 2019 - 2026
