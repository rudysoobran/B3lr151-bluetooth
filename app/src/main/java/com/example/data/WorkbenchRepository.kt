package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.workbenchDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "b3lr151_workbench_prefs")

class WorkbenchRepository(private val context: Context) {

  private object PrefKeys {
    val CHECKED_BOM_IDS = stringSetPreferencesKey("checked_bom_ids")
    val COMPLETED_STEP_IDS = stringSetPreferencesKey("completed_step_ids")
    val SMOKE_TEST_PASSED = booleanPreferencesKey("smoke_test_passed")
  }

  val checkedBomIdsFlow: Flow<Set<String>> =
    context.workbenchDataStore.data.map { prefs -> prefs[PrefKeys.CHECKED_BOM_IDS] ?: emptySet() }

  val completedStepIdsFlow: Flow<Set<String>> =
    context.workbenchDataStore.data.map { prefs -> prefs[PrefKeys.COMPLETED_STEP_IDS] ?: emptySet() }

  val smokeTestPassedFlow: Flow<Boolean> =
    context.workbenchDataStore.data.map { prefs -> prefs[PrefKeys.SMOKE_TEST_PASSED] ?: false }

  suspend fun toggleBomItem(itemId: String) {
    context.workbenchDataStore.edit { prefs ->
      val current = prefs[PrefKeys.CHECKED_BOM_IDS] ?: emptySet()
      prefs[PrefKeys.CHECKED_BOM_IDS] =
        if (itemId in current) current - itemId else current + itemId
    }
  }

  suspend fun toggleStepCompleted(stepId: String) {
    context.workbenchDataStore.edit { prefs ->
      val current = prefs[PrefKeys.COMPLETED_STEP_IDS] ?: emptySet()
      prefs[PrefKeys.COMPLETED_STEP_IDS] =
        if (stepId in current) current - stepId else current + stepId
    }
  }

  suspend fun setSmokeTestPassed(passed: Boolean) {
    context.workbenchDataStore.edit { prefs -> prefs[PrefKeys.SMOKE_TEST_PASSED] = passed }
  }

  suspend fun resetBuildProgress() {
    context.workbenchDataStore.edit { prefs ->
      prefs[PrefKeys.CHECKED_BOM_IDS] = emptySet()
      prefs[PrefKeys.COMPLETED_STEP_IDS] = emptySet()
      prefs[PrefKeys.SMOKE_TEST_PASSED] = false
    }
  }

