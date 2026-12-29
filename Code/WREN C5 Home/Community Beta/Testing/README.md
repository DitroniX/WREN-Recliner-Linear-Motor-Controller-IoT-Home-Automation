# WREN C5 Home testing and methodology

[Complete test methodology and execution matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology)

The wiki consolidates normal use, rapid nudges/reversals, individual/dual/overlapping motor commands, long commands, cooling, loaded Motor 2 follow-ups, mixed endurance, USB connection/command tests, Bluetooth responsiveness, real fault repetition and diagnostic readout/export. It identifies passed, partial and open checks, build versions, measurements and limitations.

[Download numeric measurement data](WREN-C5-Home-measurements-2026-12-29.zip?raw=true) · [Physical fault report and timing plots](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Obstruction-Fault-Testing) · [USB command reference](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Home-USB-Control).

The rig supports unloaded, spring-loaded, controlled obstruction and resistive-load configurations. A resistive load permits quiet, repeatable electrical/endurance tests; motor tests cover startup, reversal and mechanical-load effects. Not every available configuration has a completed result. Photographs published on the wiki have metadata removed, and source photographs remain unchanged.

Recorded voltage samples and board temperature are useful diagnostics, not an oscilloscope trace, motor-current measurement or driver-junction temperature. No recorded unexplained motor-driver fault occurred in the completed mixed endurance profile. Deliberately obstructing M1 produced repeatable physical faults; that does not establish the cause of a customer's unexplained normal-use fault.

## Android Community Beta - 29 December 2026

[Android changes, four-screen gallery and download](../Android/) | [Scoped verification report](../Android/TEST-REPORT.md). Android 1.2612.6-beta.4 includes the voltage trace, sharing, grouped configuration and state-based recovery feedback. Manual results, unit checks, earlier beta.3 comparisons and continuing qualification limits are distinguished.
