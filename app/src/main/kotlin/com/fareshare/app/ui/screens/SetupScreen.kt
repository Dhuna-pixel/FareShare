package com.fareshare.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.FarePreset
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Formatters
import com.fareshare.app.model.Rider
import com.fareshare.app.ui.components.AestheticCard
import com.fareshare.app.ui.components.RiderAvatar
import com.fareshare.app.ui.components.iconForPresetKey
import com.fareshare.app.ui.theme.LocalAccentColors

private val ICON_CHOICES = listOf(
  "auto" to "Auto",
  "cab" to "Cab",
  "metro" to "Metro",
  "bus" to "Bus",
  "bike" to "Bike",
  "car" to "Car",
)

@Composable
fun SetupScreen(
  snapshot: FareShareSnapshot,
  onAddPreset: (label: String, amount: Double, iconKey: String, makeDefault: Boolean) -> Unit,
  onUpdatePreset: (id: Long, label: String, amount: Double, iconKey: String, makeDefault: Boolean) -> Unit,
  onSetDefaultPreset: (Long) -> Unit,
  onDeletePreset: (Long) -> Unit,
  onAddRider: (name: String, isDaily: Boolean) -> Unit,
  onUpdateRider: (id: Long, name: String, isActive: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  var showPresetDialog by remember { mutableStateOf(false) }
  var editingPreset by remember { mutableStateOf<FarePreset?>(null) }

  var showAddRiderDialog by remember { mutableStateOf(false) }
  var editingRider by remember { mutableStateOf<Rider?>(null) }

  val riderStats = remember(snapshot.riders, snapshot.rides) {
    FareShareCalculator.computeRiderStats(snapshot.riders, snapshot.rides)
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        Text(
          text = "Riders & Fares",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
        )
        Text(
          text = "Set 1-tap fares (like ₹60 Auto) and manage commute buddies",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Section 1: Common Fares
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Common Fares (1-Tap Presets)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Tap the star to set the fare pre-selected when logging rides",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        FilledTonalButton(
          onClick = {
            editingPreset = null
            showPresetDialog = true
          }
        ) {
          Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Add Fare")
        }
      }
    }

    items(snapshot.presets, key = { "preset_${it.id}" }) { preset ->
      AestheticCard(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        borderColor = accents.cardBorder,
        glowColor = MaterialTheme.colorScheme.primary,
        cornerRadius = 24.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            IconButton(
              onClick = { onSetDefaultPreset(preset.id) },
              modifier = Modifier.size(36.dp),
            ) {
              Icon(
                imageVector = if (preset.isDefault) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "Set as default fare",
                tint = if (preset.isDefault) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = iconForPresetKey(preset.iconKey),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = preset.label,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                if (preset.isDefault) {
                  Spacer(Modifier.width(6.dp))
                  Surface(
                    color = accents.highlightContainer,
                    contentColor = accents.onHighlightContainer,
                    shape = RoundedCornerShape(50),
                  ) {
                    Text(
                      text = "Default",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                }
              }
              Text(
                text = Formatters.formatRupees(preset.amount),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = accents.accentText,
              )
            }
          }

          Row {
            IconButton(
              onClick = {
                editingPreset = preset
                showPresetDialog = true
              },
              modifier = Modifier.size(36.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit preset",
                modifier = Modifier.size(18.dp),
              )
            }
            if (snapshot.presets.size > 1) {
              IconButton(
                onClick = { onDeletePreset(preset.id) },
                modifier = Modifier.size(36.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.DeleteOutline,
                  contentDescription = "Delete preset",
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }

    // Section 2: Riders Roster & Stats
    item {
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Riders & Turn Fairness",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Daily riders get individual stacks; occasional riders share a grouped stack",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        FilledTonalButton(onClick = { showAddRiderDialog = true }) {
          Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Add Person")
        }
      }
    }

    items(riderStats, key = { "rider_${it.rider.id}" }) { stat ->
      val rider = stat.rider
      val personStyle = accents.personStyleFor(rider.id)
      AestheticCard(
        containerColor = personStyle.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
        borderColor = personStyle.border,
        glowColor = personStyle.avatarBg,
        cornerRadius = 24.dp,
        borderWidth = 1.5.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            RiderAvatar(
              name = rider.name,
              colorHex = rider.avatarColorHex,
              overrideColor = personStyle.avatarBg,
              size = 42.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = rider.name,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                if (rider.isMe) {
                  Spacer(Modifier.width(6.dp))
                  Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50),
                  ) {
                    Text(
                      text = "Me",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                } else if (!rider.isActive) {
                  Spacer(Modifier.width(6.dp))
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50),
                  ) {
                    Text(
                      text = "Occasional",
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                } else {
                  Spacer(Modifier.width(6.dp))
                  Surface(
                    color = accents.mintContainer,
                    contentColor = accents.onMintContainer,
                    shape = RoundedCornerShape(50),
                  ) {
                    Text(
                      text = "Daily",
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                }
              }

              Text(
                text = "Shared: Paid ${stat.sharedTimesPaid}x / Joined ${stat.sharedRidesJoined}x (${Formatters.formatRupees(stat.totalPaidInShared)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (stat.lastPaidDateIso != null) {
                Text(
                  text = "Last paid shared ride: ${Formatters.formatRelativeOrShortDate(stat.lastPaidDateIso)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = accents.accentText,
                )
              }
            }
          }

          IconButton(onClick = { editingRider = rider }) {
            Icon(Icons.Outlined.Edit, contentDescription = "Edit rider")
          }
        }
      }
    }
  }

  // Add / Edit Common Fare Dialog
  if (showPresetDialog) {
    PresetEditorDialog(
      initial = editingPreset,
      onDismiss = { showPresetDialog = false },
      onConfirm = { label, amount, iconKey, makeDefault ->
        val existing = editingPreset
        if (existing == null) {
          onAddPreset(label, amount, iconKey, makeDefault)
        } else {
          onUpdatePreset(existing.id, label, amount, iconKey, makeDefault)
        }
        showPresetDialog = false
      },
    )
  }

  // Add Rider Dialog
  if (showAddRiderDialog) {
    var name by remember { mutableStateOf("") }
    var isDaily by remember { mutableStateOf(true) }
    AlertDialog(
      onDismissRequest = { showAddRiderDialog = false },
      title = { Text("Add Commute Buddy") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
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
                  "Gets own stack & pre-selected in shared rides"
                } else {
                  "Grouped into the Others stack when they pay"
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
            if (name.isNotBlank()) {
              onAddRider(name, isDaily)
              showAddRiderDialog = false
            }
          },
          enabled = name.isNotBlank(),
        ) {
          Text("Add")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddRiderDialog = false }) { Text("Cancel") }
      },
    )
  }

  // Edit Rider Dialog
  editingRider?.let { rider ->
    var name by remember(rider) { mutableStateOf(rider.name) }
    var isActive by remember(rider) { mutableStateOf(rider.isActive) }
    AlertDialog(
      onDismissRequest = { editingRider = null },
      title = { Text(if (rider.isMe) "Edit Your Display Name" else "Edit Rider") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
          )
          if (!rider.isMe) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Daily commuter", fontWeight = FontWeight.SemiBold)
                Text(
                  text = "Own stack & pre-selected in shared rides (turn off for Occasional group stack)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(checked = isActive, onCheckedChange = { isActive = it })
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (name.isNotBlank()) {
              onUpdateRider(rider.id, name, if (rider.isMe) true else isActive)
              editingRider = null
            }
          },
          enabled = name.isNotBlank(),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingRider = null }) { Text("Cancel") }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetEditorDialog(
  initial: FarePreset?,
  onDismiss: () -> Unit,
  onConfirm: (label: String, amount: Double, iconKey: String, makeDefault: Boolean) -> Unit,
) {
  var label by remember(initial) { mutableStateOf(initial?.label ?: "") }
  var amountText by remember(initial) {
    mutableStateOf(initial?.let { Formatters.formatCleanNumber(it.amount) } ?: "")
  }
  var iconKey by remember(initial) { mutableStateOf(initial?.iconKey ?: "auto") }
  var makeDefault by remember(initial) { mutableStateOf(initial?.isDefault ?: false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Add Common Fare" else "Edit Common Fare") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = label,
          onValueChange = { label = it },
          label = { Text("Label (e.g. Daily Auto)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Amount in ₹ (e.g. 60)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = "Vehicle Icon",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ICON_CHOICES.forEach { (key, title) ->
            FilterChip(
              selected = iconKey == key,
              onClick = { iconKey = key },
              leadingIcon = {
                Icon(
                  imageVector = iconForPresetKey(key),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = { Text(title) },
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = makeDefault, onCheckedChange = { makeDefault = it })
          Text(
            text = "Set as default 1-tap fare",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    },
    confirmButton = {
      val parsed = amountText.trim().toDoubleOrNull()
      Button(
        onClick = {
          if (label.isNotBlank() && parsed != null && parsed > 0) {
            onConfirm(label.trim(), parsed, iconKey, makeDefault)
          }
        },
        enabled = label.isNotBlank() && parsed != null && parsed > 0,
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