  val schematicComponents: List<SchematicComponentSpec> =
    listOf(
      SchematicComponentSpec(
        id = ComponentId.POWER_IN,
        title = "5V DC Power Input & Protection",
        partNumber = "USB-C 5V Breakout + 1A Polyfuse (F1) + 1N5819",
        layer = SchematicLayer.POWER,
        voltageRating = "5.0V DC Input (min 1.5A–2.0A recommended)",
        summary =
          "Powers the two wired USB-A downstream ports (keyboard + mouse), the SL2.1A hub IC, the RP2040 host MCU, and the dedicated 3.3V LDO for the B3LR151.",
        pinConnections =
          listOf(
            "USB-C VBUS (+5V) -> F1 (1A Polyfuse) -> 5V_BUS rail",
            "5V_BUS -> C_BULK (470 uF 10V) + 100 nF to GND (anti-brownout)",
            "5V_BUS -> D1 (1N5819 Anode) -> RP2040 Pin 39 VSYS (Cathode)",
            "USB-C CC1 & CC2 -> Separate 5.1 kohm resistors to GND (for USB-C PD chargers)",
            "USB-C GND -> Common Star Ground Plane",
          ),
        engineeringNote =
          "Backlit mechanical keyboards can surge 350–500 mA on plug-in. Always add the 470 uF bulk capacitor on 5V_BUS so plugging in the keyboard never resets the B3LR151.",
      ),
      SchematicComponentSpec(
        id = ComponentId.USB_KEYBOARD_PORT,
        title = "Female USB-A Port #1 (Keyboard)",
        partNumber = "J1: USB 2.0 Type-A Female Receptacle",
        layer = SchematicLayer.PERIPHERALS,
        voltageRating = "5.0V Downstream Host Port (up to 500 mA)",
        summary =
          "Standard female USB Type-A socket where your wired USB keyboard plugs in. Supplies 5V VBUS and routes D+/D- to SL2.1A Downstream Port 1.",
        pinConnections =
          listOf(
            "J1 Pin 1 (VBUS) <- 5V_BUS + local C5 (100 uF) & C6 (100 nF) to GND",
            "J1 Pin 2 (D-) <-> R1 (22 ohm) <-> SL2.1A Pin 7 (DM1)",
            "J1 Pin 3 (D+) <-> R2 (22 ohm) <-> SL2.1A Pin 8 (DP1)",
            "J1 Pin 4 (GND) -> Common GND",
            "J1 Metal Shield Tabs -> Common GND",
          ),
        engineeringNote =
          "Place C5 (100 uF) within 10 mm of J1 Pin 1 and Pin 4 to absorb hot-plug current inrush when connecting or disconnecting the keyboard.",
      ),
      SchematicComponentSpec(
        id = ComponentId.USB_MOUSE_PORT,
        title = "Female USB-A Port #2 (Mouse)",
        partNumber = "J2: USB 2.0 Type-A Female Receptacle",
        layer = SchematicLayer.PERIPHERALS,
        voltageRating = "5.0V Downstream Host Port (up to 500 mA)",
        summary =
          "Second female USB Type-A socket for your wired optical/gaming mouse. Supplies 5V VBUS and routes D+/D- to SL2.1A Downstream Port 2.",
        pinConnections =
          listOf(
            "J2 Pin 1 (VBUS) <- 5V_BUS + local C7 (100 uF) & C8 (100 nF) to GND",
            "J2 Pin 2 (D-) <-> R3 (22 ohm) <-> SL2.1A Pin 5 (DM2)",
            "J2 Pin 3 (D+) <-> R4 (22 ohm) <-> SL2.1A Pin 6 (DP2)",
            "J2 Pin 4 (GND) -> Common GND",
            "J2 Metal Shield Tabs -> Common GND",
          ),
        engineeringNote =
          "Even though SL2.1A Ports 1 & 2 handle Low-Speed (1.5 Mbps) and Full-Speed (12 Mbps) HID mice identically, keep each D+/D- pair twisted tightly together.",
      ),
      SchematicComponentSpec(
        id = ComponentId.USB_HUB_IC,
        title = "SL2.1A Dual-Port USB 2.0 Hub IC",
        partNumber = "CoreChips SL2.1A (SOP-16) + 12.000 MHz Crystal",
        layer = SchematicLayer.PERIPHERALS,
        voltageRating = "5.0V Input (VDD5) | Internal 3.3V & 1.8V LDOs",
        summary =
          "Combines the two female USB-A peripheral ports (Keyboard + Mouse) onto a single upstream USB bus connected to the RP2040 PIO-USB Host.",
        pinConnections =
          listOf(
            "Pin 11 (VDD5) <- 5V_BUS + 10 uF + 100 nF to GND",
            "Pin 12 (GND) -> Common GND",
            "Pin 13 (VDD33) -> 1 uF + 100 nF bypass cap to GND (OUTPUT ONLY!)",
            "Pin 14 (VDD18) -> 1 uF + 100 nF bypass cap to GND (OUTPUT ONLY!)",
            "Pin 15 (XOUT) & Pin 16 (XIN) <-> 12.000 MHz Crystal (Y1)",
            "Pin 9 (UDM) <-> R5 (22 ohm) <-> RP2040 GPIO13 (PIO-USB D-)",
            "Pin 10 (UDP) <-> R6 (22 ohm) <-> RP2040 GPIO12 (PIO-USB D+)",
            "Pins 7/8 (DM1/DP1) -> Keyboard J1 | Pins 5/6 (DM2/DP2) -> Mouse J2",
            "Pins 1–4 (DM4/DP4, DM3/DP3) -> Leave unconnected (NC)",
          ),
        engineeringNote =
          "NEVER inject external 3.3V into SL2.1A Pin 13 (VDD33) or Pin 14 (VDD18)—they are internal regulator outputs that only need decoupling caps to GND.",
      ),
      SchematicComponentSpec(
        id = ComponentId.HOST_MCU,
        title = "RP2040 USB-Host-to-BT Bridge MCU",
        partNumber = "Raspberry Pi Pico (RP2040) — TinyUSB + BTstack",
        layer = SchematicLayer.B3LR151_LINK,
        voltageRating = "VSYS: 4.5V–5.0V (via D1) | GPIO Logic: 3.3V",
        summary =
          "Acts as the required USB Host brain: reads HID reports from Keyboard & Mouse via PIO-USB + SL2.1A, translates them in BTstack, and drives the B3LR151 over native USB HCI.",
        pinConnections =
          listOf(
            "Pin 39 (VSYS) <- Cathode of D1 (1N5819 from 5V_BUS)",
            "Pins 38, 33, 28, 23, 18, 13, 8, 3 -> Common GND",
            "Pin 16 (GPIO12) -> PIO-USB D+ (w/ R7 15 kohm pull-down to GND) -> SL2.1A UDP",
            "Pin 17 (GPIO13) -> PIO-USB D- (w/ R8 15 kohm pull-down to GND) -> SL2.1A UDM",
            "TP3 (Native USB_DP) <-> R9 (22 ohm) <-> B3LR151 USB_DP",
            "TP2 (Native USB_DM) <-> R10 (22 ohm) <-> B3LR151 USB_DM",
            "Pin 19 (GPIO14) -> SW1 Pair Button to GND | Pin 20 (GPIO15) -> 330 ohm -> Blue LED",
            "Pin 21 (GPIO16) -> Optional B3LR151 BT_EN reset control (or 10k pull-up to 3.3V)",
          ),
        engineeringNote =
          "Using Pico's underside test pads TP2 (DM) and TP3 (DP) keeps the micro-USB connector free for flashing firmware, while D1 (1N5819) prevents 5V backfeeding into your PC during flashing.",
      ),
      SchematicComponentSpec(
        id = ComponentId.LDO_REGULATOR,
        title = "Dedicated 3.3V LDO for B3LR151",
        partNumber = "AMS1117-3.3 (SOT-223 or Breakout)",
        layer = SchematicLayer.POWER,
        voltageRating = "IN: 5.0V_BUS | OUT: 3.30V (up to 800 mA)",
        summary =
          "Provides an isolated, low-ripple 3.3V supply exclusively for the B3LR151 RF transceiver so Pico digital switching noise and keyboard surges never glitch Bluetooth TX.",
        pinConnections =
          listOf(
            "Pin 3 (VIN) <- 5V_BUS + C1 (10 uF) + C2 (100 nF) to GND",
            "Pin 1 (GND) -> Common GND",
            "Pin 2 / Center Tab (VOUT) -> 3V3_BT rail + C3 (10 uF) + C4 (100 nF) to GND",
            "3V3_BT -> R12 (1 kohm) -> Power LED (+) -> GND",
          ),
        engineeringNote =
          "Do NOT power the B3LR151 from the Pico's onboard 3V3(OUT) pin (Pin 36)—the Pico's tiny regulator lacks headroom for simultaneous PIO-USB + 300 mA Bluetooth TX bursts.",
      ),
      SchematicComponentSpec(
        id = ComponentId.B3LR151_MODULE,
        title = "B3LR151 Bluetooth 5.0 Radio Module",
        partNumber = "Gaoshengda B3LR151 (FCC ID: 2AC23-B3L / RTL8761)",
        layer = SchematicLayer.B3LR151_LINK,
        voltageRating = "VCC: 3.3V +/- 10% ONLY (< 300 mA peak)",
        summary =
          "Receives Bluetooth HCI commands from the RP2040 over USB 2.0 and transmits standard BLE/Classic HID Keyboard + Mouse packets wirelessly to your PC.",
        pinConnections =
          listOf(
            "VCC (3.3V) <- 3V3_BT from AMS1117-3.3 VOUT (+ 10 uF & 100 nF right at pad)",
            "GND -> Common Star GND (bonded to metal RF shield)",
            "USB_DM (D-) <-> R10 (22 ohm) <-> RP2040 TP2 (Native USB_DM)",
            "USB_DP (D+) <-> R9 (22 ohm) <-> RP2040 TP3 (Native USB_DP)",
            "BT_EN / REG_ON (if 6-pin) <- 3V3_BT via R13 (10 kohm) pull-up (or GPIO16)",
            "WAKE / STATUS (if 6-pin) -> Leave unconnected (NC)",
          ),
        engineeringNote =
          "Keep the gold 2.4 GHz PCB meander antenna at least 15 mm clear of the Pico, SL2.1A crystal, and metal USB-A shells.",
      ),
    )

