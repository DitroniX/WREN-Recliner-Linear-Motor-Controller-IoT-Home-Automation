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

// This Activity builds the demo screen and manages one WREN Bluetooth connection.
// The phone requests actions and displays the state reported by the board.
package net.ditronix.wrenbench;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.BitmapFactory;
import java.io.IOException;
import android.os.*;
import android.view.Gravity;
import android.view.MotionEvent;

import android.widget.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.UUID;

@SuppressLint("MissingPermission")
public final class MainActivity extends Activity {
    // The BLE identifiers match the firmware. CCCD is the standard descriptor that enables notifications.
    private static final UUID SERVICE = uuid("5000");
    private static final UUID CONTROL = uuid("5001");
    private static final UUID STATUS = uuid("5002");
    private static final UUID TELEMETRY = uuid("5003");
    private static final UUID WIRED_INPUTS = uuid("5004");
    private static final UUID CCCD = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    private static final String[] PERMISSIONS = {
        Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT
    };
    private static final String[] DIRECTIONS = {
        "Stopped", "Motor 1 up", "Motor 1 down", "Motor 2 up", "Motor 2 down"
    };
    // These command values are shared with the board. Return Upright may report both retract outputs.
    private static final int STOP = 0;
    private static final int CLEAR_FAULT = 5;
    private static final int RETURN_UPRIGHT = 6;
    private static final int UNKNOWN = -1;

    // Update both the screen and the connection state on the main Android thread.
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Button[] motion = new Button[4];
    private BluetoothLeScanner scanner;
    private ScanCallback scan;
    private LinearLayout boardChoices;
    private final Set<String> discoveredAddresses = new HashSet<>();
    private String selectedName;
    private String selectedAddress;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic control;
    private TextView connection, status, temperatureReading, supplyReading;
    private BluetoothGattCharacteristic report;
    private final Runnable telemetryTimeout = () -> showTelemetry(null);
    private Button connect, stop, clearFault, returnUpright;
    // Keep board-reported state separate from the direction the user is holding on the phone.
    private int flags = UNKNOWN;
    private int boardDirection = STOP;
    private int held = STOP;
    private int wiredButtons;
    private boolean wiredStatusKnown;
    private boolean uprightSupported;
    private boolean stopHighlight;
    private final Runnable endStopHighlight = () -> {
        stopHighlight = false;
        render();
    };
    // Allow one Bluetooth write at a time. Remember Stop if a write is already in progress.
    private int pendingWrite = UNKNOWN;
    private boolean stopQueued;
    private boolean authenticated;
    private boolean awaitingBond;
    private boolean foreground;
    private boolean reconnectUsed;
    private Runnable pendingReconnect;
    private boolean alertBright;
    private boolean holdingAlert;

    // Flash the alert only while the app is visible and the board reports an alert condition.
    private final Runnable alertFlash = new Runnable() {
        @Override public void run() {
            if (!foreground || !hasAlert()) return;
            alertBright = !alertBright;
            tintAlert();
            main.postDelayed(this, 500);
        }
    };
    private final Runnable acknowledgeAlert = () -> {
        if (holdingAlert && canClearFault()) write(CLEAR_FAULT);
        cancelAlertHold();
    };

