package com.fareshare.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.DirectionsSubway
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ElectricRickshaw
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fareshare.app.model.Formatters
import com.fareshare.app.model.RideEntry
import com.fareshare.app.model.Rider
import com.fareshare.app.ui.theme.LocalAccentColors

fun iconForPresetKey(iconKey: String): ImageVector = when (iconKey.lowercase()) {
  "auto" -> Icons.Outlined.ElectricRickshaw
  "cab" -> Icons.Outlined.LocalTaxi
  "car" -> Icons.Outlined.DirectionsCar
  "metro" -> Icons.Outlined.DirectionsSubway
  "bus" -> Icons.Outlined.DirectionsBus
  "bike" -> Icons.Outlined.TwoWheeler
  else -> Icons.Outlined.ElectricRickshaw
}

@Composable
fun RiderAvatar(
  name: String,
  colorHex: Long,
  overrideColor: Color? = null,
  size: Dp = 38.dp,
  modifier: Modifier = Modifier,
) {
  val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
  val bg = overrideColor ?: Color(colorHex)
  val textColor = if (bg.luminance() > 0.45f) Color(0xFF18376E) else Color.White

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(bg)
      .border(1.5.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initial,
      color = textColor,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.ExtraBold,
    )
  }
}

@Composable
fun RideModeBadge(
  isSolo: Boolean,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  val containerColor = if (isSolo) accents.skyContainer else accents.mintContainer
  val contentColor = if (isSolo) accents.onSkyContainer else accents.onMintContainer

  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Text(
      text = if (isSolo) "Solo" else "Shared",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RideHistoryCard(
  ride: RideEntry,
  ridersById: Map<Long, Rider>,
  showDateHeaderInCard: Boolean = false,
  onEdit: (() -> Unit)? = null,
  onDelete: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  val personStyle = accents.personStyleFor(ride.payerId)
  val payer = ridersById[ride.payerId]
  val payerName = payer?.name ?: "Unknown"
  val participantNames = ride.participantIds.mapNotNull { ridersById[it]?.name }

  AestheticCard(
    containerColor = personStyle.container,
    contentColor = MaterialTheme.colorScheme.onSurface,
    borderColor = personStyle.border,
    glowColor = personStyle.avatarBg,
    cornerRadius = 22.dp,
    borderWidth = 1.5.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Signature per-person vertical accent capsule
      Box(
        modifier = Modifier
          .width(4.dp)
          .height(54.dp)
          .clip(RoundedCornerShape(50))
          .background(personStyle.avatarBg)
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          RideModeBadge(isSolo = ride.isSolo)
          Spacer(Modifier.width(8.dp))
          Text(
            text = ride.presetLabel.ifBlank { "Commute" },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (showDateHeaderInCard) {
            Text(
              text = " • ${Formatters.formatRelativeOrShortDate(ride.dateIso)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }

        Surface(
          color = personStyle.pillContainer,
          contentColor = MaterialTheme.colorScheme.onSurface,
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = Formatters.formatRupees(ride.amount),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          RiderAvatar(
            name = payerName,
            colorHex = payer?.avatarColorHex ?: 0xFF3B6FD8L,
            overrideColor = personStyle.avatarBg,
            size = 34.dp,
          )
          Spacer(Modifier.width(10.dp))
          Column {
            Text(
              text = if (ride.isSolo) "Solo commute" else "Paid by $payerName",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
            )
            if (!ride.isSolo && participantNames.isNotEmpty()) {
              Text(
                text = "With ${participantNames.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        if (onEdit != null || onDelete != null) {
          Row {
            if (onEdit != null) {
              IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = "Edit ride",
                  modifier = Modifier.size(18.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            if (onDelete != null) {
              IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                  imageVector = Icons.Outlined.DeleteOutline,
                  contentDescription = "Delete ride",
                  modifier = Modifier.size(18.dp),
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }

      if (ride.note.isNotBlank()) {
        FlowRow(modifier = Modifier.padding(top = 10.dp)) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = ride.note,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }
      }
    }
  }
}