  val detailedWireList: List<DetailedWireConnection> =
    listOf(
      DetailedWireConnection(
        netName = "B3LR151_VCC_3V3",
        fromPoint = "AMS1117-3.3 Pin 2 / Tab (VOUT)",
        inlinePart = "C3 (10 uF) + C4 (100 nF) to GND",
        toPoint = "B3LR151 VCC (3.3V) Pad",
        wireSpec = "24–26 AWG Amber Wire (< 25 mm)",
        signalRole = "Regulated 3.30V RF power (< 300 mA TX bursts)",
        isB3lr151Critical = true,
      ),
      DetailedWireConnection(
        netName = "B3LR151_GND",
        fromPoint = "Star GND Bus (AMS1117 Pin 1 + Pico TP1/Pin 38)",
        inlinePart = "Direct low-impedance bond",
        toPoint = "B3LR151 GND Pad (Shield Reference)",
        wireSpec = "24–26 AWG Black Wire (< 25 mm)",
        signalRole = "DC return & RF ground plane",
        isB3lr151Critical = true,
      ),
      DetailedWireConnection(
        netName = "B3LR151_USB_DM",
        fromPoint = "RP2040 Pico TP2 (Native USB_DM)",
        inlinePart = "R10 (22 ohm series damping)",
        toPoint = "B3LR151 USB_DM (D-) Pad",
        wireSpec = "28–30 AWG White Wire (twisted w/ DP, < 35 mm)",
        signalRole = "12 Mbps USB HCI Data Negative (3.3V swing)",
        isB3lr151Critical = true,
      ),
      DetailedWireConnection(
        netName = "B3LR151_USB_DP",
        fromPoint = "RP2040 Pico TP3 (Native USB_DP)",
        inlinePart = "R9 (22 ohm series damping)",
        toPoint = "B3LR151 USB_DP (D+) Pad",
        wireSpec = "28–30 AWG Green Wire (twisted w/ DM, < 35 mm)",
        signalRole = "12 Mbps USB HCI Data Positive (3.3V swing)",
        isB3lr151Critical = true,
      ),
      DetailedWireConnection(
        netName = "B3LR151_BT_EN",
        fromPoint = "3V3_BT Rail (or Pico GPIO16 Pin 21)",
        inlinePart = "R13 (10 kohm Pull-Up Resistor)",
        toPoint = "B3LR151 BT_EN / REG_ON Pad (6-pin OEM)",
        wireSpec = "28–30 AWG Blue Wire",
        signalRole = "Enables internal Realtek radio power domain",
        isB3lr151Critical = true,
      ),
      DetailedWireConnection(
        netName = "PIO_HOST_DP",
        fromPoint = "RP2040 Pin 16 (GPIO12) + R7 (15k to GND)",
        inlinePart = "R6 (22 ohm series)",
        toPoint = "SL2.1A Pin 10 (UDP Upstream D+)",
        wireSpec = "28–30 AWG Green Wire (twisted w/ DM, < 35 mm)",
        signalRole = "PIO-USB Host D+ to USB Hub IC",
      ),
      DetailedWireConnection(
        netName = "PIO_HOST_DM",
        fromPoint = "RP2040 Pin 17 (GPIO13) + R8 (15k to GND)",
        inlinePart = "R5 (22 ohm series)",
        toPoint = "SL2.1A Pin 9 (UDM Upstream D-)",
        wireSpec = "28–30 AWG White Wire (twisted w/ DP, < 35 mm)",
        signalRole = "PIO-USB Host D- to USB Hub IC",
      ),
      DetailedWireConnection(
        netName = "KB_USB1_PORT",
        fromPoint = "SL2.1A Pin 8 (DP1) / Pin 7 (DM1)",
        inlinePart = "R2 (22 ohm on DP1) / R1 (22 ohm on DM1)",
        toPoint = "Female USB-A #1 (J1): Pin 3 (D+) / Pin 2 (D-)",
        wireSpec = "28 AWG Twisted Pair + 22 AWG 5V/GND (100 uF at J1)",
        signalRole = "Wired Keyboard USB HID Downstream Port 1",
      ),
      DetailedWireConnection(
        netName = "MOUSE_USB2_PORT",
        fromPoint = "SL2.1A Pin 6 (DP2) / Pin 5 (DM2)",
        inlinePart = "R4 (22 ohm on DP2) / R3 (22 ohm on DM2)",
        toPoint = "Female USB-A #2 (J2): Pin 3 (D+) / Pin 2 (D-)",
        wireSpec = "28 AWG Twisted Pair + 22 AWG 5V/GND (100 uF at J2)",
        signalRole = "Wired Mouse USB HID Downstream Port 2",
      ),
      DetailedWireConnection(
        netName = "PWR_5V_INPUT",
        fromPoint = "USB-C 5V Power Jack VBUS",
        inlinePart = "F1 (1A Polyfuse) + 470 uF Bulk Cap",
        toPoint = "J1/J2 Pin 1, SL2.1A Pin 11, AMS1117 VIN, D1->VSYS",
        wireSpec = "22 AWG Red Wire (handles up to 1A total load)",
        signalRole = "Main 5V power distribution bus",
      ),
    )

