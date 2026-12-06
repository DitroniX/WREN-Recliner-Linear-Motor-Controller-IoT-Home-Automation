[CmdletBinding()]
param(
    [string]$Port,
    [string]$Image = (Join-Path $PSScriptRoot 'WREN-C5-BLE-Demo-1.2612.5-factory.bin')
)

$ErrorActionPreference = 'Stop'

if (-not (Test-Path -LiteralPath $Image -PathType Leaf)) {
    throw "Firmware image not found: $Image. Save it beside this script or pass -Image."
}
$Image = (Resolve-Path -LiteralPath $Image).Path

& py -m esptool version | Out-Null
if ($LASTEXITCODE -ne 0) {
    throw 'Install esptool with: py -m pip install esptool'
}

if (-not $Port) {
    $ports = @(& py -c 'from serial.tools.list_ports import comports; print(*sorted(p.device for p in comports() if p.vid is not None), sep=chr(10))' |
        Where-Object { $_ -match '^COM[0-9]+$' })
    if ($LASTEXITCODE -ne 0) {
        throw 'Could not list USB serial ports.'
    }
    if ($ports.Count -eq 0) {
        throw 'No USB serial port found. Check the USB data cable or pass -Port COMx.'
    }
    if ($ports.Count -eq 1) {
        $Port = $ports[0]
    } else {
        $Port = Read-Host "Multiple USB serial ports found ($($ports -join ', ')). Enter the WREN COM port"
        if ($Port -notin $ports) {
            throw 'Choose one of the listed ports or rerun with -Port COMx.'
        }
    }
}

if ($Port -notmatch '^COM[0-9]+$') {
    throw 'Use a Windows serial port such as COM5.'
}

Write-Host "Flashing WREN C5 on $Port..."
& py -m esptool --chip esp32c5 --port $Port --baud 460800 write-flash 0x0 $Image
if ($LASTEXITCODE -ne 0) {
    throw "Flashing failed on $Port."
}

Write-Host "Opening the serial monitor on $Port at 115200 baud. Press Ctrl+] to exit."
Write-Host 'If the startup version line has already passed, press RESET on the board with the monitor open.'
& py -m serial.tools.miniterm --dtr 0 --rts 0 $Port 115200
if ($LASTEXITCODE -ne 0) {
    throw "Could not monitor $Port. If Windows assigned a different port after reset, open it with py -m serial.tools.miniterm COMx 115200."
}
