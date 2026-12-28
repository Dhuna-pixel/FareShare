package com.fareshare.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Formatters
import com.fareshare.app.model.HistoryFilterMode
import com.fareshare.app.model.RideEntry
import com.fareshare.app.ui.components.RideHistoryCard
import com.fareshare.app.ui.theme.LocalAccentColors
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HistoryScreen(
  snapshot: FareShareSnapshot,
  filterMode: HistoryFilterMode,
  riderFilterId: Long?,
  monthFilter: YearMonth?,
  onSelectFilterMode: (HistoryFilterMode) -> Unit,
  onSelectRiderFilter: (Long?) -> Unit,
  onSelectMonthFilter: (YearMonth?) -> Unit,
  onEditRide: (RideEntry) -> Unit,
  onDeleteRide: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  val ridersById = remember(snapshot.riders) { snapshot.riders.associateBy { it.id } }
  val meId = snapshot.meRider?.id
  var pendingDeleteRide by remember { mutableStateOf<RideEntry?>(null) }

  val availableMonths = remember(snapshot.rides) {
    snapshot.rides
      .mapNotNull { runCatching { YearMonth.from(LocalDate.parse(it.dateIso)) }.getOrNull() }
      .distinct()
      .sortedDescending()
  }

  val filteredRides = remember(
    snapshot.rides,
    filterMode,
    riderFilterId,
    monthFilter,
    meId,
  ) {
    snapshot.rides.filter { ride ->
      val modeMatch = when (filterMode) {
        HistoryFilterMode.ALL -> true
        HistoryFilterMode.SHARED -> !ride.isSolo
        HistoryFilterMode.SOLO -> ride.isSolo
        HistoryFilterMode.PAID_BY_ME -> meId != null && ride.payerId == meId
      }
      val riderMatch = if (riderFilterId == null) {
        true
      } else {
        ride.payerId == riderFilterId || riderFilterId in ride.participantIds
      }
      val monthMatch = if (monthFilter == null) {
        true
      } else {
        val ym = runCatching { YearMonth.from(LocalDate.parse(ride.dateIso)) }.getOrNull()
        ym == monthFilter
      }
      modeMatch && riderMatch && monthMatch
    }
  }

  val groupedByDate = remember(filteredRides) {
    filteredRides.groupBy { it.dateIso }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Commute History",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
        )

        // Mode Filter Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HistoryFilterMode.entries.forEach { mode ->
            val selected = filterMode == mode
            FilterChip(
              selected = selected,
              onClick = { onSelectFilterMode(mode) },
              leadingIcon = if (selected) {
                {
                  Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                }
              } else {
                null
              },
              label = { Text(mode.label) },
            )
          }
        }

        // Co-Rider Filter Row (if multiple riders exist)
        if (snapshot.riders.size > 1) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = riderFilterId == null,
              onClick = { onSelectRiderFilter(null) },
              label = { Text("Everyone") },
            )
            snapshot.riders.forEach { rider ->
              FilterChip(
                selected = riderFilterId == rider.id,
                onClick = {
                  onSelectRiderFilter(if (riderFilterId == rider.id) null else rider.id)
                },
                label = { Text(rider.name) },
              )
            }
          }
        }

        // Month Filter Row (if multiple months exist)
        if (availableMonths.size > 1) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = monthFilter == null,
              onClick = { onSelectMonthFilter(null) },
              label = { Text("All Months") },
            )
            availableMonths.forEach { ym ->
              FilterChip(
                selected = monthFilter == ym,
                onClick = { onSelectMonthFilter(if (monthFilter == ym) null else ym) },
                label = { Text(Formatters.formatShortMonth(ym)) },
              )
            }
          }
        }
      }
    }

    if (filteredRides.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = "No matching rides",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Try clearing a filter or log a new commute.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
        }
      }
    } else {
      item {
        val filteredTotal = filteredRides.sumOf { it.amount }
        Text(
          text = "Showing ${filteredRides.size} ${if (filteredRides.size == 1) "ride" else "rides"} • Total fare volume: ${Formatters.formatRupees(filteredTotal)}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      groupedByDate.forEach { (dateIso, ridesForDate) ->
        item(key = "header_$dateIso") {
          Text(
            text = Formatters.formatFriendlyDate(dateIso),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accents.accentText,
            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
          )
        }

        items(ridesForDate, key = { it.id }) { ride ->
          RideHistoryCard(
            ride = ride,
            ridersById = ridersById,
            onEdit = { onEditRide(ride) },
            onDelete = { pendingDeleteRide = ride },
          )
        }
      }
    }
  }

  pendingDeleteRide?.let { ride ->
    AlertDialog(
      onDismissRequest = { pendingDeleteRide = null },
      title = { Text("Delete this ride?") },
      text = {
        Text(
          "Remove ${ride.presetLabel} (${Formatters.formatRupees(ride.amount)}) on ${Formatters.formatRelativeOrShortDate(ride.dateIso)}?"
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteRide(ride.id)
            pendingDeleteRide = null
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
          ),
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteRide = null }) { Text("Cancel") }
      },
    )
  }
}
