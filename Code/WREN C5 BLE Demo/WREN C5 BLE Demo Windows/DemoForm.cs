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

using System.Diagnostics;
using System.Reflection;
using Windows.Devices.Bluetooth.Advertisement;

namespace WrenBtDemo;

internal sealed class DemoForm : Form
{
    private const BoardFlags Inhibits = BoardFlags.LiveFault | BoardFlags.Latched |
        BoardFlags.SupplyFault | BoardFlags.ExpanderFault | BoardFlags.WiredActive | BoardFlags.Conflicting;
    private static readonly string[] Direction = ["Stopped", "Motor 1 extend", "Motor 1 retract",
        "Motor 2 extend", "Motor 2 retract", "Reserved", "Both motors retracting", "Both motors extending"];
    private static readonly Color Ink = Color.FromArgb(22, 38, 53);
    private static readonly Color Blue = Color.FromArgb(0, 83, 160);
    private static readonly Color Green = Color.FromArgb(0, 105, 69);
    private static readonly Color Idle = Color.FromArgb(230, 237, 244);
    private readonly Stopwatch clock = Stopwatch.StartNew();
    private readonly System.Windows.Forms.Timer timer = new() { Interval = 35 };
    private readonly ComboBox boards = new() { DropDownStyle = ComboBoxStyle.DropDownList, Dock = DockStyle.Fill };
    private readonly TextBox pin = new() { Text = "000000", MaxLength = 6, Width = 84, UseSystemPasswordChar = true };
    private readonly Button search = ButtonFor("Search for WREN");
    private readonly Button connect = ButtonFor("Connect");
    private readonly Button stop = ButtonFor("Stop Bluetooth movement");
    private readonly Button upright = ButtonFor("Hold to Close");
    private readonly Button open = ButtonFor("Hold to Open");
    private readonly Button alert = ButtonFor("Alert status unknown");
    private readonly Button[] movement = new Button[4];
    private readonly Label connection = TextFor("Disconnected");
    private readonly Label state = TextFor("Safety status unknown");
    private readonly Label wired = TextFor("Wired inputs unavailable");
    private readonly Label temperature = TextFor("TMP102 temperature: unavailable");
    private readonly Label boardVersion = TextFor("Board version unavailable");
    private readonly Label voltage = TextFor("Supply voltage: unavailable");
    private BluetoothLEAdvertisementWatcher? watcher;
    private WrenLink? link;
    private CancellationTokenSource? lifetime;
    private bool ready;
    private bool writing;
    private bool stopPending;
    private bool closing;
    private long scanUntil;
    private long nextWrite;
    private long lastTelemetry = -1;
    private long holdStarted;
    private Command outputAtTrip;
    private long stopFlashUntil;
    private Button? heldButton;
    private Command held;
    private BoardFlags? flags;
    private int direction;
    private byte? inputs;

