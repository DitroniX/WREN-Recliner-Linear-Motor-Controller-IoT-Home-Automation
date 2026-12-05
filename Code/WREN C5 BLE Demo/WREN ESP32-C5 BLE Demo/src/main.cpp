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

// The Android app sends movement requests over Bluetooth Low Energy (BLE).
// The board evaluates those requests and controls the motor outputs.
#include <Arduino.h>
#include <BLEDevice.h>
#include <BLE2902.h>
#include <BLESecurity.h>
#include <Wire.h>
#include <esp_mac.h>
#if defined(CONFIG_NIMBLE_ENABLED)
#include <host/ble_hs.h>
#endif

namespace {
#if defined(CONFIG_NIMBLE_ENABLED)
ble_gap_event_listener diagnosticListener{};

// Report link and security events without logging addresses or pairing secrets.
int logBluetoothEvent(ble_gap_event *event, void *) {
    switch (event->type) {
    case BLE_GAP_EVENT_CONNECT:
        Serial.printf("BLE connect status=0x%X\n", event->connect.status);
        break;
    case BLE_GAP_EVENT_DISCONNECT:
        Serial.printf("BLE disconnected reason=0x%X\n", event->disconnect.reason);
        break;
    case BLE_GAP_EVENT_ENC_CHANGE: {
        ble_gap_conn_desc link{};
        const int result = ble_gap_conn_find(event->enc_change.conn_handle, &link);
        Serial.printf("BLE security status=0x%X lookup=%d encrypted=%u authenticated=%u bonded=%u\n",
                      event->enc_change.status, result, link.sec_state.encrypted,
                      link.sec_state.authenticated, link.sec_state.bonded);
        break;
    }
    case BLE_GAP_EVENT_PASSKEY_ACTION:
        Serial.println("BLE passkey exchange requested");
        break;
    default:
        break;
    }
    return 0;
}
#endif
// Update this version for each firmware release. BLE packet versions are managed separately.
constexpr char firmwareVersion[] = "1.2612.5";
// BLE identifies the service and its values by UUID. Keep these IDs in sync with the Android app.
constexpr char serviceUuid[] = "ca3a5000-830c-47ea-9415-a09d6072f241";
constexpr char commandUuid[] = "ca3a5001-830c-47ea-9415-a09d6072f241";
constexpr char statusUuid[] = "ca3a5002-830c-47ea-9415-a09d6072f241";
constexpr char wiredInputsUuid[] = "ca3a5004-830c-47ea-9415-a09d6072f241";
constexpr char firmwareVersionUuid[] = "ca3a5005-830c-47ea-9415-a09d6072f241";
constexpr char tripOutputUuid[] = "ca3a5006-830c-47ea-9415-a09d6072f241";
constexpr char telemetryUuid[] = "ca3a5003-830c-47ea-9415-a09d6072f241";
// The temperature sensor address and the supply scaling factor match the WREN ESPHome configuration.
constexpr uint8_t tmp102Address = 0x4a;
constexpr int16_t noTemperature = INT16_MIN;
constexpr float supplyDivider = 44.4444f;
constexpr uint32_t telemetryPeriodMs = 2000;
// SFLAG is the board fault signal. PROGRAM is active low.
// The wired direction pins are listed in the order M1 extend, M1 retract, M2 extend, M2 retract.
constexpr int sflagPin = 10;
constexpr int programPin = 28;
constexpr uint32_t acknowledgeHoldMs = 1000;
constexpr int blueLedPin = 27;
constexpr int supplyPin = 4;
constexpr int wiredPins[] = {8, 9, 14, 13};
// The TCA6408A I2C expander drives the enables, directions and yellow ALERT LED.
// A bit mask lets the firmware write the requested outputs together.
constexpr uint8_t expanderAddress = 0x21;
constexpr uint8_t outputRegister = 0x01;
constexpr uint8_t configurationRegister = 0x03;
constexpr uint8_t enableBits = 0x09;
constexpr uint8_t alertBit = 0x80;
// Combined commands use the corresponding direction output for each motor.
constexpr uint8_t directionBits[] = {0x00, 0x04, 0x02, 0x20, 0x10, 0x00, 0x12, 0x24};
constexpr uint32_t directionPauseMs = 50;
constexpr uint32_t commandTimeoutMs = 350;

// These command values are shared with the phone. Value 5 is reserved for fault acknowledgement.
enum Command : uint8_t { Stop, Motor1Up, Motor1Down, Motor2Up, Motor2Down, ReturnUpright = 6, ExtendBoth = 7 };
constexpr const char *motorNames[] = {
    "Motor outputs stopped", "Motor 1 Extend", "Motor 1 Retract",
    "Motor 2 Extend", "Motor 2 Retract", "Reserved", "Both motors retracting", "Both motors extending"
};
constexpr uint32_t combinedTravelMs = 11000;
constexpr uint8_t combinedMotionCapabilities = 0xc0;
constexpr uint8_t clearFaultCommand = 5;

// Bluetooth callbacks, the fault interrupt and the main loop can run independently.
// Use this lock for their shared state. The main loop does the hardware I2C writes.
portMUX_TYPE stateLock = portMUX_INITIALIZER_UNLOCKED;
Command command = Stop;
uint32_t lastCommandMs = 0;
bool connected = false;
bool restartAdvertising = false;
bool sflagLatched = false;
Command confirmedOutput = Stop;
Command outputAtTrip = Stop;
bool movementInhibited = true;
bool bleStopRequired = false;
bool bleClearRequested = false;
bool wiredActive = false;
bool expanderFault = false;
bool expanderReady = false;
uint8_t outputs = 0;
BLECharacteristic *status = nullptr;
BLECharacteristic *telemetry = nullptr;
BLECharacteristic *wiredInputs = nullptr;
BLECharacteristic *tripOutput = nullptr;

// Begin every connection at Stop. After disconnection, ask the main loop to advertise again.
class ServerEvents final : public BLEServerCallbacks {
    void onConnect(BLEServer *) override {
        portENTER_CRITICAL(&stateLock);
        connected = true;
        bleStopRequired = false;
        command = Stop;
        portEXIT_CRITICAL(&stateLock);
    }

