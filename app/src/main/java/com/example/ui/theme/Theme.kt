package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WorkbenchDarkColorScheme =
  darkColorScheme(
    primary = CyanSpark,
    onPrimary = BlueprintVoid,
    primaryContainer = CyanSparkDim,
    onPrimaryContainer = SlateTextPrimary,
    secondary = CopperAmber,
    onSecondary = BlueprintVoid,
    secondaryContainer = CopperAmberDim,
    onSecondaryContainer = CopperAmber,
    tertiary = SolderEmerald,
    onTertiary = BlueprintVoid,
    tertiaryContainer = SolderEmeraldDim,
    onTertiaryContainer = SolderEmerald,
    error = CoralAlert,
    onError = BlueprintVoid,
    errorContainer = CoralAlertDim,
    onErrorContainer = CoralAlert,
    background = BlueprintVoid,
    onBackground = SlateTextPrimary,
    surface = BlueprintSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = BlueprintSurfaceElevated,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = BlueprintVoid,
    surfaceContainerLow = BlueprintSurface,
    surfaceContainer = BlueprintSurfaceElevated,
    surfaceContainerHigh = BlueprintSurfaceHigh,
    outline = BlueprintBorder,
    outlineVariant = BlueprintBorder,
  )

private val WorkbenchLightColorScheme =
  lightColorScheme(
    primary = BlueprintInk,
    onPrimary = DraftingSurface,
    primaryContainer = BlueprintInkContainer,
    onPrimaryContainer = InkPrimary,
    secondary = CopperDark,
    onSecondary = DraftingSurface,
    secondaryContainer = CopperContainer,
    onSecondaryContainer = CopperDark,
    tertiary = EmeraldDark,
    onTertiary = DraftingSurface,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldDark,
    error = AlertDark,
    onError = DraftingSurface,
    errorContainer = AlertContainer,
    onErrorContainer = AlertDark,
    background = DraftingPaper,
    onBackground = InkPrimary,
    surface = DraftingSurface,
    onSurface = InkPrimary,
    surfaceVariant = DraftingSurfaceElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = DraftingSurface,
    surfaceContainerLow = DraftingPaper,
    surfaceContainer = DraftingSurfaceElevated,
    surfaceContainerHigh = DraftingBorder,
    outline = DraftingBorder,
    outlineVariant = DraftingBorder,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
  )

@Composable
fun B3LR151LabTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) WorkbenchDarkColorScheme else WorkbenchLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