  val modulePins: List<ModulePinSpec> =
    listOf(
      ModulePinSpec(
        pinLabel = "VCC (3.3V)",
        function = "Main DC Power Supply",
        targetConnection = "Dedicated AMS1117-3.3 VOUT + 10 uF + 100 nF caps",
        voltage = "3.3V DC (Max 3.6V)",
        wireColorHint = "Amber / Orange (NEVER 5V_BUS or Pico VSYS!)",
        multimeterClue = "Routes to largest SMD decoupling capacitors near the metal RF shield.",
        isCriticalWarning = true,
      ),
      ModulePinSpec(
        pinLabel = "GND",
        function = "Ground & RF Shield Return",
        targetConnection = "Common Star GND (LDO Pin 1 + Pico GND + J1/J2 Pin 4)",
        voltage = "0.0V Reference",
        wireColorHint = "Black / Slate",
        multimeterClue = "0.0–0.3 ohm continuity directly to the metal RF shield can.",
      ),
      ModulePinSpec(
        pinLabel = "USB_DM (D-)",
        function = "USB 2.0 Differential Negative",
        targetConnection = "RP2040 Pico TP2 (USB_DM) via 22 ohm R10",
        voltage = "0–3.3V differential",
        wireColorHint = "White (twisted tightly with Green D+)",
        multimeterClue = "Diode mode (~0.55–0.75V to GND); ~15–50 kohm to GND on unpowered chip.",
      ),
      ModulePinSpec(
        pinLabel = "USB_DP (D+)",
        function = "USB 2.0 Differential Positive",
        targetConnection = "RP2040 Pico TP3 (USB_DP) via 22 ohm R9",
        voltage = "0–3.3V differential",
        wireColorHint = "Green (twisted tightly with White D-)",
        multimeterClue = "Matches D- diode drop (~0.55–0.75V to GND); adjacent trace to DM.",
      ),
      ModulePinSpec(
        pinLabel = "BT_EN / REG_ON",
        function = "Radio Enable (6-pin OEM variant)",
        targetConnection = "3.3V_BT via 10 kohm R13 pull-up (or Pico GPIO16)",
        voltage = "3.3V Logic High",
        wireColorHint = "Blue / Yellow",
        multimeterClue = "High impedance (>100 kohm) or weak pull-down to GND; not shorted to shield.",
      ),
      ModulePinSpec(
        pinLabel = "WAKE / STATUS",
        function = "Host Wakeup (optional OEM pin)",
        targetConnection = "Leave unconnected (NC)",
        voltage = "3.3V I/O",
        wireColorHint = "Purple / Gray",
        multimeterClue = "Auxiliary pin on 6-pin TV harnesses; unused in USB HCI bridge mode.",
      ),
    )

  val explanationBlocks: List<CircuitExplanationBlock> =
    listOf(
      CircuitExplanationBlock(
        id = "why_mcu_bridge",
        badge = "STAGE 1 • WHY AN MCU + HUB?",
        title = "Why Wired Peripherals Cannot Wire Passively to B3LR151",
        subtitle = "Both your Keyboard/Mouse AND the B3LR151 are USB Devices.",
        keyFacts =
          listOf(
            "Wired Keyboard & Mouse = USB HID Devices",
            "B3LR151 Module = USB HCI Bluetooth Device",
            "RP2040 + SL2.1A = Dual-Bus USB Host & BLE HID Translator",
          ),
        detailParagraphs =
          listOf(
            "In USB architecture, a passive wire splice between two female USB-A receptacles and the B3LR151 cannot communicate because USB is strictly host-centric. Neither a wired keyboard nor the B3LR151 can initiate USB enumeration or convert HID scancodes into Bluetooth wireless packets on its own.",
            "Adding a low-cost RP2040 (Raspberry Pi Pico) + SL2.1A 4-port USB Hub IC solves this cleanly: the RP2040 uses PIO-USB + SL2.1A as a USB Host for your two female USB-A ports, parses keyboard/mouse HID reports via TinyUSB, and sends them out as standard Bluetooth HID (BLE HOGP) packets through the B3LR151 on its native USB port!",
          ),
        warningTip =
          "Firmware stack: TinyUSB Host (with pico-pio-usb) reads J1/J2 HID reports while BTstack drives the B3LR151 over native USB HCI.",
      ),
      CircuitExplanationBlock(
        id = "dual_usb_ports",
        badge = "STAGE 2 • 2x FEMALE USB-A + SL2.1A",
        title = "How the Two Female USB-A Ports Share One Host Bus",
        subtitle = "SL2.1A multiplexes Keyboard (Port 1) and Mouse (Port 2) at up to 12/480 Mbps.",
        keyFacts =
          listOf(
            "J1 (Keyboard) -> SL2.1A DM1/DP1 (Pins 7 & 8) w/ 22 ohm",
            "J2 (Mouse) -> SL2.1A DM2/DP2 (Pins 5 & 6) w/ 22 ohm",
            "15 kohm Pull-Downs on RP2040 GPIO12/GPIO13 for Host Idle",
          ),
        detailParagraphs =
          listOf(
            "The SL2.1A is an inexpensive SOP-16 USB 2.0 hub controller that gives you dedicated downstream ports with internal 15 kohm host pull-downs and per-port framing. A 12.000 MHz crystal across Pins 15 & 16 locks its internal PLL, while 1 uF caps on Pins 13 (VDD33) and 14 (VDD18) stabilize its internal regulators.",
            "Each female USB-A connector gets its own 100 uF + 100 nF capacitors right across Pin 1 (+5V) and Pin 4 (GND). When you plug in a mouse or backlit keyboard live, these local caps supply the instantaneous charging surge so the 5V rail never sags.",
          ),
      ),
      CircuitExplanationBlock(
        id = "b3lr151_native_link",
        badge = "STAGE 3 • B3LR151 DEDICATED LINK",
        title = "Wiring the B3LR151 to Pico TP2/TP3 & Dedicated 3.3V LDO",
        subtitle = "Isolated 3.3V power + direct native USB differential pair.",
        keyFacts =
          listOf(
            "Pico TP3 (USB_DP) --[22 ohm R9]--> B3LR151 USB_DP",
            "Pico TP2 (USB_DM) --[22 ohm R10]--> B3LR151 USB_DM",
            "Dedicated AMS1117-3.3 -> B3LR151 VCC (Never Pico 3V3 Pin 36!)",
          ),
        detailParagraphs =
          listOf(
            "Wiring the B3LR151 to the RP2040's native USB pads (TP2 = DM, TP3 = DP on the underside of the Pico) reserves full hardware USB reliability for Bluetooth HCI firmware upload and low-latency HID transmission, while leaving the Micro-USB port available for flashing.",
            "Because the B3LR151 draws sharp 250–300 mA RF transmission spikes, power it from its own AMS1117-3.3 LDO with 10 uF + 100 nF decoupling capacitors soldered right next to the module pads. Put Schottky diode D1 (1N5819) between 5V_BUS and Pico VSYS so 5V never backfeeds into your PC when updating firmware.",
          ),
        warningTip =
          "Always verify 3.30V on AMS1117 VOUT with a multimeter before soldering the B3LR151 VCC wire!",
      ),
      CircuitExplanationBlock(
        id = "rf_layout",
        badge = "STAGE 4 • RF & ANTI-INTERFERENCE",
        title = "Preventing 12 MHz Clock & USB Noise from Killing Range",
        subtitle = "Keep the B3LR151 meander antenna physically separated from digital buses.",
        keyFacts =
          listOf(
            "Antenna Keep-Out: 15 mm clear around B3LR151 gold trace",
            "Twisted Pairs: Keep D+/D- lengths matched & < 35 mm",
            "Enclosure: Plastic / ABS only (shielding blocks 2.4 GHz)",
          ),
        detailParagraphs =
          listOf(
            "Your circuit now combines a 12 MHz hub crystal, two 5V peripheral cables, and a 2.4 GHz Bluetooth radio. Route the USB-A cables and SL2.1A crystal on one side of your perfboard, and orient the B3LR151 at the opposite edge with its gold meander PCB antenna pointing outward into free air.",
            "Keep the B3LR151 metal RF shield bonded directly to your Star GND node so it shields the Realtek transceiver IC from switching noise.",
          ),
      ),
    )

