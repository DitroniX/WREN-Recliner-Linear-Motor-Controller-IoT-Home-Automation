/*
  Dave Williams, DitroniX 2019-2026 (ditronix.net)
  WREN | ESP32-C5 Recliner Linear Motor Controller | IoT Home Automation

  Example Code, to demonstrate and test the WREN C5 over Bluetooth

  Remember!
  - Set the BOARD to Use ESP32C5 Dev Module (or similar).
  - You can also set the BAUD rate up to 921600 to speed up flashing.
  - The SDK does NOT need external power to flash.  It will take Power from the USB 5V.
  - The Serial Monitor is configured for BAUD 115200

  The purpose of this test code is to cycle through the various main functions of the board as part of bring up testing.

  This test code is OPEN SOURCE and formatted for easier viewing.  Although is is not intended for real world use, it may be freely used, or modified as needed.
  It is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.

  For board configuration, see:

  * github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Arduino-IDE
  * github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/PlatformIO-ESP32%E2%80%90C5
  * github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/Home-Assistant-and-ESPHome
  * github.com/DitroniX/Home-Assistant-Dev

  Further information, details and examples can be found on our website or github.com/DitroniX

  * ditronix.net
  * github.com/DitroniX
  * github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation
  * github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki
  * github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation/wiki/FAQ
  * hackster.io/DitroniX/
  * hackster.io/DitroniX/wren-esp32-c5-recliner-linear-motor-controller-iot-rs485-e2b397
*/

using System.Buffers.Binary;
using Windows.Devices.Bluetooth;
using Windows.Devices.Bluetooth.Advertisement;
using Windows.Devices.Bluetooth.GenericAttributeProfile;
using Windows.Devices.Enumeration;
using Windows.Storage.Streams;

namespace WrenBtDemo;

// Keep IDs, command numbers and byte offsets in sync with the firmware README.
internal enum Command : byte
{
    Stop, Motor1Extend, Motor1Retract, Motor2Extend, Motor2Retract, ClearFault, ReturnUpright, ExtendBoth
}

[Flags]
internal enum BoardFlags : byte
{
    LiveFault = 1, Latched = 2, SupplyFault = 4, ExpanderFault = 8,
    WiredActive = 16, Conflicting = 32, CanAcknowledge = 64, Simulator = 128
}

internal sealed record BoardChoice(ulong Address, BluetoothAddressType AddressType, string Name, string? FirmwareVersion)
{
    internal string AddressText => string.Join(":", Enumerable.Range(0, 6)
        .Select(i => ((Address >> ((5 - i) * 8)) & 0xff).ToString("X2")));

    public override string ToString() => $"{Name}  ({AddressText})";
}

internal sealed class WrenLink : IDisposable
{
    internal static readonly Guid ServiceId = Id("5000");
    internal static readonly Guid StatusId = Id("5002");
    internal static readonly Guid TelemetryId = Id("5003");
    internal static readonly Guid WiredId = Id("5004");
    private static readonly Guid FirmwareVersionId = Id("5005");
    internal static readonly Guid TripOutputId = Id("5006");
    internal string? FirmwareVersion { get; private set; }
    private static readonly Guid ControlId = Id("5001");
    private BluetoothLEDevice? device;
    private GattSession? session;
    private GattDeviceService? service;
    internal string ConnectionStep { get; private set; } = "opening Windows device";
    private GattCharacteristic? control;
    private readonly List<GattCharacteristic> subscriptions = [];
    private bool disposed;

    internal event Action<Guid, byte[]>? Packet;
    internal event Action? Disconnected;

    private static Guid Id(string suffix) => Guid.Parse($"ca3a{suffix}-830c-47ea-9415-a09d6072f241");

    // Windows can deliver the UUID and local name in separate advertising packets.
    internal static BluetoothLEAdvertisementWatcher CreateWatcher() =>
        new() { ScanningMode = BluetoothLEScanningMode.Active };

