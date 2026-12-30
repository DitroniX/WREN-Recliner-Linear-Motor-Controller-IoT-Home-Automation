# WREN C5 Home Android Community Beta

**Android app:** final beta <span style="white-space:nowrap">1.2612.6-beta.5</span> → stable <span style="white-space:nowrap">1.2612.8 (70)</span> (**30 December 2026**).

> **Board and Android beta closed — 30 December 2026.** Their diagnostic features are now released in stable **1.2612.8**. The archived board and Android beta versions are **unsupported**; use their stable replacements. Windows remains an active Community Beta.
>
> [Stable board firmware](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board) · [Stable Android APK](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20C5%20Home%20Android)

The WREN C5 Home Android app can be used on a compatible **Android phone or tablet**.

**Updated 30 December 2026 - Android app 1.2612.6-beta.5** fixes Wi-Fi power-status compatibility on the diagnostic firmware. It includes phone voltage traces and diagnostic sharing. It also makes post-fault control verification visible. This is a separate APK; the existing Google Play Home app and BLE Demo app remain available.

[Download Android Community Beta APK](<App 1.2612.6-beta.5/WREN-C5-Home-Android-1.2612.6-beta.5.apk>) | [Source ZIP](<App 1.2612.6-beta.5/WREN-C5-Home-Android-1.2612.6-beta.5-source.zip>) | [Browse source](<App 1.2612.6-beta.5/Source/>) | [Checksums](<App 1.2612.6-beta.5/SHA256SUMS.txt>) | [Test report](TEST-REPORT.md)

## What is different from the standard Android app?

| Area | Community Beta difference |
| --- | --- |
| Configuration | Outlined device/app/board groups, compact reverse controls and per-device handset-icon preference. This creates room for future options. |
| Diagnostics | Sectioned report with versions, current readings, configured name, short board reference and bounded recovery events. |
| Voltage monitoring | Adds recorded voltage history, a saved-fault marker, raw and averaged graphing, and PNG/CSV/text sharing. Existing live voltage and temperature readings are retained. |
| Fault recovery | Visibly muted movement controls, state-based checking feedback and an explicit Ready state. No automatic fault clearing or fixed countdown. |
| Beta identification | Grey BETA launcher icon and WREN C5 Home (Beta) heading; installs alongside the standard Home app. |

Per-device options are groundwork for a saved-device selector in a forthcoming release. This beta controls one board at a time and remembers the last selected board. Quick selection between saved devices is planned; it is not enabled here.

## Screenshots

<table>
<tr><th width="50%">About</th><th width="50%">Configuration</th></tr>
<tr><td width="50%"><img src="Images/WREN-C5-Android-beta-about.png" alt="Android beta About page, disconnected example" width="330"></td><td width="50%"><img src="Images/WREN-C5-Android-beta-configuration.png" alt="Android beta grouped Configuration page" width="330"></td></tr>
<tr><th>Diagnostics</th><th>Voltage trace</th></tr>
<tr><td><img src="Images/WREN-C5-Android-beta-diagnostics.png" alt="Android beta sectioned diagnostic report and privacy footer" width="330"></td><td><img src="Images/WREN-C5-Android-beta-trace.png" alt="Android beta recorded voltage trace and sharing controls" width="330"></td></tr>
</table>

All four screenshots use the same dimensions. About is shown disconnected so full network addresses are absent. The connected diagnostic examples deliberately include the configured test-device name and short board reference. Screenshot PNGs contain no embedded EXIF, GPS or camera metadata.

## Installation and connection

Use Android 13 or later and a Bluetooth LE-capable phone. The diagnostic trace features were checked with board firmware 1.2612.6 on hardware 1.2611.105. This APK does not flash the board. A board without the history service can use its compatible controls, but cannot supply the trace.

The beta installs alongside the stable Home and BLE Demo apps. Its slate-grey icon has a white ring and BETA label. The main screen reads WREN C5 Home (Beta). Android manages saved Bluetooth pairings; the app reconnects to the last selected board. Disconnect another Bluetooth control client before connecting the phone. Select the correct board and review its reported status before movement.

