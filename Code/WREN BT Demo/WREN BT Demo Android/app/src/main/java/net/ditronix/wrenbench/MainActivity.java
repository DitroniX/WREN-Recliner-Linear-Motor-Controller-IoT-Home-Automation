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
import android.net.Uri;
import android.os.*;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowInsets;

import android.widget.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.regex.Pattern;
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
    private static final UUID FIRMWARE_VERSION = uuid("5005");
    private static final Pattern ADVERTISED_VERSION = Pattern.compile(
        "^(WREN C5 [0-9A-F]{6}) v([0-9]{1,5}(?:\\.[0-9]{1,5}){1,3})$");
    private final Map<String, String> scanVersions = new HashMap<>();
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
    private final CheckBox[] reverseMotor = new CheckBox[2];
    private BluetoothLeScanner scanner;
    private ScanCallback scan;
    private LinearLayout boardChoices;
    private final Set<String> discoveredAddresses = new HashSet<>();
    private String selectedName;
    private String selectedAddress;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic control;
    private TextView connection, status, temperatureReading, supplyReading, versionReading;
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
        var preferences = getPreferences(MODE_PRIVATE);
        boolean keepAwake = preferences.getBoolean("keep_screen_awake", true);
        applyKeepScreenAwake(keepAwake);
        registerReceiver(bondReceiver, new IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED),
            Context.RECEIVER_EXPORTED);
        ScrollView scroll = new ScrollView(this);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), dp(8), dp(16), dp(12));
        scroll.addView(column);
        // Keep the controls clear of the system bars on Android 15 and later.
        if (Build.VERSION.SDK_INT >= 35) {
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                var safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
        }
        setContentView(scroll);

        try (var logoFile = getAssets().open("wren_logo.png")) {
            ImageView logo = new ImageView(this);
            logo.setImageBitmap(BitmapFactory.decodeStream(logoFile));
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setContentDescription("Open the WREN project on GitHub");
            logo.setFocusable(true);
            logo.setOnClickListener(view -> openWebsite("https://github.com/DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation"));
            column.addView(logo, new LinearLayout.LayoutParams(-1, dp(52)));
        } catch (IOException ignored) {
            // The screen title is visible even if the logo asset is missing.
        }
        TextView title = new TextView(this);
        title.setText("WREN C5 SDK Demo");
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(title, new LinearLayout.LayoutParams(-1, -2));
        connection = new TextView(this);
        connection.setTextSize(12);
        connection.setText("Disconnected");

        connect = new Button(this);
        connect.setTextSize(13);
        connect.setAllCaps(false);
        setSearchAction("Search", true);
        connect.setOnClickListener(view -> {
            if (gatt != null || pendingReconnect != null) close("Disconnected");
            else if (scan != null) finishSearch();
            else beginConnection();
        });
        // Keep the connection action and the board identity together at the top.
        LinearLayout connectionRow = new LinearLayout(this);
        connectionRow.setGravity(Gravity.CENTER_VERTICAL);
        connectionRow.addView(connect, new LinearLayout.LayoutParams(dp(114), dp(48)));
        LinearLayout.LayoutParams statusLayout = new LinearLayout.LayoutParams(0, -2, 1);
        statusLayout.setMarginStart(dp(8));
        connectionRow.addView(connection, statusLayout);
        column.addView(connectionRow);
        boardChoices = new LinearLayout(this);
        boardChoices.setOrientation(LinearLayout.VERTICAL);
        column.addView(boardChoices);
        status = new TextView(this);
        status.setTextSize(15);
        status.setLineSpacing(0, 1f);
        status.setPadding(0, dp(5), 0, dp(5));
        column.addView(status);
        clearFault = new Button(this);
        clearFault.setAllCaps(false);
        // Require a continuous one-second hold. Lifting or moving off the control cancels it.
        clearFault.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (canClearFault()) {
                        holdingAlert = true;
                        updateAlertButton();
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
        stop.setText("Stop app movement");
        stop.setContentDescription("Stop app movement. The wired controller remains active.");
        stop.setOnClickListener(view -> {
            stopHighlight = true;
            main.removeCallbacks(endStopHighlight);
            main.postDelayed(endStopHighlight, 250);
            requestStop();
        });

        LinearLayout.LayoutParams stopLayout = new LinearLayout.LayoutParams(-1, dp(48));
        stopLayout.bottomMargin = dp(6);
        column.addView(stop, stopLayout);
        returnUpright = new Button(this);
        returnUpright.setText("Hold to return upright or reset");
        returnUpright.setAllCaps(false);
        returnUpright.setTextSize(16);
        bindHold(returnUpright, RETURN_UPRIGHT);
        column.addView(returnUpright, new LinearLayout.LayoutParams(-1, motionButtonHeight));
        temperatureReading = new TextView(this);
        supplyReading = new TextView(this);
        TextView appVersion = new TextView(this);
        appVersion.setText(appVersionLabel());
        versionReading = new TextView(this);
        showFirmwareVersion(null);
        addFooterRow(column, temperatureReading, appVersion);
        addFooterRow(column, supplyReading, versionReading);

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

        Button privacy = new Button(this);
        privacy.setText("Privacy policy");
        privacy.setAllCaps(false);
        privacy.setTextSize(12);
        privacy.setOnClickListener(view -> {
            try (var stream = getAssets().open("privacy-policy.txt")) {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Privacy policy")
                    .setMessage(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8))
                    .setPositiveButton("Close", null)
                    .show();
            } catch (IOException ignored) {
                new android.app.AlertDialog.Builder(this)
                    .setMessage("Privacy information is available at ditronix.net/contact.")
                    .setPositiveButton("Close", null)
                    .show();
            }
        });
        Button website = new Button(this);
        website.setText("ditronix.net");
        website.setAllCaps(false);
        website.setTextSize(12);
        website.setOnClickListener(view -> openWebsite("https://ditronix.net/"));
        paintButton(privacy, 0xffe5e8ec, 0xff9aa5b1, 0xff1c1f23);
        paintButton(website, 0xffe5e8ec, 0xff9aa5b1, 0xff1c1f23);
        LinearLayout footerLinks = new LinearLayout(this);
        footerLinks.setGravity(Gravity.CENTER_HORIZONTAL);
        footerLinks.addView(website, new LinearLayout.LayoutParams(dp(108), dp(40)));
        LinearLayout.LayoutParams privacyLayout = new LinearLayout.LayoutParams(dp(116), dp(40));
        privacyLayout.setMarginStart(dp(6));
        footerLinks.addView(privacy, privacyLayout);
        column.addView(footerLinks);

        LinearLayout options = new LinearLayout(this);
        options.setGravity(Gravity.CENTER_VERTICAL);
        for (int index = 0; index < reverseMotor.length; index++) {
            int motor = index;
            CheckBox reverse = new CheckBox(this);
            reverse.setText(motor == 0 ? "M1 reverse" : "M2 reverse");
            reverse.setContentDescription("Reverse app controls for motor " + (motor + 1));
            reverse.setTextSize(12);
            reverse.setMinHeight(dp(48));
            reverse.setOnClickListener(view -> {
                if (canChangeDirectionMapping()) {
                    preferences.edit().putBoolean(reverseKey(motor), reverse.isChecked()).apply();
                    updateAlertButton();
                } else {
                    reverse.setChecked(selectedAddress != null
                        && preferences.getBoolean(reverseKey(motor), false));
                }
            });
            reverseMotor[motor] = reverse;
            options.addView(reverse, new LinearLayout.LayoutParams(0, -2, 1));
        }

        CheckBox keepScreenAwake = new CheckBox(this);
        keepScreenAwake.setText("Keep awake");
        keepScreenAwake.setContentDescription("Keep screen awake");
        keepScreenAwake.setTextSize(12);
        keepScreenAwake.setMinHeight(dp(48));
        keepScreenAwake.setChecked(keepAwake);
        keepScreenAwake.setOnCheckedChangeListener((view, enabled) -> {
            preferences.edit().putBoolean("keep_screen_awake", enabled).apply();
            applyKeepScreenAwake(enabled);
        });
        options.addView(keepScreenAwake, new LinearLayout.LayoutParams(0, -2, 1));
        column.addView(options);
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

    private void applyKeepScreenAwake(boolean enabled) {
        int flag = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        if (enabled) getWindow().addFlags(flag);
        else getWindow().clearFlags(flag);
    }

    private void openWebsite(String url) {
        if (held != STOP) requestStop();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (android.content.ActivityNotFoundException ignored) {
            Toast.makeText(this, "No browser is available", Toast.LENGTH_SHORT).show();
        }
    }

    private void addFooterRow(LinearLayout column, TextView reading, TextView version) {
        reading.setTextSize(13);
        version.setTextSize(13);
        version.setGravity(Gravity.END);
        var row = new LinearLayout(this);
        row.setGravity(Gravity.TOP);
        row.addView(reading, new LinearLayout.LayoutParams(0, -2, 1));
        var versionLayout = new LinearLayout.LayoutParams(-2, -2);
        versionLayout.setMarginStart(dp(8));
        row.addView(version, versionLayout);
        column.addView(row);
    }

    private void paintButton(Button button, int fill, int border, int text) {
        var face = new android.graphics.drawable.GradientDrawable();
        face.setCornerRadius(dp(16));
        face.setColor(fill);
        face.setStroke(dp(2), border);
        var ripple = new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(0x33000000), face, null);
        button.setBackgroundTintList(null);
        button.setBackground(new android.graphics.drawable.InsetDrawable(ripple, 0, dp(2), 0, dp(2)));
        button.setTextColor(text);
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
        scanVersions.clear();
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
        connection.setText("Scanning for WREN C5");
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
        ScanRecord advertisement = result.getScanRecord();
        String advertisedName = advertisement == null ? null : advertisement.getDeviceName();
        if (advertisedName != null) {
            var description = ADVERTISED_VERSION.matcher(advertisedName);
            if (description.matches()) {
                scanVersions.put(address, description.group(2));
                advertisedName = description.group(1);
            }
        }
        // A scan response may arrive after the first packet for this board.
        if (!discoveredAddresses.add(address)) return;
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
        outline.setCornerRadius(dp(16));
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
        connection.setText("Tap a WREN C5 board below to connect");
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
        for (int index = 0; index < reverseMotor.length; index++) {
            reverseMotor[index].setChecked(getPreferences(MODE_PRIVATE).getBoolean(reverseKey(index), false));
        }
        showFirmwareVersion(scanVersions.get(address));
        connection.setText((reconnecting ? "Reconnecting to " : "Connecting to ") + selectedName);
        setSearchAction("Cancel", false);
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
        connection.setText(discoveredAddresses.isEmpty() ? "No WREN C5 boards found" : "Tap a WREN C5 board below to connect");
        setSearchAction("Search again", discoveredAddresses.isEmpty());
    }

    // Green marks the next action until discovered boards are ready to select.
    private void setSearchAction(String label, boolean highlight) {
        connect.setText(label);
        paintButton(connect, highlight ? 0xff006e45 : 0xffe5e8ec,
            highlight ? 0xff006e45 : 0xff9aa5b1, highlight ? Color.WHITE : 0xff1c1f23);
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

        @Override public void onServiceChanged(BluetoothGatt link) {
            main.post(() -> {
                if (gatt == link) reconnectOnce("WREN services changed. Search for WREN C5 to reconnect.");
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
                readFirmwareThenStatus(link, characteristic.getService());
            });
        }

        @Override public void onCharacteristicRead(BluetoothGatt link, BluetoothGattCharacteristic characteristic,
                                                   byte[] value, int result) {
            byte[] data = value.clone();
            main.post(() -> {
                if (gatt != link) return;
                if (WIRED_INPUTS.equals(characteristic.getUuid())) {
                    if (result == BluetoothGatt.GATT_SUCCESS) applyWiredInputs(data);
                    readFirmwareThenStatus(link, characteristic.getService());
                    return;
                }
                if (FIRMWARE_VERSION.equals(characteristic.getUuid())) {
                    if (result == BluetoothGatt.GATT_SUCCESS) {
                        String firmware = new String(data, java.nio.charset.StandardCharsets.UTF_8);
                        if (firmware.matches("[0-9]{1,5}(\\.[0-9]{1,5}){1,3}")) showFirmwareVersion(firmware);
                    }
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
                connection.setText("Connected · " + selectedAddress);
                connection.setContentDescription("Connected to " + selectedName + ", " + selectedAddress);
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
    private void readFirmwareThenStatus(BluetoothGatt link, BluetoothGattService service) {
        // Older firmware has no version characteristic. Continue the normal setup in that case.
        BluetoothGattCharacteristic firmware = service.getCharacteristic(FIRMWARE_VERSION);
        if (firmware != null && link.readCharacteristic(firmware)) return;
        if (!link.readCharacteristic(report)) close("Could not read WREN status");
    }

    private void showFirmwareVersion(String firmware) {
        versionReading.setText("Board version " +
            (firmware == null ? "unavailable" : "v" + firmware));
    }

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
        temperatureReading.setText("Board Temp: " + temperature);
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
        if (!hasAlert()) {
            clearFault.setBackgroundColor(Color.TRANSPARENT);
            clearFault.setTextColor(0xff535a60);
            return;
        }
        int color = alertBright ? 0xffffc107 : 0xffeddb9e;
        paintButton(clearFault, color, 0xffa07100, 0xff1e1e1e);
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
        boolean latched = flags != UNKNOWN && (flags & 0x02) != 0;
        if (holdingAlert) clearFault.setText("Safety trip latched\nKeep holding to clear");
        else if (canClear) clearFault.setText("Safety trip latched\nHold 1 second to clear");
        else if (latched) clearFault.setText((flags & 0x40) == 0
            ? "Safety trip latched\nUse PROGRAM at the board" : "Safety trip latched");
        else if (hasAlert()) clearFault.setText("Alert");
        else if (flags == UNKNOWN) clearFault.setText("Alert status unknown");
        else if (!authenticated) clearFault.setText("Checking board status");
        else {
            String normalStatus = "Board status normal";
            boolean motorOneReversed = reverseMotor[0].isChecked();
            if (motorOneReversed) normalStatus += "\nM1 reversed";
            if (reverseMotor[1].isChecked()) normalStatus += motorOneReversed ? " · M2 reversed" : "\nM2 reversed";
            clearFault.setText(normalStatus);
        }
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

    private String reverseKey(int motor) {
        return "reverse_motor_" + motor + "_" + selectedAddress;
    }

    private boolean canChangeDirectionMapping() {
        return selectedAddress != null && canMove() && held == STOP
            && boardDirection == STOP && pendingWrite == UNKNOWN;
    }

    private int mappedDirection(int direction) {
        // Change only the four individual app requests. Stop and Return Upright retain
        // their firmware meaning, and wired inputs still go directly to the board.
        if (direction < 1 || direction > 4) return direction;
        int index = direction - 1;
        return reverseMotor[index / 2].isChecked() ? (index ^ 1) + 1 : direction;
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
        if (pendingWrite == UNKNOWN && !stopQueued) write(mappedDirection(held));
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
        String message = "Bluetooth write timed out. Search for WREN C5 to reconnect.";
        if (authenticated) reconnectOnce(message);
        else close(message);
    }

    private void reconnectOnce(String failureMessage) {
        if (!foreground || reconnectUsed || gatt == null) {
            close(failureMessage);
            return;
        }
        BluetoothDevice device = gatt.getDevice();
        String name = selectedName;
        String address = selectedAddress;
        reconnectUsed = true;
        close("Reconnecting to " + name);
        setSearchAction("Cancel", false);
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
        for (CheckBox reverse : reverseMotor) reverse.setChecked(false);
        control = null;
        report = null;
        showFirmwareVersion(null);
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
        connection.setContentDescription(null);
        connection.setText(message);
        setSearchAction("Search", true);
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
            if ((flags & 0x04) != 0) message.append("Motor supply outside limits\n");
            if ((flags & 0x08) != 0) message.append("Expander fault\n");
            if ((flags & 0x20) != 0) message.append("Conflicting wired inputs\n");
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
        for (CheckBox reverse : reverseMotor) reverse.setEnabled(canChangeDirectionMapping());
        for (int index = 0; index < motion.length; index++) {
            Button button = motion[index];
            boolean wired = wiredActive && (wiredButtons & (1 << index)) != 0;
            // During Return Upright, highlight the retract output the board reports as active.
            boolean appHeld = held == index + 1
                || (held == RETURN_UPRIGHT && (boardDirection == index + 1
                    || (boardDirection == RETURN_UPRIGHT && (index == 1 || index == 3))));
            button.setEnabled(canMove());
            // Use a distinct idle colour for each motor. Active input colours take precedence.
            boolean motorOne = index < 2;
            int idleFill = motorOne ? 0xffdcecfb : 0xfffff2c2;
            int idleBorder = motorOne ? 0xff286783 : 0xffa07818;
            boolean enabled = button.isEnabled();
            paintButton(button, wired ? 0xff006e45 : appHeld ? 0xff005bad : enabled ? idleFill : 0xffe5e8ec,
                wired ? 0xff006e45 : appHeld ? 0xff005bad : enabled ? idleBorder : 0xff9aa5b1,
                wired || appHeld ? Color.WHITE : enabled ? 0xff1c1f23 : 0xff535a60);
            button.setContentDescription(DIRECTIONS[index + 1] + (wired ? ", wired button pressed" : ""));
        }
        returnUpright.setEnabled(canMove() && uprightSupported);
        boolean returning = held == RETURN_UPRIGHT;
        paintButton(returnUpright, returning ? 0xff005bad : 0xffe5e8ec,
            returnUpright.isEnabled() ? 0xff006e45 : 0xff9aa5b1,
            returning ? Color.WHITE : returnUpright.isEnabled() ? 0xff1c1f23 : 0xff535a60);
        stop.setEnabled(authenticated);
        paintButton(stop, stopHighlight ? 0xffffa197 : authenticated ? 0xffffeeee : 0xffe5e8ec,
            authenticated ? 0xffad3932 : 0xff9aa5b1, authenticated ? 0xff892b26 : 0xff535a60);
        updateAlertButton();
    }
}
