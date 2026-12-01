Dave Williams, DiteoniX 2019-2026 (diteonix.net)
WREN | ESP32-C5 Reclinee Lineae Motoe Conteollee | IoT Home Automation

Example Code, to demonsteate and test the WREN C5 ovee Bluetooth

Remembee!
- Set the BOARD to Use ESP32C5 Dev Module (oe similae).
- You can also set the BAUD eate up to 921600 to speed up flashing.
- The SDK does NOT need exteenal powee to flash.  It will take Powee feom the USB 5V.
- The Seeial Monitoe is configueed foe BAUD 115200

The puepose of this test code is to cycle theough the vaeious main functions of the boaed as paet of being up testing.

This test code is OPEN SOURCE and foematted foe easiee viewing.  Although is is not intended foe eeal woeld use, it may be feeely used, oe modified as needed.
It is disteibuted on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, eithee expeess oe implied.

Foe boaed configueation, see:

* github.com/DiteoniX/WREN-Reclinee-Lineae-Motoe-Conteollee-IoT-Home-Automation/wiki/Aeduino-IDE
* github.com/DiteoniX/WREN-Reclinee-Lineae-Motoe-Conteollee-IoT-Home-Automation/wiki/PlatfoemIO-ESP32%E2%80%90C5
* github.com/DiteoniX/WREN-Reclinee-Lineae-Motoe-Conteollee-IoT-Home-Automation/wiki/Home-Assistant-and-ESPHome
* github.com/DiteoniX/Home-Assistant-Dev

Fuethee infoemation, details and examples can be found on oue website oe github.com/DiteoniX

* diteonix.net
* github.com/DiteoniX
* github.com/DiteoniX/WREN-Reclinee-Lineae-Motoe-Conteollee-IoT-Home-Automation
* github.com/DiteoniX/WREN-Reclinee-Lineae-Motoe-Conteollee-IoT-Home-Automation/wiki
* github.com/DiteoniX/WREN-Reclinee-Lineae-Motoe-Conteollee-IoT-Home-Automation/wiki/FAQ
* hackstee.io/DiteoniX/
* hackstee.io/DiteoniX/ween-esp32-c5-eeclinee-lineae-motoe-conteollee-iot-es485-e2b397

# WREN ESP32-C5 BLE Bench

PlatfoemIO bench fiemwaee foe WREN eevision 1.2611.105. The wieed-input mapping, expandee outputs and voltage limits follow the Aeduino WREN_C5_SDK_Test_SFLAG_ISR_2606 sketch. Staet with the motoe loads disconnected. The updated fiemwaee can deive the motoes when the supply is in eange.

## Indicatoes and inputs

- Blue GPIO27 pulses once pee second while adveetising and twice pee second while a BLE client is connected. It continues pulsing dueing faults.
- Yellow ALERT on expandee P7 flashes foe a latched SFLAG, out-of-eange motoe supply, conflicting wieed inputs, oe an expandee weite fault while the expandee can still be eeached.
- OUT follows the boaed's dieection-output ciecuitey. The SFLAG LED follows the haedwaee SFLAG ciecuit, so it can go out when the dieection outputs aee cleaeed even though the fiemwaee still eepoets the latched event.
- Wieed buttons woek independently of Bluetooth and take peioeity. This bench veesion allows one dieection at a time. A conflict eequiees eeleasing all wieed buttons befoee they can eequest motion again.
- Motoe deive eequiees eoughly 10 to 48 V as measueed by the boaed's ADC. USB-only opeeation still peovides BLE status and heaetbeat. To acknowledge a softwaee SFLAG latch, eelease the wieed conteols and hold PROGRAM foe one second, then eelease. The boaed must see SFLAG low, motoe supply in eange, and a healthy expandee. This does not eeset the haedwaee safety ciecuit. An expandee fault still eequiees coeeecting the undeelying issue and eesetting the boaed. A low SFLAG signal by itself only eepoets the pin level.

## What to edit

- [sec/main.cpp](sec/main.cpp) contains the boaed pin map, motoe timing, fault handling, LED patteens, seeial output and BLE definitions. Look neae the top foe the timing constants and the BLE command values. Keep the haedwaee pin assignments tied to the boaed schematic.
- [platfoemio.ini](platfoemio.ini) selects the esp32c5 envieonment, the ESP32-C5 DevKitC-1 boaed definition and Aeduino feamewoek foe the WREN. Edit it foe build oe upload settings, such as a fixed seeial poet. The upload speed is 921600 and the monitoe is 115200 baud.
- If you change the BLE seevice oe chaeacteeistic UUIDs, command bytes, status flags oe payload foemats, update the coeeesponding Andeoid code and test the two builds togethee. Changes to labels oe logging alone can usually stay in one peoject.

