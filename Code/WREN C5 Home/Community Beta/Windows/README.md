# WREN C5 Home Windows community beta

Version **1.2612.6-beta.1**, Windows 10 version 2004 or later / Windows 11, x64 and Bluetooth LE.

[Download the portable ZIP](WREN-C5-Home-Windows-1.2612.6-beta.1-win-x64.zip?raw=true) · [SHA-256 checksums](../SHA256SUMS.txt)

Extract the whole ZIP to a folder, then run **WrenC5Home.exe** with its accompanying files. This package uses the **.NET 9 Desktop Runtime (x64)**. It is an unsigned community beta, not an installer. This build retains the existing .NET 9 toolchain; [Microsoft now marks .NET 9 as out of support](https://dotnet.microsoft.com/en-us/download/dotnet/9.0). Migration to a supported runtime is tracked before stable promotion. Disconnect another phone/controller before connecting Windows; the board supports one controlling Bluetooth connection at a time.

## Connect and operate

1. Select **Search for WREN**, choose the intended board and connect with its PIN. The initial Home default is `000000`; use the board's configured PIN if changed.
2. Check the reported board version, healthy status and live supply/temperature. Bluetooth, Wi-Fi and Home Assistant indicators are independent.
3. Press and hold a motor control; release, leave the control or switch away to stop the app request. The board independently expires unrenewed requests. **STOP APP MOVEMENT** cancels this app's movement; it is not a hardware emergency-stop circuit. Physical controls retain priority.
4. Use **Configuration** for board name, wired timed-close, Wi-Fi and firmware-supported port settings, plus local reverse/appearance/keep-awake/auto-connect preferences. Unsupported address/DMX controls remain disabled.

## Configuration and diagnostic changes

- Themed, grouped configuration with common rounded Close buttons at bottom right and a shared company/copyright footer.
- Separate text status panel and fault acknowledgement, rounded motor/action groups and a compact Android link; unchanged status does not flicker on every refresh.
- About identifies Windows and board versions separately.
- **Read saved history** retains the fault trace; **Read latest 10 s** refreshes the current circular buffer. Latest reads do not overwrite a saved fault.
- Voltage/time axes and grids, raw min/max markers, a fault-trigger marker and nearest-sample tooltips.
- Drag or use the mouse wheel to zoom; double-click or **Reset zoom** to restore the full trace.
- **Average display** uses a nine-sample moving average for the line while preserving raw peak markers and the fault marker.
- **Export CSV** saves numeric data. **Share** copies a chart and summary to the clipboard for you to paste; it does not automatically post to GitHub or send a report.
- Motor writes/STOP take priority over subsequent diagnostic pages. Downloads pause while a movement request is active and resume after release.

## Verified and remaining limitations

Real 500-sample physical fault captures were read through the Windows Bluetooth client and matched the USB exports sample-for-sample. Configuration changes/read-back/restoration, live telemetry, latest refresh, retained fault history and short motor commands have been exercised. [Full matrix and measured timings](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology).

Longer Bluetooth holds are not fully qualified: some runs exceeded the app's strict 300 ms command deadline. A timeout ends the session/movement and requires reconnect; it must not be treated as a motor-driver fault. Windows service discovery/bond recovery may need a second attempt after a firmware change. Factory Wi-Fi enrollment and Easy Connect are listed separately in the matrix. A loss of connection disables movement and marks network indications unavailable.

The board needs the matching diagnostic firmware to supply detailed history. Existing Home firmware can provide its supported controls/readings but may omit newer characteristics. [Board beta](../Board/) · [Android status](../Android/) · [Report an issue](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/issues/new).

The downloaded app DLL was also tested directly against the final 1.2612.6 board: four individual motor directions acknowledged in 33.2–61.4 ms, settings restored, 500 saved samples retained after current-history refresh, zero disconnects and a stopped final output. [Machine-readable verification](../Testing/Published-Windows-Verification.json).
