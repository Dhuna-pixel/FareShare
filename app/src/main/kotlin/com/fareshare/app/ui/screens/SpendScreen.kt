package com.fareshare.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Formatters
import com.fareshare.app.ui.components.AestheticCard
import com.fareshare.app.ui.theme.LocalAccentColors
import java.time.YearMonth

@Composable
fun SpendScreen(
  snapshot: FareShareSnapshot,
  selectedMonth: YearMonth,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToCurrentMonth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  val me = snapshot.meRider
  val currentMonth = remember { YearMonth.now() }

  val summary = remember(me, selectedMonth, snapshot.rides) {
    if (me != null) {
      FareShareCalculator.computeMonthlySpend(me.id, selectedMonth, snapshot.rides)
    } else {
      null
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column {
        Text(
          text = "Monthly Expenditure",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
        )
        Text(
          text = "Your out-of-pocket spending across solo & shared rides",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Month Selector Bar
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onPrevMonth) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month")
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = Formatters.formatMonthTitle(selectedMonth),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            if (selectedMonth != currentMonth) {
              TextButton(
                onClick = onJumpToCurrentMonth,
                colors = ButtonDefaults.textButtonColors(contentColor = accents.accentText),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
              ) {
                Text("Jump to this month", style = MaterialTheme.typography.labelSmall)
              }
            }
          }

          IconButton(onClick = onNextMonth) {
            Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month")
          }
        }
      }
    }

    if (summary != null) {
      // Total Out-Of-Pocket Hero Card
      item {
        AestheticCard(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          borderColor = accents.cardBorder,
          glowColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(22.dp)) {
            Text(
              text = "TOTAL YOU SPENT",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = Formatters.formatRupees(summary.totalSpentByMe),
              style = MaterialTheme.typography.displayMedium,
              fontWeight = FontWeight.ExtraBold,
            )

            val totalPaidTrips = summary.soloRidesCount + summary.sharedRidesPaidByMeCount
            Text(
              text = if (totalPaidTrips == 0) {
                "No paid rides recorded in ${Formatters.formatMonthTitle(selectedMonth)}"
              } else {
                "Paid across $totalPaidTrips ${if (totalPaidTrips == 1) "commute" else "commutes"} (${summary.sharedRidesPaidByMeCount} shared + ${summary.soloRidesCount} solo)"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              modifier = Modifier.padding(top = 4.dp),
            )

            if (summary.totalSpentByMe > 0.0) {
              Spacer(Modifier.height(16.dp))
              val sharedRatio = (summary.sharedSpentByMe / summary.totalSpentByMe).toFloat()
                .coerceIn(0f, 1f)
              val soloRatio = (1f - sharedRatio).coerceIn(0f, 1f)

              // Two-segment visual bar
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(12.dp)
                  .clip(RoundedCornerShape(50))
                  .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)),
              ) {
                if (sharedRatio > 0f) {
                  Box(
                    modifier = Modifier
                      .fillMaxHeight()
                      .weight(sharedRatio.coerceAtLeast(0.01f))
                      .background(MaterialTheme.colorScheme.primary)
                  )
                }
                if (soloRatio > 0f) {
                  Box(
                    modifier = Modifier
                      .fillMaxHeight()
                      .weight(soloRatio.coerceAtLeast(0.01f))
                      .background(MaterialTheme.colorScheme.tertiary)
                  )
                }
              }

              Spacer(Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary)
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = "Shared: ${(sharedRatio * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.tertiary)
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = "Solo: ${(soloRatio * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
            }
          }
        }
      }

      // Detailed Side-by-Side Breakdown Cards
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
              containerColor = accents.mintContainer,
              contentColor = accents.onMintContainer,
            ),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Groups,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Shared",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
              Spacer(Modifier.height(8.dp))
              Text(
                text = Formatters.formatRupees(summary.sharedSpentByMe),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = "You paid ${summary.sharedRidesPaidByMeCount} of ${summary.sharedRidesJoinedByMeCount} shared rides joined",
                style = MaterialTheme.typography.bodySmall,
                color = accents.onMintContainer.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 4.dp),
              )
            }
          }

          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
              containerColor = accents.skyContainer,
              contentColor = accents.onSkyContainer,
            ),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Person,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Solo",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
              Spacer(Modifier.height(8.dp))
              Text(
                text = Formatters.formatRupees(summary.soloSpentByMe),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = "${summary.soloRidesCount} solo ${if (summary.soloRidesCount == 1) "commute" else "commutes"} this month",
                style = MaterialTheme.typography.bodySmall,
                color = accents.onSkyContainer.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 4.dp),
              )
            }
          }
        }
      }

      // Spend by Common Fare / Vehicle
      if (summary.spendByPreset.isNotEmpty()) {
        item {
          Text(
            text = "Expenditure by Fare Type",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        items(summary.spendByPreset, key = { it.label }) { item ->
          AestheticCard(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            borderColor = accents.cardBorder,
            glowColor = MaterialTheme.colorScheme.primary,
            cornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = item.label,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "${item.count} ${if (item.count == 1) "time" else "times"} paid by you",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = Formatters.formatRupees(item.amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}