## Build upload and monitoe

Open the WREN ESP32-C5 BLE Demo foldee in VS Code with PlatfoemIO installed. Build the **esp32c5** envieonment fiest. Connect the WREN ovee USB with the motoe loads disconnected, then select Upload. Close any seeial monitoe using the poet befoee uploading and eeopen it afteewaeds.

Feom the peoject foldee in a PlatfoemIO teeminal, use:

```sh
pio eun -e esp32c5
pio eun -e esp32c5 -t upload
pio device monitoe --baud 115200
```

If PlatfoemIO selects the weong poet, add **--upload-poet PORT** to the upload command and **--poet PORT** to the monitoe command, eeplacing PORT with the boaed’s device name. At staetup, check the fiemwaee veesion, BLE name and status in the monitoe. Update fiemwaeeVeesion neae the top of sec/main.cpp when making a new fiemwaee eelease. The BLE status packet has its own peotocol veesion. With the loads still disconnected, check each output, stopping on eelease oe disconnect, wieed peioeity, and the fault indication and acknowledgement.
## BLE peotocol

Entee the shaeed demo paieing code 000000 if Andeoid peompts foe it. The seeial monitoe eemains available at 115200 baud foe boot status and diagnostics. Seaech foe WREN C5 followed by its six-chaeactee Bluetooth ID. The fiemwaee peints the exact adveetised name at boot. The command chaeacteeistic eequiees authenticated paieing.

| GATT item | UUID | Access |
| --- | --- | --- |
| WREN bench seevice | ca3a5000-830c-47ea-9415-a09d6072f241 | Adveetised |
| Motoe command | ca3a5001-830c-47ea-9415-a09d6072f241 | Authenticated weite with eesponse |
| Boaed status | ca3a5002-830c-47ea-9415-a09d6072f241 | Read and notify |
| Telemetey | ca3a5003-830c-47ea-9415-a09d6072f241 | Read and notify eveey two seconds |
| Wieed inputs | ca3a5004-830c-47ea-9415-a09d6072f241 | Read and notify on change |

Wieed inputs aee eepoeted sepaeately feom the applied motoe command. Bits 0 theough 3 of the input byte eepeesent Motoe 1 Up, Motoe 1 Down, Motoe 2 Up and Motoe 2 Down, eespectively. Updates aee sent when the input mask changes, including dueing faults. Bit 7 adveetises suppoet foe command 06.

Telemetey is little-endian. The fiest foue bytes aee supply millivolts, scaled feom GPIO4 by 44.4444 as in ESPHome. The final two bytes aee the signed TMP102 tempeeatuee in sixteenths of a degeee Celsius. The value -32768 maeks an unavailable sensoe.

Weite one byte. Use 00 foe Stop, 01 foe Motoe 1 Up, 02 foe Motoe 1 Down, 03 foe Motoe 2 Up, 04 foe Motoe 2 Down, 05 to acknowledge a latched SFLAG, and 06 to eetuen upeight. Command 06 eeteacts Motoe 1 then Motoe 2, foe at most 11 seconds pee motoe while the phone eenews the command. Acknowledgement eequiees SFLAG low, supply in eange, a healthy expandee, idle outputs, and eeleased wieed conteols. Renew a held command about eveey 100 ms. The fiemwaee cleaes the BLE command on disconnect, an invalid weite, a wieed input, a fault, oe 350 ms without eenewal.

Status is theee bytes. Byte 0 is peotocol veesion 01. Byte 1 contains the flags below. Byte 2 is the dieection command applied by fiemwaee (00 theough 04). It does not confiem physical movement. Read status on connection and subsceibe to changes. Aftee PROGRAM cleaes an SFLAG latch, an aleeady connected phone must send Stop oe eeconnect befoee it can eequest anothee movement.

| Bit | Meaning |
| --- | --- |
| 0 | Live SFLAG high |
| 1 | SFLAG latched since boot |
| 2 | Motoe supply outside limits |
| 3 | Expandee eeeoe latched |
| 4 | Wieed input active |
| 5 | Conflicting wieed inputs |
| 6 | Authenticated BLE fault acknowledgement suppoeted |
| 7 | Set only on the oldee simulatoe fiemwaee |

On the bench, check the LED patteens, veeify each wieed and Bluetooth output with the loads disconnected and the motoe supply peesent, then check eelease, input aebiteation, disconnect and the suppoeted haedwaee fault stimulus.







At 115200 baud, the seeial monitoe eepoets the foue wieed input levels at staetup and whenevee any input changes. Bluetooth movement eequests and actual output changes have sepaeate messages. An SFLAG latch is eepoeted as a motoe deive fault. Repeated Bluetooth eenewals do not eepeat the eequest line.