    private final Runnable renew = () -> sendHeld();
    private final Runnable scanTimeout = () -> finishSearch();
    private final Runnable bondTimeout = () -> close("Pairing timed out. Select the WREN and try again.");
    private final BroadcastReceiver bondReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            BluetoothGatt link = gatt;
            BluetoothDevice changed = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
            if (!awaitingBond || link == null || !link.getDevice().equals(changed)) return;
            try {
                int current = changed.getBondState();
                if (current == BluetoothDevice.BOND_BONDED) {
                    awaitingBond = false;
                    main.removeCallbacks(bondTimeout);
                    verifyCommandAccess();
                } else if (current == BluetoothDevice.BOND_NONE
                    && intent.getIntExtra(BluetoothDevice.EXTRA_PREVIOUS_BOND_STATE, BluetoothDevice.ERROR)
                        == BluetoothDevice.BOND_BONDING) {
                    close("Pairing was declined or failed. Select the WREN and try again.");
                }
            } catch (SecurityException e) {
                close("Bluetooth permission was withdrawn");
            }
        }
    };

    private final Runnable setupTimeout = () -> close("Connection setup timed out");
    private final Runnable writeTimeout = this::handleWriteTimeout;

    private static UUID uuid(String suffix) {
        return UUID.fromString("ca3a" + suffix + "-830c-47ea-9415-a09d6072f241");
    }

    // Build a scrollable screen so the controls also fit on smaller phones.
    @Override public void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        registerReceiver(bondReceiver, new IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED),
            Context.RECEIVER_EXPORTED);
        ScrollView scroll = new ScrollView(this);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), dp(8), dp(16), dp(12));
        scroll.addView(column);
        setContentView(scroll);

        try (var logoFile = getAssets().open("wren_logo.png")) {
            ImageView logo = new ImageView(this);
            logo.setImageBitmap(BitmapFactory.decodeStream(logoFile));
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setContentDescription("WREN Linear Motor Controller");
            column.addView(logo, new LinearLayout.LayoutParams(-1, dp(52)));
        } catch (IOException ignored) {
            // The screen title is visible even if the logo asset is missing.
        }
        TextView title = new TextView(this);
        title.setText("WREN C5 Demonstration");
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(title, new LinearLayout.LayoutParams(-1, -2));
        connection = new TextView(this);
        connection.setTextSize(15);
        connection.setText("Disconnected");
        column.addView(connection);
        connect = new Button(this);
        setSearchAction("Search for WREN", true);
        connect.setOnClickListener(view -> {
            if (gatt != null || pendingReconnect != null) close("Disconnected");
            else if (scan != null) finishSearch();
            else beginConnection();
        });
        column.addView(connect);
        boardChoices = new LinearLayout(this);
        boardChoices.setOrientation(LinearLayout.VERTICAL);
        column.addView(boardChoices);
        status = new TextView(this);
        status.setTextSize(15);
        status.setLineSpacing(0, 1f);
        status.setPadding(0, dp(5), 0, dp(5));
        column.addView(status);
        clearFault = new Button(this);
        // Require a continuous one-second hold. Lifting or moving off the control cancels it.
        clearFault.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (canClearFault()) {
                        holdingAlert = true;
                        clearFault.setText("Keep holding to clear");
                        main.postDelayed(acknowledgeAlert, 1000);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (event.getX() >= 0 && event.getY() >= 0 &&
                        event.getX() < view.getWidth() && event.getY() < view.getHeight()) return true;
                    // Leaving the button cancels the hold.
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_POINTER_UP:
                    cancelAlertHold();
                    return true;
                default:
                    return true;
            }
        });
        column.addView(clearFault);
        int motionButtonHeight = dp(74);
        // The columns identify the motors. Up is always above Down in each column.
        for (int travel = 0; travel < 2; travel++) {
            LinearLayout row = new LinearLayout(this);
            column.addView(row);
            for (int motor = 0; motor < 2; motor++) {
                int direction = motor * 2 + travel + 1;
                Button button = new Button(this);
                button.setText(DIRECTIONS[direction]);
                button.setTextSize(15);
                LinearLayout.LayoutParams buttonLayout = new LinearLayout.LayoutParams(0, motionButtonHeight, 1);
                if (motor == 0) buttonLayout.setMarginEnd(dp(6));
                buttonLayout.bottomMargin = dp(6);
                row.addView(button, buttonLayout);
                bindHold(button, direction);
                motion[direction - 1] = button;
            }
        }
        stop = new Button(this);
        stop.setText("Stop Bluetooth movement");
        stop.setOnClickListener(view -> {
            stopHighlight = true;
            main.removeCallbacks(endStopHighlight);
            main.postDelayed(endStopHighlight, 250);
            requestStop();
        });
        stop.setText("Stop Bluetooth");
        column.addView(stop, new LinearLayout.LayoutParams(-1, dp(48)));
        returnUpright = new Button(this);
        returnUpright.setText("Hold to return upright");
        returnUpright.setAllCaps(false);
        returnUpright.setTextSize(16);
        bindHold(returnUpright, RETURN_UPRIGHT);
        column.addView(returnUpright, new LinearLayout.LayoutParams(-1, motionButtonHeight));
        temperatureReading = new TextView(this);
        temperatureReading.setTextSize(16);
        temperatureReading.setPadding(0, dp(6), 0, 0);
        column.addView(temperatureReading);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.TOP);
        column.addView(footer);
        supplyReading = new TextView(this);
        supplyReading.setTextSize(16);
        footer.addView(supplyReading, new LinearLayout.LayoutParams(0, -2, 1));

        TextView version = new TextView(this);
        version.setTextSize(16);
        version.setGravity(Gravity.END);
        version.setPadding(dp(8), 0, 0, 0);
        version.setText(appVersionLabel());
        footer.addView(version, new LinearLayout.LayoutParams(-2, -2));

        TextView integration = new TextView(this);
        integration.setText("WREN supports Home Assistant via ESPHome");
        integration.setTextSize(13);

        LinearLayout integrationRow = new LinearLayout(this);
        integrationRow.setGravity(Gravity.CENTER_VERTICAL);
        integrationRow.setPadding(0, dp(4), 0, 0);
        try (java.io.InputStream image = getAssets().open("home-assistant.png")) {
            ImageView integrationLogo = new ImageView(this);
            integrationLogo.setImageBitmap(BitmapFactory.decodeStream(image));
            integrationLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            integrationLogo.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams logoSize = new LinearLayout.LayoutParams(dp(32), dp(32));
            logoSize.setMarginEnd(dp(8));
            integrationRow.addView(integrationLogo, logoSize);
        } catch (IOException ignored) {
            // The integration text is available even without the logo.
        }
        integrationRow.addView(integration, new LinearLayout.LayoutParams(0, -2, 1));
        column.addView(integrationRow);
        showTelemetry(null);
        render();
    }

    // Start on touch down. Stop on release, cancellation or a drag outside the button.
    private void bindHold(Button button, int command) {
        button.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (canMove() && held == STOP && (command != RETURN_UPRIGHT || uprightSupported)) {
                        held = command;
                        writeNeutralBeforeHold();
                        render();
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (held == command && (event.getX() < 0 || event.getY() < 0
                        || event.getX() >= view.getWidth() || event.getY() >= view.getHeight())) {
                        requestStop();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_POINTER_UP:
                    if (held == command) requestStop();
                    return true;
                default:
                    return true;
            }
        });
    }

    // The installed package supplies the same version shown in Android settings and Gradle.
    private String appVersionLabel() {
        try {
            String versionName = getPackageManager().getPackageInfo(
                getPackageName(), PackageManager.PackageInfoFlags.of(0)).versionName;
            return versionName == null ? "App version unknown" : "App v" + versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "App version unknown";
        }
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    @Override protected void onResume() {
        super.onResume();
        foreground = true;
        render();
    }

    // Stop a held direction when the app loses foreground access. Disconnect when the Activity stops.
    @Override protected void onPause() {
        foreground = false;
        cancelAlertHold();
        if (held != STOP) requestStop();
        super.onPause();
    }

    @Override protected void onStop() {
        if (!awaitingBond) close("Disconnected");
        super.onStop();
    }

    @Override protected void onDestroy() {
        close("Disconnected");
        unregisterReceiver(bondReceiver);
        super.onDestroy();
    }

    private boolean hasPermissions() {
        for (String permission : PERMISSIONS) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    // Request Nearby devices permission and check Bluetooth before scanning for the WREN service.
    private void beginConnection() {
        if (!hasPermissions()) {
            requestPermissions(PERMISSIONS, 1);
            return;
        }
        BluetoothAdapter adapter = getSystemService(BluetoothManager.class).getAdapter();
        if (adapter == null) {
            close("Bluetooth is unavailable");
            return;
        }
        if (!adapter.isEnabled()) {
            startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), 2);
            return;
        }
        scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) {
            close("Bluetooth scanning is unavailable");
            return;
        }
        boardChoices.removeAllViews();
        discoveredAddresses.clear();
        scan = new ScanCallback() {
            @Override public void onScanResult(int kind, ScanResult result) {
                main.post(() -> {
                    if (scan != this) return;
                    addBoard(result);
                });
            }
            @Override public void onScanFailed(int error) {
                main.post(() -> {
                    if (scan == this) {
                        finishSearch();
                        connection.setText("Bluetooth search failed");
                    }
                });
            }
        };
        connection.setText("Scanning for WREN");
        setSearchAction("Stop search", true);
        try {
            scanner.startScan(List.of(new ScanFilter.Builder()
                .setServiceUuid(new ParcelUuid(SERVICE)).build()),
                new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), scan);
            main.postDelayed(scanTimeout, 10000);
        } catch (SecurityException e) {
            close("Bluetooth permission was withdrawn");
        }
    }

    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request != 1) return;
        if (hasPermissions()) beginConnection();
        else close("Nearby devices permission is needed");
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 2 && result == RESULT_OK) beginConnection();
    }

    // List each address once so the user can select the intended board.
    private void addBoard(ScanResult result) {
        BluetoothDevice device = result.getDevice();
        String address = device.getAddress();
        if (!discoveredAddresses.add(address)) return;
        ScanRecord advertisement = result.getScanRecord();
        String advertisedName = advertisement == null ? null : advertisement.getDeviceName();
        String name = advertisedName == null
            ? "WREN C5 " + address.replace(":", "").substring(6)
            : advertisedName;
        Button choice = new Button(this);
        choice.setAllCaps(false);
        choice.setText(name + "\n" + address);
        choice.setOnClickListener(view -> selectBoard(device, name, address));
        // Make each discovered board look like a selectable control, with feedback on touch.
        android.graphics.drawable.GradientDrawable outline = new android.graphics.drawable.GradientDrawable();
        outline.setColor(Color.rgb(237, 248, 241));
        outline.setCornerRadius(dp(10));
        outline.setStroke(dp(2), Color.rgb(0, 110, 69));
        choice.setBackgroundTintList(null);
        choice.setBackground(new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(0x33006e45), outline, null));
        choice.setTextColor(Color.rgb(0, 75, 48));
        choice.setMinHeight(dp(60));
        choice.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams choiceLayout = new LinearLayout.LayoutParams(-1, -2);
        choiceLayout.topMargin = dp(6);
        boardChoices.addView(choice, choiceLayout);
        setSearchAction("Stop search", false);
        connection.setText("Tap a WREN board below to connect");
    }

    // Stop the scan before connecting and keep the selected board identity available for display.
    private void selectBoard(BluetoothDevice device, String name, String address) {
        reconnectUsed = false;
        connectBoard(device, name, address, false);
    }

    private void connectBoard(BluetoothDevice device, String name, String address, boolean reconnecting) {
        if (gatt != null) return;
        stopScan();
        boardChoices.removeAllViews();
        selectedName = name;
        selectedAddress = address;
        connection.setText((reconnecting ? "Reconnecting to " : "Connecting to ") + selectedName);
        setSearchAction("Cancel connection", false);
        try {
            gatt = device.connectGatt(this, false, callbacks, BluetoothDevice.TRANSPORT_LE);
            if (gatt == null) close("Could not connect to WREN");
            else main.postDelayed(setupTimeout, 15000);
        } catch (SecurityException e) {
            close("Bluetooth permission was withdrawn");
        }
    }

    private void finishSearch() {
        stopScan();
        connection.setText(discoveredAddresses.isEmpty() ? "No WREN boards found" : "Tap a WREN board below to connect");
        setSearchAction("Search again", discoveredAddresses.isEmpty());
    }

    // Green marks the next action until discovered boards are ready to select.
    private void setSearchAction(String label, boolean highlight) {
        connect.setText(label);
        connect.setBackgroundTintList(ColorStateList.valueOf(highlight
            ? Color.rgb(0, 110, 69) : Color.rgb(229, 232, 236)));
        connect.setTextColor(highlight ? Color.WHITE : Color.rgb(28, 31, 35));
    }

    private void stopScan() {
        main.removeCallbacks(scanTimeout);
        main.removeCallbacks(setupTimeout);
        if (scan != null) {
            try {
                scanner.stopScan(scan);
            } catch (SecurityException ignored) {
                // Permission can be changed in Settings while the app runs.
            }
            scan = null;
        }
    }

    // Android delivers these results asynchronously. Post updates to the main thread.
    // Before changing state, confirm the callback belongs to the current link.
    private final BluetoothGattCallback callbacks = new BluetoothGattCallback() {
        @Override public void onConnectionStateChange(BluetoothGatt link, int result, int state) {
            main.post(() -> {
                if (gatt != link) return;
                if (result != BluetoothGatt.GATT_SUCCESS || state == BluetoothProfile.STATE_DISCONNECTED) {
                    close("Disconnected from WREN");
                } else if (state == BluetoothProfile.STATE_CONNECTED) {
                    connection.setText("Reading WREN services");
                    if (!link.discoverServices()) close("Could not discover WREN services");
                }
            });
        }

        @Override public void onServicesDiscovered(BluetoothGatt link, int result) {
            main.post(() -> {
                if (gatt != link) return;
                BluetoothGattService service = link.getService(SERVICE);
                if (result != BluetoothGatt.GATT_SUCCESS || service == null) {
                    close("WREN service is unavailable");
                    return;
                }
                control = service.getCharacteristic(CONTROL);
                report = service.getCharacteristic(STATUS);
                BluetoothGattDescriptor descriptor = report == null ? null : report.getDescriptor(CCCD);
                if (control == null || descriptor == null ||
                    !link.setCharacteristicNotification(report, true) ||
                    link.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                        != BluetoothStatusCodes.SUCCESS) {
                    close("Could not subscribe to WREN status");
                }
            });
        }

        // Subscribe to status first and then to the optional values. Wait for each BLE operation before starting the next.
        @Override public void onDescriptorWrite(BluetoothGatt link, BluetoothGattDescriptor descriptor, int result) {
            main.post(() -> {
                if (gatt != link || !CCCD.equals(descriptor.getUuid())) return;
                BluetoothGattCharacteristic characteristic = descriptor.getCharacteristic();
                UUID uuid = characteristic.getUuid();
                if (STATUS.equals(uuid)) {
                    if (result != BluetoothGatt.GATT_SUCCESS) {
                        close("Could not subscribe to WREN status");
                        return;
                    }
                    if (subscribe(link, characteristic.getService().getCharacteristic(TELEMETRY))) return;
                }
                if (STATUS.equals(uuid) || TELEMETRY.equals(uuid)) {
                    if (subscribe(link, characteristic.getService().getCharacteristic(WIRED_INPUTS))) return;
                }
                if (WIRED_INPUTS.equals(uuid) && result == BluetoothGatt.GATT_SUCCESS
                    && link.readCharacteristic(characteristic)) return;
                if (!link.readCharacteristic(report)) close("Could not read WREN status");
            });
        }

        @Override public void onCharacteristicRead(BluetoothGatt link, BluetoothGattCharacteristic characteristic,
                                                   byte[] value, int result) {
            byte[] data = value.clone();
            main.post(() -> {
                if (gatt != link) return;
                if (WIRED_INPUTS.equals(characteristic.getUuid())) {
                    if (result == BluetoothGatt.GATT_SUCCESS) applyWiredInputs(data);
                    if (!link.readCharacteristic(report)) close("Could not read WREN status");
                    return;
                }
                if (!STATUS.equals(characteristic.getUuid())) return;
                if (result != BluetoothGatt.GATT_SUCCESS) {
                    close("Could not read WREN status");
                    return;
                }
                main.removeCallbacks(setupTimeout);
                applyStatus(data);
                if (gatt == link) {
                    pairBeforeCommands(link);
                }
            });
        }

        @Override public void onCharacteristicChanged(BluetoothGatt link, BluetoothGattCharacteristic characteristic,
                                                      byte[] value) {
            byte[] data = value.clone();
            main.post(() -> {
                if (gatt != link) return;
                if (STATUS.equals(characteristic.getUuid())) applyStatus(data);
                else if (TELEMETRY.equals(characteristic.getUuid())) showTelemetry(data);
                else if (WIRED_INPUTS.equals(characteristic.getUuid())) applyWiredInputs(data);
            });
        }

        @Override public void onCharacteristicWrite(BluetoothGatt link, BluetoothGattCharacteristic characteristic,
                                                    int result) {
            main.post(() -> {
                if (gatt != link || !CONTROL.equals(characteristic.getUuid()) || pendingWrite == UNKNOWN) return;
                // The result frees the write slot. Give a waiting Stop priority over a motion renewal.
                int completed = pendingWrite;
                pendingWrite = UNKNOWN;
                main.removeCallbacks(writeTimeout);
                if (result != BluetoothGatt.GATT_SUCCESS) {
                    close(authenticated ? "Bluetooth command failed" :
                        "Command access was rejected. Forget the WREN in Android Bluetooth settings and pair again.");
                    return;
                }
                authenticated = true;
                connection.setText("Connected to " + selectedName + " (" + selectedAddress + ")");
                setSearchAction("Disconnect", false);
                if (stopQueued) {
                    stopQueued = false;
                    if (completed != STOP) write(STOP);
                }
                render();
            });
        }
    };

    // A board can provide public telemetry before accepting commands. Request a saved
    // bond explicitly and still require an authenticated Stop before enabling motion.
    private void pairBeforeCommands(BluetoothGatt link) {
        BluetoothDevice device = link.getDevice();
        try {
            int state = device.getBondState();
            if (state == BluetoothDevice.BOND_BONDED) {
                verifyCommandAccess();
                return;
            }
            awaitingBond = true;
            connection.setText("Pairing with " + selectedName + ". Enter 000000 if Android asks.");
            main.postDelayed(bondTimeout, 60000);
            if (state != BluetoothDevice.BOND_BONDING && !device.createBond()) {
                close("Android could not start pairing. Select the WREN and try again.");
            }
        } catch (SecurityException e) {
            close("Bluetooth permission was withdrawn");
        }
    }

    private void verifyCommandAccess() {
        connection.setText("Checking command access for " + selectedName);
        write(STOP);
    }

    private boolean subscribe(BluetoothGatt link, BluetoothGattCharacteristic characteristic) {
        BluetoothGattDescriptor descriptor = characteristic == null ? null : characteristic.getDescriptor(CCCD);
        return descriptor != null && link.setCharacteristicNotification(characteristic, true)
            && link.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                == BluetoothStatusCodes.SUCCESS;
    }

    // The low four bits are the physical directions. The high bit indicates Return Upright support.
    private void applyWiredInputs(byte[] data) {
        if (data.length == 1) {
            wiredButtons = data[0] & 0x0f;
            wiredStatusKnown = true;
            uprightSupported = (data[0] & 0x80) != 0;
            render();
        }
    }

    // Decode the little-endian sensor packet. Mark readings unavailable if updates stop arriving.
    private void showTelemetry(byte[] data) {
        main.removeCallbacks(telemetryTimeout);
        String temperature = "Unavailable";
        String voltage = "Unavailable";
        if (data != null && data.length == 6) {
            ByteBuffer payload = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            voltage = String.format(Locale.getDefault(), "%.1f V", payload.getInt() / 1000.0);
            short sample = payload.getShort();
            if (sample != Short.MIN_VALUE) {
                temperature = String.format(Locale.getDefault(), "%.1f %cC", sample / 16.0, 176);
            }
            main.postDelayed(telemetryTimeout, 6000);
        }
        temperatureReading.setText("TMP102 temperature: " + temperature);
        supplyReading.setText("Supply voltage: " + voltage);
    }

    // Check the packet version and direction before using it. Cancel a held request if the board becomes unavailable for motion.
    private void applyStatus(byte[] data) {
        if (data.length != 3 || data[0] != 1 || ((data[2] & 0xff) >= DIRECTIONS.length && (data[2] & 0xff) != RETURN_UPRIGHT)) {
            close("Unsupported WREN status");
            return;
        }
        int previous = flags;
        flags = data[1] & 0xff;
        boardDirection = data[2] & 0xff;
        if (held != STOP && !canMove()) requestStop();
        if (authenticated && previous != UNKNOWN && (previous & 0x02) != 0 && (flags & 0x02) == 0) {
            requestStop();
        }
        render();
    }

    private boolean hasAlert() {
        return flags != UNKNOWN && (flags & 0x2f) != 0;
    }

    private void tintAlert() {
        int color = !hasAlert() ? Color.rgb(221, 226, 230)
            : alertBright ? Color.rgb(255, 193, 7) : Color.rgb(237, 219, 158);
        clearFault.setBackgroundTintList(ColorStateList.valueOf(color));
        clearFault.setTextColor(Color.rgb(30, 30, 30));
    }

    private void cancelAlertHold() {
        main.removeCallbacks(acknowledgeAlert);
        holdingAlert = false;
        if (clearFault != null) updateAlertButton();
    }

    private void updateAlertButton() {
        boolean canClear = canClearFault();
        if (!canClear && holdingAlert) {
            main.removeCallbacks(acknowledgeAlert);
            holdingAlert = false;
        }
        if (holdingAlert) clearFault.setText("Keep holding to clear");
        else if (canClear) clearFault.setText("Alert: hold 1 second to clear");
        else if (hasAlert()) clearFault.setText("Alert");
        else if (flags == UNKNOWN) clearFault.setText("Alert status unknown");
        else clearFault.setText("No alert reported");
        clearFault.setEnabled(canClear);
        if (foreground && hasAlert()) {
            if (!main.hasCallbacks(alertFlash)) {
                alertBright = true;
                main.postDelayed(alertFlash, 500);
            }
        } else {
            main.removeCallbacks(alertFlash);
        }
        tintAlert();
    }

    // Offer fault acknowledgement only on an idle board with a software latch, no live fault and no wired input.
    private boolean canClearFault() {
        return foreground && authenticated && pendingWrite == UNKNOWN && flags != UNKNOWN
            && (flags & 0x7f) == 0x42 && boardDirection == STOP;
    }

    // Enable motion only when the app is in front, the link is authenticated and the board reports no inhibit condition.
    private boolean canMove() {
        return foreground && authenticated && flags != UNKNOWN && (flags & 0x3f) == 0;
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus) {
            cancelAlertHold();
            if (held != STOP) requestStop();
        }
    }

    // Begin each fresh hold with Stop. This also meets the firmware requirement for a Stop after fault acknowledgement.
    private void writeNeutralBeforeHold() {
        if (pendingWrite == UNKNOWN) write(STOP);
        else stopQueued = true;
        if (held != STOP) main.postDelayed(renew, 100);
    }

    // Renew the command while held. Without renewals, the board stops the Bluetooth request.
    private void sendHeld() {
        main.removeCallbacks(renew);
        if (held == STOP || !canMove()) return;
        if (pendingWrite == UNKNOWN && !stopQueued) write(held);
        if (held != STOP) main.postDelayed(renew, 100);
    }

    // Clear the held request, cancel renewals, and send or queue the Stop command.
    private void requestStop() {
        held = STOP;
        main.removeCallbacks(renew);
        render();
        if (gatt == null || control == null || !authenticated) return;
        if (pendingWrite != UNKNOWN) stopQueued = true;
        else write(STOP);
    }

    // Send one command byte and wait for the Bluetooth write result.
    private void write(int direction) {
        pendingWrite = direction;
        try {
            if (gatt.writeCharacteristic(control, new byte[] {(byte) direction},
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) != BluetoothStatusCodes.SUCCESS) {
                close("Bluetooth write could not start");
                return;
            }
        } catch (SecurityException e) {
            close("Bluetooth permission was withdrawn");
            return;
        }
        // A fault acknowledgement cannot move a motor. Allow time for its response without
        // extending the motion write deadline or allowing a second write in flight.
        long timeout = !authenticated ? 60000 : direction == CLEAR_FAULT ? 2000 : 250;
        main.postDelayed(writeTimeout, timeout);
        render();
    }

    // One recovery attempt per manually selected board. Close drops the in-flight command
    // and any hold before reconnecting. Connection setup only verifies access with Stop.
    private void handleWriteTimeout() {
        android.util.Log.w("WrenDemo", "Bluetooth write timed out for command " + pendingWrite);
        if (!authenticated || !foreground || reconnectUsed || gatt == null) {
            close("Bluetooth write timed out. Search for WREN to reconnect.");
            return;
        }
        BluetoothDevice device = gatt.getDevice();
        String name = selectedName;
        String address = selectedAddress;
        reconnectUsed = true;
        close("Reconnecting to " + name);
        setSearchAction("Cancel reconnect", false);
        pendingReconnect = () -> {
            pendingReconnect = null;
            if (foreground) connectBoard(device, name, address, true);
            else close("Disconnected");
        };
        main.postDelayed(pendingReconnect, 750);
    }

    // Release the connection and clear old readings so they cannot appear to belong to a new board.
    private void close(String message) {
        if (pendingReconnect != null) {
            main.removeCallbacks(pendingReconnect);
            pendingReconnect = null;
        }
        cancelAlertHold();
        stopScan();
        awaitingBond = false;
        main.removeCallbacks(bondTimeout);
        main.removeCallbacks(renew);
        main.removeCallbacks(writeTimeout);
        BluetoothGatt link = gatt;
        gatt = null;
        if (link != null) {
            try {
                link.disconnect();
                link.close();
            } catch (SecurityException ignored) {
                // The board expires any movement request when renewals stop.
            }
        }
        boardChoices.removeAllViews();
        discoveredAddresses.clear();
        selectedName = null;
        selectedAddress = null;
        control = null;
        report = null;
        showTelemetry(null);
        held = STOP;
        pendingWrite = UNKNOWN;
        stopQueued = false;
        authenticated = false;
        flags = UNKNOWN;
        wiredButtons = 0;
        wiredStatusKnown = false;
        uprightSupported = false;
        stopHighlight = false;
        main.removeCallbacks(endStopHighlight);
        connection.setText(message);
        setSearchAction("Search for WREN", true);
        render();
    }

    private String wiredState(int index) {
        if (!wiredStatusKnown) return "Unknown";
        return (wiredButtons & (1 << index)) != 0 ? "Pressed" : "Released";
    }

    // Draw the state last received from the board. Green marks a wired press and blue marks a phone hold.
    // The Board command line shows the applied direction independently of the highlighted buttons.
    private void render() {
        connection.setTextColor(authenticated ? Color.rgb(0, 110, 69) : Color.rgb(28, 31, 35));
        StringBuilder message = new StringBuilder();
        if (flags == UNKNOWN) {
            message.append("Safety status unknown");
        } else {
            if ((flags & 0x01) != 0) message.append("SFLAG active\n");
            if ((flags & 0x02) != 0) {
                message.append((flags & 0x40) != 0
                    ? "Safety trip latched\n" : "Safety trip latched. Use PROGRAM at the board.\n");
            }
            if ((flags & 0x04) != 0) message.append("Motor supply outside limits\n");
            if ((flags & 0x08) != 0) message.append("Expander fault\n");
            if ((flags & 0x20) != 0) message.append("Conflicting wired inputs\n");
            if ((flags & 0x2f) == 0) message.append('\n'); // Reserve the fault row.
            message.append((flags & 0x80) != 0 ? "Simulator: " : "Board command: ");
            message.append(boardDirection == RETURN_UPRIGHT ? "Both motors down" : DIRECTIONS[boardDirection]);
            if ((flags & 0x10) != 0) message.append(" · Wired");
        }
        message.append("\nWired button states");
        message.append("\nM1 Extend: ").append(wiredState(0));
        message.append("  |  Retract: ").append(wiredState(1));
        message.append("\nM2 Extend: ").append(wiredState(2));
        message.append("  |  Retract: ").append(wiredState(3));
        status.setText(message);
        boolean wiredActive = flags != UNKNOWN && (flags & 0x10) != 0;
        for (int index = 0; index < motion.length; index++) {
            Button button = motion[index];
            boolean wired = wiredActive && (wiredButtons & (1 << index)) != 0;
            // During Return Upright, highlight the retract output the board reports as active.
            boolean appHeld = held == index + 1
                || (held == RETURN_UPRIGHT && (boardDirection == index + 1
                    || (boardDirection == RETURN_UPRIGHT && (index == 1 || index == 3))));
            button.setEnabled(canMove());
            android.graphics.drawable.GradientDrawable face = new android.graphics.drawable.GradientDrawable();
            face.setCornerRadius(dp(10));
            face.setColor(wired ? Color.rgb(0, 110, 69)
                : appHeld ? Color.rgb(0, 91, 173) : Color.rgb(229, 232, 236));
            if (button.isEnabled() || wired) face.setStroke(dp(2), Color.rgb(0, 110, 69));
            button.setBackgroundTintList(null);
            button.setBackground(face);
            button.setTextColor(wired || appHeld ? Color.WHITE
                : canMove() ? Color.rgb(28, 31, 35) : Color.rgb(83, 90, 96));
            button.setContentDescription(DIRECTIONS[index + 1] + (wired ? ", wired button pressed" : ""));
        }
        returnUpright.setEnabled(canMove() && uprightSupported);
        returnUpright.setBackgroundTintList(ColorStateList.valueOf(held == RETURN_UPRIGHT
            ? Color.rgb(0, 91, 173) : Color.rgb(229, 232, 236)));
        returnUpright.setTextColor(held == RETURN_UPRIGHT ? Color.WHITE : Color.rgb(83, 90, 96));
        stop.setEnabled(authenticated);
        stop.setBackgroundTintList(new ColorStateList(
            new int[][] {{android.R.attr.state_pressed}, {}},
            new int[] {Color.rgb(255, 161, 151), stopHighlight ? Color.rgb(255, 161, 151)
                : Color.rgb(229, 232, 236)}));
        updateAlertButton();
    }
}