  val multimeterClues: List<MultimeterClueOption> =
    listOf(
      MultimeterClueOption(
        id = "clue_gnd",
        observationTitle = "0.0 - 0.5 ohm continuity to metal RF shield",
        probeSetup = "Continuity mode: Black probe on B3LR151 metal RF shield, Red probe on pin.",
        likelyPin = "GND (Ground)",
        verificationSteps =
          "Confirm 0 ohm continuity to the ground side of the large SMD capacitors. Wire this pin directly to your Star GND bus.",
        confidenceNote = "High certainty — RF shield cans are always bonded to PCB ground.",
      ),
      MultimeterClueOption(
        id = "clue_vcc",
        observationTitle = "Connects to largest decoupling capacitors (not shield)",
        probeSetup = "Continuity to SMD caps; Diode mode (Red on GND, Black on pin) reads ~0.40–0.65V.",
        likelyPin = "VCC (3.3V Power Input)",
        verificationSteps =
          "Wire ONLY to AMS1117-3.3 VOUT (3.30V). Never connect to 5V_BUS or J1/J2 VBUS!",
        confidenceNote = "Confirm visually before applying 3.3V power.",
      ),
      MultimeterClueOption(
        id = "clue_data",
        observationTitle = "Adjacent pair with matching ~0.55-0.75V diode drop to GND",
        probeSetup = "Diode mode: Red probe on GND (shield), Black probe on each candidate pin.",
        likelyPin = "USB_DP (D+) and USB_DM (D-)",
        verificationSteps =
          "Connect via 22 ohm resistors R9/R10 to RP2040 TP3 (DP) and TP2 (DM). If TinyUSB fails to enumerate the B3LR151, simply swap DP and DM!",
        confidenceNote = "Swapping D+ and D- temporarily at 3.3V is completely safe.",
      ),
      MultimeterClueOption(
        id = "clue_en",
        observationTitle = "Open / High impedance (>100 kohm) or weak pull-down",
        probeSetup = "Resistance mode between pin and GND reads high k-ohms or OL.",
        likelyPin = "BT_EN / REG_ON or WAKE (6-pin OEM harness)",
        verificationSteps =
          "Connect via a 10 kohm resistor (R13) to 3V3_BT or Pico GPIO16 so the B3LR151 radio powers up cleanly.",
        confidenceNote = "10 kohm series resistance prevents damage if the pin turns out to be an output.",
      ),
    )