    internal DemoForm()
    {
        Text = "WREN C5 BLE Demo";
        StartPosition = FormStartPosition.CenterScreen;
        ClientSize = new Size(700, 690);
        MinimumSize = new Size(500, 565);
        AutoScaleMode = AutoScaleMode.Dpi;
        Font = new Font("Segoe UI", 10F);
        ForeColor = Ink;
        BackColor = Color.FromArgb(248, 250, 252);

        // Build an ordinary scrolling Windows form. Its controls remain usable at larger text sizes.
        var scroll = new Panel { Dock = DockStyle.Fill, AutoScroll = true, Padding = new Padding(22, 16, 22, 16) };
        var content = new TableLayoutPanel { AutoSize = true, Dock = DockStyle.Top, ColumnCount = 1 };
        content.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        scroll.Controls.Add(content);
        Controls.Add(scroll);
        // Equal side columns keep the original banner centred beside the Demo badge.
        var branding = new TableLayoutPanel { Dock = DockStyle.Top, Height = 82, ColumnCount = 3 };
        branding.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 76));
        branding.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        branding.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 76));
        branding.Controls.Add(BrandImage("WrenBtDemo.Logo", "WREN Linear Motor Controller"), 1, 0);
        branding.Controls.Add(BrandImage("WrenBtDemo.DemoLogo", "Demo WREN C5"), 2, 0);
        content.Controls.Add(branding);
        var title = TextFor("WREN C5 BLE Demo");
        title.Font = new Font("Segoe UI Semibold", 22);
        title.Margin = new Padding(3, 12, 3, 8);
        content.Controls.Add(title);
        content.Controls.Add(connection);

        var devices = new TableLayoutPanel { AutoSize = true, Dock = DockStyle.Top, ColumnCount = 3 };
        devices.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        devices.ColumnStyles.Add(new ColumnStyle(SizeType.AutoSize));
        devices.ColumnStyles.Add(new ColumnStyle(SizeType.AutoSize));
        boards.AccessibleName = "Nearby WREN boards";
        devices.Controls.Add(boards, 0, 0);
        devices.Controls.Add(search, 1, 0);
        devices.Controls.Add(connect, 2, 0);
        content.Controls.Add(devices);

        var pairing = new FlowLayoutPanel { AutoSize = true, Dock = DockStyle.Top };
        pairing.Controls.Add(TextFor("Demo pairing PIN"));
        pin.AccessibleName = "Demo pairing PIN";
        pairing.Controls.Add(pin);
        var showPin = new CheckBox { AutoSize = true, Text = "Show PIN", Margin = new Padding(8, 5, 3, 3) };
        showPin.CheckedChanged += (_, _) => pin.UseSystemPasswordChar = !showPin.Checked;
        pairing.Controls.Add(showPin);
        content.Controls.Add(pairing);
        content.Controls.Add(state);
        content.Controls.Add(wired);
        content.Controls.Add(alert);
        BindHold(alert, Command.ClearFault);

        var grid = new TableLayoutPanel
        {
            Dock = DockStyle.Top, AutoSize = true, AutoSizeMode = AutoSizeMode.GrowAndShrink,
            ColumnCount = 2, RowCount = 2
        };
        grid.RowStyles.Add(new RowStyle(SizeType.AutoSize));
        grid.RowStyles.Add(new RowStyle(SizeType.AutoSize));
        grid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50));
        grid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50));
        for (int index = 0; index < movement.Length; index++)
        {
            var command = (Command)(index + 1);
            var button = ButtonFor(Direction[index + 1]);
            button.Dock = DockStyle.Top;
            movement[index] = button;
            grid.Controls.Add(button, index / 2, index % 2);
            BindHold(button, command);
        }
        content.Controls.Add(grid);
        var actions = new FlowLayoutPanel
        {
            AutoSize = true, Anchor = AnchorStyles.None, WrapContents = false,
            Margin = new Padding(0, 12, 0, 6)
        };
        actions.Controls.Add(stop);
        actions.Controls.Add(upright);
        actions.Controls.Add(open);
        content.Controls.Add(actions);
        BindHold(upright, Command.ReturnUpright);
        BindHold(open, Command.ExtendBoth);
        content.Controls.Add(temperature);
        var footer = new TableLayoutPanel { AutoSize = true, Dock = DockStyle.Top, ColumnCount = 3 };
        footer.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        footer.ColumnStyles.Add(new ColumnStyle(SizeType.AutoSize));
        footer.ColumnStyles.Add(new ColumnStyle(SizeType.AutoSize));
        footer.Controls.Add(voltage, 0, 0);
        footer.Controls.Add(boardVersion, 1, 0);
        var version = Assembly.GetExecutingAssembly().GetName().Version?.ToString(3);
        footer.Controls.Add(TextFor($"App v{version}"), 2, 0);
        content.Controls.Add(footer);

        search.Click += (_, _) => { if (watcher is null) StartSearch(); else StopSearch(); };
        connect.Click += async (_, _) => { if (link is not null) Drop("Disconnected"); else await ConnectAsync(); };
        stop.Click += (_, _) => { stopFlashUntil = clock.ElapsedMilliseconds + 250; CancelHold(true); };
        boards.SelectedIndexChanged += (_, _) => Render();
        Deactivate += (_, _) => CancelHold(false);
        FormClosing += (_, _) =>
        {
            closing = true;
            timer.Stop();
            StopSearch();
            Drop("Disconnected");
        };
        timer.Tick += (_, _) => Tick();
        timer.Start();
        Render();
    }

    private static Label TextFor(string text) =>
        new() { Text = text, AutoSize = true, Margin = new Padding(3, 6, 3, 6) };

    private static PictureBox BrandImage(string resourceName, string description)
    {
        var picture = new PictureBox
        {
            Dock = DockStyle.Fill, SizeMode = PictureBoxSizeMode.Zoom, AccessibleName = description
        };
        using var stream = Assembly.GetExecutingAssembly().GetManifestResourceStream(resourceName);
        if (stream is null) return picture;
        using var source = Image.FromStream(stream);
        var bitmap = new Bitmap(source);
        picture.Image = bitmap;
        picture.Disposed += (_, _) => bitmap.Dispose();
        return picture;
    }

    private static Button ButtonFor(string text) => new()
    {
        Text = text, AutoSize = true, MinimumSize = new Size(0, 36), FlatStyle = FlatStyle.Flat,
        Margin = new Padding(3, 3, 3, 4), Padding = new Padding(7, 0, 7, 0)
    };

    private void StartSearch()
    {
        boards.Items.Clear();
        try
        {
            watcher = WrenLink.CreateWatcher();
            watcher.Received += OnAdvertisement;
            watcher.Stopped += OnScanStopped;
            watcher.Start();
            scanUntil = clock.ElapsedMilliseconds + 10000;
            connection.Text = "Searching for WREN boards...";
        }
        catch (Exception exception)
        {
            StopSearch();
            connection.Text = $"Bluetooth search failed: {exception.Message}";
        }
        Render();
    }

    // WinRT events can arrive on a worker thread. Post UI changes and discard callbacks from old links.
    private void OnAdvertisement(BluetoothLEAdvertisementWatcher sender, BluetoothLEAdvertisementReceivedEventArgs args)
    {
        var name = args.Advertisement.LocalName;
        // New firmware includes its version in the complete local name in the scan response.
        var versionedName = System.Text.RegularExpressions.Regex.Match(name,
            @"^(WREN C5 [0-9A-Fa-f]{6}) v([0-9]+(?:\.[0-9]+){1,3})\z");
        var advertisedVersion = versionedName.Success ? versionedName.Groups[2].Value : null;
        if (versionedName.Success) name = versionedName.Groups[1].Value;
        var address = args.BluetoothAddress;
        var addressType = args.BluetoothAddressType;
        var hasService = args.Advertisement.ServiceUuids.Contains(WrenLink.ServiceId);
        Post(() =>
        {
            if (watcher != sender) return;
            int index = Enumerable.Range(0, boards.Items.Count)
                .FirstOrDefault(i => boards.Items[i] is BoardChoice item && item.Address == address, -1);
            if (index < 0 && !hasService && !name.StartsWith("WREN C5", StringComparison.OrdinalIgnoreCase))
                return;
            if (index >= 0)
            {
                if (boards.Items[index] is BoardChoice previous && !string.IsNullOrWhiteSpace(name))
                {
                    var updated = previous with { Name = name, FirmwareVersion = advertisedVersion ?? previous.FirmwareVersion };
                    if (updated != previous)
                    {
                        var selectedIndex = boards.SelectedIndex;
                        boards.Items[index] = updated;
                        boards.SelectedIndex = selectedIndex;
                    }
                }
                return;
            }
            boards.Items.Add(new BoardChoice(address, addressType,
                string.IsNullOrWhiteSpace(name) ? $"WREN C5 {address & 0xffffff:X6}" : name, advertisedVersion));
            if (boards.SelectedIndex < 0) boards.SelectedIndex = 0;
            connection.Text = "Select Connect or choose another WREN board.";
        });
    }

    private void OnScanStopped(BluetoothLEAdvertisementWatcher sender, BluetoothLEAdvertisementWatcherStoppedEventArgs args) =>
        Post(() =>
        {
            if (watcher != sender) return;
            StopSearch();
            if (args.Error != Windows.Devices.Bluetooth.BluetoothError.Success)
                connection.Text = $"Bluetooth search stopped: {args.Error}.";
        });

    private void StopSearch()
    {
        var old = watcher;
        watcher = null;
        if (old is not null)
        {
            old.Received -= OnAdvertisement;
            old.Stopped -= OnScanStopped;
            old.Stop();
            if (!closing)
                connection.Text = boards.Items.Count == 0 ? "No WREN boards found." : "Choose a WREN board.";
        }
        Render();
    }

    private async Task ConnectAsync()
    {
        if (boards.SelectedItem is not BoardChoice selected) return;
        if (pin.Text.Length != 6 || pin.Text.Any(c => c is < '0' or > '9'))
        {
            connection.Text = "Enter the board's six-digit pairing PIN.";
            return;
        }
        StopSearch();
        var session = new WrenLink();
        link = session;
        lifetime = new CancellationTokenSource();
        using var connectTimeout = CancellationTokenSource.CreateLinkedTokenSource(lifetime.Token);
        connectTimeout.CancelAfter(TimeSpan.FromSeconds(60));
        session.Packet += (id, data) => Post(() => { if (link == session) ApplyPacket(id, data); });
        session.Disconnected += () => Post(() => { if (link == session && ready) Drop("WREN disconnected."); });
        connection.Text = $"Connecting to {selected}. Approve the Windows pairing prompt if shown.";
        Render();
        try
        {
            await session.OpenAsync(selected, pin.Text, connectTimeout.Token);
            if (link != session) return;
            var firmware = session.FirmwareVersion ?? selected.FirmwareVersion;
            boardVersion.Text = firmware is null ? "Board version unavailable" : $"Board v{firmware}";
            ready = true;
            connection.Text = $"Connected to {selected}";
            Render();
        }
        catch (Exception exception)
        {
            if (link == session)
            {
                var detail = exception is OperationCanceledException ? "Timed out." : exception.Message;
                if (string.IsNullOrWhiteSpace(detail)) detail = $"Windows error 0x{exception.HResult:X8}.";
                Drop($"Could not connect while {session.ConnectionStep}: {detail}");
            }
        }
    }

    // Status is version, flags and applied direction. Wired input and telemetry have separate packets
    // so a physical button can be shown as pressed even if the safety logic prevents motor drive.
    private void ApplyPacket(Guid id, byte[] data)
    {
        if (id == WrenLink.StatusId)
        {
            if (data.Length != 3 || data[0] != 1 || data[2] >= Direction.Length || data[2] == (byte)Command.ClearFault)
            {
                Drop("Unsupported WREN status packet.");
                return;
            }
            flags = (BoardFlags)data[1];
            direction = data[2];
            if ((flags.Value & Inhibits) != 0 && held != Command.ClearFault) CancelHold(false);
        }
        else if (id == WrenLink.WiredId && data.Length == 1)
        {
            inputs = data[0];
            if ((inputs.Value & 15) != 0 && held != Command.ClearFault) CancelHold(false);
        }
        else if (id == WrenLink.TripOutputId && data.Length == 1)
        {
            outputAtTrip = (Command)data[0];
        }
        else if (id == WrenLink.TelemetryId && data.Length == 6)
        {
            var (volts, degrees) = WrenLink.DecodeTelemetry(data);
            lastTelemetry = clock.ElapsedMilliseconds;
            temperature.Text = degrees is null ? "TMP102 temperature: unavailable" : $"TMP102 temperature: {degrees:F1} °C";
            voltage.Text = $"Supply voltage: {volts:F1} V";
        }
        Render();
    }

    // Telemetry arrives every two seconds. If it goes quiet, treat the connection as stale
    // even if Windows has yet to report a disconnect.
    private bool Fresh => lastTelemetry >= 0 && clock.ElapsedMilliseconds - lastTelemetry < 6000;
    private bool CanMove => ready && Fresh && flags is BoardFlags report && (report & Inhibits) == 0
        && inputs is byte buttons && (buttons & 15) == 0;
    private bool CanClear => ready && Fresh && direction == 0 && inputs is byte buttons && (buttons & 15) == 0
        && flags is BoardFlags report && (report & (Inhibits | BoardFlags.CanAcknowledge))
            == (BoardFlags.Latched | BoardFlags.CanAcknowledge);

    private bool Supports(Command command) => command switch
    {
        Command.ReturnUpright => ((inputs ?? 0) & 0x80) != 0,
        Command.ExtendBoth => ((inputs ?? 0) & 0x40) != 0,
        _ => true
    };

    private string TripMotorLabel() => outputAtTrip switch
    {
        Command.Motor1Extend or Command.Motor1Retract => "Motor 1 active at trip",
        Command.Motor2Extend or Command.Motor2Retract => "Motor 2 active at trip",
        Command.ReturnUpright or Command.ExtendBoth => "Both motors active at trip",
        _ => "Motor at trip unknown"
    };

    private string SupplyFaultLabel() => (((inputs ?? 0) & 0x70) switch
    {
        0x50 => "Supply voltage low",
        0x60 => "Supply voltage high",
        _ => "Supply voltage fault"
    });

    // The button captures the mouse so release or a drag away cancels the hold.
    // Deliberately use press events rather than Click, which would make motion toggle.
    private void BindHold(Button button, Command command)
    {
        button.MouseDown += (_, args) =>
        {
            bool allowed = command == Command.ClearFault ? CanClear :
                CanMove && Supports(command);
            if (args.Button != MouseButtons.Left || !allowed || heldButton is not null) return;
            held = command;
            heldButton = button;
            button.Capture = true;
            holdStarted = clock.ElapsedMilliseconds;
            // A Stop precedes a fresh movement, including after physical PROGRAM acknowledgement.
            if (command != Command.ClearFault) stopPending = true;
            Render();
        };
        button.MouseUp += (_, _) => { if (heldButton == button) CancelHold(false); };
        button.MouseLeave += (_, _) => { if (heldButton == button) CancelHold(false); };
        button.MouseCaptureChanged += (_, _) =>
        {
            if (heldButton == button && !button.Capture) CancelHold(false);
        };
    }

    private void CancelHold(bool sendStop)
    {
        var button = heldButton;
        if (button is not null && held != Command.ClearFault) sendStop = true;
        heldButton = null;
        held = Command.Stop;
        if (button is not null) button.Capture = false;
        if (sendStop && ready) stopPending = true;
        Render();
    }

    private void Tick()
    {
        var now = clock.ElapsedMilliseconds;
        if (watcher is not null && now >= scanUntil) StopSearch();
        if (ready && !Fresh)
        {
            Drop("WREN telemetry timed out. Reconnect before moving.");
            return;
        }

        if (heldButton is not null && (held == Command.ClearFault ? !CanClear : !CanMove))
            CancelHold(false);

        // Send a priority Stop before any renewal. A single write can be in flight.
        if (!writing && ready && link is not null)
        {
            if (stopPending)
            {
                stopPending = false;
                Send(Command.Stop);
            }
            else if (heldButton is not null && held == Command.ClearFault && now - holdStarted >= 1000)
            {
                CancelHold(false);
                Send(Command.ClearFault);
            }
            else if (heldButton is not null && held != Command.ClearFault && now >= nextWrite)
            {
                nextWrite = now + 100;
                Send(held);
            }
        }
        Render();
    }

    // A stalled write closes the link rather than queuing more motion. The WREN also expires
    // unrenewed Bluetooth requests independently of the PC.
    private async void Send(Command command)
    {
        var session = link;
        if (session is null || lifetime is null) return;
        writing = true;
        using var timeout = CancellationTokenSource.CreateLinkedTokenSource(lifetime.Token);
        timeout.CancelAfter(300);
        try { await session.WriteAsync(command, timeout.Token); }
        catch (Exception exception)
        {
            if (link == session) Drop($"Bluetooth write stopped: {exception.Message}");
        }
        finally { if (link == session) writing = false; }
    }

    // Invalidate the session before cancelling its outstanding work. Older callbacks are ignored.
    private void Drop(string reason)
    {
        ready = false;
        CancelHold(false);
        var session = link;
        link = null;
        lifetime?.Cancel();
        lifetime?.Dispose();
        lifetime = null;
        session?.Dispose();
        writing = stopPending = false;
        flags = null;
        inputs = null;
        outputAtTrip = Command.Stop;
        lastTelemetry = -1;
        temperature.Text = "TMP102 temperature: unavailable";
        voltage.Text = "Supply voltage: unavailable";
        boardVersion.Text = "Board version unavailable";
        connection.Text = reason;
        Render();
    }

    private void Post(Action action)
    {
        if (!closing && IsHandleCreated)
            try { BeginInvoke(() => { if (!closing) action(); }); }
            catch (InvalidOperationException) { }
    }

    // The controls show requested, wired and reported states independently.
    private void Render()
    {
        if (closing) return;
        search.Enabled = link is null;
        search.Text = watcher is null ? "Search for WREN" : "Stop search";
        connect.Enabled = link is not null || boards.SelectedItem is BoardChoice;
        connect.Text = link is null ? "Connect" : "Disconnect";
        boards.Enabled = pin.Enabled = link is null;
        stop.Enabled = ready;
        PaintButton(stop, clock.ElapsedMilliseconds < stopFlashUntil ? Color.Salmon : Idle);
        upright.Enabled = CanMove && Supports(Command.ReturnUpright);
        open.Enabled = CanMove && Supports(Command.ExtendBoth);
        PaintButton(open, heldButton == open ? Blue : Idle);
        PaintButton(upright, heldButton == upright ? Blue : Idle);
        alert.Enabled = CanClear;
        alert.Text = CanClear ? "Alert: hold one second to clear" : "Alert";
        if (flags is not BoardFlags report)
        {
            state.Text = "Safety status unknown";
            alert.Text = "Alert status unknown";
            PaintButton(alert, Idle);
        }
        else
        {
            var faults = new List<string>();
            if (report.HasFlag(BoardFlags.LiveFault)) faults.Add("SFLAG active");
            if (report.HasFlag(BoardFlags.Latched)) faults.Add($"Safety trip latched ({TripMotorLabel()})");
            if (report.HasFlag(BoardFlags.SupplyFault)) faults.Add(SupplyFaultLabel());
            if (report.HasFlag(BoardFlags.ExpanderFault)) faults.Add("Expander fault");
            if (report.HasFlag(BoardFlags.Conflicting)) faults.Add("Conflicting wired inputs");
            if (faults.Count == 0) alert.Text = "No alert reported";
            state.Text = $"{(faults.Count == 0 ? "No fault reported" : string.Join(" • ", faults))}\n" +
                $"{(report.HasFlag(BoardFlags.Simulator) ? "Simulated command" : "Board command")}: {Direction[direction]}";
            PaintButton(alert, faults.Count == 0 ? Idle :
                (clock.ElapsedMilliseconds / 500) % 2 == 0 ? Color.Gold : Color.PaleGoldenrod);
        }
        wired.Text = inputs is byte value ? "Wired buttons\n" +
            string.Join("  /  ", Enumerable.Range(0, 2).Select(i =>
                $"M1 {(i == 0 ? "extend" : "retract")}: {InputState(value, i)}")) + "\n" +
            string.Join("  /  ", Enumerable.Range(2, 2).Select(i =>
                $"M2 {(i == 2 ? "extend" : "retract")}: {InputState(value, i)}")) : "Wired inputs unavailable";
        for (int i = 0; i < movement.Length; i++)
        {
            movement[i].Enabled = CanMove;
            bool wiredPressed = ((inputs ?? 0) & (1 << i)) != 0;
            int motorDirection = i + 1;
            bool uprightRetracting = heldButton == upright &&
                (direction == motorDirection || (direction == (int)Command.ReturnUpright &&
                    (motorDirection == (int)Command.Motor1Retract || motorDirection == (int)Command.Motor2Retract)));
            PaintButton(movement[i], wiredPressed ? Green :
                heldButton == movement[i] || uprightRetracting ||
                (heldButton == open && direction == (int)Command.ExtendBoth && i % 2 == 0) ? Blue : Idle);
            movement[i].FlatAppearance.BorderColor = movement[i].Enabled || wiredPressed ? Green : Ink;
            movement[i].FlatAppearance.BorderSize = movement[i].Enabled || wiredPressed ? 2 : 1;
        }
    }

    private static string InputState(byte value, int bit) => (value & (1 << bit)) != 0 ? "pressed" : "released";

    private static void PaintButton(Button button, Color color)
    {
        button.BackColor = color;
        button.ForeColor = color == Blue || color == Green ? Color.White : Ink;
    }
}
