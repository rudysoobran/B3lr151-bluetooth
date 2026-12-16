package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ComponentId
import com.example.data.DetailedWireConnection
import com.example.data.ModulePinSpec
import com.example.data.SchematicComponentSpec
import com.example.data.SchematicLayer
import com.example.ui.WorkbenchUiState
import com.example.ui.components.InteractiveSchematicCanvas

@Composable
fun SchematicScreen(
  uiState: WorkbenchUiState,
  components: List<SchematicComponentSpec>,
  detailedWireList: List<DetailedWireConnection>,
  modulePins: List<ModulePinSpec>,
  onSelectLayer: (SchematicLayer) -> Unit,
  onSelectComponent: (ComponentId) -> Unit,
  onSelectPin: (String?) -> Unit,
  onOpenFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedComponent =
    components.firstOrNull { it.id == uiState.selectedComponentId } ?: components.first()

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("schematic_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item { HeroModuleBanner() }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Dual-USB HID to Bluetooth Schematic",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          FilledTonalButton(
            onClick = onOpenFullscreen,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("open_fullscreen_wiring_button"),
          ) {
            Icon(
              Icons.Default.Fullscreen,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Full Screen", style = MaterialTheme.typography.labelMedium)
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SchematicLayer.entries.forEach { layer ->
            FilterChip(
              selected = uiState.activeLayer == layer,
              onClick = { onSelectLayer(layer) },
              label = { Text(layer.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
              modifier = Modifier.testTag("layer_chip_${layer.name.lowercase()}"),
            )
          }
        }
      }
    }

    item {
      InteractiveSchematicCanvas(
        activeLayer = uiState.activeLayer,
        selectedComponentId = uiState.selectedComponentId,
        onSelectComponent = onSelectComponent,
        onOpenFullscreen = onOpenFullscreen,
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        components.forEach { comp ->
          val isSelected = comp.id == uiState.selectedComponentId
          Surface(
            shape = RoundedCornerShape(10.dp),
            color =
              if (isSelected) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .clickable { onSelectComponent(comp.id) }
                .border(
                  width = 1.dp,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.outline,
                  shape = RoundedCornerShape(10.dp),
                )
                .testTag("select_comp_${comp.id.name.lowercase()}"),
          ) {
            Text(
              text = comp.title.substringBefore(" ("),
              style = MaterialTheme.typography.labelMedium,
              color =
                if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }
        }
      }
    }

    item { ComponentInspectorCard(component = selectedComponent) }

    // Point-to-point Wire Netlist Matrix
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Point-to-Point Wiring Matrix (Netlist)",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Exact pin-to-pin wire gauge, inline components, and B3LR151 critical links.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    items(detailedWireList, key = { it.netName }) { wire ->
      WireNetlistCard(wire = wire)
    }

    item {
      Text(
        text = "B3LR151 Pinout & Probing Reference",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    items(modulePins, key = { it.pinLabel }) { pin ->
      val isExpanded = uiState.selectedPinLabel == pin.pinLabel
      PinMappingRow(
        pin = pin,
        isExpanded = isExpanded,
        onClick = { onSelectPin(if (isExpanded) null else pin.pinLabel) },
      )
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun HeroModuleBanner() {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(168.dp)) {
        Image(
          painter = painterResource(id = R.drawable.img_workbench_hero),
          contentDescription = "Dual USB Keyboard and Mouse to B3LR151 Bluetooth Bridge",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    )
                )
              )
        )
        Row(
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SpecBadge("2x USB-A (F)", Icons.Default.Keyboard, MaterialTheme.colorScheme.tertiary)
          SpecBadge("MOUSE + KB", Icons.Default.Mouse, MaterialTheme.colorScheme.secondary)
          SpecBadge("BT 5.0", Icons.Default.Bluetooth, MaterialTheme.colorScheme.primary)
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
          Text(
            text = "Wired KB + Mouse -> Bluetooth",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "2x Female USB-A -> SL2.1A Hub -> RP2040 Host -> B3LR151 -> PC",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        QuickStat("Inputs", "2x USB-A (F)")
        QuickStat("Host MCU", "RP2040 + SL2.1A")
        QuickStat("B3LR151", "3.3V LDO + TP2/3")
      }
    }
  }
}

@Composable
private fun SpecBadge(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
    shape = RoundedCornerShape(8.dp),
    modifier = Modifier.border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
      Spacer(modifier = Modifier.width(4.dp))
      Text(text = text, style = MaterialTheme.typography.labelSmall, color = tint)
    }
  }
}

@Composable
private fun QuickStat(label: String, value: String) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun ComponentInspectorCard(component: SchematicComponentSpec) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        .testTag("component_inspector_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Default.Memory,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = component.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${component.partNumber}  •  ${component.voltageRating}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      Text(
        text = component.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "TERMINAL CONNECTIONS",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        component.pinConnections.forEach { conn ->
          Row(verticalAlignment = Alignment.Top) {
            Icon(
              Icons.Default.Cable,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.padding(top = 2.dp).size(15.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = conn,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            Icons.Default.Warning,
            contentDescription = "Engineering note",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = component.engineeringNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun WireNetlistCard(wire: DetailedWireConnection) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color =
            if (wire.isB3lr151Critical) MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outline,
          shape = RoundedCornerShape(14.dp),
        ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = wire.netName,
          style = MaterialTheme.typography.labelLarge,
          color =
            if (wire.isB3lr151Critical) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        if (wire.isB3lr151Critical) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = "B3LR151 NET",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
        }
      }
      Text(
        text = "FROM: ${wire.fromPoint}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "VIA:  ${wire.inlinePart}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.tertiary,
      )
      Text(
        text = "TO:   ${wire.toPoint}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Text(
        text = "${wire.wireSpec}  •  ${wire.signalRole}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun PinMappingRow(
  pin: ModulePinSpec,
  isExpanded: Boolean,
  onClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color =
            if (pin.isCriticalWarning) MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outline,
          shape = RoundedCornerShape(14.dp),
        )
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag("pin_row_${pin.pinLabel}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            imageVector = if (pin.isCriticalWarning) Icons.Default.Warning else Icons.Default.CheckCircle,
            contentDescription = null,
            tint =
              if (pin.isCriticalWarning) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = pin.pinLabel,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = pin.function,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = pin.voltage,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = "-> ${pin.targetConnection}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )

      AnimatedVisibility(visible = isExpanded) {
        Column(
          modifier = Modifier.padding(top = 6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          Text(
            text = "Wire Color Hint: ${pin.wireColorHint}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Multimeter Clue: ${pin.multimeterClue}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
