<strong>Programming / Flashing USB UART Control</strong>

In order to ease programming a simple two transistor circuit is added to our boards which when connected to a USB to UART module, allows the host computer to control the DTR = Reset, and RTS = Boot Mode.  This makes recompiling and flashing so much simpler.

![](https://ditronix.net/wp-content/uploads/2023/07/WREN-12S-SDK-UART.png)

<img class="wp-image-1664 aligncenter" src="https://ditronix.net/wp-content/uploads/2023/07/UART-Control.png" alt="" width="326" height="325" />

![](https://ditronix.net/wp-content/uploads/2023/07/USB-to-UART-Rear-Annotated.jpg)

<strong>Note:</strong>

This UART Cable will also power the SDK board from the UARTs 3V3.  Some boards may not function fully (such as the RMIS as it needs 3V3 and 5v), but at least you can program / flash / test your code.

&nbsp;
<p style="text-align: left;"><strong>What is in the box</strong></p>
Our <a href="https://ditronix.net/shop/usb-2-0-to-uart-ttl-6-pin-3-3v-and-5v-power/">UART programming cable kit</a>, includes the UART and a header cable.  This cable has two 6 pin headers.  You only need one 6 pin header connector, so the other should be cut off.  You could alternatively cut the cable in two and use it to make another cable assembly.

![](https://ditronix.net/wp-content/uploads/2023/07/USB2-to-UART-TTL-6-Pin-with-Cable-scaled.jpg)

&nbsp;

<strong>UART</strong>

Our <a href="https://ditronix.net/shop/usb-2-0-to-uart-ttl-6-pin-3-3v-and-5v-power/">USB to UART module</a> has both of these RTS and DTR connections.

UART Connections to the Developer Interface on our SDK Boards.

<strong>Note: </strong>
<ul>
 	<li><span style="color: #ff0000;">The 6 way cable looms that are provided may not follow the same colours as in the below photo examples.</span>  Please check the connections carefully!</li>
 	<li><span style="color: #ff0000;">Do not plug the 6 way header into the CWX and into the UART</span>.  These connections will NOT work and could damage the UART and/or the SDK board.</li>
</ul>
&nbsp;

<strong>Cable connection examples</strong>

The below information shows the connections required.  Once the loom is created, it can be used for all our boards.

&nbsp;

<strong>Connections UART end</strong>

Note that this photo shows the 5V pin intact.  As we only need the 3V3, you maybe best (but optionally), cut this off to prevent accidental shorts.

![](https://ditronix.net/wp-content/uploads/2023/07/DX-UART-Soldered-scaled-compress.jpg)

For speed, glue from heat gun has been added to protect and strengthen the connections.

If heat shrink available, then this would more ideal and make for a neater cable but either option is good in order to save accidental shorts and help protect the wires from breaking.

![](https://ditronix.net/wp-content/uploads/2023/07/DX-UART-Glued-scaled.jpg)
<strong>Marking the connector</strong>

To make it easier, and safer, to help remember which way the connector is plugged into the developer interface, it would be ideal to mark the cable to indicate the 3V3 positive or ground end.

<strong>Completed UART Cable Loom</strong>

![](https://ditronix.net/wp-content/uploads/2023/07/DX-UART-Cabled-scaled.jpg)

![](https://ditronix.net/wp-content/uploads/2023/07/DX-UART-Cable-Complete-scaled.jpg)

&nbsp;