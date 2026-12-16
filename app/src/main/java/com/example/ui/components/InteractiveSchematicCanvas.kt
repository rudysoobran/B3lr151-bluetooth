package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ComponentId
import com.example.data.SchematicComponentSpec
import com.example.data.SchematicLayer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.WireColors
import kotlin.math.min

private const val LOGICAL_W = 1200f
private const val LOGICAL_H = 720f

private data class ComponentHitBox(val id: ComponentId, val rect: Rect)

private val componentBoxes =
  listOf(
    ComponentHitBox(ComponentId.POWER_IN, Rect(36f, 44f, 224f, 182f)),
    ComponentHitBox(ComponentId.USB_KEYBOARD_PORT, Rect(36f, 206f, 224f, 386f)),
    ComponentHitBox(ComponentId.USB_MOUSE_PORT, Rect(36f, 412f, 224f, 592f)),
    ComponentHitBox(ComponentId.USB_HUB_IC, Rect(310f, 210f, 514f, 590f)),
    ComponentHitBox(ComponentId.LDO_REGULATOR, Rect(546f, 44f, 820f, 182f)),
    ComponentHitBox(ComponentId.HOST_MCU, Rect(586f, 210f, 804f, 608f)),
    ComponentHitBox(ComponentId.B3LR151_MODULE, Rect(886f, 118f, 1164f, 608f)),
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveSchematicCanvas(
  activeLayer: SchematicLayer,
  selectedComponentId: ComponentId,
  onSelectComponent: (ComponentId) -> Unit,
  onOpenFullscreen: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var panOffset by remember { mutableStateOf(Offset.Zero) }
  var canvasSize by remember { mutableStateOf(Size.Zero) }
  val textMeasurer = rememberTextMeasurer()

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(16f / 10f)
          .clip(RoundedCornerShape(16.dp))
          .background(WireColors.CanvasBg)
          .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
      SchematicCanvasCore(
        activeLayer = activeLayer,
        selectedComponentId = selectedComponentId,
        scale = scale,
        panOffset = panOffset,
        rotate90 = false,
        textMeasurer = textMeasurer,
        onTransform = { zoom, pan ->
          val newScale = (scale * zoom).coerceIn(1f, 3.5f)
          val maxPanX = (canvasSize.width * (newScale - 1f)) / 2f + 160f
          val maxPanY = (canvasSize.height * (newScale - 1f)) / 2f + 120f
          val nextOffset = panOffset + pan
          scale = newScale
          panOffset =
            if (newScale <= 1.02f) {
              Offset.Zero
            } else {
              Offset(
                nextOffset.x.coerceIn(-maxPanX, maxPanX),
                nextOffset.y.coerceIn(-maxPanY, maxPanY),
              )
            }
        },
        onSizeReady = { canvasSize = it },
        onSelectComponent = onSelectComponent,
        modifier = Modifier.fillMaxSize().testTag("schematic_canvas"),
      )

      Surface(
        color = WireColors.ComponentFill.copy(alpha = 0.9f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
      ) {
        Text(
          text = "Tap block to inspect • Pinch/drag to zoom",
          style = MaterialTheme.typography.labelSmall,
          color = WireColors.ComponentStroke,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      if (onOpenFullscreen != null) {
        FilledTonalIconButton(
          onClick = onOpenFullscreen,
          colors =
            IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = WireColors.ComponentFill.copy(alpha = 0.92f),
              contentColor = WireColors.ComponentStroke,
            ),
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(6.dp)
              .size(48.dp)
              .testTag("schematic_fullscreen_button"),
        ) {
          Icon(Icons.Default.Fullscreen, contentDescription = "Show wiring in full screen")
        }
      }

      ZoomControlBar(
        onZoomOut = {
          scale = (scale - 0.35f).coerceAtLeast(1f)
          if (scale <= 1.02f) panOffset = Offset.Zero
        },
        onReset = {
          scale = 1f
          panOffset = Offset.Zero
        },
        onZoomIn = { scale = (scale + 0.35f).coerceAtMost(3.5f) },
        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
      )
    }

    FlowRow(
      modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      WireLegendChip("5V_BUS", WireColors.FiveVoltBus)
      WireLegendChip("3.3V_BT (LDO)", WireColors.ThreeVoltBus)
      WireLegendChip("USB D+", WireColors.DataPlus)
      WireLegendChip("USB D-", WireColors.DataMinus)
      WireLegendChip("GND", WireColors.Ground)
      WireLegendChip("BT_EN / Ctrl", WireColors.Control)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullscreenSchematicOverlay(
  activeLayer: SchematicLayer,
  selectedComponent: SchematicComponentSpec,
  onSelectLayer: (SchematicLayer) -> Unit,
  onSelectComponent: (ComponentId) -> Unit,
  onExitFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var panOffset by remember { mutableStateOf(Offset.Zero) }
  var canvasSize by remember { mutableStateOf(Size.Zero) }
  var rotate90 by remember { mutableStateOf(false) }
  var showInspectorDrawer by remember { mutableStateOf(true) }
  val textMeasurer = rememberTextMeasurer()

  Box(
    modifier =
      modifier.fillMaxSize().background(WireColors.CanvasBg).testTag("fullscreen_schematic_view")
  ) {
    SchematicCanvasCore(
      activeLayer = activeLayer,
      selectedComponentId = selectedComponent.id,
      scale = scale,
      panOffset = panOffset,
      rotate90 = rotate90,
      textMeasurer = textMeasurer,
      onTransform = { zoom, pan ->
        val newScale = (scale * zoom).coerceIn(1f, 4.5f)
        val maxPanX = (canvasSize.width * (newScale - 1f)) / 2f + 240f
        val maxPanY = (canvasSize.height * (newScale - 1f)) / 2f + 240f
        val nextOffset = panOffset + pan
        scale = newScale
        panOffset =
          if (newScale <= 1.02f) {
            Offset.Zero
          } else {
            Offset(
              nextOffset.x.coerceIn(-maxPanX, maxPanX),
              nextOffset.y.coerceIn(-maxPanY, maxPanY),
            )
          }
      },
      onSizeReady = { canvasSize = it },
      onSelectComponent = { id ->
        onSelectComponent(id)
        showInspectorDrawer = true
      },
      modifier = Modifier.fillMaxSize().testTag("fullscreen_schematic_canvas"),
    )

    // Floating Top Toolbar (Exit, Layer Filter, Rotate 90)
    Row(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilledTonalIconButton(
        onClick = onExitFullscreen,
        colors =
          IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = WireColors.ComponentFill.copy(alpha = 0.92f),
            contentColor = Color.White,
          ),
        modifier = Modifier.size(48.dp).testTag("schematic_exit_fullscreen"),
      ) {
        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit full screen wiring")
      }

      Row(
        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SchematicLayer.entries.forEach { layer ->
          FilterChip(
            selected = activeLayer == layer,
            onClick = { onSelectLayer(layer) },
            label = { Text(layer.label, style = MaterialTheme.typography.labelSmall) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = WireColors.ComponentFill.copy(alpha = 0.88f),
                labelColor = Color(0xFFCBD5E1),
                selectedContainerColor = WireColors.ComponentStroke.copy(alpha = 0.25f),
                selectedLabelColor = WireColors.ComponentStroke,
              ),
          )
        }
      }

      FilledTonalIconButton(
        onClick = {
          rotate90 = !rotate90
          scale = 1f
          panOffset = Offset.Zero
        },
        colors =
          IconButtonDefaults.filledTonalIconButtonColors(
            containerColor =
              if (rotate90) WireColors.ThreeVoltBus.copy(alpha = 0.25f)
              else WireColors.ComponentFill.copy(alpha = 0.92f),
            contentColor = if (rotate90) WireColors.ThreeVoltBus else Color.White,
          ),
        modifier = Modifier.size(48.dp).testTag("schematic_rotate_button"),
      ) {
        Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate schematic 90 degrees")
      }
    }

    // Floating Bottom Controls + Compact Pin Inspector
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Surface(
          color = WireColors.ComponentFill.copy(alpha = 0.92f),
          shape = RoundedCornerShape(10.dp),
          modifier =
            Modifier.border(
                1.dp,
                WireColors.ComponentStroke.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp),
              )
              .clip(RoundedCornerShape(10.dp))
              .clickable { showInspectorDrawer = !showInspectorDrawer },
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          ) {
            Text(
              text = selectedComponent.title.substringBefore(" ("),
              style = MaterialTheme.typography.labelMedium,
              color = WireColors.ThreeVoltBus,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector =
                if (showInspectorDrawer) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
              contentDescription = "Toggle wiring details",
              tint = WireColors.ComponentStroke,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        ZoomControlBar(
          onZoomOut = {
            scale = (scale - 0.4f).coerceAtLeast(1f)
            if (scale <= 1.02f) panOffset = Offset.Zero
          },
          onReset = {
            scale = 1f
            panOffset = Offset.Zero
          },
          onZoomIn = { scale = (scale + 0.4f).coerceAtMost(4.5f) },
        )
      }

      AnimatedVisibility(visible = showInspectorDrawer) {
        Surface(
          color = WireColors.ComponentFill.copy(alpha = 0.94f),
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(
                1.dp,
                WireColors.ComponentStroke.copy(alpha = 0.45f),
                RoundedCornerShape(14.dp),
              ),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "${selectedComponent.partNumber}  •  ${selectedComponent.voltageRating}",
              style = MaterialTheme.typography.labelSmall,
              color = WireColors.ThreeVoltBus,
            )
            selectedComponent.pinConnections.take(4).forEach { conn ->
              Text(
                text = "• $conn",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE2E8F0),
              )
            }
            FlowRow(
              modifier = Modifier.padding(top = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              WireLegendChip("5V_BUS", WireColors.FiveVoltBus, Color(0xFFCBD5E1))
              WireLegendChip("3.3V_BT", WireColors.ThreeVoltBus, Color(0xFFCBD5E1))
              WireLegendChip("D+", WireColors.DataPlus, Color(0xFFCBD5E1))
              WireLegendChip("D-", WireColors.DataMinus, Color(0xFFCBD5E1))
              WireLegendChip("GND", WireColors.Ground, Color(0xFFCBD5E1))
              WireLegendChip("BT_EN", WireColors.Control, Color(0xFFCBD5E1))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ZoomControlBar(
  onZoomOut: () -> Unit,
  onReset: () -> Unit,
  onZoomIn: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier) {
    FilledTonalIconButton(
      onClick = onZoomOut,
      colors =
        IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = WireColors.ComponentFill.copy(alpha = 0.92f),
          contentColor = Color.White,
        ),
      modifier = Modifier.size(48.dp).testTag("schematic_zoom_out"),
    ) {
      Icon(Icons.Default.Remove, contentDescription = "Zoom out schematic")
    }
    FilledTonalIconButton(
      onClick = onReset,
      colors =
        IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = WireColors.ComponentFill.copy(alpha = 0.92f),
          contentColor = WireColors.ComponentStroke,
        ),
      modifier = Modifier.size(48.dp).testTag("schematic_zoom_reset"),
    ) {
      Icon(Icons.Default.CenterFocusStrong, contentDescription = "Reset schematic view")
    }
    FilledTonalIconButton(
      onClick = onZoomIn,
      colors =
        IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = WireColors.ComponentFill.copy(alpha = 0.92f),
          contentColor = Color.White,
        ),
      modifier = Modifier.size(48.dp).testTag("schematic_zoom_in"),
    ) {
      Icon(Icons.Default.Add, contentDescription = "Zoom in schematic")
    }
  }
}

@Composable
private fun SchematicCanvasCore(
  activeLayer: SchematicLayer,
  selectedComponentId: ComponentId,
  scale: Float,
  panOffset: Offset,
  rotate90: Boolean,
  textMeasurer: TextMeasurer,
  onTransform: (zoom: Float, pan: Offset) -> Unit,
  onSizeReady: (Size) -> Unit,
  onSelectComponent: (ComponentId) -> Unit,
  modifier: Modifier = Modifier,
) {
  var localSize by remember { mutableStateOf(Size.Zero) }
  Canvas(
    modifier =
      modifier
        .pointerInput(Unit) {
          detectTransformGestures { _, pan, zoom, _ -> onTransform(zoom, pan) }
        }
        .pointerInput(scale, panOffset, rotate90) {
          detectTapGestures { tapOffset ->
            if (localSize.width <= 0f || localSize.height <= 0f) return@detectTapGestures
            val centerX = localSize.width / 2f
            val centerY = localSize.height / 2f
            val unpannedX = (tapOffset.x - panOffset.x - centerX) / scale + centerX
            val unpannedY = (tapOffset.y - panOffset.y - centerY) / scale + centerY

            val (logicalX, logicalY) =
              if (!rotate90) {
                val baseScale = min(localSize.width / LOGICAL_W, localSize.height / LOGICAL_H)
                val originX = (localSize.width - LOGICAL_W * baseScale) / 2f
                val originY = (localSize.height - LOGICAL_H * baseScale) / 2f
                Pair((unpannedX - originX) / baseScale, (unpannedY - originY) / baseScale)
              } else {
                // Inverse 90deg clockwise rotation around canvas center
                val baseScale = min(localSize.width / LOGICAL_H, localSize.height / LOGICAL_W)
                val dx = unpannedX - centerX
                val dy = unpannedY - centerY
                val rotBackX = dy
                val rotBackY = -dx
                Pair(rotBackX / baseScale + LOGICAL_W / 2f, rotBackY / baseScale + LOGICAL_H / 2f)
              }

            val hit =
              componentBoxes.firstOrNull { box -> box.rect.contains(Offset(logicalX, logicalY)) }
            if (hit != null) {
              onSelectComponent(hit.id)
            }
          }
        }
  ) {
    localSize = size
    onSizeReady(size)
    val centerX = size.width / 2f
    val centerY = size.height / 2f

    withTransform({
      translate(panOffset.x, panOffset.y)
      scale(scale, scale, pivot = Offset(centerX, centerY))
      if (!rotate90) {
        val baseScale = min(size.width / LOGICAL_W, size.height / LOGICAL_H)
        val originX = (size.width - LOGICAL_W * baseScale) / 2f
        val originY = (size.height - LOGICAL_H * baseScale) / 2f
        translate(originX, originY)
        scale(baseScale, baseScale, pivot = Offset.Zero)
      } else {
        val baseScale = min(size.width / LOGICAL_H, size.height / LOGICAL_W)
        translate(centerX, centerY)
        rotate(90f, pivot = Offset.Zero)
        scale(baseScale, baseScale, pivot = Offset.Zero)
        translate(-LOGICAL_W / 2f, -LOGICAL_H / 2f)
      }
    }) {
      drawSchematicGrid()
      drawAllNets(activeLayer)
      drawPowerInputBlock(selectedComponentId == ComponentId.POWER_IN, activeLayer, textMeasurer)
      drawFemaleUsbPort(
        rect = Rect(40f, 210f, 220f, 382f),
        title = "J1 USB-A (F)",
        subtitle = "KEYBOARD IN",
        vbusY = 266f,
        dmY = 300f,
        dpY = 334f,
        gndY = 364f,
        isSelected = selectedComponentId == ComponentId.USB_KEYBOARD_PORT,
        activeLayer = activeLayer,
        textMeasurer = textMeasurer,
      )
      drawFemaleUsbPort(
        rect = Rect(40f, 416f, 220f, 588f),
        title = "J2 USB-A (F)",
        subtitle = "MOUSE IN",
        vbusY = 472f,
        dmY = 506f,
        dpY = 540f,
        gndY = 570f,
        isSelected = selectedComponentId == ComponentId.USB_MOUSE_PORT,
        activeLayer = activeLayer,
        textMeasurer = textMeasurer,
      )
      drawUsbHubBlock(selectedComponentId == ComponentId.USB_HUB_IC, activeLayer, textMeasurer)
      drawLdoBlock(selectedComponentId == ComponentId.LDO_REGULATOR, activeLayer, textMeasurer)
      drawHostMcuBlock(selectedComponentId == ComponentId.HOST_MCU, activeLayer, textMeasurer)
      drawB3lr151Block(selectedComponentId == ComponentId.B3LR151_MODULE, activeLayer, textMeasurer)
      drawSchematicTitleBlock(textMeasurer)
    }
  }
}

@Composable
private fun WireLegendChip(
  label: String,
  color: Color,
  textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
    )
  }
}

private fun layerAlpha(layer: SchematicLayer, target: SchematicLayer): Float {
  return if (layer == SchematicLayer.ALL || layer == target) 1f else 0.18f
}

private fun DrawScope.drawSchematicGrid() {
  val minorStep = 30f
  var x = 0f
  while (x <= LOGICAL_W) {
    val isMajor = (x.toInt() % 120 == 0)
    drawLine(
      color = if (isMajor) WireColors.GridMajor else WireColors.GridLine,
      start = Offset(x, 0f),
      end = Offset(x, LOGICAL_H),
      strokeWidth = if (isMajor) 1.2f else 0.6f,
    )
    x += minorStep
  }
  var y = 0f
  while (y <= LOGICAL_H) {
    val isMajor = (y.toInt() % 120 == 0)
    drawLine(
      color = if (isMajor) WireColors.GridMajor else WireColors.GridLine,
      start = Offset(0f, y),
      end = Offset(LOGICAL_W, y),
      strokeWidth = if (isMajor) 1.2f else 0.6f,
    )
    y += minorStep
  }
}

private fun DrawScope.drawAllNets(activeLayer: SchematicLayer) {
  val pwrAlpha = layerAlpha(activeLayer, SchematicLayer.POWER)
  val periphAlpha = layerAlpha(activeLayer, SchematicLayer.PERIPHERALS)
  val btLinkAlpha = layerAlpha(activeLayer, SchematicLayer.B3LR151_LINK)

  val c5v = WireColors.FiveVoltBus.copy(alpha = pwrAlpha)
  val c3v3 = WireColors.ThreeVoltBus.copy(alpha = pwrAlpha)
  val cDpHub = WireColors.DataPlus.copy(alpha = periphAlpha)
  val cDmHub = WireColors.DataMinus.copy(alpha = periphAlpha)
  val cDpBt = WireColors.DataPlus.copy(alpha = btLinkAlpha)
  val cDmBt = WireColors.DataMinus.copy(alpha = btLinkAlpha)
  val cCtrl = WireColors.Control.copy(alpha = btLinkAlpha)
  val cGnd = WireColors.Ground.copy(alpha = 0.9f)

  // === 5V_BUS DISTRIBUTION ===
  // Power In (220, 96) -> top 5V rail -> LDO VIN (622, 96)
  drawLine(c5v, Offset(220f, 96f), Offset(622f, 96f), 4f)
  // Drop to J1 VBUS (220, 266) and J2 VBUS (220, 472) via vertical bus at x=244
  drawJunction(Offset(244f, 96f), c5v)
  drawLine(c5v, Offset(244f, 96f), Offset(244f, 472f), 3.4f)
  drawJunction(Offset(244f, 266f), c5v)
  drawLine(c5v, Offset(244f, 266f), Offset(220f, 266f), 3.2f)
  drawLine(c5v, Offset(244f, 472f), Offset(220f, 472f), 3.2f)
  // Drop to SL2.1A VDD5 (314, 248) via x=286
  drawJunction(Offset(286f, 96f), c5v)
  drawTrace(listOf(Offset(286f, 96f), Offset(286f, 248f), Offset(314f, 248f)), c5v, 3f)
  // Drop via D1 (1N5819) at x=536 to Pico Pin 39 VSYS (590, 248)
  drawJunction(Offset(536f, 96f), c5v)
  drawTrace(listOf(Offset(536f, 96f), Offset(536f, 248f), Offset(590f, 248f)), c5v, 3f)

  // === DEDICATED 3V3_BT RAIL ===
  // AMS1117 VOUT (744, 96) -> B3LR151 VCC (890, 200)
  drawTrace(listOf(Offset(744f, 96f), Offset(850f, 96f), Offset(850f, 200f), Offset(890f, 200f)), c3v3, 4f)
  // Tap 3V3_BT down to 10k R13 -> BT_EN (890, 456)
  drawJunction(Offset(850f, 200f), c3v3)
  drawTrace(listOf(Offset(850f, 200f), Offset(850f, 456f), Offset(890f, 456f)), cCtrl, 2.5f)

  // === J1 KEYBOARD (220, 300/334) <-> R1/R2 22R <-> SL2.1A DM1/DP1 (314, 300/334) ===
  drawLine(cDmHub, Offset(220f, 300f), Offset(314f, 300f), 3f)
  drawLine(cDpHub, Offset(220f, 334f), Offset(314f, 334f), 3f)

  // === J2 MOUSE (220, 506/540) <-> R3/R4 22R <-> SL2.1A DM2/DP2 (314, 506/540) ===
  drawLine(cDmHub, Offset(220f, 506f), Offset(314f, 506f), 3f)
  drawLine(cDpHub, Offset(220f, 540f), Offset(314f, 540f), 3f)

  // === SL2.1A UPSTREAM (510, 334/384) <-> R5/R6 22R <-> PICO PIO-USB GPIO12/13 (590, 334/384) ===
  drawLine(cDpHub, Offset(510f, 334f), Offset(590f, 334f), 3.2f)
  drawLine(cDmHub, Offset(510f, 384f), Offset(590f, 384f), 3.2f)

  // === PICO NATIVE USB TP3/TP2 (800, 316/374) <-> R9/R10 22R <-> B3LR151 DP/DM (890, 316/374) ===
  drawLine(cDpBt, Offset(800f, 316f), Offset(890f, 316f), 3.4f)
  drawLine(cDmBt, Offset(800f, 374f), Offset(890f, 374f), 3.4f)

  // === COMMON STAR GROUND BUS (y = 656) ===
  drawTrace(listOf(Offset(220f, 152f), Offset(260f, 152f), Offset(260f, 656f), Offset(868f, 656f)), cGnd, 3.5f)
  // J1 & J2 GND -> Star GND
  drawLine(cGnd, Offset(220f, 364f), Offset(260f, 364f), 2.8f)
  drawJunction(Offset(260f, 364f), cGnd)
  drawLine(cGnd, Offset(220f, 570f), Offset(260f, 570f), 2.8f)
  drawJunction(Offset(260f, 570f), cGnd)
  // SL2.1A GND (412, 586 -> 656)
  drawLine(cGnd, Offset(412f, 586f), Offset(412f, 656f), 2.8f)
  drawJunction(Offset(412f, 656f), cGnd)
  // Pico GND (695, 604 -> 656)
  drawLine(cGnd, Offset(695f, 604f), Offset(695f, 656f), 2.8f)
  drawJunction(Offset(695f, 656f), cGnd)
  // LDO GND (683, 178 -> 196 -> 558 -> 656)
  drawTrace(listOf(Offset(683f, 178f), Offset(683f, 196f), Offset(562f, 196f), Offset(562f, 656f)), cGnd, 2.4f)
  drawJunction(Offset(562f, 656f), cGnd)
  // B3LR151 GND (890, 250 -> 868, 250 -> 868, 656)
  drawTrace(listOf(Offset(868f, 656f), Offset(868f, 250f), Offset(890f, 250f)), cGnd, 3.2f)
  drawGroundSymbol(Offset(562f, 656f), cGnd)
}

private fun DrawScope.drawPowerInputBlock(
  isSelected: Boolean,
  activeLayer: SchematicLayer,
  textMeasurer: TextMeasurer,
) {
  val alpha = layerAlpha(activeLayer, SchematicLayer.POWER)
  val rect = Rect(40f, 48f, 220f, 178f)
  drawComponentFrame(rect, "5V POWER IN", "USB-C + F1 (1A)", isSelected, alpha, textMeasurer)
  drawLabel(textMeasurer, "VBUS + 470uF", Offset(52f, 92f), WireColors.FiveVoltBus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "CC1/2: 5.1k", Offset(52f, 114f), Color(0xFF94A3B8).copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "STAR GND", Offset(52f, 144f), WireColors.Ground.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawCircle(WireColors.FiveVoltBus.copy(alpha = alpha), 5.5f, Offset(220f, 96f))
  drawCircle(WireColors.Ground.copy(alpha = alpha), 5.5f, Offset(220f, 152f))
}

private fun DrawScope.drawFemaleUsbPort(
  rect: Rect,
  title: String,
  subtitle: String,
  vbusY: Float,
  dmY: Float,
  dpY: Float,
  gndY: Float,
  isSelected: Boolean,
  activeLayer: SchematicLayer,
  textMeasurer: TextMeasurer,
) {
  val pwrAlpha = layerAlpha(activeLayer, SchematicLayer.POWER)
  val dataAlpha = layerAlpha(activeLayer, SchematicLayer.PERIPHERALS)
  drawComponentFrame(rect, title, subtitle, isSelected, 1f, textMeasurer)
  drawLabel(textMeasurer, "1 +5V (100uF)", Offset(rect.left + 12f, vbusY - 9f), WireColors.FiveVoltBus.copy(alpha = pwrAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "2 D-  (22R)", Offset(rect.left + 12f, dmY - 9f), WireColors.DataMinus.copy(alpha = dataAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "3 D+  (22R)", Offset(rect.left + 12f, dpY - 9f), WireColors.DataPlus.copy(alpha = dataAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "4 GND", Offset(rect.left + 12f, gndY - 9f), WireColors.Ground, 10f, FontWeight.Bold)

  drawCircle(WireColors.FiveVoltBus.copy(alpha = pwrAlpha), 5f, Offset(rect.right, vbusY))
  drawCircle(WireColors.DataMinus.copy(alpha = dataAlpha), 5f, Offset(rect.right, dmY))
  drawCircle(WireColors.DataPlus.copy(alpha = dataAlpha), 5f, Offset(rect.right, dpY))
  drawCircle(WireColors.Ground, 5f, Offset(rect.right, gndY))
}

private fun DrawScope.drawUsbHubBlock(
  isSelected: Boolean,
  activeLayer: SchematicLayer,
  textMeasurer: TextMeasurer,
) {
  val alpha = layerAlpha(activeLayer, SchematicLayer.PERIPHERALS)
  val pwrAlpha = layerAlpha(activeLayer, SchematicLayer.POWER)
  val rect = Rect(314f, 214f, 510f, 586f)
  drawComponentFrame(rect, "SL2.1A HUB IC", "SOP-16 + 12MHz", isSelected, alpha, textMeasurer)

  drawLabel(textMeasurer, "11 VDD5", Offset(324f, 240f), WireColors.FiveVoltBus.copy(alpha = pwrAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "13/14: 1uF", Offset(418f, 240f), Color(0xFF94A3B8).copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "7 DM1", Offset(324f, 291f), WireColors.DataMinus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "8 DP1", Offset(324f, 325f), WireColors.DataPlus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "10 UDP", Offset(448f, 325f), WireColors.DataPlus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "9  UDM", Offset(448f, 375f), WireColors.DataMinus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "15/16: 12MHz XTAL", Offset(342f, 434f), WireColors.GoldPad.copy(alpha = alpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "5 DM2", Offset(324f, 497f), WireColors.DataMinus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "6 DP2", Offset(324f, 531f), WireColors.DataPlus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "12 GND", Offset(386f, 562f), WireColors.Ground.copy(alpha = alpha), 10f, FontWeight.Bold)

  // Inline resistor labels on J1/J2 & upstream links
  drawLabel(textMeasurer, "R1 22R", Offset(248f, 282f), WireColors.DataMinus.copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "R2 22R", Offset(248f, 316f), WireColors.DataPlus.copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "R3 22R", Offset(248f, 488f), WireColors.DataMinus.copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "R4 22R", Offset(248f, 522f), WireColors.DataPlus.copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "R6 22R", Offset(526f, 316f), WireColors.DataPlus.copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "R5 22R", Offset(526f, 366f), WireColors.DataMinus.copy(alpha = alpha), 9.5f)
}

private fun DrawScope.drawLdoBlock(
  isSelected: Boolean,
  activeLayer: SchematicLayer,
  textMeasurer: TextMeasurer,
) {
  val alpha = layerAlpha(activeLayer, SchematicLayer.POWER)
  val rect = Rect(550f, 48f, 816f, 178f)
  drawComponentFrame(rect, "AMS1117-3.3 LDO", "ISOLATED 3.30V", isSelected, alpha, textMeasurer)
  drawLabel(textMeasurer, "VIN 5V", Offset(562f, 88f), WireColors.FiveVoltBus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "10uF+100n", Offset(562f, 108f), Color(0xFF94A3B8).copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "VOUT 3.3V", Offset(724f, 88f), WireColors.ThreeVoltBus.copy(alpha = alpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "10uF+100n", Offset(724f, 108f), Color(0xFF94A3B8).copy(alpha = alpha), 9.5f)
  drawLabel(textMeasurer, "1 GND", Offset(662f, 154f), WireColors.Ground.copy(alpha = alpha), 10f, FontWeight.Bold)
  drawCircle(WireColors.FiveVoltBus.copy(alpha = alpha), 5f, Offset(622f, 96f))
  drawCircle(WireColors.ThreeVoltBus.copy(alpha = alpha), 5f, Offset(744f, 96f))
}

private fun DrawScope.drawHostMcuBlock(
  isSelected: Boolean,
  activeLayer: SchematicLayer,
  textMeasurer: TextMeasurer,
) {
  val periphAlpha = layerAlpha(activeLayer, SchematicLayer.PERIPHERALS)
  val btAlpha = layerAlpha(activeLayer, SchematicLayer.B3LR151_LINK)
  val rect = Rect(590f, 214f, 800f, 604f)
  drawComponentFrame(rect, "RP2040 PICO", "USB HOST + BTSTACK", isSelected, 1f, textMeasurer)

  drawLabel(textMeasurer, "39 VSYS (D1)", Offset(600f, 240f), WireColors.FiveVoltBus.copy(alpha = layerAlpha(activeLayer, SchematicLayer.POWER)), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "16 GP12 (D+)", Offset(600f, 325f), WireColors.DataPlus.copy(alpha = periphAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "17 GP13 (D-)", Offset(600f, 375f), WireColors.DataMinus.copy(alpha = periphAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "15k PD to GND", Offset(600f, 405f), Color(0xFF94A3B8).copy(alpha = periphAlpha), 9.5f)

  drawLabel(textMeasurer, "TP3 USB_DP", Offset(704f, 307f), WireColors.DataPlus.copy(alpha = btAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "TP2 USB_DM", Offset(704f, 365f), WireColors.DataMinus.copy(alpha = btAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "R9 22R", Offset(824f, 297f), WireColors.DataPlus.copy(alpha = btAlpha), 9.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "R10 22R", Offset(824f, 355f), WireColors.DataMinus.copy(alpha = btAlpha), 9.5f, FontWeight.Bold)

  drawLabel(textMeasurer, "19 GP14: SW1 PAIR", Offset(600f, 478f), WireColors.Control.copy(alpha = btAlpha), 9.5f)
  drawLabel(textMeasurer, "20 GP15: BT LED", Offset(600f, 502f), WireColors.Control.copy(alpha = btAlpha), 9.5f)
  drawLabel(textMeasurer, "38 GND", Offset(668f, 580f), WireColors.Ground, 10f, FontWeight.Bold)
}

private fun DrawScope.drawB3lr151Block(
  isSelected: Boolean,
  activeLayer: SchematicLayer,
  textMeasurer: TextMeasurer,
) {
  val btAlpha = layerAlpha(activeLayer, SchematicLayer.B3LR151_LINK)
  val pwrAlpha = layerAlpha(activeLayer, SchematicLayer.POWER)
  val rect = Rect(890f, 122f, 1160f, 604f)
  drawComponentFrame(rect, "B3LR151 MODULE", "BT 5.0 (RTL8761)", isSelected, 1f, textMeasurer)

  drawLabel(textMeasurer, "VCC 3.3V", Offset(902f, 191f), WireColors.ThreeVoltBus.copy(alpha = pwrAlpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "GND", Offset(902f, 241f), WireColors.Ground, 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "USB_DP", Offset(902f, 307f), WireColors.DataPlus.copy(alpha = btAlpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "USB_DM", Offset(902f, 365f), WireColors.DataMinus.copy(alpha = btAlpha), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "BT_EN (10k)", Offset(902f, 447f), WireColors.Control.copy(alpha = btAlpha), 10f, FontWeight.Bold)
  drawLabel(textMeasurer, "WAKE (NC)", Offset(902f, 496f), Color(0xFF64748B), 9.5f)

  // RF Shield Can
  drawRoundRect(
    color = WireColors.ShieldFill,
    topLeft = Offset(1012f, 192f),
    size = Size(124f, 176f),
    cornerRadius = CornerRadius(8f, 8f),
  )
  drawRoundRect(
    color = Color(0xFF475569),
    topLeft = Offset(1012f, 192f),
    size = Size(124f, 176f),
    cornerRadius = CornerRadius(8f, 8f),
    style = Stroke(2f),
  )
  drawLabel(textMeasurer, "RF SHIELD", Offset(1032f, 256f), Color(0xFFCBD5E1), 10.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "2AC23-B3L", Offset(1032f, 276f), Color(0xFF94A3B8), 9.5f)

  // Gold Meander PCB Antenna
  val antPath =
    Path().apply {
      moveTo(1014f, 412f)
      lineTo(1014f, 464f)
      lineTo(1038f, 464f)
      lineTo(1038f, 412f)
      lineTo(1062f, 412f)
      lineTo(1062f, 464f)
      lineTo(1086f, 464f)
      lineTo(1086f, 412f)
      lineTo(1118f, 412f)
    }
  drawPath(antPath, WireColors.GoldPad, style = Stroke(4.5f))
  drawLabel(textMeasurer, "2.4GHz PCB ANT", Offset(1006f, 478f), WireColors.GoldPad, 9.5f, FontWeight.Bold)
  drawLabel(textMeasurer, "-> TO PC BT HID", Offset(1006f, 540f), WireColors.ComponentStroke, 10.5f, FontWeight.Bold)
}

private fun DrawScope.drawSchematicTitleBlock(textMeasurer: TextMeasurer) {
  drawLabel(
    textMeasurer,
    "SCHEMATIC: 2x FEMALE USB (KB + MOUSE) -> SL2.1A -> RP2040 -> B3LR151 -> PC BLUETOOTH",
    Offset(40f, 14f),
    WireColors.ComponentStroke.copy(alpha = 0.9f),
    11.5f,
    FontWeight.Bold,
  )
  drawLabel(
    textMeasurer,
    "REV 2.0 • ISOLATED 3.3V LDO FOR B3LR151 • 15k HOST PULL-DOWNS • 22R SERIES DAMPING",
    Offset(40f, 686f),
    Color(0xFF64748B),
    10f,
  )
}

private fun DrawScope.drawComponentFrame(
  rect: Rect,
  title: String,
  subtitle: String,
  isSelected: Boolean,
  alpha: Float,
  textMeasurer: TextMeasurer,
) {
  drawRoundRect(
    color = WireColors.ComponentFill.copy(alpha = alpha),
    topLeft = rect.topLeft,
    size = rect.size,
    cornerRadius = CornerRadius(12f, 12f),
  )
  val borderColor =
    if (isSelected) WireColors.ThreeVoltBus else WireColors.ComponentStroke.copy(alpha = 0.7f * alpha)
  drawRoundRect(
    color = borderColor,
    topLeft = rect.topLeft,
    size = rect.size,
    cornerRadius = CornerRadius(12f, 12f),
    style = Stroke(width = if (isSelected) 3.5f else 2f),
  )
  drawLabel(textMeasurer, title, Offset(rect.left + 12f, rect.top + 8f), Color.White.copy(alpha = alpha), 11.5f, FontWeight.Bold)
  drawLabel(
    textMeasurer,
    subtitle,
    Offset(rect.left + 12f, rect.top + 25f),
    WireColors.ComponentStroke.copy(alpha = alpha),
    9.5f,
  )
}

private fun DrawScope.drawTrace(points: List<Offset>, color: Color, strokeWidth: Float) {
  if (points.size < 2) return
  val path = Path().apply {
    moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
      lineTo(points[i].x, points[i].y)
    }
  }
  drawPath(path, color, style = Stroke(width = strokeWidth))
}

private fun DrawScope.drawJunction(center: Offset, color: Color) {
  drawCircle(color = color, radius = 4.5f, center = center)
}

private fun DrawScope.drawGroundSymbol(top: Offset, color: Color) {
  drawLine(color, top, Offset(top.x, top.y + 10f), 2.5f)
  drawLine(color, Offset(top.x - 15f, top.y + 10f), Offset(top.x + 15f, top.y + 10f), 2.5f)
  drawLine(color, Offset(top.x - 9f, top.y + 16f), Offset(top.x + 9f, top.y + 16f), 2.2f)
  drawLine(color, Offset(top.x - 4f, top.y + 22f), Offset(top.x + 4f, top.y + 22f), 2f)
}

private fun DrawScope.drawLabel(
  textMeasurer: TextMeasurer,
  text: String,
  topLeft: Offset,
  color: Color,
  fontSizeSp: Float,
  fontWeight: FontWeight = FontWeight.Normal,
) {
  val measured =
    textMeasurer.measure(
      text = text,
      style =
        TextStyle(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = fontWeight,
          fontSize = fontSizeSp.sp,
          color = color,
        ),
    )
  drawText(measured, topLeft = topLeft)
}
