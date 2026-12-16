package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.BomCategory
import com.example.data.BomItem
import com.example.ui.WorkbenchUiState

@Composable
fun PartsScreen(
  uiState: WorkbenchUiState,
  bomItems: List<BomItem>,
  onSelectFilter: (BomCategory?) -> Unit,
  onToggleBomItem: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredItems =
    if (uiState.bomFilter == null) bomItems
    else bomItems.filter { it.category == uiState.bomFilter }

  val checkedCount = bomItems.count { it.id in uiState.checkedBomIds }
  val progress = if (bomItems.isEmpty()) 0f else checkedCount.toFloat() / bomItems.size

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("parts_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Default.Build,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Bill of Materials & Tools",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = "$checkedCount / ${bomItems.size} ready",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.tertiary,
            )
          }

          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = uiState.bomFilter == null,
              onClick = { onSelectFilter(null) },
              label = { Text("All (${bomItems.size})") },
              modifier = Modifier.testTag("bom_filter_all"),
            )
            BomCategory.entries.forEach { cat ->
              val count = bomItems.count { it.category == cat }
              FilterChip(
                selected = uiState.bomFilter == cat,
                onClick = { onSelectFilter(cat) },
                label = { Text("${cat.label} ($count)") },
                modifier = Modifier.testTag("bom_filter_${cat.name.lowercase()}"),
              )
            }
          }
        }
      }
    }

    items(filteredItems, key = { it.id }) { item ->
      val isChecked = item.id in uiState.checkedBomIds
      BomItemCard(
        item = item,
        isChecked = isChecked,
        onToggle = { onToggleBomItem(item.id) },
      )
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun BomItemCard(
  item: BomItem,
  isChecked: Boolean,
  onToggle: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isChecked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.surface
      ),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          1.dp,
          if (isChecked) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outline,
          RoundedCornerShape(14.dp),
        )
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onToggle)
        .testTag("bom_card_${item.id}"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Checkbox(
        checked = isChecked,
        onCheckedChange = { onToggle() },
        colors =
          CheckboxDefaults.colors(
            checkedColor = MaterialTheme.colorScheme.tertiary,
            checkmarkColor = MaterialTheme.colorScheme.onTertiary,
          ),
        modifier = Modifier.testTag("bom_checkbox_${item.id}"),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = item.quantity,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Text(
          text = item.spec,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = item.purpose,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(verticalAlignment = Alignment.Top) {
          Icon(
            imageVector = if (item.isCritical) Icons.Default.Warning else Icons.Default.Lightbulb,
            contentDescription = null,
            tint =
              if (item.isCritical) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 2.dp).size(14.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = item.substituteTip,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
