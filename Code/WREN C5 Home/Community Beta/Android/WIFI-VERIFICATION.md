# Android and board Wi-Fi verification

## Wi-Fi and Android follow-up — 30 December 2026

Android **1.2612.6-beta.5 (69)** was installed on the test phone. COM4 remained on published board firmware **1.2612.6**. No candidate firmware was flashed and no protection threshold was changed.

| Check | Result and scope |
| --- | --- |
| Intended bench network | The phone reported connected, and a private comparison confirmed the intended network and an assigned address. Values were not retained. |
| Manual enrollment from Android | The updated phone sent the existing ESPHome credentials over authenticated Bluetooth. Joining and an assigned address were observed after about 32 seconds of polling. |
| Wi-Fi power and recovery | Off was read back from the board, Bluetooth remained available, and two reconnections were confirmed. One was observed after about 38 seconds; the second after about 21 seconds of final polling. These are UI observation intervals, not precise association/DHCP timings. |
| Restart with saved settings | COM4 was restarted without writing or erasing flash. Uptime reset and normal/stopped status were verified. The phone subsequently reported restored Wi-Fi with an assigned address. |
| Board health | An initial 90-second stopped monitor reported 88 healthy samples. A separately retained final 25-second capture contains 25 normal/stopped samples. No fault was cleared automatically. |
| Android screens and trace | Configuration, About, Diagnostics and latest-history Trace were checked. Sharing created PNG, CSV and text attachments locally; the latest CSV has 500 samples. No destination was selected. Text/CSV checks found no IPv4 or full Bluetooth address. |
| Bounded Motor 2 smoke check | Both directions were applied for 500 ms requests and stopped on release. COM4 captured commands 3, 0, 4, 0 with no fault and no forced-stop intervention. |
| Regression checks | All 19 recovery-state checks and 20 trace protocol/export checks passed. |

The Android Wi-Fi power control previously expected the older embedded power-state format. This firmware supplies a separate 5012 power characteristic. The update reads that value, confirms requested changes, and accepts OFF/CONNECTING setup states. Legacy status support remains.

The earlier Windows provisioning attempts include Bluetooth failures before credentials were sent. A masked editor value also differed from the revealed ESPHome value in one unsuccessful setup attempt. Those attempts cannot establish a firmware join cause. The verified phone checks succeeded with unchanged firmware, so the proposed Wi-Fi lifecycle firmware candidate remains unflashed and unqualified.

Interrupted Android screen inspections and one on request that remained off are retained as automation/test-path limitations. They are not counted as successful cycles or proof of a network rejection. Later explicit on and connection checks passed.

This completes the listed manual-enrollment and saved-network recovery checks on this board/phone/network combination. A deliberate factory erase, Easy Connect, external access-point loss and wider hardware/network coverage were not qualified in this follow-up. Windows remains a separate beta task.

Stable promotion is separate from passing these checks. The diagnostic board branch still lacks the stable dashboard, OTA updater and RS485 address commissioning. It must not be described as a complete stable replacement merely because Wi-Fi now works.

Credentials, network names/addresses, phone-debug authorisations and full Bluetooth identifiers are excluded from the published evidence and downloads.
