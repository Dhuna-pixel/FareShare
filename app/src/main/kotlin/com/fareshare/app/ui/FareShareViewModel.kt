package com.fareshare.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fareshare.app.data.FareShareRepository
import com.fareshare.app.data.SqliteFareShareRepository
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.FarePreset
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Formatters
import com.fareshare.app.model.HistoryFilterMode
import com.fareshare.app.model.RideEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class AppTab(val label: String) {
  HOME("Home"),
  HISTORY("History"),
  SPEND("Expenditure"),
  SETUP("Riders & Fares"),
}

data class RideDraftState(
  val editingRideId: Long? = null,
  val dateIso: String = LocalDate.now().toString(),
  val isSolo: Boolean = false,
  val selectedPresetId: Long? = null,
  val customAmountText: String = "",
  val customLabelText: String = "Custom Fare",
  val isCustomFare: Boolean = false,
  val selectedParticipantIds: Set<Long> = emptySet(),
  val payerId: Long? = null,
  val hasManualPayerSelection: Boolean = false,
  val note: String = "",
  val errorMessage: String? = null,
)

private data class LocalUiControls(
  val isLoaded: Boolean = false,
  val currentTab: AppTab = AppTab.HOME,
  val spendMonth: YearMonth = YearMonth.now(),
  val historyFilterMode: HistoryFilterMode = HistoryFilterMode.ALL,
  val historyRiderFilterId: Long? = null,
  val historyMonthFilter: YearMonth? = null,
  val rideDraft: RideDraftState? = null,
  val snackbarMessage: String? = null,
)

data class FareShareUiState(
  val isLoaded: Boolean = false,
  val snapshot: FareShareSnapshot = FareShareSnapshot(),
  val currentTab: AppTab = AppTab.HOME,
  val spendMonth: YearMonth = YearMonth.now(),
  val historyFilterMode: HistoryFilterMode = HistoryFilterMode.ALL,
  val historyRiderFilterId: Long? = null,
  val historyMonthFilter: YearMonth? = null,
  val rideDraft: RideDraftState? = null,
  val snackbarMessage: String? = null,
)