This is a debug-signed APK, not a Google Play update. The test phone's security software displayed a suspicious-app notice. That notice has not been classified as a false positive; no security protection was disabled. Source and checksums are supplied for review. The existing [Play early-access app](https://play.google.com/apps/testing/net.ditronix.wrenc5home) remains an alternative.

## Movement and fault recovery

Press and hold to move. Release to stop. STOP ends app-requested movement; wired inputs remain independent. A fault or unavailable connection visibly mutes the six movement controls.

Fault acknowledgement requires the deliberate one-second hold and the board's existing safe-clear conditions. The app never clears a recurring fault automatically. After acknowledgement it shows checking status with elapsed time. Movement remains inhibited until normal, stopped status and the corresponding post-clear STOP acknowledgement are confirmed. A fresh movement press is required. There is no artificial ten-second countdown. Failed verification disconnects rather than silently enabling movement.

A previously observed gap after fault clearance remains under investigation. This UI change is not proof of a firmware or hardware root cause and does not relax protection thresholds.

## Configuration

Outlined groups distinguish the selected device, app preferences and board settings. Motor-reverse controls share a row. Handset icons are per device; turn them off for generic motor labels on applications such as vents. Dark theme and Keep awake are app preferences. Dark theme is available in Configuration, not on the front page.

The normal configuration fits the tested phone without scrolling. Options wrap and scrolling is available for smaller screens or larger text. A saved multi-device quick selector is planned, not enabled in this release.

## Diagnostics and trace

Open About, then Diagnostics and share report. The report separates device identity, versions, current readings, Bluetooth, USB reference and recent recovery checks.

Trace downloads a snapshot while movement is stopped. Saved fault selects the retained fault capture; Latest selects the current circular history. A loading panel stays the same size when the graph arrives. Neither option clears history or the fault latch.

The graph shows raw voltage and a trailing five-sample average. Raw minima remain available. Time is relative to the board's recorded fault marker, or to the first sample for current history. Simulated captures are labelled. Up to 500 samples cover roughly ten seconds; actual span depends on sampling intervals. The trace does not contain a historical temperature or current waveform and cannot establish a fault's cause by itself.

The board retains a fault capture until it is explicitly cleared. A later fault does not automatically replace it. Export important captures first. The USB HISTCLEAR command re-arms history on a stopped board; it is separate from clearing the motor-fault latch.

## Sharing and privacy

The share title is WREN C5 voltage trace. Share opens Android's destination chooser with a PNG graph, CSV and text report. No destination is selected and nothing is sent automatically. Share is left of Close; Close stays bottom right.

Reports include the configured device name and the board's existing six-hex-digit discovery reference. The reference also helps identify an unnamed device. It is not a guarantee of global uniqueness or anonymity. A configured name can contain personal information, so review it before sharing.

Network names, IP addresses, full Bluetooth addresses and passwords are excluded. Device identity accompanies the report, CSV and graph so detached attachments remain attributable. CSV preserves raw ADC values and timestamps alongside converted and averaged voltage. Current supply/temperature readings are labelled separately from the historical capture. Recovery records contain bounded local timing/state events, not network credentials.

## Wi-Fi update

This version reads the diagnostic firmware’s separate Wi-Fi power characteristic. Manual enrollment, Wi-Fi off/on recovery and restoration after a board restart passed on the test rig. Windows remains a separate beta task. [Wi-Fi verification report](WIFI-VERIFICATION.md)

## Remaining qualification

The phone's working Wi-Fi debugging connection is separate from board Wi-Fi. Manual board Wi-Fi enrollment, power recovery and saved-network restoration were verified on 30 December 2026. Easy Connect and wider network coverage remain unqualified. A phone Record voltage history switch needs a matching Bluetooth firmware command; current firmware uses USB HISTON/HISTOFF. Turning recording off must not disable motor protection.

Wider phone/display/hardware coverage, multi-board switching, and longer independent runtime qualification remain open. See the [execution matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology) for scoped evidence.

[Community Beta overview](../) | [Existing Android guide](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Home-Android-Early-Access)