    void onDisconnect(BLEServer *) override {
        portENTER_CRITICAL(&stateLock);
        connected = false;
        bleClearRequested = false;
        command = Stop;
        restartAdvertising = true;
        portEXIT_CRITICAL(&stateLock);
    }
};

// Read one authenticated command byte and remember the request time.
// The main loop decides whether and when to apply it.
class CommandEvents final : public BLECharacteristicCallbacks {
    void onWrite(BLECharacteristic *characteristic) override {
        const auto value = characteristic->getValue();
        const uint32_t now = millis();

        portENTER_CRITICAL(&stateLock);
        if (connected && value.length() == 1 && value[0] == clearFaultCommand) {
            bleClearRequested = sflagLatched;
            command = Stop;
            portEXIT_CRITICAL(&stateLock);
            return;
        }
        if (connected && !movementInhibited && value.length() == 1 && value[0] == Stop) {
            bleStopRequired = false;
        }
        if (!connected || sflagLatched || movementInhibited || bleStopRequired ||
            wiredActive || value.length() != 1 ||
            static_cast<uint8_t>(value[0]) > ExtendBoth) {
            command = Stop;
        } else {
            command = static_cast<Command>(value[0]);
            lastCommandMs = now;
        }
        portEXIT_CRITICAL(&stateLock);
    }
};

// Latch a short fault edge even if it disappears before the next loop pass.
void ARDUINO_ISR_ATTR captureSflag() {
    portENTER_CRITICAL_ISR(&stateLock);
    if (!sflagLatched) outputAtTrip = confirmedOutput;
    sflagLatched = true;
    command = Stop;
    portEXIT_CRITICAL_ISR(&stateLock);
}

// Write one expander register and report whether the I2C device acknowledged the write.
bool writeExpander(uint8_t address, uint8_t value) {
    Wire.beginTransmission(expanderAddress);
    Wire.write(address);
    Wire.write(value);
    return Wire.endTransmission() == 0;
}

// Convert the TMP102 register to a signed value in sixteenths of a degree Celsius.
int16_t readTemperature() {
    Wire.beginTransmission(tmp102Address);
    Wire.write(0x00);  // Temperature register
    if (Wire.endTransmission(false) != 0 || Wire.requestFrom(tmp102Address, 2) != 2) {
        return noTemperature;
    }
    const int high = Wire.read();
    const int low = Wire.read();
    const int sample = (high << 4) | (low >> 4);
    return sample >= 2048 ? sample - 4096 : sample;
}

// Scale the ADC reading to supply millivolts. Send four voltage bytes and two temperature bytes, least significant byte first.
void publishTelemetry(uint32_t supplyMv, bool isConnected) {
    const uint32_t voltage = static_cast<uint32_t>(supplyMv * supplyDivider + 0.5f);
    const uint16_t temperature = static_cast<uint16_t>(readTemperature());
    uint8_t payload[] = {
        static_cast<uint8_t>(voltage), static_cast<uint8_t>(voltage >> 8),
        static_cast<uint8_t>(voltage >> 16), static_cast<uint8_t>(voltage >> 24),
        static_cast<uint8_t>(temperature), static_cast<uint8_t>(temperature >> 8)
    };
    telemetry->setValue(payload, sizeof(payload));
    if (isConnected) telemetry->notify();
}

ServerEvents serverEvents;
CommandEvents commandEvents;
}  // namespace

