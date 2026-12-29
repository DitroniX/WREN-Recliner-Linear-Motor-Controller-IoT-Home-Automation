# Android Community Beta verification

**Android 1.2612.6-beta.4 - 29 December 2026**

The APK was built and signature-verified, installed over the paired phone Wi-Fi link, and checked with board firmware 1.2612.6 on hardware 1.2611.105. Board firmware was unchanged. Phone-to-board control remains Bluetooth.

| Check | Evidence and scope |
| --- | --- |
| Voltage decoder/export | 20 checks passed: 500 samples, calibration, averaging, malformed packets, timestamp rollover, identity columns and safe CSV name quoting. |
| Recovery state | 19 checks passed, including stale STOP acknowledgement rejection and no timer-based readiness. |
| Manual fault clear | User confirmed the fault clears and the app works. The local event record confirms the hold threshold, normal/stopped status and post-clear STOP acknowledgement; Ready occurred 211 ms after verification began in this one stopped software-fault check. |
| Muted controls | All six movement controls were visually muted during the labelled software fault; capture recorded no movement. |
| Screens and identity | Final main heading is WREN C5 Home (Beta). Configuration, About, sectioned Diagnostics and Trace navigation were checked. Reports include configured name and short reference; privacy wording discloses this. |
| Prior live trace consistency | Beta.3 exported all 500 timestamps and raw ADC values identically to USB. That remains scoped to beta.3; it is not relabelled as a new beta.4 endurance result. |
| Prior bounded Motor 2 check | Beta.3 applied both directions and stopped on release, with no fault or forced-stop intervention. |
| Installation | Separate app ID retains the stable Home and BLE Demo installations; grey BETA icon is user-approved. Source, APK and SHA-256 files identify the release. |

Automated injected holds ended before the one-second threshold, including one at approximately 987 ms. This is recorded as an automation limitation, not a passed app clear or a board failure. The manual check provides the clear evidence. The 211 ms observation is app readiness after the clear request, not physical motor-fault propagation timing or proof that the earlier physical-test wait is resolved.

No automatic recurring-fault clear, altered protection threshold, new board flash or deliberately obstructed movement was used in this release check. The existing recorded fault history was retained. Screenshots and downloads contain no Wi-Fi credentials or debugging pairing authorisations.

## Continuing limits

Wider phones/display scaling, multi-board selection, longer independent runtime and board Wi-Fi enrollment remain open. The phone's working Wi-Fi debugging link does not qualify board Wi-Fi. The Bluetooth recording switch needs matching firmware. Historical voltage is not a temperature/current timeline and does not establish a fault cause.

The phone security app flagged the debug-signed preview. The notice was dismissed with Cancel as requested; no protection settings changed. It has not been classified as a false positive. Source and checksums are supplied for review.
