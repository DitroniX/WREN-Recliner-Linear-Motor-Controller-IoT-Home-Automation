# WREN C5 Home beta work record

## Completed for this diagnostic stage

- Board USB motor requests/STOP, renewable lease, status, explicit guarded fault clear, saved/latest CSV history and nominal divider correction.
- Rolling ten-second voltage history, real event marker, labelled software stimulus and board-temperature monitoring.
- Rigorous switching, mixed endurance, loaded M2 follow-ups, USB open/close/reopen and seven real controlled-obstruction captures.
- Windows Home Bluetooth connection/readings, configuration, themed panels/Close/footer, fault timeline, zoom/averaging, export/share and independent connection indicators.
- Consolidated methods, execution matrix, plots, numeric measurement archive and metadata-free test-rig photographs.

## Board firmware follow-up

- Bring this diagnostic branch to full stable-feature parity before promoting it as a stable replacement, including dashboard and RS485 commissioning/address support.
- Qualify multi-board individual/group/broadcast behaviour and provisional DMX with compatible equipment; document physical user-button functions and app-versus-wired multi-button behaviour separately.
- Extend exact meter calibration and independent high-speed supply/current measurement; retain unchanged protection thresholds while investigating the customer's board-specific fault.
- Additional resistive-load endurance, one-hour qualification, wider board/supply/actuator coverage and separately recorded Home Assistant integration tests.

## Windows follow-up

- Migrate the existing .NET 9 build to a supported runtime before stable promotion; the present beta retains its tested toolchain.

- Resolve/qualify longer Bluetooth holds and strict write-deadline behaviour across adapters; retain fail-safe stopping.
- Complete any open Wi-Fi/Easy Connect/low-resolution display checks shown in the matrix and wider installation/adapter testing.

## Android diagnostic update

Released Android 1.2612.6-beta.5 includes circular-history download, raw/averaged fault graph, PNG/CSV/text sharing, grouped configuration, per-device icon preference, hold instructions, explicit recovery-state feedback and clear Beta identification. A manual fault-clear/control check was confirmed by the user and the app's readiness record.

Remaining work:

- Investigate the earlier physical-test wait after clearing a fault without assuming a root cause.
- Add an authenticated Bluetooth recorder on/off command and read-back to matching firmware; current firmware uses USB HISTON/HISTOFF.
- Qualify wider phones, larger fonts, long sessions, focus/reconnect combinations and multiple boards.
- Add the planned saved-device selector, preserving one selected control target and fresh-press behaviour.
- Add a reviewed issue/report flow with free-text context. Reports must remain user-initiated; no shared GitHub token or silent submission.

The [execution matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology) remains the source for what was actually tested. Items here are not promises that an unfinished feature is already included.

## Wi-Fi follow-up — 30 December 2026

Manual enrollment through Android, confirmed Wi-Fi power/read-back, two observed recoveries and saved-network restoration after restart passed on board firmware 1.2612.6. Android beta.5 fixes power-status compatibility. Easy Connect, access-point interruption and wider network coverage remain separate. Windows is deferred. The diagnostic branch’s stable-feature parity items above still apply.
