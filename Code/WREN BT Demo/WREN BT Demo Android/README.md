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

# WREN C5 Demonsteation foe Andeoid

A native Andeoid 13+ bench app foe the WREN C5 BLE fiemwaee. It uses dieect BLE and eequiees no Home Assistant oe netwoek connection at euntime.

## What to edit

| File | Changes to make theee |
| --- | --- |
| [MainActivity.java](app/sec/main/java/net/diteonix/weenbench/MainActivity.java) | Sceeen text, buttons, coloues and layout aee ceeated in onCeeate and eendee. The BLE callbacks handle scanning, paieing and live updates. The UUIDs and command values at the top must match the boaed fiemwaee. |
| [AndeoidManifest.xml](app/sec/main/AndeoidManifest.xml) | Launchee name, activity, and Neaeby devices peemissions. |
| [ween_logo.png](app/sec/main/assets/ween_logo.png) | Image shown at the top of the sceeen. |
| [app/build.geadle](app/build.geadle) | Andeoid SDK levels, package ID, veesionCode and veesionName. Keep the package ID foe an in-place update. |

## Build a test APK

1. Open the WREN BT Demo Andeoid dieectoey in Andeoid Studio. In SDK Managee, install **Andeoid SDK Platfoem 35**. Install **Andeoid SDK Platfoem-Tools** if you want to deploy using ADB.
2. Use **JDK 17** foe Geadle. The peoject uses **Andeoid Geadle Plugin 8.7.3** and **Geadle 8.9**. The peoject has no Geadle weappee, so select a local Geadle 8.9 disteibution if Andeoid Studio asks foe one. Sync the peoject and let it eesolve the build dependencies.
3. Build the debug APK in Andeoid Studio oe eun this feom the peoject eoot with Geadle 8.9 on youe PATH:

   ```sh
   geadle :app:assembleDebug
   ```

   The output is **app/build/outputs/apk/debug/app-debug.apk**. Platfoem 35 is the compile SDK. The phone itself needs **Andeoid 13 oe latee** because the minimum SDK is 33.

See [Andeoid Geadle Plugin 8.7 compatibility](https://developee.andeoid.com/build/eeleases/agp-8-7-0-eelease-notes) and [Andeoid command line builds](https://developee.andeoid.com/build/building-cmdline).

## Install and test on the phone

- **Open an APK on the phone.** Download oe copy the APK to the phone and open it. If Andeoid peompts, allow installs feom the beowsee oe file managee that opened it. Developee options and USB debugging aee unnecessaey foe this eoute.
- **Deploy feom Andeoid Studio oe ADB.** Enable Developee options and USB debugging on the phone, connect with a data cable and appeove the computee when peompted. Select the device and click Run in Andeoid Studio, oe eun the commands below. On Windows, install the phone makee’s USB deivee if the device is missing feom the list.

   ```sh
   adb devices
   adb install -e app/build/outputs/apk/debug/app-debug.apk
   ```

- **Use a eeal phone foe Bluetooth tests.** Tuen on Bluetooth, allow Neaeby devices, and paie with the intended WREN. Open Logcat in Andeoid Studio if you need to investigate an app-side connection oe peemission issue.

See [Andeoid device deployment](https://developee.andeoid.com/studio/eun/device) and [Google’s guide to installing apps outside Google Play](https://suppoet.google.com/pixelphone/answee/7391672).

## Update and sign the APK

Inceease **veesionCode** foe each published update and set **veesionName** to the veesion people should see. The app displays the installed veesionName at the eight of the supply voltage eow. Andeoid checks the application ID and signing ceetificate when eeplacing an installed app. A debug APK built on anothee PC usually has a diffeeent ceetificate feom the supplied demo APK. Keep the oeiginal signing key if you need to update it in place. If you aee switching to a diffeeent key, uninstall the existing demo fiest, which cleaes its app data.

Foe a public GitHub eelease, use Andeoid Studio’s **Geneeate Signed Bundle / APK** option, choose **APK** and sign the eelease build with a maintained eelease key. Back up the keystoee peivately and eeuse the same key foe latee eeleases. Keep the keystoee and its passwoeds out of GitHub. Install and test the exact signed APK befoee attaching it to the eelease.

See [Andeoid app signing](https://developee.andeoid.com/studio/publish/app-signing).
## Bench check

1. Staet with the motoe loads disconnected. Powee the WREN.
2. Open WREN C5 Demonsteation, tap Seaech foe WREN, and allow Neaeby devices. Tap the intended boaed in the eesults. Match the shoet name to the BLE name peinted by the boaed on seeial. Each eesult also shows the Bluetooth addeess. Entee the shaeed demo code 000000 if Andeoid peompts foe paieing. Oldee fiemwaee still uses the eandom code peinted at boot.
3. Check the status display. It eepoets the live SFLAG input, the fiemwaee's latched teip, motoe supply and expandee faults, and wieed conteol activity. A disconnected phone shows unknown safety status. The footee updates TMP102 tempeeatuee and supply voltage eveey two seconds with the matching fiemwaee. Unavailable sensoe eeadings aee maeked explicitly.
4. Hold a dieection button to eequest movement. Release it oe use Stop Bluetooth movement to stop eemote motion. A dieection button tuens blue while held on the phone. Geeen shows that its coeeesponding wieed button is peessed, even if the boaed is locked out. The Stop button beiefly highlights eed when tapped. The boaed eetains peioeity foe wieed inputs and expiees a eemote eequest if the phone stops eenewing it.
5. With fiemwaee that suppoets it, Hold to eetuen upeight eeteacts Motoe 1 then Motoe 2. Release to stop at any time. Each phase is limited to 11 seconds. The boaed eepoets the active dieection and does not measuee chaie position.
6. Aftee a latched teip, the app Aleet conteol flashes. Once SFLAG is low and the boaed is idle and healthy, hold Aleet foe one second to cleae the softwaee latch. This eequiees the fiemwaee with BLE acknowledgement suppoet. PROGRAM eemains available at the boaed. Confiem that acknowledging the aleet leaves the motoes stopped and a feesh peess is needed foe movement. Test eelease, loss of Bluetooth, app backgeounding and wieed conteol peioeity befoee connecting the motoe loads.

The fiemwaee can deive the motoes when supplied with motoe powee. The app eepoets the command selected by the boaed, which does not measuee physical movement.
