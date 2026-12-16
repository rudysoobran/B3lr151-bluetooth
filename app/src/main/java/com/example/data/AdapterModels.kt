package com.example.data

enum class WorkbenchTab(val label: String) {
  SCHEMATIC("Schematic"),
  EXPLAIN("Explain"),
  PARTS("Parts"),
  ASSEMBLE("Assemble"),
}

enum class SchematicLayer(val label: String) {
  ALL("All Nets"),
  POWER("5V & 3.3V Power"),
  PERIPHERALS("KB + Mouse Hub"),
  B3LR151_LINK("MCU <-> B3LR151"),
}

enum class ComponentId {
  POWER_IN,
  USB_KEYBOARD_PORT,
  USB_MOUSE_PORT,
  USB_HUB_IC,
  HOST_MCU,
  LDO_REGULATOR,
  B3LR151_MODULE,
}

data class SchematicComponentSpec(
  val id: ComponentId,
  val title: String,
  val partNumber: String,
  val layer: SchematicLayer,
  val voltageRating: String,
  val summary: String,
  val pinConnections: List<String>,
  val engineeringNote: String,
)

data class DetailedWireConnection(
  val netName: String,
  val fromPoint: String,
  val inlinePart: String,
  val toPoint: String,
  val wireSpec: String,
  val signalRole: String,
  val isB3lr151Critical: Boolean = false,
)

data class ModulePinSpec(
  val pinLabel: String,
  val function: String,
  val targetConnection: String,
  val voltage: String,
  val wireColorHint: String,
  val multimeterClue: String,
  val isCriticalWarning: Boolean = false,
)

data class CircuitExplanationBlock(
  val id: String,
  val badge: String,
  val title: String,
  val subtitle: String,
  val keyFacts: List<String>,
  val detailParagraphs: List<String>,
  val warningTip: String? = null,
)

data class MultimeterClueOption(
  val id: String,
  val observationTitle: String,
  val probeSetup: String,
  val likelyPin: String,
  val verificationSteps: String,
  val confidenceNote: String,
)

enum class BomCategory(val label: String) {
  COMPONENTS("Components"),
  PASSIVES("Resistors & Caps"),
  TOOLS("Tools & Supplies"),
}

data class BomItem(
  val id: String,
  val name: String,
  val spec: String,
  val quantity: String,
  val category: BomCategory,
  val purpose: String,
  val substituteTip: String,
  val isCritical: Boolean = false,
)

data class AssemblyStep(
  val id: String,
  val stepNumber: Int,
  val title: String,
  val phase: String,
  val estimatedMinutes: Int,
  val summary: String,
  val instructions: List<String>,
  val wiringCheck: String? = null,
  val safetyWarning: String? = null,
  val isSmokeTestGate: Boolean = false,
)

data class DriverCommand(
  val osName: String,
  val commandOrPath: String,
  val expectedResult: String,
)
