# WREN C5 Home Community Beta

**Updated 30 December 2026.** Community diagnostic builds for investigating motor behaviour, voltage dips and fault recovery. This release is offered separately from the current stable Home downloads.

| Component | Version / status | Download and information |
| --- | --- | --- |
| Board firmware | **1.2612.6 — community diagnostic beta**, hardware **1.2611.105** | [USB factory image and setup](Board/) |
| Windows Bluetooth app | **1.2612.6-beta.1**, Windows x64 | [Portable app and operating notes](Windows/) |
| Android Bluetooth app | **1.2612.6-beta.5**, Android 13+, separate APK | [Android APK, screenshots, differences and test report](Android/) |
| Testing | Completed, partial and open checks are distinguished | [Methods, full execution matrix, plots and measurement data](Testing/) |

The board beta is **installed by USB**. It does not offer or install OTA updates. The portable Windows package is downloaded manually. The stable OTA manifest is unchanged.

Start with the board's hardware revision and the [installation notes](Board/). The beta adds USB motor commands, explicit USB fault acknowledgement and a rolling voltage history, readable over USB or the Windows Bluetooth app. The Windows app adds themed configuration/diagnostic panels, fault markers, zoom, optional averaging and CSV/clipboard export.

## Qualification and limits

The motor qualification includes rigorous reversal/nudge patterns, a 31-minute mixed endurance run with cooling, loaded Motor 2 follow-ups and seven real Motor 1 obstruction captures. Separate final-package checks identify the published build. [Read the execution matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology).

This diagnostic branch is not a claim of complete stable-feature parity. Stable OTA/browser-dashboard support and RS485 address commissioning are not included in this branch; the RS485 port toggle remains available. DMX remains provisional and is not enabled in the app. Use the [current stable Home release](../) where those features are required.

Windows Bluetooth long holds can hit the app's strict write deadline on some runs, ending movement and requiring reconnect. This is a documented beta limitation; protections have not been relaxed to conceal it. The separate Android Community Beta adds recorded voltage traces and PNG/CSV/text sharing; the standard Play app keeps its existing feature set. Factory-fresh Wi-Fi/Easy Connect qualification is listed individually in the matrix.

## Feedback

[Report an issue](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/issues/new). Include board hardware/firmware, Windows or Android app version, motor/load arrangement, steps, expected result and actual result. Attach a diagnostic CSV or chart if useful. Include whether a fault was real or a labelled software test. Remove network credentials and other personal information from attachments.

For a feature request, identify **board firmware**, **Windows**, **Android** or **Home Assistant**, then describe the desired behaviour. [Remaining work and completed features](BACKLOG.md).

[Stable Home downloads](../) · [SHA-256 checksums](SHA256SUMS.txt) · [Testing wiki](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology)
