package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AssemblyStep
import com.example.data.BomCategory
import com.example.data.BomItem
import com.example.data.CircuitExplanationBlock
import com.example.data.ComponentId
import com.example.data.DetailedWireConnection
import com.example.data.DriverCommand
import com.example.data.ModulePinSpec
import com.example.data.MultimeterClueOption
import com.example.data.SchematicComponentSpec
import com.example.data.SchematicLayer
import com.example.data.WorkbenchRepository
import com.example.data.WorkbenchTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkbenchUiState(
  val activeTab: WorkbenchTab = WorkbenchTab.SCHEMATIC,
  val activeLayer: SchematicLayer = SchematicLayer.ALL,
  val selectedComponentId: ComponentId = ComponentId.B3LR151_MODULE,
  val selectedPinLabel: String? = null,
  val selectedClueId: String = "clue_gnd",
  val bomFilter: BomCategory? = null,
  val checkedBomIds: Set<String> = emptySet(),
  val completedStepIds: Set<String> = emptySet(),
  val smokeTestPassed: Boolean = false,
  val expandedStepIds: Set<String> = setOf("step_1", "step_6"),
  val isFullscreenSchematic: Boolean = false,
)

class WorkbenchViewModel(private val repository: WorkbenchRepository) : ViewModel() {

  private val localUiState = MutableStateFlow(WorkbenchUiState())

  val uiState: StateFlow<WorkbenchUiState> =
    combine(
        localUiState,
        repository.checkedBomIdsFlow,
        repository.completedStepIdsFlow,
        repository.smokeTestPassedFlow,
      ) { local, checkedBom, completedSteps, smokeTest ->
        local.copy(
          checkedBomIds = checkedBom,
          completedStepIds = completedSteps,
          smokeTestPassed = smokeTest,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkbenchUiState(),
      )

  val schematicComponents: List<SchematicComponentSpec> = repository.schematicComponents
  val detailedWireList: List<DetailedWireConnection> = repository.detailedWireList
  val modulePins: List<ModulePinSpec> = repository.modulePins
  val explanationBlocks: List<CircuitExplanationBlock> = repository.explanationBlocks
  val multimeterClues: List<MultimeterClueOption> = repository.multimeterClues
  val bomItems: List<BomItem> = repository.bomItems
  val assemblySteps: List<AssemblyStep> = repository.assemblySteps
  val driverCommands: List<DriverCommand> = repository.driverCommands

  fun selectTab(tab: WorkbenchTab) {
    localUiState.value = localUiState.value.copy(activeTab = tab)
  }

  fun setFullscreenSchematic(fullscreen: Boolean) {
    localUiState.value = localUiState.value.copy(isFullscreenSchematic = fullscreen)
  }

  fun selectLayer(layer: SchematicLayer) {
    localUiState.value = localUiState.value.copy(activeLayer = layer)
  }

  fun selectComponent(componentId: ComponentId) {
    localUiState.value =
      localUiState.value.copy(selectedComponentId = componentId, selectedPinLabel = null)
  }

  fun selectPin(pinLabel: String?) {
    localUiState.value =
      localUiState.value.copy(
        selectedComponentId = ComponentId.B3LR151_MODULE,
        selectedPinLabel = pinLabel,
      )
  }

  fun selectMultimeterClue(clueId: String) {
    localUiState.value = localUiState.value.copy(selectedClueId = clueId)
  }

  fun selectBomFilter(category: BomCategory?) {
    localUiState.value = localUiState.value.copy(bomFilter = category)
  }

  fun toggleStepExpanded(stepId: String) {
    val current = localUiState.value.expandedStepIds
    val updated = if (stepId in current) current - stepId else current + stepId
    localUiState.value = localUiState.value.copy(expandedStepIds = updated)
  }

  fun toggleBomItem(itemId: String) {
    viewModelScope.launch { repository.toggleBomItem(itemId) }
  }

  fun toggleStepCompleted(stepId: String) {
    viewModelScope.launch { repository.toggleStepCompleted(stepId) }
  }

  fun setSmokeTestPassed(passed: Boolean) {
    viewModelScope.launch { repository.setSmokeTestPassed(passed) }
  }

  fun resetBuildProgress() {
    viewModelScope.launch { repository.resetBuildProgress() }
  }

  class Factory(private val repository: WorkbenchRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(WorkbenchViewModel::class.java)) {
        return WorkbenchViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
