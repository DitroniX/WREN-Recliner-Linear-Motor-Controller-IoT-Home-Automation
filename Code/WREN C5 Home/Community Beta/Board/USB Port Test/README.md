# WREN C5 Home USB port test

[Download the Windows USB test utility](WREN-C5-Home-USB-Port-Test-1.0.zip?raw=true). A small .NET Framework 4 console program, separate from the Windows Bluetooth app. No Python is required to run it. It requires the board diagnostic firmware and opens serial at 115200, 8N1.

Default command-line mode is **read-only**: open, read history/connection status, close and reopen three times. Opening the executable interactively asks for a port; motor jogs run only after entering `TEST` with the rig clear. Close other serial programs first.

```text
WrenC5UsbPortTest.exe --port SERIAL_PORT
WrenC5UsbPortTest.exe --port SERIAL_PORT --motor-test --confirm-clear
```

The opt-in motor test makes eight short, bounded individual-motor requests, each followed by STOP, a read and port closure. Keep the mechanism clear and verify direction. Replies confirm requests/output records, not independent physical position. A timestamped local report records open/read/close results. USB device/driver failures are reported separately from board fault flags.

Useful firmware commands: `STOP`, `M1U`, `M1D`, `M2U`, `M2D`, `BOTHU`, `BOTHD`, `STATUS`, `CLEARFAULT`, `HISTSTAT`, `HISTCSV`, `HISTLATEST`, `HISTPAGE <index>`, `HISTCLEAR`. [Full command meanings, request expiry and CSV format](https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/WREN-C5-Home-USB-Control).

`CLEARFAULT` is an explicit safety-gated acknowledgement, not an instruction to bypass an unresolved obstruction. Only one process can hold a COM port at a time. The utility closes/disposes the handle in its completion/error path.
