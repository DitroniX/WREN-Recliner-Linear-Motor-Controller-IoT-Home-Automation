# WREN C5 Home for Android

**Stable release 1.2612.8 (70) — 30 December 2026.** For compatible Android phones and tablets running Android 13 or later.

[Signed APK](1.2612.8/WREN-C5-Home-Android-1.2612.8.apk) · [Source ZIP](1.2612.8/WREN-C5-Home-Android-1.2612.8-source.zip) · [Source](1.2612.8/Source/) · [Checksums](1.2612.8/SHA256SUMS.txt) · [Release verification](RELEASE-VERIFICATION.md)

## Update an existing Google Play installation

<p><a class="code-download" href="https://play.google.com/store/apps/details?id=net.ditronix.wrenc5home">Check for updates in Google Play</a></p>

Open this link on your Android phone or tablet. Tap **Update** if Google Play offers it. You can install an available update manually without waiting for automatic updates.

**Google Play status — 30 December 2026:** version **1.2612.8 (70)** is available to enrolled early-access testers.

Use the Google account enrolled in the test. [Join the test](https://play.google.com/apps/testing/net.ditronix.wrenc5home) with that account if you have been added to the tester list.

If Play shows **Open** instead of **Update**, it is not currently offering a newer version to that account and device. Check that you are using your tester account, then try again later. This link opens the listing; it cannot force Google Play to make an update available.

## Version history

| Release | Version | Released | What changed |
| --- | --- | --- | --- |
| **Current stable APK** | <span style="white-space:nowrap">1.2612.8 (70)</span> | <span style="white-space:nowrap">30 December 2026</span> | Adds diagnostic reports and recorded voltage traces. Includes fault markers, averaging and PNG/CSV/text sharing. Groups configuration options and makes fault-recovery status clearer. |
| Previous published Android release | <span style="white-space:nowrap">1.2612.4 (63)</span> | <span style="white-space:nowrap">8 December 2026</span> | Bluetooth motor controls, configuration and board Wi-Fi setup. The About panel shows live supply voltage and PCB temperature. This is the baseline for the additions listed above. |

The version includes the Android build number in brackets. Google Play availability is managed separately from the direct APK download.

## Included in this release

- Grouped Configuration panels distinguish per-device options from app preferences. Motor-reversal options share a row, with Close at the bottom right.
- Diagnostics identify the configured name, short board reference, versions, supply voltage, PCB temperature and recovery events.
- Trace downloads current voltage history or a saved fault capture. It shows the event marker, raw readings and optional averaging.
- Share creates a PNG graph, CSV samples and text report. It includes the configured name and short reference. Network names, passwords, IP addresses and full Bluetooth addresses are omitted.
- Movement controls are muted during recovery. They become available after normal status and the post-clear STOP acknowledgement. No automatic fault clearing is added.
- Board Wi-Fi setup confirms reported power and connection state, retaining earlier status-format compatibility.
- Firmware-update signalling has a separate authenticated command on diagnostic firmware, preserving the history interface.

The stable Home icon retains the official WREN logo, purple colour and white ring. The grey BETA icon belongs to the archived beta.

Per-device options provide room for future expansion. This release controls one board at a time; a saved-device selector is planned.

## Screenshots

<table>
<tr><th width="50%">About — disconnected example</th><th width="50%">Configuration</th></tr>
<tr><td width="50%" align="center"><img src="../Images/Android-1.2612.8/about-disconnected.png" width="330" alt="WREN C5 Home 1.2612.8 About, disconnected example"></td><td width="50%" align="center"><img src="../Images/Android-1.2612.8/configuration.png" width="330" alt="Grouped per-device and app configuration options"></td></tr>
<tr><th width="50%">Diagnostics</th><th width="50%">Recorded voltage trace</th></tr>
<tr><td width="50%" align="center"><img src="../Images/Android-1.2612.8/diagnostics.png" width="330" alt="Sectioned report with versions, voltage, temperature and a separate privacy footer"></td><td width="50%" align="center"><img src="../Images/Android-1.2612.8/trace.png" width="330" alt="Saved simulated-fault voltage trace with raw samples, averaging and sharing"></td></tr>
</table>

Screenshots use the release application code in a parallel verification package. The trace example is explicitly simulated.

## Installation and Google Play

The signed APK is available directly above. Google Play manages updates to Play-installed copies and may use a different signing certificate. A direct APK may therefore be unable to replace a Play installation. Keep the Play copy and use its Play update route.

For a Play-installed copy, use [Check for updates in Google Play](#update-an-existing-google-play-installation) above. The direct APK remains a separate installation route.

## Build from source

Use JDK 17, Gradle 8.11.1, Android SDK API 36 and Build Tools 35.0.0. Configure your SDK location locally.

The assembleDebug task builds a parallel developer package. For signed production builds, provide WREN_UPLOAD_KEYSTORE, WREN_UPLOAD_ALIAS and WREN_UPLOAD_PASSWORD privately, then build assembleRelease and bundleRelease. No signing key, device API key or Wi-Fi credential is included.

[Bluetooth and diagnostics guide](https://docs.ditronix.net/projects/wren/WREN-C5-Home-Bluetooth) · [Board firmware](../WREN%20ESP32-C5%20Home%20Board/) · [Testing and methodology](https://docs.ditronix.net/projects/wren/WREN-C5-Testing-and-Methodology)
