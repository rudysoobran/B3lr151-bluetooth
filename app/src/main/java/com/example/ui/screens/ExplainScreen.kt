package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CircuitExplanationBlock
import com.example.data.MultimeterClueOption
import com.example.ui.WorkbenchUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExplainScreen(
  uiState: WorkbenchUiState,
  explanationBlocks: List<CircuitExplanationBlock>,
  multimeterClues: List<MultimeterClueOption>,
  onSelectClue: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedClue =
    multimeterClues.firstOrNull { it.id == uiState.selectedClueId } ?: multimeterClues.first()

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("explain_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Signal & Power Architecture Overview
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "How the Dual-USB Bridge Works",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text =
            "Wired keyboards and mice are USB Devices—and so is the B3LR151. An RP2040 MCU + SL2.1A Hub acts as the USB Host bridge, reading HID reports from two female USB-A sockets and streaming them wirelessly to your PC via the B3LR151.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SignalFlowSummaryCard()
      }
    }

    // 2. Engineering Deep-Dive Cards
    items(explanationBlocks, key = { it.id }) { block ->
      ExplanationCard(block = block)
    }

    // 3. Interactive Multimeter Pin-Finder Lab
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier =
          Modifier.fillMaxWidth()
            .border(
              1.5.dp,
              MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
              RoundedCornerShape(18.dp),
            )
            .testTag("multimeter_pin_finder"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.Build,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Interactive Multimeter Pin-Finder",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Select what your multimeter measures on an unlabeled TV harness pin:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            multimeterClues.forEach { clue ->
              val isSelected = clue.id == selectedClue.id
              Surface(
                shape = RoundedCornerShape(10.dp),
                color =
                  if (isSelected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surface,
                modifier =
                  Modifier.clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectClue(clue.id) }
                    .border(
                      1.dp,
                      if (isSelected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline,
                      RoundedCornerShape(10.dp),
                    )
                    .testTag("clue_option_${clue.id}"),
              ) {
                Text(
                  text = clue.observationTitle,
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline)

          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Likely Pin: ${selectedClue.likelyPin}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.tertiary,
                )
              }
              Text(
                text = "Probe Setup: ${selectedClue.probeSetup}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
              )
              Text(
                text = selectedClue.verificationSteps,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Default.Info,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = selectedClue.confidenceNote,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun SignalFlowSummaryCard() {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "THREE-STAGE BRIDGE ARCHITECTURE",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      FlowPathRow(
        pathName = "Peripheral Input Path (Keyboard + Mouse)",
        nodes = listOf("J1/J2 USB-A (F)", "SL2.1A Hub", "GPIO12/13 PIO", "RP2040 Host"),
        accent = MaterialTheme.colorScheme.tertiary,
      )
      FlowPathRow(
        pathName = "B3LR151 Radio & Wireless Output",
        nodes = listOf("TP2/TP3 + 22Ω", "B3LR151 (3.3V)", "2.4GHz ANT", "PC Bluetooth"),
        accent = MaterialTheme.colorScheme.secondary,
      )
      FlowPathRow(
        pathName = "Power Isolation Path",
        nodes = listOf("5V USB-C + 1A F1", "J1/J2 + Pico VSYS", "AMS1117-3.3", "B3LR151 VCC"),
        accent = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowPathRow(
  pathName: String,
  nodes: List<String>,
  accent: androidx.compose.ui.graphics.Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = pathName,
      style = MaterialTheme.typography.labelMedium,
      color = accent,
      fontWeight = FontWeight.Bold,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      nodes.forEachIndexed { index, node ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(6.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(text = node, style = MaterialTheme.typography.labelSmall, color = accent)
          }
          if (index < nodes.lastIndex) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 2.dp).size(14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExplanationCard(block: CircuitExplanationBlock) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(6.dp),
      ) {
        Text(
          text = block.badge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      Text(
        text = block.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = block.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary,
      )

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        block.keyFacts.forEach { fact ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.ElectricBolt,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = fact,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      block.detailParagraphs.forEach { para ->
        Text(
          text = para,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      block.warningTip?.let { tip ->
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
              contentDescription = "Warning",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = tip,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}
