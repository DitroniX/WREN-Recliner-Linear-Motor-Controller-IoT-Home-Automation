# Android Community Beta verification

**Android 1.2612.6-beta.4 - 29 December 2026**

The APK was built and signature-verified, installed over the paired phone Wi-Fi link, and checked with board firmware 1.2612.6 on hardware 1.2611.105. Board firmware was unchanged. Phone-to-board control remains Bluetooth.

| Check | Evidence and scope |
| --- | --- |
| Voltage decoder/export | 20 checks passed: 500 samples, calibration, averaging, malformed packets, timestamp rollover, identity columns and safe CSV name quoting. |
| Recovery state | 19 checks passed, including stale STOP acknowledgement rejection and no timer-based readiness. |
| Manual fault clear | An operator check verified fault clearance and normal app operation. The local event record confirms the hold threshold, normal/stopped status and post-clear STOP acknowledgement; Ready occurred 211 ms after verification began in this one stopped software-fault check. |
| Muted controls | All six movement controls were visually muted during the labelled software fault; capture recorded no movement. |
| Screens and identity | Final main heading is WREN C5 Home (Beta). Configuration, About, sectioned Diagnostics and Trace navigation were checked. Reports include configured name and short reference; privacy wording discloses this. |
| Prior live trace consistency | Beta.3 exported all 500 timestamps and raw ADC values identically to USB. That remains scoped to beta.3; it is not relabelled as a new beta.4 endurance result. |
| Prior bounded Motor 2 check | Beta.3 applied both directions and stopped on release, with no fault or forced-stop intervention. |
| Installation | Separate app ID retains the stable Home and BLE Demo installations; grey BETA icon is user-approved. Source, APK and SHA-256 files identify the release. |

Automated injected holds ended before the one-second threshold, including one at approximately 987 ms. This is recorded as an automation limitation, not a passed app clear or a board failure. The manual check provides the clear evidence. The 211 ms observation is app readiness after the clear request, not physical motor-fault propagation timing or proof that the earlier physical-test wait is resolved.

No automatic recurring-fault clear, altered protection threshold, new board flash or deliberately obstructed movement was used in this release check. The existing recorded fault history was retained. Screenshots and downloads contain no Wi-Fi credentials or debugging pairing authorisations.

## Continuing limits

Wider phones/display scaling, multi-board selection, longer independent runtime and board Wi-Fi enrollment remain open. The phone's working Wi-Fi debugging link does not qualify board Wi-Fi. The Bluetooth recording switch needs matching firmware. Historical voltage is not a temperature/current timeline and does not establish a fault cause.

The phone security app flagged the debug-signed preview. The notice was dismissed with Cancel during the test; no protection settings changed. It has not been classified as a false positive. Source and checksums are supplied for review.

## Wi-Fi and Android follow-up — 30 December 2026

Android **1.2612.6-beta.5 (69)** was installed on the test phone. The test-rig board remained on published board firmware **1.2612.6**. No candidate firmware was flashed and no protection threshold was changed.

| Check | Result and scope |
| --- | --- |
| Intended bench network | The phone reported connected, and a private comparison confirmed the intended network and an assigned address. Values were not retained. |
| Manual enrollment from Android | The updated phone sent the existing ESPHome credentials over authenticated Bluetooth. Joining and an assigned address were observed after about 32 seconds of polling. |
| Wi-Fi power and recovery | Off was read back from the board, Bluetooth remained available, and two reconnections were confirmed. One was observed after about 38 seconds; the second after about 21 seconds of final polling. These are UI observation intervals, not precise association/DHCP timings. |
| Restart with saved settings | The test-rig board was restarted without writing or erasing flash. Uptime reset and normal/stopped status were verified. The phone subsequently reported restored Wi-Fi with an assigned address. |
| Board health | An initial 90-second stopped monitor reported 88 healthy samples. A separately retained final 25-second capture contains 25 normal/stopped samples. No fault was cleared automatically. |
| Android screens and trace | Configuration, About, Diagnostics and latest-history Trace were checked. Sharing created PNG, CSV and text attachments locally; the latest CSV has 500 samples. No destination was selected. Text/CSV checks found no IPv4 or full Bluetooth address. |
| Bounded Motor 2 smoke check | Both directions were applied for 500 ms requests and stopped on release. USB serial capture recorded commands 3, 0, 4, 0 with no fault and no forced-stop intervention. |
| Regression checks | All 19 recovery-state checks and 20 trace protocol/export checks passed. |

The Android Wi-Fi power control previously expected the older embedded power-state format. This firmware supplies a separate 5012 power characteristic. The update reads that value, confirms requested changes, and accepts OFF/CONNECTING setup states. Legacy status support remains.

The verified Android manual-enrollment and recovery checks succeeded with unchanged board firmware. Windows application qualification is separate and remains deferred. Detailed Windows investigation notes are retained locally.

Interrupted Android screen inspections and one on request that remained off are retained as automation/test-path limitations. They are not counted as successful cycles or proof of a network rejection. Later explicit on and connection checks passed.

This completes the listed manual-enrollment and saved-network recovery checks on this board/phone/network combination. A deliberate factory erase, Easy Connect, external access-point loss and wider hardware/network coverage were not qualified in this follow-up. Windows remains a separate beta task.

Stable promotion is separate from passing these checks. The diagnostic board branch still lacks the stable dashboard, OTA updater and RS485 address commissioning. It must not be described as a complete stable replacement merely because Wi-Fi now works.

Credentials, network names/addresses, phone-debug authorisations and full Bluetooth identifiers are excluded from the published evidence and downloads.