    internal async Task OpenAsync(BoardChoice choice, string pin, CancellationToken token)
    {
        // Creating the device and beginning pairing from the UI thread permits Windows prompts.
        device = await BluetoothLEDevice.FromBluetoothAddressAsync(choice.Address, choice.AddressType).AsTask(token);
        if (disposed || token.IsCancellationRequested)
        {
            device?.Dispose();
            device = null;
            token.ThrowIfCancellationRequested();
            throw new ObjectDisposedException(nameof(WrenLink));
        }
        if (device is null)
            throw new InvalidOperationException("Windows could not find the selected WREN.");
        device.ConnectionStatusChanged += ConnectionChanged;

        // Windows may close an idle LE link between service reads. Maintain one connection
        // so discovery, pairing and the initial command use the same session.
        ConnectionStep = "opening the Bluetooth session";
        session = await GattSession.FromDeviceIdAsync(device.BluetoothDeviceId).AsTask(token);
        if (session?.CanMaintainConnection == true) session.MaintainConnection = true;

        ConnectionStep = "discovering the WREN service";
        var services = await device.GetGattServicesAsync(BluetoothCacheMode.Uncached).AsTask(token);
        foreach (var item in services.Services)
        {
            if (service is null && item.Uuid == ServiceId) service = item;
            else item.Dispose();
        }
        if (services.Status != GattCommunicationStatus.Success || service is null)
            throw new InvalidOperationException($"The WREN service is unavailable ({services.Status}).");

        var resultChars = await service.GetCharacteristicsAsync(BluetoothCacheMode.Uncached).AsTask(token);
        if (resultChars.Status != GattCommunicationStatus.Success)
            throw new InvalidOperationException("Windows could not discover the WREN characteristics.");
        var chars = resultChars.Characteristics;
        control = chars.FirstOrDefault(c => c.Uuid == ControlId)
            ?? throw new InvalidOperationException("The WREN command characteristic is missing.");

        // Establish a readable GATT link before starting the PIN exchange. The board
        // independently requires an authenticated link for every command write.
        var status = chars.FirstOrDefault(c => c.Uuid == StatusId)
            ?? throw new InvalidOperationException("The WREN status characteristic is missing.");
        var initialStatus = await status.ReadValueAsync(BluetoothCacheMode.Uncached).AsTask(token);
        if (initialStatus.Status != GattCommunicationStatus.Success)
            throw new InvalidOperationException($"Windows could not read WREN status ({initialStatus.Status}).");
        Packet?.Invoke(StatusId, Bytes(initialStatus.Value));
        ConnectionStep = "pairing in Windows";
        // A fixed demo PIN is entered by the operator for the board they picked.
        var pairing = device.DeviceInformation.Pairing;
        if (!pairing.IsPaired)
        {
            var custom = pairing.Custom;
            void ProvidePin(DeviceInformationCustomPairing _, DevicePairingRequestedEventArgs request)
            {
                if (request.PairingKind == DevicePairingKinds.ProvidePin)
                    request.Accept(pin);
            }

            custom.PairingRequested += ProvidePin;
            try
            {
                var result = await custom.PairAsync(DevicePairingKinds.ProvidePin,
                    DevicePairingProtectionLevel.EncryptionAndAuthentication).AsTask(token);
                if (result.Status != DevicePairingResultStatus.Paired &&
                    result.Status != DevicePairingResultStatus.AlreadyPaired)
                    throw new InvalidOperationException($"Windows pairing returned {result.Status}.");
            }
            finally { custom.PairingRequested -= ProvidePin; }
        }

        ConnectionStep = "subscribing to WREN updates";
        // Read the current status and subscribe to subsequent changes. The motor controls stay off
        // until the form has both a valid report and proof of an authenticated Stop write.
        foreach (var id in new[] { StatusId, TelemetryId, WiredId, TripOutputId })
        {
            bool optional = id == TripOutputId;
            var characteristic = chars.FirstOrDefault(c => c.Uuid == id);
            if (characteristic is null && optional) continue;
            if (characteristic is null) throw new InvalidOperationException("Update the board to the WREN BLE Demo firmware.");
            characteristic.ValueChanged += ValueChanged;
            subscriptions.Add(characteristic);
            var subscribed = await characteristic.WriteClientCharacteristicConfigurationDescriptorAsync(
                GattClientCharacteristicConfigurationDescriptorValue.Notify).AsTask(token);
            if (optional && subscribed != GattCommunicationStatus.Success) continue;
            if (subscribed != GattCommunicationStatus.Success)
                throw new InvalidOperationException($"Windows could not subscribe to {id} ({subscribed}).");

            var snapshot = await characteristic.ReadValueAsync(BluetoothCacheMode.Uncached).AsTask(token);
            if (optional && snapshot.Status != GattCommunicationStatus.Success) continue;
            if (snapshot.Status != GattCommunicationStatus.Success)
                throw new InvalidOperationException($"Windows could not read {id} ({snapshot.Status}).");
            Packet?.Invoke(id, Bytes(snapshot.Value));
        }

        ConnectionStep = "verifying authenticated command access";
        await WriteAsync(Command.Stop, token);

        // A board that did not send its scan response can still report the version over GATT.
        // Older firmware omits the characteristic and remains fully usable.
        var version = chars.FirstOrDefault(c => c.Uuid == FirmwareVersionId);
        if (choice.FirmwareVersion is null && version is not null)
        {
            using var versionTimeout = CancellationTokenSource.CreateLinkedTokenSource(token);
            versionTimeout.CancelAfter(TimeSpan.FromSeconds(1));
            try
            {
                var result = await version.ReadValueAsync(BluetoothCacheMode.Uncached).AsTask(versionTimeout.Token);
                if (result.Status == GattCommunicationStatus.Success)
                {
                    var value = System.Text.Encoding.ASCII.GetString(Bytes(result.Value));
                    if (System.Text.RegularExpressions.Regex.IsMatch(value, @"^[0-9]+(?:\.[0-9]+){1,3}\z"))
                        FirmwareVersion = value;
                }
            }
            catch (Exception exception) when (exception is OperationCanceledException or System.Runtime.InteropServices.COMException)
            {
                token.ThrowIfCancellationRequested();
            }
        }
    }

