"""USB installer for released WREN C5 Home 1.2612.8, hardware 1.2611.105.

Requires Python 3 and esptool. Saved settings are never copied into files.
Keep mode writes around the existing NVS partition. Reset mode erases all flash.
"""
import argparse
import hashlib
from pathlib import Path
import struct
import subprocess
import sys
import tempfile
import re
import time

IMAGE = 'WREN-C5-Home-fw-1.2612.8-hw-1.2611.105-factory.bin'
SHA256 = '4bc479289c07960cc152987f7d496464bfa6e9c549d729ea8705f53a7a388c55'
NVS_START, NVS_END = 0x9000, 0xE000

def check_layout(table):
    entries = []
    for offset in range(0, len(table) - 31, 32):
        magic, kind, subtype, start, size, label, flags = struct.unpack_from('<HBBII16sI', table, offset)
        if magic != 0x50AA:
            break
        entries.append((kind, subtype, start, size, label.rstrip(b'\0'), flags))
    expected = (1, 2, NVS_START, NVS_END - NVS_START, b'nvs', 0)
    if expected not in entries or any(kind == 1 and subtype == 4 for kind, subtype, *_ in entries):
        raise ValueError('Keep-settings mode requires the compatible, unencrypted WREN NVS layout. No firmware was written. Use OTA, or choose reset-settings for a fresh installation.')

def segments(data, keep):
    if keep:
        return [(0, data[:NVS_START]), (NVS_END, data[NVS_END:])]
    return [(0, data)]

def install(args, invoke=None):
    image = Path(args.image)
    data = image.read_bytes()
    if hashlib.sha256(data).hexdigest() != SHA256:
        raise ValueError('Factory image checksum does not match released firmware 1.2612.8. Nothing was written.')
    check_layout(data[0x8000:0x9000])
    if invoke is None:
        def invoke(operation):
            mode = [] if operation[0] == 'erase-flash' else ['--no-stub']
            subprocess.run([sys.executable, '-m', 'esptool', '--chip', 'esp32c5', '--port', args.port,
                            '--baud', str(args.baud), *mode, *operation], check=True)
    print('Image checksum verified: WREN C5 Home 1.2612.8.', flush=True)
    with tempfile.TemporaryDirectory(prefix='wren-flash-') as temporary:
        directory = Path(temporary)
        if args.keep_settings:
            table = directory / 'partition-table.bin'
            invoke(['read-flash', '0x8000', '0x1000', str(table)])
            check_layout(table.read_bytes())
            print('Keeping board settings: the NVS partition will not be erased or written.', flush=True)
        else:
            print('Resetting board settings: erasing the whole flash.', flush=True)
            invoke(['erase-flash'])
        command = ['write-flash']
        for index, (address, contents) in enumerate(segments(data, args.keep_settings)):
            part = directory / ('firmware-' + str(index) + '.bin')
            part.write_bytes(contents)
            command.extend([hex(address), str(part)])
        invoke(command)
    print('Flash write completed. Checking the running firmware next.', flush=True)

def verify_board(port, serial_factory=None, clock=time.monotonic):
    if serial_factory is None:
        import serial
        serial_factory = serial.Serial
    connection = serial_factory(port=None, baudrate=115200, timeout=0.2)
    connection.dtr = False
    connection.rts = False
    connection.port = port
    version = None
    command = None
    try:
        connection.open()
        connection.reset_input_buffer()
        deadline = clock() + 30
        next_request = 0
        while clock() < deadline:
            if clock() >= next_request:
                connection.write(b'OTASTAT\nSTATUS\n')
                next_request = clock() + 1
            line = connection.readline().decode('utf-8', 'replace').strip()
            status = re.fullmatch(r'OTASTAT firmware=([0-9.]+) partition=app[01] state=-?\d+ maintenance=[01] ready=[01]', line)
            if status:
                version = status[1]
                if version != '1.2612.8':
                    raise ValueError('The board reports firmware ' + version + '; expected 1.2612.8.')
            movement = re.match(r'^STATUS ms=\d+ flags=0x[0-9A-Fa-f]+ command=(\d+)\b', line)
            if movement:
                command = int(movement[1])
            if version == '1.2612.8' and command == 0:
                break
        else:
            raise ValueError('Running firmware and stopped outputs were not confirmed within 30 seconds. Flash verification is incomplete.')
    finally:
        connection.close()
    print('PASS: board reports firmware 1.2612.8; outputs stopped; serial port released.', flush=True)
    return version

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--port', required=True, help='USB serial port, for example COM6')
    parser.add_argument('--image', default=str(Path(__file__).with_name(IMAGE)))
    parser.add_argument('--baud', type=int, default=921600)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument('--keep-settings', action='store_true')
    mode.add_argument('--reset-settings', action='store_true')
    mode.add_argument('--verify-only', action='store_true', help='Read running version and stopped state without flashing')
    try:
        args = parser.parse_args()
        if not args.verify_only:
            install(args)
        verify_board(args.port)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        parser.exit(1, 'Flash stopped: ' + str(error) + '\n')

if __name__ == '__main__':
    main()