// Start with low motor outputs, then set up the Bluetooth connection and published values.
void setup() {
    Serial.begin(115200);
    Serial.printf("WREN C5 BLE Demo firmware v%s\n", firmwareVersion);
    pinMode(blueLedPin, OUTPUT);
    for (const int pin : wiredPins) {
        pinMode(pin, INPUT_PULLDOWN);
    }
    Wire.begin(2, 3);
    Wire.setTimeOut(10);
    // Preload all outputs low before making the expander pins outputs.
    expanderReady = writeExpander(outputRegister, 0) &&
                    writeExpander(configurationRegister, 0);
    expanderFault = !expanderReady;
    pinMode(programPin, INPUT_PULLUP);
    pinMode(sflagPin, INPUT_PULLDOWN);
    attachInterrupt(digitalPinToInterrupt(sflagPin), captureSflag, RISING);

    // Use the final three bytes of the factory Bluetooth address as the visible board identifier.
    uint8_t bluetoothMac[6] = {};
    char boardName[20] = "WREN C5";
    if (esp_read_mac(bluetoothMac, ESP_MAC_BT) == ESP_OK) {
        snprintf(boardName, sizeof(boardName), "WREN C5 %02X%02X%02X",
                 static_cast<unsigned>(bluetoothMac[3]), static_cast<unsigned>(bluetoothMac[4]),
                 static_cast<unsigned>(bluetoothMac[5]));
    }
    BLEDevice::init(boardName);
#if defined(CONFIG_NIMBLE_ENABLED)
    ble_gap_event_listener_register(&diagnosticListener, logBluetoothEvent, nullptr);
#endif
    Serial.printf("BLE name: %s\n", boardName);
#if defined(CONFIG_BLUEDROID_ENABLED)
    BLESecurity::setCapability(ESP_IO_CAP_OUT);
#else
    BLESecurity::setCapability(BLE_HS_IO_DISPLAY_ONLY);
#endif
    // Use the shared demo passkey. The command characteristic requires authenticated encryption.
#if defined(CONFIG_NIMBLE_ENABLED)
    // Let the central start pairing after service discovery. The authenticated write
    // characteristic still enforces encryption and MITM protection in NimBLE.
    ble_hs_cfg.sm_bonding = 1;
    ble_hs_cfg.sm_mitm = 1;
    ble_hs_cfg.sm_sc = 1;
#else
    // Save pairing keys and require authenticated writes on Bluedroid too.
    BLESecurity::setAuthenticationMode(true, true, true);
#endif
    const auto passkey = BLESecurity::setPassKey(true, 0);
    Serial.printf("WREN BLE pairing code: %06lu\n", static_cast<unsigned long>(passkey));
    BLEServer *server = BLEDevice::createServer();
    server->setCallbacks(&serverEvents);
    BLEService *service = server->createService(serviceUuid);

    BLECharacteristic *control = service->createCharacteristic(
        commandUuid, BLECharacteristic::PROPERTY_WRITE |
                     BLECharacteristic::PROPERTY_WRITE_AUTHEN);
#if defined(CONFIG_BLUEDROID_ENABLED)
    control->setAccessPermissions(ESP_GATT_PERM_WRITE_ENC_MITM);
#endif
    control->setCallbacks(&commandEvents);

    // The app can read and subscribe to the status, telemetry and wired input characteristics.
    status = service->createCharacteristic(
        statusUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
#if defined(CONFIG_BLUEDROID_ENABLED)
    status->addDescriptor(new BLE2902());
#endif
    telemetry = service->createCharacteristic(
        telemetryUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
#if defined(CONFIG_BLUEDROID_ENABLED)
    telemetry->addDescriptor(new BLE2902());
#endif
    wiredInputs = service->createCharacteristic(
        wiredInputsUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
#if defined(CONFIG_BLUEDROID_ENABLED)
    wiredInputs->addDescriptor(new BLE2902());
#endif
    tripOutput = service->createCharacteristic(
        tripOutputUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
#if defined(CONFIG_BLUEDROID_ENABLED)
    tripOutput->addDescriptor(new BLE2902());
#endif
    uint8_t initialTripOutput = Stop;
    tripOutput->setValue(&initialTripOutput, sizeof(initialTripOutput));
    uint8_t initialWired = combinedMotionCapabilities;
    wiredInputs->setValue(&initialWired, sizeof(initialWired));
    uint8_t initialStatus[] = {1, 0x44, Stop};
    status->setValue(initialStatus, sizeof(initialStatus));
    // Report the running build version without changing the status packet.
    auto *version = service->createCharacteristic(firmwareVersionUuid, BLECharacteristic::PROPERTY_READ);
    version->setValue(firmwareVersion);
    service->start();
    BLEDevice::getAdvertising()->addServiceUUID(serviceUuid);
    // Send the version in the scan response so a paired phone can read it even
    // when it is still using an older Bluetooth service table.
    char scanName[30];
    snprintf(scanName, sizeof(scanName), "%s v%s", boardName, firmwareVersion);
    BLEAdvertisementData scanResponse;
    scanResponse.setName(scanName);
    BLEDevice::getAdvertising()->setScanResponse(true);
    BLEDevice::getAdvertising()->setScanResponseData(scanResponse);

    // Publish the first sampled state before advertising.
    Serial.println("WREN BLE bench controller: wired and BLE motor inputs");
}

// Sample the inputs, evaluate safety and command priority, then apply outputs and publish changes.
void loop() {
    static bool firstSample = true;
    static uint32_t lastTelemetryMs = 0;
    static uint8_t previousFlags = 0;
    static uint8_t previousButtons = 0;
    static uint8_t previousInputStatus = 0;
    static Command activeCommand = Stop;
    static uint8_t previousTripOutput = Stop;
    static Command previousBleRequest = Stop;
    static Command previousCommand = Stop;
    static uint32_t stoppedAt = 0;
    static bool wiredArmed = false;
    static bool combinedMotionHeld = false;
    static uint32_t combinedMotionStartedAt = 0;
    static bool programArmed = false;
    static bool programPressed = false;
    static bool acknowledgeHandled = false;
    static uint32_t programPressedAt = 0;

    const uint32_t now = millis();
    const bool sflagHigh = digitalRead(sflagPin) == HIGH;
    const uint32_t supplyMv = analogReadMilliVolts(supplyPin);
    // The test sketch scales the ADC input by 44.4444.
    const bool supplyLow = supplyMv < 225;
    const bool supplyHigh = supplyMv > 1080;
    const bool supplyFault = supplyLow || supplyHigh;
    // Record every pressed wired direction, including combinations that prevent movement.
    uint8_t buttonMask = 0;
    Command wiredCommand = Stop;
    for (size_t index = 0; index < sizeof(wiredPins) / sizeof(wiredPins[0]); ++index) {
        if (digitalRead(wiredPins[index]) == HIGH) {
            // Each wired button pair is reversed relative to the logical command order.
            const int logicalIndex = index ^ 1;
            buttonMask |= 1 << logicalIndex;
            wiredCommand = static_cast<Command>(logicalIndex + 1);
        }
    }
    const bool conflictingButtons = (buttonMask & (buttonMask - 1)) != 0;

    // Acknowledge only after a fresh one-second hold of the physical PROGRAM button.
    const bool programLow = digitalRead(programPin) == LOW;
    if (!programLow) {
        programArmed = true;
        acknowledgeHandled = false;
    } else if (!programPressed) {
        programPressedAt = now;
    }
    programPressed = programLow;
    const bool acknowledge = programArmed && programPressed && !acknowledgeHandled &&
                             now - programPressedAt >= acknowledgeHoldMs;
    if (acknowledge) {
        acknowledgeHandled = true;
    }

    bool clearedSflag = false;
    bool rejectedAcknowledgement = false;

    portENTER_CRITICAL(&stateLock);
    if (sflagHigh && !sflagLatched) outputAtTrip = confirmedOutput;
    sflagLatched = sflagLatched || sflagHigh;
    // Consume a phone acknowledgement once. The same checks apply to phone and PROGRAM acknowledgements.
    const bool remoteAcknowledgement = bleClearRequested;
    bleClearRequested = false;
    if ((acknowledge || remoteAcknowledgement) && sflagLatched) {
        if (!sflagHigh && digitalRead(sflagPin) == LOW && !supplyFault &&
            expanderReady && !expanderFault && buttonMask == 0 &&
            (outputs & ~alertBit) == 0) {
            sflagLatched = false;
            outputAtTrip = Stop;
            bleStopRequired = connected;
            command = Stop;
            clearedSflag = true;
        } else {
            rejectedAcknowledgement = true;
        }
    }
    movementInhibited = sflagLatched || supplyFault || expanderFault ||
                        (programPressed && acknowledgeHandled);
    // Wired controls take priority over Bluetooth. After a conflict or fault, release them before trying again.
    wiredActive = buttonMask != 0;
    if (movementInhibited || conflictingButtons) {
        wiredArmed = false;
    } else if (!wiredActive) {
        wiredArmed = true;
    }
    if (!connected || movementInhibited || wiredActive ||
        millis() - lastCommandMs >= commandTimeoutMs) {
        if (combinedMotionHeld && connected) bleStopRequired = true;
        command = Stop;
    }
    // Take a snapshot of shared requests before releasing the lock and working with the hardware.
    const Command bleRequest = command;
    Command requested = wiredActive && wiredArmed ? wiredCommand : bleRequest;
    const bool isConnected = connected;
    const bool alert = sflagLatched || supplyFault || expanderFault || conflictingButtons;
    const bool latched = sflagLatched;
    const bool advertise = restartAdvertising;
    restartAdvertising = false;
    portEXIT_CRITICAL(&stateLock);

    // Move both motors together while the remote hold remains active.
    // The board has no actuator position feedback, so cap each hold by time.
    if (requested == ReturnUpright || requested == ExtendBoth) {
        if (!combinedMotionHeld) {
            combinedMotionHeld = true;
            combinedMotionStartedAt = now;
        }
        if (now - combinedMotionStartedAt >= combinedTravelMs) requested = Stop;
    } else {
        combinedMotionHeld = false;
    }

    // Always pass through neutral before changing direction or motor.
    if (activeCommand != Stop && activeCommand != requested) {
        requested = Stop;
        stoppedAt = now;
    }
    if (activeCommand == Stop && now - stoppedAt < directionPauseMs) {
        requested = Stop;
    }
    if (digitalRead(sflagPin) == HIGH) {
        requested = Stop;
    }
    // Assemble a complete expander output value with the selected direction and alert LED.
    const uint8_t desired = (requested == Stop ? 0 : enableBits | directionBits[requested]) |
                            (alert && (now / 250) % 2 == 0 ? alertBit : 0);
    if (expanderReady && (desired != outputs || expanderFault)) {
        // While changing motor outputs their exact state is unknown.
        if (requested != activeCommand || expanderFault) {
            portENTER_CRITICAL(&stateLock);
            confirmedOutput = Stop;
            portEXIT_CRITICAL(&stateLock);
        }
        if (writeExpander(outputRegister, desired)) {
            portENTER_CRITICAL(&stateLock);
            confirmedOutput = requested;
            portEXIT_CRITICAL(&stateLock);
            outputs = desired;
        } else {
            expanderFault = true;
            // Try to remove drive immediately and retry safe output on later loops.
            writeExpander(outputRegister, 0);
            requested = Stop;
        }
    }
    activeCommand = requested;
    if (bleRequest != previousBleRequest) {
        if (bleRequest == Stop) Serial.println("Bluetooth movement request ended");
        else if (bleRequest == ReturnUpright) Serial.println("Bluetooth request: Return Upright");
        else Serial.printf("Bluetooth request: %s\n", motorNames[bleRequest]);
        previousBleRequest = bleRequest;
    }
    if (clearedSflag) {
        Serial.println(remoteAcknowledgement ? "SFLAG latch cleared by BLE client"
                                             : "SFLAG latch cleared by PROGRAM button");
    } else if (rejectedAcknowledgement) {
        Serial.println("SFLAG latch retained: check SFLAG, supply, expander and wired controls");
    }

    // The blue heartbeat flashes once per second while disconnected and twice per second while connected.
    const uint32_t phase = now % 1000;
    digitalWrite(blueLedPin, phase < 100 || (isConnected && phase >= 200 && phase < 300));

    portENTER_CRITICAL(&stateLock);
    uint8_t trip = outputAtTrip;
    portEXIT_CRITICAL(&stateLock);
    if (trip != previousTripOutput) {
        tripOutput->setValue(&trip, sizeof(trip));
        if (isConnected) tripOutput->notify();
        previousTripOutput = trip;
    }

    // The status message contains the protocol version, condition flags and the applied direction.
    const uint8_t flags = 0x40 | (sflagHigh ? 0x01 : 0) | (latched ? 0x02 : 0) |
                          (supplyFault ? 0x04 : 0) | (expanderFault ? 0x08 : 0) |
                          (wiredActive ? 0x10 : 0) | (conflictingButtons ? 0x20 : 0);
    if (firstSample || flags != previousFlags || activeCommand != previousCommand) {
        uint8_t payload[] = {1, flags, activeCommand};
        status->setValue(payload, sizeof(payload));
        if (isConnected) {
            status->notify();
        }
        if (firstSample || activeCommand != previousCommand) {
            Serial.println(motorNames[activeCommand]);
        }
        const uint8_t newFaults = flags & ~previousFlags;
        if (newFaults & 0x02) Serial.println("Motor drive fault: SFLAG latched");
        if (newFaults & 0x04) Serial.println("Motor supply outside limits");
        if (newFaults & 0x08) Serial.println("Motor expander fault");
        if (newFaults & 0x20) Serial.println("Conflicting wired motor buttons");
        Serial.printf("Status flags=0x%02X, motor command=%u, ADC=%lu mV\n",
                      static_cast<unsigned>(flags), static_cast<unsigned>(activeCommand),
                      static_cast<unsigned long>(supplyMv));
        previousFlags = flags;
        previousCommand = activeCommand;
    }
    // Report wired presses with the capability bits for both combined commands.
    if (firstSample || buttonMask != previousButtons) {
        Serial.printf("Wired buttons: 1A=%c 1B=%c 2A=%c 2B=%c | Supply=%.1f V\n",
                      buttonMask & 0x01 ? 'H' : 'L', buttonMask & 0x02 ? 'H' : 'L',
                      buttonMask & 0x04 ? 'H' : 'L', buttonMask & 0x08 ? 'H' : 'L',
                      supplyMv * supplyDivider / 1000.0);
        previousButtons = buttonMask;
    }
    uint8_t inputStatus = buttonMask | combinedMotionCapabilities |
                          (supplyLow ? 0x10 : 0) | (supplyHigh ? 0x20 : 0);
    if (firstSample || inputStatus != previousInputStatus) {
        wiredInputs->setValue(&inputStatus, sizeof(inputStatus));
        if (isConnected) wiredInputs->notify();
        previousInputStatus = inputStatus;
    }
    // Sample temperature on its own schedule instead of reading it on every control loop pass.
    if (firstSample || now - lastTelemetryMs >= telemetryPeriodMs) {
        lastTelemetryMs = now;
        publishTelemetry(supplyMv, isConnected);
    }
    if (firstSample || advertise) {
        BLEDevice::startAdvertising();
    }
    firstSample = false;
    delay(5);
}
