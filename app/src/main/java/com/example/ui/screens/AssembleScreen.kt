package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AssemblyStep
import com.example.data.DriverCommand
import com.example.ui.WorkbenchUiState

@Composable
fun AssembleScreen(
  uiState: WorkbenchUiState,
  steps: List<AssemblyStep>,
  driverCommands: List<DriverCommand>,
  onToggleStepExpanded: (String) -> Unit,
  onToggleStepCompleted: (String) -> Unit,
  onSetSmokeTestPassed: (Boolean) -> Unit,
  onResetProgress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedCount = steps.count { it.id in uiState.completedStepIds }
  val progress = if (steps.isEmpty()) 0f else completedCount.toFloat() / steps.size
  var showResetDialog by remember { mutableStateOf(false) }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Reset Build Progress?") },
      text = {
        Text("This clears all checked parts, completed assembly steps, and your 3.3V smoke-test status.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onResetProgress()
            showResetDialog = false
          }
        ) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
      },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("assemble_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Assembly Progress Header
    item {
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
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Step-by-Step Assembly",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$completedCount of ${steps.size} steps complete • ~72 min build",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { showResetDialog = true },
              modifier = Modifier.size(48.dp).testTag("reset_progress_button"),
            ) {
              Icon(
                Icons.Default.RestartAlt,
                contentDescription = "Reset build progress",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )

          // Safety Smoke-Test Gate Switch
          Surface(
            color =
              if (uiState.smokeTestPassed) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
              else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector =
                    if (uiState.smokeTestPassed) Icons.Default.VerifiedUser
                    else Icons.Default.Warning,
                  contentDescription = null,
                  tint =
                    if (uiState.smokeTestPassed) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "3.3V Smoke Test Gate",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text =
                      if (uiState.smokeTestPassed) "Verified 3.30V LDO output before module wiring"
                      else "Measure 3.25–3.35V on LDO VOUT before connecting B3LR151",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = uiState.smokeTestPassed,
                onCheckedChange = onSetSmokeTestPassed,
                modifier = Modifier.testTag("smoke_test_switch"),
              )
            }
          }
        }
      }
    }

    // 2. Numbered Assembly Steps
    items(steps, key = { it.id }) { step ->
      val isExpanded = step.id in uiState.expandedStepIds
      val isCompleted = step.id in uiState.completedStepIds
      AssemblyStepCard(
        step = step,
        isExpanded = isExpanded,
        isCompleted = isCompleted,
        onToggleExpand = { onToggleStepExpanded(step.id) },
        onToggleComplete = { onToggleStepCompleted(step.id) },
      )
    }

    // 3. OS Driver & Verification Reference
    item {
      DriverVerificationCard(commands = driverCommands)
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun AssemblyStepCard(
  step: AssemblyStep,
  isExpanded: Boolean,
  isCompleted: Boolean,
  onToggleExpand: () -> Unit,
  onToggleComplete: () -> Unit,
) {
  val borderColor =
    when {
      isCompleted -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
      step.isSmokeTestGate -> MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
      isExpanded -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
      else -> MaterialTheme.colorScheme.outline
    }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.2.dp, borderColor, RoundedCornerShape(16.dp))
        .testTag("assembly_step_${step.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color =
            if (isCompleted) MaterialTheme.colorScheme.tertiary
            else if (step.isSmokeTestGate) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            if (isCompleted) {
              Icon(
                Icons.Default.Check,
                contentDescription = "Step completed",
                tint = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.size(18.dp),
              )
            } else {
              Text(
                text = "${step.stepNumber}",
                style = MaterialTheme.typography.labelLarge,
                color =
                  if (step.isSmokeTestGate) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${step.phase}  •  ~${step.estimatedMinutes} min",
            style = MaterialTheme.typography.labelSmall,
            color =
              if (step.isSmokeTestGate) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = step.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Icon(
          imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (isExpanded) "Collapse step" else "Expand step",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(24.dp),
        )
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = step.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outline)

          step.instructions.forEachIndexed { idx, line ->
            Row(verticalAlignment = Alignment.Top) {
              Text(
                text = "${idx + 1}.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(22.dp),
              )
              Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
            }
          }

          step.wiringCheck?.let { check ->
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "WIRING CHECK: $check",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          step.safetyWarning?.let { warning ->
            Surface(
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  Icons.Default.Warning,
                  contentDescription = "Safety warning",
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = warning,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            if (isCompleted) {
              OutlinedButton(
                onClick = onToggleComplete,
                modifier = Modifier.testTag("complete_step_btn_${step.id}"),
              ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Completed (Tap to Undo)")
              }
            } else {
              Button(
                onClick = onToggleComplete,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.testTag("complete_step_btn_${step.id}"),
              ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mark Step Done")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DriverVerificationCard(commands: List<DriverCommand>) {
  val context = LocalContext.current
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Default.Terminal,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "OS Enumeration & Driver Checks",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      commands.forEach { cmd ->
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = cmd.osName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
              )
              IconButton(
                onClick = { copyCommand(context, cmd.commandOrPath) },
                modifier = Modifier.size(36.dp),
              ) {
                Icon(
                  Icons.Default.ContentCopy,
                  contentDescription = "Copy command",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = cmd.commandOrPath,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Expected: ${cmd.expectedResult}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

private fun copyCommand(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText("B3LR151 Command", text))
  Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}
