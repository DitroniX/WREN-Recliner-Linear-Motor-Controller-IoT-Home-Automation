# WREN C5 Home Community Beta

> **Board and Android beta closed — 30 December 2026.** Their diagnostic features are now released in stable **1.2612.8**. The archived board and Android beta versions are **unsupported**; use their stable replacements. Windows remains an active Community Beta.
>
> [Stable board firmware](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20ESP32-C5%20Home%20Board) · [Stable Android APK](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/tree/main/Code/WREN%20C5%20Home/WREN%20C5%20Home%20Android)

**Updated 30 December 2026.** Windows remains available for community testing. The board and Android downloads below are historical diagnostic builds retained for reference.

## Beta to stable release

| Component | Final community beta | Stable release / status | Downloads |
| --- | --- | --- | --- |
| Board firmware | <span style="white-space:nowrap">1.2612.6</span> | <span style="white-space:nowrap">1.2612.8</span> — released 30 December 2026 | [Stable firmware](../WREN%20ESP32-C5%20Home%20Board/) · [Archived beta](Board/) |
| Android phone/tablet app | <span style="white-space:nowrap">1.2612.6-beta.5</span> | <span style="white-space:nowrap">1.2612.8 (70)</span> — released 30 December 2026 | [Stable APK and source](../WREN%20C5%20Home%20Android/) · [Archived beta](Android/) |
| Windows app | <span style="white-space:nowrap">1.2612.6-beta.1</span> | **Active beta; stable release pending** | [Windows beta](Windows/) |

The board beta is **installed by USB**. It does not offer or install OTA updates. The portable Windows package is downloaded manually. Archived diagnostic downloads remain available; the stable OTA feed now offers 1.2612.8.

The archived [board installation notes](Board/) describe the historical diagnostic build. That beta added USB motor commands, explicit USB fault acknowledgement and a rolling voltage history, readable over USB or the Windows Bluetooth app. The Windows app adds themed configuration/diagnostic panels, fault markers, zoom, optional averaging and CSV/clipboard export.

## Qualification and limits

The motor qualification includes rigorous reversal/nudge patterns, a 31-minute mixed endurance run with cooling, loaded Motor 2 follow-ups and seven real Motor 1 obstruction captures. Separate final-package checks identify the published build. [Read the execution matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology).

This diagnostic branch is not a claim of complete stable-feature parity. Stable OTA/browser-dashboard support and RS485 address commissioning are not included in this branch; the RS485 port toggle remains available. DMX remains provisional and is not enabled in the app. Use the [current stable Home release](../) where those features are required.

The new Windows application remains a separate Community Beta under investigation. Its qualification does not determine the board firmware or Android results. Detailed Windows transport findings are retained locally. The Android Community Beta includes voltage traces, sharing and separately documented Wi-Fi verification.

## Feedback

[Report an issue](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/issues/new). Include board hardware/firmware, Windows or Android app version, motor/load arrangement, steps, expected result and actual result. Attach a diagnostic CSV or chart if useful. Include whether a fault was real or a labelled software test. Remove network credentials and other personal information from attachments.

For a feature request, identify **board firmware**, **Windows**, **Android** or **Home Assistant**, then describe the desired behaviour. [Remaining work and completed features](BACKLOG.md).

[Stable Home downloads](../) · [SHA-256 checksums](SHA256SUMS.txt) · [Testing wiki](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology)
