# Stable release verification — 30 December 2026

Board firmware **1.2612.8**, hardware **1.2611.105**. Android release **1.2612.8 (70)**, minimum Android 13 and target API 36.

| Check | Result |
| --- | --- |
| Native ESPHome OTA | Encrypted uploads passed on both boards. Slots changed, saved network/API settings remained usable, and images reached valid boot state. |
| OTA authentication | An upload without the required per-device key was rejected; the active slot remained unchanged. |
| HTTPS update | The guarded ESPHome update entity installed 1.2612.8 from 1.2612.7 over certificate-verified HTTPS. |
| Factory image | Exact generic download written, hash-verified and booted on the USB-only spare. Outputs stayed stopped. Low motor-supply indication was expected on USB power. |
| Browser status | Read-only dashboard reported version 1.2612.8, connected Wi-Fi and stopped outputs. |
| USB control | Motor 2 requests in both directions were applied and stopped on release, without a fault. |
| Android control | Both 500 ms Motor 2 holds were applied over Bluetooth and stopped on release, without a fault. |
| Recovery | A labelled software event muted movement controls. Deliberate clear succeeded; Ready followed normal status and STOP acknowledgement after 257 ms. Outputs remained stopped. |
| History comparison | All 500 timestamps and raw ADC samples matched USB. The simulated-event label was retained. |
| Sharing | PNG, CSV and text attachments created locally. Text/CSV checks found no IP or full Bluetooth address. Nothing was sent. |
| Regression | All 19 recovery checks and 20 trace protocol/export checks passed. |
| Distribution | Production package/version, target API and signing identity checked separately from the parallel runtime test package. |

Runtime checks used the same release application source in a separate verification package, version 1.2612.8-rc.1, preserving an existing Play installation. The production APK is 1.2612.8 (70). Google Play approval and distribution are separate from the downloadable APK.

The controlled software event verifies recovery and transport. Earlier real obstruction tests, loaded Motor 2 checks, endurance records and plots remain in the [complete methodology](https://docs.ditronix.net/projects/wren/WREN-C5-Testing-and-Methodology) and [obstruction report](https://docs.ditronix.net/projects/wren/WREN-C5-Obstruction-Fault-Testing).

These results cover the stated configurations. Android movement checks used 500 ms holds; they do not promise that every shorter tap produces movement. Easy Connect and wider hardware/network coverage remain separate checks. RS485 commissioning and Windows qualification are deferred.

No network credentials, device API keys or phone-debug authorisations are included.
