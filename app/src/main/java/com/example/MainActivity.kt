package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WorkbenchRepository
import com.example.data.WorkbenchTab
import com.example.ui.WorkbenchViewModel
import com.example.ui.components.FullscreenSchematicOverlay
import com.example.ui.screens.AssembleScreen
import com.example.ui.screens.ExplainScreen
import com.example.ui.screens.PartsScreen
import com.example.ui.screens.SchematicScreen
import com.example.ui.theme.B3LR151LabTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val repository = WorkbenchRepository(applicationContext)
    val viewModelFactory = WorkbenchViewModel.Factory(repository)

    setContent {
      B3LR151LabTheme {
        val viewModel: WorkbenchViewModel = viewModel(factory = viewModelFactory)
        B3LR151WorkbenchApp(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun B3LR151WorkbenchApp(viewModel: WorkbenchViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  // Exit full-screen wiring first on back press, otherwise return from secondary tabs to Schematic
  BackHandler(enabled = uiState.isFullscreenSchematic) {
    viewModel.setFullscreenSchematic(false)
  }
  BackHandler(enabled = !uiState.isFullscreenSchematic && uiState.activeTab != WorkbenchTab.SCHEMATIC) {
    viewModel.selectTab(WorkbenchTab.SCHEMATIC)
  }

  val completedSteps = uiState.completedStepIds.size
  val totalSteps = viewModel.assemblySteps.size
  val selectedComponent =
    viewModel.schematicComponents.firstOrNull { it.id == uiState.selectedComponentId }
      ?: viewModel.schematicComponents.first()

  if (uiState.isFullscreenSchematic) {
    FullscreenSchematicOverlay(
      activeLayer = uiState.activeLayer,
      selectedComponent = selectedComponent,
      onSelectLayer = viewModel::selectLayer,
      onSelectComponent = viewModel::selectComponent,
      onExitFullscreen = { viewModel.setFullscreenSchematic(false) },
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 680.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "B3LR151 Lab",
                style = MaterialTheme.typography.titleLarge,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = "KB+Mouse -> BT",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
              }
            }
          },
          actions = {
            Surface(
              color =
                if (completedSteps == totalSteps && totalSteps > 0)
                  MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.padding(end = 12.dp),
            ) {
              Text(
                text = "$completedSteps/$totalSteps built",
                style = MaterialTheme.typography.labelMedium,
                color =
                  if (completedSteps == totalSteps && totalSteps > 0)
                    MaterialTheme.colorScheme.onTertiaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
        )
      },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            WorkbenchTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            WorkbenchTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp)) {
            when (uiState.activeTab) {
              WorkbenchTab.SCHEMATIC ->
                SchematicScreen(
                  uiState = uiState,
                  components = viewModel.schematicComponents,
                  detailedWireList = viewModel.detailedWireList,
                  modulePins = viewModel.modulePins,
                  onSelectLayer = viewModel::selectLayer,
                  onSelectComponent = viewModel::selectComponent,
                  onSelectPin = viewModel::selectPin,
                  onOpenFullscreen = { viewModel.setFullscreenSchematic(true) },
                )
              WorkbenchTab.EXPLAIN ->
                ExplainScreen(
                  uiState = uiState,
                  explanationBlocks = viewModel.explanationBlocks,
                  multimeterClues = viewModel.multimeterClues,
                  onSelectClue = viewModel::selectMultimeterClue,
                )
              WorkbenchTab.PARTS ->
                PartsScreen(
                  uiState = uiState,
                  bomItems = viewModel.bomItems,
                  onSelectFilter = viewModel::selectBomFilter,
                  onToggleBomItem = viewModel::toggleBomItem,
                )
              WorkbenchTab.ASSEMBLE ->
                AssembleScreen(
                  uiState = uiState,
                  steps = viewModel.assemblySteps,
                  driverCommands = viewModel.driverCommands,
                  onToggleStepExpanded = viewModel::toggleStepExpanded,
                  onToggleStepCompleted = viewModel::toggleStepCompleted,
                  onSetSmokeTestPassed = viewModel::setSmokeTestPassed,
                  onResetProgress = viewModel::resetBuildProgress,
                )
            }
          }
        }
      }
    }
  }
}

private fun tabIcon(tab: WorkbenchTab, selected: Boolean) =
  when (tab) {
    WorkbenchTab.SCHEMATIC -> if (selected) Icons.Filled.AccountTree else Icons.Outlined.AccountTree
    WorkbenchTab.EXPLAIN -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    WorkbenchTab.PARTS -> if (selected) Icons.Filled.Checklist else Icons.Outlined.Checklist
    WorkbenchTab.ASSEMBLE -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
  }