  val bomItems: List<BomItem> =
    listOf(
      BomItem(
        id = "bom_b3lr151",
        name = "B3LR151 Bluetooth 5.0 Module",
        spec = "Gaoshengda B3LR151 (3.3V USB 2.0, RTL8761 family)",
        quantity = "1x",
        category = BomCategory.COMPONENTS,
        purpose = "Wireless 2.4 GHz Bluetooth 5.0 transceiver transmitting HID reports to PC.",
        substituteTip = "Clean any TV factory hot-glue off pins gently with isopropyl alcohol.",
        isCritical = true,
      ),
      BomItem(
        id = "bom_pico",
        name = "Raspberry Pi Pico (RP2040)",
        spec = "RP2040 board w/ accessible TP2 (DM) & TP3 (DP) pads",
        quantity = "1x",
        category = BomCategory.COMPONENTS,
        purpose = "USB Host controller & HID-to-Bluetooth bridge running TinyUSB + BTstack.",
        substituteTip = "Any RP2040 board exposing USB D+/D- pads and 2 free GPIOs works.",
        isCritical = true,
      ),
      BomItem(
        id = "bom_sl21a",
        name = "SL2.1A USB 2.0 4-Port Hub IC + 12 MHz Crystal",
        spec = "CoreChips SL2.1A (SOP-16) + 12.000 MHz HC-49S/SMD crystal",
        quantity = "1x pair",
        category = BomCategory.COMPONENTS,
        purpose = "Expands RP2040 PIO-USB into 2 independent downstream USB ports.",
        substituteTip = "A mini pre-assembled SL2.1A / FE1.1s 4-port USB hub PCB also works directly!",
        isCritical = true,
      ),
      BomItem(
        id = "bom_usb_f",
        name = "Female USB Type-A Receptacles (J1 & J2)",
        spec = "USB 2.0 Type-A Female 4-pin PCB/Panel-mount sockets",
        quantity = "2x",
        category = BomCategory.COMPONENTS,
        purpose = "J1 connects your wired keyboard; J2 connects your wired mouse.",
        substituteTip = "Use through-hole PCB sockets with sturdy side shield tabs for mechanical strength.",
        isCritical = true,
      ),
      BomItem(
        id = "bom_usbc_pwr",
        name = "5V Power Input Breakout (USB-C)",
        spec = "USB-C 6-pin Power Breakout (w/ 5.1 kohm CC1/CC2 pull-downs)",
        quantity = "1x",
        category = BomCategory.COMPONENTS,
        purpose = "Accepts 5V 2A power from a wall charger or power bank to run hub + peripherals.",
        substituteTip = "Barrel jack (5V regulated) or LiPo + 5V boost converter works for wireless battery use.",
      ),
      BomItem(
        id = "bom_ldo",
        name = "AMS1117-3.3 LDO Voltage Regulator",
        spec = "AMS1117-3.3 (SOT-223 or mini 3.3V regulator board)",
        quantity = "1x",
        category = BomCategory.COMPONENTS,
        purpose = "Provides dedicated, clean 3.30V supply exclusively for B3LR151.",
        substituteTip = "XC6206P332MR or MIC5219-3.3 are valid low-noise alternatives.",
        isCritical = true,
      ),
      BomItem(
        id = "bom_protect",
        name = "1A Polyfuse (F1) + 1N5819 Schottky Diode (D1)",
        spec = "1.0A Resettable PTC Fuse + 1N5819 1A Schottky Diode",
        quantity = "1x each",
        category = BomCategory.COMPONENTS,
        purpose = "F1 guards against shorted keyboard/mouse cables; D1 prevents 5V backfeed on Pico USB.",
        substituteTip = "SS14 SMD Schottky diode is equivalent to 1N5819.",
      ),
      BomItem(
        id = "bom_ui",
        name = "Tactile Pair Button (SW1) & Status LEDs",
        spec = "1x 6x6mm momentary switch + 1x Green LED + 1x Blue LED",
        quantity = "1x set",
        category = BomCategory.COMPONENTS,
        purpose = "Triggers Bluetooth pairing mode (GPIO14) and displays 3.3V power + BT status (GPIO15).",
        substituteTip = "Optional, but makes pairing with your PC effortless.",
      ),
      BomItem(
        id = "bom_resistors",
        name = "Resistors: 22 ohm, 330 ohm, 1k, 5.1k, 10k, 15k",
        spec = "6x 22 ohm (R1–R6/R9/R10=8x), 1x 330 ohm, 1x 1k, 2x 5.1k, 1x 10k, 2x 15k",
        quantity = "15x total",
        category = BomCategory.PASSIVES,
        purpose = "22R USB damping, 15k host pull-downs, 10k BT_EN pull-up, 5.1k USB-C CC, LED limits.",
        substituteTip = "Keep 8x 22 ohm resistors on hand (2 per USB pair: J1, J2, Hub UDM/UDP, B3LR151).",
      ),
      BomItem(
        id = "bom_caps",
        name = "Capacitors: 470 uF, 100 uF, 10 uF, 1 uF, 100 nF",
        spec = "1x 470 uF, 2x 100 uF, 3x 10 uF, 2x 1 uF, 7x 100 nF ceramic",
        quantity = "15x total",
        category = BomCategory.PASSIVES,
        purpose = "Bulk 5V anti-brownout, hot-plug caps at J1/J2, LDO & SL2.1A VDD33/VDD18 bypass.",
        substituteTip = "All electrolytic caps should be rated 10V or 16V.",
      ),
      BomItem(
        id = "tool_board",
        name = "5x7 cm Perfboard + SOP-16 Adapter + 22/28 AWG Wire",
        spec = "Double-sided protoboard, SOP-16-to-DIP breakout, 22 AWG power & 28 AWG data wire",
        quantity = "1x set",
        category = BomCategory.TOOLS,
        purpose = "Mounts J1, J2, SL2.1A, Pico, LDO, and B3LR151 with rigid strain relief.",
        substituteTip = "Use solid-core or stranded 28 AWG twisted pairs for all D+/D- runs.",
      ),
      BomItem(
        id = "tool_dmm_iron",
        name = "Fine-Tip Soldering Iron + Digital Multimeter",
        spec = "0.5–1.0 mm tip, flux, 63/37 solder, DMM (Continuity + Volts + Diode)",
        quantity = "1x set",
        category = BomCategory.TOOLS,
        purpose = "Solders TP2/TP3, B3LR151 fine pads, and verifies 3.30V before power-on.",
        substituteTip = "Never skip the 3.3V smoke test or B3LR151 pin probing!",
        isCritical = true,
      ),
    )

