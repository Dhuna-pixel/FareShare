package com.fareshare.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.FarePreset
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Formatters
import com.fareshare.app.ui.RideDraftState
import com.fareshare.app.ui.components.iconForPresetKey
import com.fareshare.app.ui.theme.LocalAccentColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogRideSheet(
  draft: RideDraftState,
  snapshot: FareShareSnapshot,
  onDismiss: () -> Unit,
  onChangeMode: (Boolean) -> Unit,
  onChangeDate: (String) -> Unit,
  onSelectPreset: (FarePreset) -> Unit,
  onEnableCustomFare: () -> Unit,
  onChangeCustomAmount: (String) -> Unit,
  onChangeCustomLabel: (String) -> Unit,
  onToggleParticipant: (Long) -> Unit,
  onSelectPayer: (Long) -> Unit,
  onChangeNote: (String) -> Unit,
  onAddRiderInline: (name: String, isDaily: Boolean) -> Unit,
  onSaveNewPresetInline: (label: String, amount: Double) -> Unit,
  onCommit: () -> Unit,
) {
  val accents = LocalAccentColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showDatePicker by remember { mutableStateOf(false) }
  var showAddRiderDialog by remember { mutableStateOf(false) }
  var showAddPresetDialog by remember { mutableStateOf(false) }

  // Available riders: daily commuters first (pre-selected by default), then occasional commuters
  val selectableRiders = remember(snapshot.riders) {
    snapshot.riders.sortedWith(
      compareByDescending<com.fareshare.app.model.Rider> { it.isMe }
        .thenByDescending { it.isActive }
        .thenBy { it.createdAtMillis }
    )
  }

  val selectedRiders = remember(selectableRiders, draft.selectedParticipantIds) {
    selectableRiders.filter { it.id in draft.selectedParticipantIds }
  }

  val liveSuggestion = remember(selectedRiders, snapshot.rides, draft.isSolo) {
    if (!draft.isSolo && selectedRiders.size >= 2) {
      FareShareCalculator.suggestNextPayer(selectedRiders, snapshot.rides)
    } else {
      null
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Title & Date selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (draft.editingRideId == null) "Log Commute" else "Edit Commute",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )

        OutlinedButton(
          onClick = { showDatePicker = true },
          shape = RoundedCornerShape(50),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = Formatters.formatRelativeOrShortDate(draft.dateIso),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // Shared vs Solo Mode Toggle
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = !draft.isSolo,
          onClick = { onChangeMode(false) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          icon = {
            Icon(
              imageVector = Icons.Outlined.Groups,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
        ) {
          Text("Shared", fontWeight = FontWeight.Bold)
        }

        SegmentedButton(
          selected = draft.isSolo,
          onClick = { onChangeMode(true) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          icon = {
            Icon(
              imageVector = Icons.Outlined.Person,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
        ) {
          Text("Solo", fontWeight = FontWeight.Bold)
        }
      }

      // 1. Common Fare Presets (1-Tap, No Typing)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "1. Select Fare (1 Tap)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          snapshot.presets.forEach { preset ->
            val isSelected = !draft.isCustomFare && draft.selectedPresetId == preset.id
            FilterChip(
              selected = isSelected,
              onClick = { onSelectPreset(preset) },
              leadingIcon = {
                Icon(
                  imageVector = if (isSelected) {
                    Icons.Outlined.Check
                  } else {
                    iconForPresetKey(preset.iconKey)
                  },
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              },
              label = {
                Text(
                  text = "${preset.label} • ${Formatters.formatRupees(preset.amount)}",
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
              },
            )
          }

          FilterChip(
            selected = draft.isCustomFare,
            onClick = onEnableCustomFare,
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text("Custom ₹") },
          )

          AssistChip(
            onClick = { showAddPresetDialog = true },
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text("Save Fare") },
          )
        }

        if (draft.isCustomFare) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = draft.customAmountText,
              onValueChange = onChangeCustomAmount,
              label = { Text("Amount (₹)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = draft.customLabelText,
              onValueChange = onChangeCustomLabel,
              label = { Text("Ride Type") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
              ),
              modifier = Modifier.weight(1.2f),
            )
          }

          val typedAmount = draft.customAmountText.trim().toDoubleOrNull()
          if (typedAmount != null && typedAmount > 0 && draft.customLabelText.isNotBlank()) {
            TextButton(
              onClick = { onSaveNewPresetInline(draft.customLabelText.trim(), typedAmount) },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.BookmarkAdd,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Save \"${draft.customLabelText.trim()} • ${Formatters.formatRupees(typedAmount)}\" as a Common Fare")
            }
          }
        }
      }

      if (!draft.isSolo) {
        HorizontalDivider()

        // 2. Who shared the ride today?
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "2. Who shared the ride?",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            selectableRiders.forEach { rider ->
              val isSelected = rider.id in draft.selectedParticipantIds
              FilterChip(
                selected = isSelected,
                onClick = { onToggleParticipant(rider.id) },
                leadingIcon = if (isSelected) {
                  {
                    Icon(
                      imageVector = Icons.Outlined.Check,
                      contentDescription = null,
                      modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                  }
                } else {
                  null
                },
                label = {
                  val baseName =
                    if (rider.isMe && rider.name != "You") "${rider.name} (You)" else rider.name
                  val chipLabel =
                    if (!rider.isActive && !rider.isMe) "$baseName · occasional" else baseName
                  Text(
                    text = chipLabel,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                  )
                },
              )
            }

            AssistChip(
              onClick = { showAddRiderDialog = true },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.PersonAdd,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = { Text("+ Person") },
            )
          }
        }

        // 3. Who paid?
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "3. Who paid the fare?",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            if (liveSuggestion != null) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.AutoAwesome,
                  contentDescription = null,
                  tint = accents.accentText,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text = "Suggested: ${liveSuggestion.rider.name}",
                  style = MaterialTheme.typography.labelMedium,
                  color = accents.accentText,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          if (selectedRiders.isEmpty()) {
            Text(
              text = "Select who shared the ride above first.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              selectedRiders.forEach { rider ->
                val isPayer = draft.payerId == rider.id
                val isSuggested = liveSuggestion?.rider?.id == rider.id
                FilterChip(
                  selected = isPayer,
                  onClick = { onSelectPayer(rider.id) },
                  leadingIcon = if (isPayer) {
                    {
                      Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                      )
                    }
                  } else {
                    null
                  },
                  label = {
                    Text(
                      text = if (isSuggested) "${rider.name} · suggested" else rider.name,
                      fontWeight = if (isPayer) FontWeight.Bold else FontWeight.Normal,
                    )
                  },
                )
              }
            }
          }
        }
      } else {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Solo ride: counts toward your Monthly Expenditure without changing the shared group's turn order.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      // Optional Note
      OutlinedTextField(
        value = draft.note,
        onValueChange = onChangeNote,
        label = { Text("Optional Note (e.g. Morning, Evening)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth(),
      )

      if (draft.errorMessage != null) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = draft.errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Button(
        onClick = onCommit,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(vertical = 15.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = if (draft.editingRideId == null) "Save Ride" else "Update Ride",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
        )
      }

      Spacer(Modifier.height(12.dp))
    }
  }

  // Date Picker Dialog
  if (showDatePicker) {
    val initialMillis = remember(draft.dateIso) {
      runCatching {
        LocalDate.parse(draft.dateIso)
          .atStartOfDay(ZoneOffset.UTC)
          .toInstant()
          .toEpochMilli()
      }.getOrElse { System.currentTimeMillis() }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
              onChangeDate(picked.toString())
            }
            showDatePicker = false
          }
        ) {
          Text("OK")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  // Inline Add Rider Dialog
  if (showAddRiderDialog) {
    var newName by remember { mutableStateOf("") }
    var isDaily by remember { mutableStateOf(true) }
    AlertDialog(
      onDismissRequest = { showAddRiderDialog = false },
      title = { Text("Add Ride-Sharing Person") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Daily commuter", fontWeight = FontWeight.SemiBold)
              Text(
                text = if (isDaily) {
                  "Gets own stack & pre-selected daily"
                } else {
                  "Grouped into Others stack when they pay"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(checked = isDaily, onCheckedChange = { isDaily = it })
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newName.isNotBlank()) {
              onAddRiderInline(newName, isDaily)
              showAddRiderDialog = false
            }
          },
          enabled = newName.isNotBlank(),
        ) {
          Text("Add")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddRiderDialog = false }) { Text("Cancel") }
      },
    )
  }

  // Inline Save Common Fare Dialog
  if (showAddPresetDialog) {
    var label by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showAddPresetDialog = false },
      title = { Text("New Common Fare") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Name (e.g. Evening Auto)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = amountStr,
            onValueChange = { amountStr = it },
            label = { Text("Fare in ₹ (e.g. 60)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        val parsed = amountStr.trim().toDoubleOrNull()
        Button(
          onClick = {
            if (label.isNotBlank() && parsed != null && parsed > 0) {
              onSaveNewPresetInline(label, parsed)
              showAddPresetDialog = false
            }
          },
          enabled = label.isNotBlank() && parsed != null && parsed > 0,
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddPresetDialog = false }) { Text("Cancel") }
      },
    )
  }
}