class FareShareViewModel(
  private val repository: FareShareRepository,
) : ViewModel() {

  private val controls = MutableStateFlow(LocalUiControls())

  val uiState: StateFlow<FareShareUiState> =
    combine(repository.snapshot, controls) { snapshot, ctrl ->
      FareShareUiState(
        isLoaded = ctrl.isLoaded,
        snapshot = snapshot,
        currentTab = ctrl.currentTab,
        spendMonth = ctrl.spendMonth,
        historyFilterMode = ctrl.historyFilterMode,
        historyRiderFilterId = ctrl.historyRiderFilterId,
        historyMonthFilter = ctrl.historyMonthFilter,
        rideDraft = ctrl.rideDraft,
        snackbarMessage = ctrl.snackbarMessage,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = FareShareUiState(),
    )

  init {
    viewModelScope.launch {
      repository.refresh()
      controls.update { it.copy(isLoaded = true) }
    }
  }

  fun selectTab(tab: AppTab) {
    controls.update { it.copy(currentTab = tab) }
  }

  fun clearSnackbar() {
    controls.update { it.copy(snackbarMessage = null) }
  }

  fun shiftSpendMonth(deltaMonths: Long) {
    controls.update { it.copy(spendMonth = it.spendMonth.plusMonths(deltaMonths)) }
  }

  fun resetSpendMonthToCurrent() {
    controls.update { it.copy(spendMonth = YearMonth.now()) }
  }

  fun setHistoryFilterMode(mode: HistoryFilterMode) {
    controls.update { it.copy(historyFilterMode = mode) }
  }

  fun setHistoryRiderFilter(riderId: Long?) {
    controls.update { it.copy(historyRiderFilterId = riderId) }
  }

  fun setHistoryMonthFilter(month: YearMonth?) {
    controls.update { it.copy(historyMonthFilter = month) }
  }

  fun openNewRideSheet(isSolo: Boolean) {
    val snap = repository.snapshot.value
    val me = snap.meRider
    val defaultPreset = snap.defaultPreset
    val activeIds = snap.activeRiders.map { it.id }.toSet()

    val participants = if (isSolo) {
      setOfNotNull(me?.id)
    } else {
      activeIds.ifEmpty { setOfNotNull(me?.id) }
    }

    val candidateRiders = snap.riders.filter { it.id in participants }
    val suggestedPayer = if (isSolo) {
      me?.id
    } else {
      FareShareCalculator.suggestNextPayer(candidateRiders, snap.rides)?.rider?.id ?: me?.id
    }

    controls.update {
      it.copy(
        rideDraft = RideDraftState(
          editingRideId = null,
          dateIso = LocalDate.now().toString(),
          isSolo = isSolo,
          selectedPresetId = defaultPreset?.id,
          isCustomFare = defaultPreset == null,
          customAmountText = defaultPreset?.let { p -> Formatters.formatCleanNumber(p.amount) } ?: "",
          customLabelText = defaultPreset?.label ?: "Custom Fare",
          selectedParticipantIds = participants,
          payerId = suggestedPayer,
          hasManualPayerSelection = false,
          note = "",
        )
      )
    }
  }

  fun openEditRideSheet(ride: RideEntry) {
    val snap = repository.snapshot.value
    val matchingPreset = snap.presets.firstOrNull {
      it.label.equals(ride.presetLabel, ignoreCase = true) && it.amount == ride.amount
    }

    controls.update {
      it.copy(
        rideDraft = RideDraftState(
          editingRideId = ride.id,
          dateIso = ride.dateIso,
          isSolo = ride.isSolo,
          selectedPresetId = matchingPreset?.id,
          isCustomFare = matchingPreset == null,
          customAmountText = Formatters.formatCleanNumber(ride.amount),
          customLabelText = ride.presetLabel.ifBlank { "Custom Fare" },
          selectedParticipantIds = ride.participantIds.toSet(),
          payerId = ride.payerId,
          hasManualPayerSelection = true,
          note = ride.note,
        )
      )
    }
  }

  fun dismissRideSheet() {
    controls.update { it.copy(rideDraft = null) }
  }

  fun updateDraftMode(isSolo: Boolean) {
    val snap = repository.snapshot.value
    val me = snap.meRider
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      if (isSolo) {
        ctrl.copy(
          rideDraft = draft.copy(
            isSolo = true,
            selectedParticipantIds = setOfNotNull(me?.id),
            payerId = me?.id,
            errorMessage = null,
          )
        )
      } else {
        val activeIds = snap.activeRiders.map { it.id }.toSet().ifEmpty { setOfNotNull(me?.id) }
        val candidates = snap.riders.filter { it.id in activeIds }
        val suggested = FareShareCalculator.suggestNextPayer(candidates, snap.rides)?.rider?.id ?: me?.id
        ctrl.copy(
          rideDraft = draft.copy(
            isSolo = false,
            selectedParticipantIds = activeIds,
            payerId = suggested,
            hasManualPayerSelection = false,
            errorMessage = null,
          )
        )
      }
    }
  }

  fun updateDraftDate(dateIso: String) {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      ctrl.copy(rideDraft = draft.copy(dateIso = dateIso, errorMessage = null))
    }
  }

  fun selectDraftPreset(preset: FarePreset) {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      ctrl.copy(
        rideDraft = draft.copy(
          selectedPresetId = preset.id,
          isCustomFare = false,
          customAmountText = Formatters.formatCleanNumber(preset.amount),
          customLabelText = preset.label,
          errorMessage = null,
        )
      )
    }
  }

  fun enableDraftCustomFare() {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      ctrl.copy(
        rideDraft = draft.copy(
          selectedPresetId = null,
          isCustomFare = true,
          customLabelText = if (draft.isCustomFare) draft.customLabelText else "Custom Fare",
          errorMessage = null,
        )
      )
    }
  }

  fun updateDraftCustomAmount(amountText: String) {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      ctrl.copy(rideDraft = draft.copy(customAmountText = amountText, errorMessage = null))
    }
  }

  fun updateDraftCustomLabel(labelText: String) {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      ctrl.copy(rideDraft = draft.copy(customLabelText = labelText, errorMessage = null))
    }
  }

  fun toggleDraftParticipant(riderId: Long) {
    val snap = repository.snapshot.value
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      if (draft.isSolo) return@update ctrl

      val updatedSet = if (riderId in draft.selectedParticipantIds) {
        draft.selectedParticipantIds - riderId
      } else {
        draft.selectedParticipantIds + riderId
      }

      val candidates = snap.riders.filter { it.id in updatedSet }
      val suggestedId = FareShareCalculator.suggestNextPayer(candidates, snap.rides)?.rider?.id

      val nextPayerId = when {
        updatedSet.isEmpty() -> null
        !draft.hasManualPayerSelection -> suggestedId ?: updatedSet.first()
        draft.payerId in updatedSet -> draft.payerId
        else -> suggestedId ?: updatedSet.first()
      }

      val keepManualFlag = draft.hasManualPayerSelection && (draft.payerId in updatedSet)

      ctrl.copy(
        rideDraft = draft.copy(
          selectedParticipantIds = updatedSet,
          payerId = nextPayerId,
          hasManualPayerSelection = keepManualFlag,
          errorMessage = null,
        )
      )
    }
  }

  fun selectDraftPayer(riderId: Long) {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      val updatedParticipants =
        if (draft.isSolo) setOf(riderId) else draft.selectedParticipantIds + riderId
      ctrl.copy(
        rideDraft = draft.copy(
          payerId = riderId,
          selectedParticipantIds = updatedParticipants,
          hasManualPayerSelection = true,
          errorMessage = null,
        )
      )
    }
  }

  fun updateDraftNote(note: String) {
    controls.update { ctrl ->
      val draft = ctrl.rideDraft ?: return@update ctrl
      ctrl.copy(rideDraft = draft.copy(note = note))
    }
  }

  fun addRiderInlineForDraft(name: String, isActive: Boolean = true) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return

    viewModelScope.launch {
      val newId = repository.addRider(trimmed, isActive)
      val snap = repository.snapshot.value
      controls.update { ctrl ->
        val draft = ctrl.rideDraft ?: return@update ctrl
        val updatedSet = draft.selectedParticipantIds + newId
        val candidates = snap.riders.filter { it.id in updatedSet }
        val suggested = FareShareCalculator.suggestNextPayer(candidates, snap.rides)?.rider?.id
        val nextPayer = if (draft.hasManualPayerSelection && draft.payerId != null) {
          draft.payerId
        } else {
          suggested ?: newId
        }
        ctrl.copy(
          rideDraft = draft.copy(
            selectedParticipantIds = updatedSet,
            payerId = nextPayer,
            errorMessage = null,
          )
        )
      }
    }
  }

  fun commitRideDraft() {
    val snap = repository.snapshot.value
    val draft = controls.value.rideDraft ?: return
    val me = snap.meRider

    val selectedPreset = snap.presets.firstOrNull { it.id == draft.selectedPresetId }
    val amount = if (!draft.isCustomFare && selectedPreset != null) {
      selectedPreset.amount
    } else {
      draft.customAmountText.trim().toDoubleOrNull()
    }

    if (amount == null || amount <= 0.0) {
      controls.update {
        it.copy(rideDraft = draft.copy(errorMessage = "Please select a common fare or enter a valid ₹ amount."))
      }
      return
    }

    val label = if (!draft.isCustomFare && selectedPreset != null) {
      selectedPreset.label
    } else {
      draft.customLabelText.trim().ifEmpty { "Custom Fare" }
    }

    if (draft.isSolo) {
      val soloPayerId = me?.id ?: snap.riders.firstOrNull()?.id ?: return
      viewModelScope.launch {
        repository.saveRide(
          existingId = draft.editingRideId,
          dateIso = draft.dateIso,
          isSolo = true,
          payerId = soloPayerId,
          participantIds = listOf(soloPayerId),
          amount = amount,
          presetLabel = label,
          note = draft.note,
        )
        controls.update {
          it.copy(
            rideDraft = null,
            snackbarMessage = "Solo ride saved (${Formatters.formatRupees(amount)})",
          )
        }
      }
    } else {
      if (draft.selectedParticipantIds.size < 2) {
        controls.update {
          it.copy(
            rideDraft = draft.copy(
              errorMessage = "Select at least 2 people for a shared ride (or switch to Solo)."
            )
          )
        }
        return
      }
      val payerId = draft.payerId
      if (payerId == null || payerId !in draft.selectedParticipantIds) {
        controls.update {
          it.copy(rideDraft = draft.copy(errorMessage = "Please choose who paid the fare."))
        }
        return
      }

      val payerName = snap.riders.firstOrNull { it.id == payerId }?.name ?: "Rider"
      viewModelScope.launch {
        repository.saveRide(
          existingId = draft.editingRideId,
          dateIso = draft.dateIso,
          isSolo = false,
          payerId = payerId,
          participantIds = draft.selectedParticipantIds.toList(),
          amount = amount,
          presetLabel = label,
          note = draft.note,
        )
        controls.update {
          it.copy(
            rideDraft = null,
            snackbarMessage = "Shared ride saved • Paid by $payerName (${Formatters.formatRupees(amount)})",
          )
        }
      }
    }
  }

  fun deleteRide(rideId: Long) {
    viewModelScope.launch {
      repository.deleteRide(rideId)
      controls.update { it.copy(snackbarMessage = "Ride deleted") }
    }
  }

  fun addRider(name: String, isActive: Boolean = true) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      repository.addRider(trimmed, isActive)
      val modeNote = if (isActive) "daily stack" else "occasional group stack"
      controls.update { it.copy(snackbarMessage = "Added $trimmed ($modeNote)") }
    }
  }

  fun updateRider(id: Long, name: String, isActive: Boolean) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      repository.updateRider(id, trimmed, isActive)
    }
  }

  fun addPreset(label: String, amount: Double, iconKey: String, makeDefault: Boolean) {
    val trimmed = label.trim()
    if (trimmed.isEmpty() || amount <= 0.0) return
    viewModelScope.launch {
      val newId = repository.addPreset(trimmed, amount, iconKey, makeDefault)
      // If Log Ride sheet is open, auto-select the newly created preset
      val latestPreset = repository.snapshot.value.presets.firstOrNull { it.id == newId }
      controls.update { ctrl ->
        val updatedDraft = if (ctrl.rideDraft != null && latestPreset != null) {
          ctrl.rideDraft.copy(
            selectedPresetId = latestPreset.id,
            isCustomFare = false,
            customAmountText = Formatters.formatCleanNumber(latestPreset.amount),
            customLabelText = latestPreset.label,
            errorMessage = null,
          )
        } else {
          ctrl.rideDraft
        }
        ctrl.copy(
          rideDraft = updatedDraft,
          snackbarMessage = "Saved common fare: $trimmed (${Formatters.formatRupees(amount)})",
        )
      }
    }
  }

  fun updatePreset(
    id: Long,
    label: String,
    amount: Double,
    iconKey: String,
    makeDefault: Boolean,
  ) {
    val trimmed = label.trim()
    if (trimmed.isEmpty() || amount <= 0.0) return
    viewModelScope.launch {
      repository.updatePreset(id, trimmed, amount, iconKey, makeDefault)
    }
  }

  fun setDefaultPreset(id: Long) {
    viewModelScope.launch {
      repository.setDefaultPreset(id)
      controls.update { it.copy(snackbarMessage = "Default common fare updated") }
    }
  }

  fun deletePreset(id: Long) {
    viewModelScope.launch {
      repository.deletePreset(id)
      controls.update { it.copy(snackbarMessage = "Common fare removed") }
    }
  }

  class Factory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return FareShareViewModel(SqliteFareShareRepository.getInstance(context)) as T
    }
  }
}
