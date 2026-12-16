package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Blueprint & PCB Workbench Palette (Dark Primary)
val BlueprintVoid = Color(0xFF08101C)
val BlueprintSurface = Color(0xFF0F1A2B)
val BlueprintSurfaceElevated = Color(0xFF16243A)
val BlueprintSurfaceHigh = Color(0xFF1E304D)
val BlueprintBorder = Color(0xFF284066)

val CyanSpark = Color(0xFF38BDF8)
val CyanSparkDim = Color(0xFF0C4A6E)
val CopperAmber = Color(0xFFF59E0B)
val CopperAmberDim = Color(0xFF452704)
val SolderEmerald = Color(0xFF10B981)
val SolderEmeraldDim = Color(0xFF064E3B)
val CoralAlert = Color(0xFFFB7185)
val CoralAlertDim = Color(0xFF4C0519)

val SlateTextPrimary = Color(0xFFF1F5F9)
val SlateTextSecondary = Color(0xFF94A3B8)

// Light Drafting Paper Palette
val DraftingPaper = Color(0xFFF3F6FA)
val DraftingSurface = Color(0xFFFFFFFF)
val DraftingSurfaceElevated = Color(0xFFE9EFF7)
val DraftingBorder = Color(0xFFCBD5E1)
val BlueprintInk = Color(0xFF0284C7)
val BlueprintInkContainer = Color(0xFFE0F2FE)
val CopperDark = Color(0xFFB45309)
val CopperContainer = Color(0xFFFEF3C7)
val EmeraldDark = Color(0xFF047857)
val EmeraldContainer = Color(0xFFD1FAE5)
val AlertDark = Color(0xFFBE123C)
val AlertContainer = Color(0xFFFFE4E6)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)

// Schematic Wire Semantic Colors (High-contrast against dark schematic canvas)
object WireColors {
  val FiveVoltBus = Color(0xFFFB7185)   // Red / Coral: 5V VBUS (Danger for 3.3V IC)
  val ThreeVoltBus = Color(0xFFF59E0B)  // Amber / Orange: Regulated 3.3V
  val DataPlus = Color(0xFF34D399)      // Green: USB D+
  val DataMinus = Color(0xFFF8FAFC)     // Crisp White: USB D-
  val Ground = Color(0xFF64748B)        // Slate Gray: GND
  val Control = Color(0xFF38BDF8)       // Cyan: BT_EN / Control / LED
  val GridLine = Color(0xFF1B2E4B)
  val GridMajor = Color(0xFF264066)
  val CanvasBg = Color(0xFF07111E)
  val ComponentFill = Color(0xFF112036)
  val ComponentStroke = Color(0xFF38BDF8)
  val ShieldFill = Color(0xFF1F2D42)
  val GoldPad = Color(0xFFEAB308)
}