    internal async Task WriteAsync(Command command, CancellationToken token)
    {
        var characteristic = control ?? throw new InvalidOperationException("No WREN link.");
        using var data = new DataWriter();
        data.WriteByte((byte)command);
        var result = await characteristic.WriteValueWithResultAsync(data.DetachBuffer(),
            GattWriteOption.WriteWithResponse).AsTask(token);
        if (result.Status != GattCommunicationStatus.Success)
            throw new InvalidOperationException($"WREN command write returned {result.Status}.");
    }

    internal static byte[] Bytes(IBuffer buffer)
    {
        using var reader = DataReader.FromBuffer(buffer);
        byte[] bytes = new byte[buffer.Length];
        reader.ReadBytes(bytes);
        return bytes;
    }

    internal static (double Volts, double? Temperature) DecodeTelemetry(byte[] data)
    {
        var temperature = BinaryPrimitives.ReadInt16LittleEndian(data.AsSpan(4));
        return (BinaryPrimitives.ReadUInt32LittleEndian(data) / 1000.0,
            temperature == short.MinValue ? null : temperature / 16.0);
    }

    private void ValueChanged(GattCharacteristic sender, GattValueChangedEventArgs args) =>
        Packet?.Invoke(sender.Uuid, Bytes(args.CharacteristicValue));

    private void ConnectionChanged(BluetoothLEDevice sender, object args)
    {
        if (sender.ConnectionStatus == BluetoothConnectionStatus.Disconnected)
            Disconnected?.Invoke();
    }

    public void Dispose()
    {
        if (disposed) return;
        disposed = true;
        foreach (var characteristic in subscriptions)
            characteristic.ValueChanged -= ValueChanged;
        if (device is not null) device.ConnectionStatusChanged -= ConnectionChanged;
        if (session?.CanMaintainConnection == true) session.MaintainConnection = false;
        session?.Dispose();
        service?.Dispose();
        device?.Dispose();
    }
}
