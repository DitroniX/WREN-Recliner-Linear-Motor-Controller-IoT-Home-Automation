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

- Add history/fault timeline, voltage/temperature detail and privacy-conscious diagnostic sharing, then build/install/test the separate APK.
- Qualify rapid/multiple app presses and focus/reconnect behaviour; clarify press-and-hold instructions and STOP wording.
- Add compact reverse controls and optional open/close icons; move appearance settings into configuration as planned.
- Add an in-app Help/report panel with issue category, automatically collected non-private versions/diagnostic context and a free-text description.
- Open a pre-filled GitHub issue for the user to review and submit; normal GitHub issue creation requires the user's GitHub login. Do not embed a shared GitHub token or silently post reports.

The [execution matrix](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Testing-and-Methodology) remains the source for what was actually tested. Items here are not promises that an unfinished feature is already included.