  val assemblySteps: List<AssemblyStep> =
    listOf(
      AssemblyStep(
        id = "step_1",
        stepNumber = 1,
        title = "Probe & Label All B3LR151 Module Pins",
        phase = "B3LR151 PREP",
        estimatedMinutes = 8,
        summary =
          "Identify GND, 3.3V VCC, USB_DM, USB_DP, and BT_EN on your salvaged B3LR151 before building.",
        instructions =
          listOf(
            "Clean any factory TV glue off the B3LR151 pads/connector with isopropyl alcohol.",
            "DMM Continuity Mode: Black probe on metal RF shield can -> find the 0.0–0.3 ohm pin = GND.",
            "Trace from the largest SMD decoupling capacitor's non-ground side to find VCC (3.3V).",
            "DMM Diode Mode (Red on shield, Black on remaining pins): Locate the adjacent pair with matching ~0.55–0.75V drops and parallel PCB traces = USB_DM and USB_DP.",
            "If your module has 6 pins, verify the remaining high-impedance pin (>100 kohm to GND) = BT_EN / REG_ON.",
          ),
        safetyWarning =
          "Do not trust OEM TV harness wire colors—many TVs use reversed red/black or all-white wires.",
      ),
      AssemblyStep(
        id = "step_2",
        stepNumber = 2,
        title = "Solder 5V Power Input, Polyfuse & Star GND",
        phase = "POWER BUS",
        estimatedMinutes = 10,
        summary =
          "Build the protected 5V_BUS power rail that feeds both female USB-A ports, the hub, Pico, and 3.3V LDO.",
        instructions =
          listOf(
            "Mount the USB-C 5V power breakout at the board edge. If using a bare USB-C port without built-in CC resistors, solder 5.1 kohm resistors from CC1->GND and CC2->GND.",
            "Wire USB-C VBUS -> F1 (1A Polyfuse) -> main 22 AWG 5V_BUS rail.",
            "Solder the 470 uF (10V+) bulk capacitor + 100 nF ceramic cap across 5V_BUS and Star GND.",
            "Solder Schottky diode D1 (1N5819): Anode to 5V_BUS, Cathode (striped end) to RP2040 Pin 39 (VSYS).",
          ),
        wiringCheck = "USB-C VBUS -> [F1 1A] -> 5V_BUS -> [D1 1N5819] -> Pico Pin 39 (VSYS)",
      ),
      AssemblyStep(
        id = "step_3",
        stepNumber = 3,
        title = "Assemble Dedicated 3.3V LDO & Smoke-Test Gate",
        phase = "SAFETY GATE",
        estimatedMinutes = 8,
        summary =
          "Build the AMS1117-3.3 stage and verify 3.30V output BEFORE connecting the B3LR151.",
        instructions =
          listOf(
            "Mount AMS1117-3.3 near where the B3LR151 will sit: Pin 3 (VIN) -> 5V_BUS, Pin 1 (GND) -> Star GND.",
            "Solder C1 (10 uF) + C2 (100 nF) across VIN and GND, and C3 (10 uF) + C4 (100 nF) across Pin 2 (VOUT) and GND.",
            "Wire Power LED: VOUT (3V3_BT) -> R12 (1 kohm) -> LED Anode -> LED Cathode -> GND.",
            "Plug 5V into the USB-C power port (with B3LR151 still disconnected!) and measure DC voltage from VOUT to GND.",
            "Confirm reading is strictly 3.25V–3.35V before unplugging power.",
          ),
        wiringCheck = "Expected DMM reading on AMS1117 VOUT: 3.30V (+/- 0.05V)",
        safetyWarning =
          "If VOUT reads > 3.6V, STOP and verify AMS1117 Pin 1 is firmly soldered to GND before touching the B3LR151!",
        isSmokeTestGate = true,
      ),
      AssemblyStep(
        id = "step_4",
        stepNumber = 4,
        title = "Mount & Wire the 2 Female USB-A Ports (J1 & J2)",
        phase = "PERIPHERAL PORTS",
        estimatedMinutes = 12,
        summary =
          "Solder J1 (Keyboard) and J2 (Mouse) female USB-A sockets with local hot-plug capacitors and 22 ohm data lines.",
        instructions =
          listOf(
            "Solder Female USB-A #1 (J1 - Keyboard) and #2 (J2 - Mouse) firmly to the front edge of your perfboard, bonding their heavy side shield tabs to GND.",
            "Connect J1 Pin 1 (VBUS) and J2 Pin 1 (VBUS) to 5V_BUS using 22 AWG wire.",
            "Solder C5 (100 uF) + C6 (100 nF) right next to J1 Pins 1 & 4, and C7 (100 uF) + C8 (100 nF) right next to J2 Pins 1 & 4.",
            "Connect J1 Pin 4 and J2 Pin 4 directly to the Star GND bus.",
            "Solder 22 ohm series resistors R1..R4 close to J1/J2 data pins: J1 Pin 2 (D-) -> R1, J1 Pin 3 (D+) -> R2, J2 Pin 2 (D-) -> R3, J2 Pin 3 (D+) -> R4.",
          ),
        wiringCheck = "J1/J2 Pin 1 = 5V_BUS (+100uF) | Pin 4 = GND | Pin 2/3 -> 22 ohm resistors",
      ),
      AssemblyStep(
        id = "step_5",
        stepNumber = 5,
        title = "Wire SL2.1A USB Hub IC & 12 MHz Crystal",
        phase = "USB HUB IC",
        estimatedMinutes = 14,
        summary =
          "Connect the SL2.1A SOP-16 hub between J1/J2 and the RP2040 PIO-USB Host pins.",
        instructions =
          listOf(
            "Solder the SL2.1A (SOP-16) onto a SOP-16 breakout board and mount it between J1/J2 and the Pico.",
            "Power & Bypass: Pin 11 (VDD5) -> 5V_BUS (+ 10 uF & 100 nF); Pin 12 -> GND; Pin 13 (VDD33) -> 1 uF + 100 nF to GND; Pin 14 (VDD18) -> 1 uF + 100 nF to GND.",
            "Clock: Solder the 12.000 MHz crystal directly across Pin 15 (XOUT) and Pin 16 (XIN) with ultra-short leads.",
            "Downstream Keyboard (J1): Twisted pair from R1 -> Pin 7 (DM1) and R2 -> Pin 8 (DP1).",
            "Downstream Mouse (J2): Twisted pair from R3 -> Pin 5 (DM2) and R4 -> Pin 6 (DP2).",
            "Upstream to RP2040: Pin 9 (UDM) -> R5 (22 ohm) -> Pico Pin 17 (GPIO13); Pin 10 (UDP) -> R6 (22 ohm) -> Pico Pin 16 (GPIO12). Add 15 kohm pull-downs R7/R8 from GPIO12 & GPIO13 to GND.",
          ),
        wiringCheck = "SL2.1A Pins 7/8 -> J1 (KB) | Pins 5/6 -> J2 (Mouse) | Pins 9/10 -> Pico GPIO13/12",
      ),
      AssemblyStep(
        id = "step_6",
        stepNumber = 6,
        title = "Detailed B3LR151-to-RP2040 Wiring (TP2/TP3)",
        phase = "B3LR151 WIRING",
        estimatedMinutes = 12,
        summary =
          "Solder the B3LR151 power, ground, enable pull-up, and twisted USB differential pair to Pico TP2/TP3.",
        instructions =
          listOf(
            "Place the B3LR151 at the far edge of the board with its gold 2.4 GHz meander antenna overhanging or pointing into free air (15 mm keep-out).",
            "Wire B3LR151 GND pad -> Star GND bus (short 24 AWG black wire).",
            "Wire AMS1117-3.3 VOUT (3V3_BT) -> B3LR151 VCC pad (24 AWG amber wire, < 25 mm).",
            "If 6-pin variant: Solder R13 (10 kohm) from 3V3_BT (or Pico Pin 21 GPIO16) to B3LR151 BT_EN pad. Leave WAKE NC.",
            "Twist two 28–30 AWG wires (< 35 mm) for USB HCI data: solder R10 (22 ohm) between Pico TP2 (USB_DM) and B3LR151 USB_DM.",
            "Solder R9 (22 ohm) between Pico TP3 (USB_DP) and B3LR151 USB_DP.",
            "Verify with DMM in Continuity mode that 3V3_BT, GND, DP, and DM have zero shorts.",
          ),
        wiringCheck = "B3LR151: VCC<-3V3_BT | GND<-GND | DM<-[22R]-TP2 | DP<-[22R]-TP3 | EN<-[10k]-3V3_BT",
        safetyWarning =
          "Pico TP2 (DM) and TP3 (DP) are small surface pads—pre-tin with flux and secure wires with Kapton tape so they cannot tear off.",
      ),
      AssemblyStep(
        id = "step_7",
        stepNumber = 7,
        title = "Add Pair Button, Status LED & Strain Relief",
        phase = "CONTROLS",
        estimatedMinutes = 6,
        summary =
          "Wire the Bluetooth pairing button and status LED, then protect delicate joints.",
        instructions =
          listOf(
            "Solder tactile switch SW1 between Pico Pin 19 (GPIO14) and GND (uses internal RP2040 pull-up).",
            "Solder Blue status LED: Pico Pin 20 (GPIO15) -> 330 ohm resistor -> LED Anode -> LED Cathode -> GND.",
            "Add a small dab of neutral-cure silicone or hot glue ONLY on the wire solder necks at TP2/TP3 and B3LR151 pads (stay 15 mm clear of the gold antenna!).",
          ),
      ),
      AssemblyStep(
        id = "step_8",
        stepNumber = 8,
        title = "Flash TinyUSB Host + BTstack HID Bridge Firmware",
        phase = "FIRMWARE",
        estimatedMinutes = 8,
        summary =
          "Load firmware onto the RP2040 that enumerates Keyboard/Mouse via PIO-USB and drives B3LR151 over native USB HCI.",
        instructions =
          listOf(
            "Disconnect the external 5V USB-C power cable first (D1 1N5819 protects against backfeed, but unplugging is cleanest).",
            "Hold the Pico BOOTSEL button and plug Pico's Micro-USB port into your PC.",
            "Compile/flash your RP2040 firmware configured with: (a) pico-pio-usb Host on GPIO12 (D+)/GPIO13 (D-) with Hub support (CFG_TUH_HUB=1, CFG_TUH_HID=4), and (b) BTstack USB HCI Host + BLE HOGP / Classic HID Composite Keyboard+Mouse profile.",
            "Unplug the Pico Micro-USB cable from your PC once flashing completes.",
          ),
      ),
      AssemblyStep(
        id = "step_9",
        stepNumber = 9,
        title = "Power Up, Plug In Keyboard & Mouse, Pair to PC",
        phase = "BRING-UP",
        estimatedMinutes = 6,
        summary =
          "Connect 5V power, plug both wired peripherals into J1 & J2, and pair wirelessly to your PC.",
        instructions =
          listOf(
            "Plug 5V power into the USB-C power jack. Green 3.3V LED should light steadily; check B3LR151 shield stays cool.",
            "Plug your wired USB Keyboard into J1 and wired USB Mouse into J2—both keyboard NumLock/CapsLock LEDs and mouse optical sensor should illuminate.",
            "Press SW1 (Pair Button) so the Blue LED blinks in BLE/BT discoverable mode.",
            "On your PC/Laptop, open Bluetooth Settings -> Add Device -> select your bridge ('Pico-B3LR151 HID') and test typing and mouse movement!",
          ),
        safetyWarning =
          "If your keyboard or mouse does not power up, check F1 Polyfuse and confirm 5.0V across J1/J2 Pin 1 and Pin 4.",
      ),
    )

  val driverCommands: List<DriverCommand> =
    listOf(
      DriverCommand(
        osName = "RP2040 Firmware Config (tusb_config.h)",
        commandOrPath = "#define CFG_TUH_HUB 1  |  #define CFG_TUH_HID 4",
        expectedResult = "Enables SL2.1A Hub + simultaneous Keyboard & Mouse HID endpoints",
      ),
      DriverCommand(
        osName = "PIO-USB Pin Config (pio_usb_configuration_t)",
        commandOrPath = ".pin_dp = 12  (D+ = GPIO12, D- = GPIO13)",
        expectedResult = "Matches SL2.1A Pin 10 (UDP) & Pin 9 (UDM) via 22 ohm R6/R5",
      ),
      DriverCommand(
        osName = "Windows 10 / 11 PC Pairing",
        commandOrPath = "Settings -> Bluetooth & devices -> Add device -> Bluetooth",
        expectedResult = "Pairs driverless as Composite HID Keyboard + HID Mouse",
      ),
      DriverCommand(
        osName = "Linux PC Verification",
        commandOrPath = "bluetoothctl devices  &&  cat /proc/bus/input/devices",
        expectedResult = "Shows paired BLE/BT HID Keyboard & Mouse input event nodes",
      ),
    )
}
