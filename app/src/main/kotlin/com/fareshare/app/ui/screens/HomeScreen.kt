package com.fareshare.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Formatters
import com.fareshare.app.model.RideEntry
import com.fareshare.app.ui.components.AestheticCard
import com.fareshare.app.ui.components.PayStacksCard
import com.fareshare.app.ui.components.RiderAvatar
import com.fareshare.app.ui.theme.LocalAccentColors
import com.fareshare.app.ui.theme.ThemePreference
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
  snapshot: FareShareSnapshot,
  themePreference: ThemePreference,
  onCycleTheme: () -> Unit,
  onLogSharedRide: () -> Unit,
  onLogSoloRide: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenSpend: () -> Unit,
  onOpenSetup: () -> Unit,
  onEditRide: (RideEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  val today = remember { LocalDate.now() }
  val currentMonth = remember { YearMonth.now() }
  val ridersById = remember(snapshot.riders) { snapshot.riders.associateBy { it.id } }
  val me = snapshot.meRider

  val monthlySpend = remember(me, currentMonth, snapshot.rides) {
    if (me != null) {
      FareShareCalculator.computeMonthlySpend(me.id, currentMonth, snapshot.rides)
    } else {
      null
    }
  }

  val lastSharedRide = remember(snapshot.rides) {
    FareShareCalculator.findLastSharedRide(snapshot.rides)
  }

  val upNextSuggestion = remember(snapshot.activeRiders, snapshot.rides) {
    if (snapshot.activeRiders.size >= 2) {
      FareShareCalculator.suggestNextPayer(snapshot.activeRiders, snapshot.rides)
    } else {
      null
    }
  }

  val payStacks = remember(snapshot.riders, snapshot.rides) {
    FareShareCalculator.computePayStacks(snapshot.riders, snapshot.rides)
  }

  val defaultPreset = snapshot.defaultPreset

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Single-Line Header: Big Date (Left) + Styled Centered FareShare (Center) + Icon Theme Toggle (Right)
    item {
      val isLightMode = themePreference == ThemePreference.PASTEL_LIGHT
      val headerAccentColor = if (isLightMode) Color(0xFF0D7682) else accents.accentText
      val headerFlourishEdge = if (isLightMode) Color(0xFF6BBDC2) else accents.cardBorder
      val shareBrush = if (isLightMode) {
        Brush.linearGradient(
          colors = listOf(Color(0xFF0A6874), Color(0xFF178E9C))
        )
      } else {
        Brush.linearGradient(
          colors = listOf(accents.accentText, accents.accentText)
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(
          modifier = Modifier.fillMaxWidth(),
        ) {
          val isWideHeader = maxWidth >= 460.dp
          val datePattern = if (isWideHeader) "EEE, d MMM" else "d MMM"
          val dateFontSize = if (isWideHeader) 20.sp else 17.sp

          // Big Date aligned on the left, inline vertically with the centered title
          Text(
            text = today.format(DateTimeFormatter.ofPattern(datePattern, Locale.ENGLISH)),
            style = MaterialTheme.typography.titleLarge.copy(
              fontSize = dateFontSize,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = (-0.2).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            modifier = Modifier.align(Alignment.CenterStart),
          )

          // Centered Editorial Styled App Name (Navy + Turquoise in Light Mode)
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center),
          ) {
            val brandTitle = buildAnnotatedString {
              withStyle(
                SpanStyle(
                  color = MaterialTheme.colorScheme.onBackground,
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Black,
                  letterSpacing = 1.sp,
                )
              ) {
                append("Fare")
              }
              withStyle(
                SpanStyle(
                  brush = shareBrush,
                  fontFamily = FontFamily.Serif,
                  fontStyle = FontStyle.Italic,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 0.8.sp,
                )
              ) {
                append("Share")
              }
            }

            Text(
              text = brandTitle,
              style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = if (isWideHeader) 31.sp else 26.sp,
                shadow = Shadow(
                  color = headerAccentColor.copy(alpha = 0.22f),
                  offset = Offset(0f, 3f),
                  blurRadius = 8f,
                ),
              ),
            )

            Spacer(Modifier.height(3.dp))

            // Delicate ornamental gradient flourish underneath centered brand mark
            Box(
              modifier = Modifier
                .width(56.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color.Transparent,
                      headerFlourishEdge,
                      headerAccentColor,
                      headerFlourishEdge,
                      Color.Transparent,
                    )
                  )
                )
            )
          }

          // Icon-only Light / Dark mode switch on the right
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = CircleShape,
            border = BorderStroke(1.dp, if (isLightMode) headerFlourishEdge else accents.cardBorder),
            modifier = Modifier
              .align(Alignment.CenterEnd)
              .size(40.dp)
              .clip(CircleShape)
              .clickable { onCycleTheme() },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (themePreference == ThemePreference.STARRY_DARK) {
                  Icons.Outlined.DarkMode
                } else {
                  Icons.Outlined.LightMode
                },
                contentDescription = if (themePreference == ThemePreference.STARRY_DARK) {
                  "Switch to Light mode"
                } else {
                  "Switch to Dark mode"
                },
                tint = headerAccentColor,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }

        if (defaultPreset != null) {
          Surface(
            color = accents.highlightContainer,
            contentColor = accents.onHighlightContainer,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, accents.cardBorder),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { onOpenSetup() },
          ) {
            Text(
              text = "Default fare: ${defaultPreset.label} • ${Formatters.formatRupees(defaultPreset.amount)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }
      }
    }

    // Monthly Expenditure Aesthetic Glass Card
    if (monthlySpend != null) {
      item {
        AestheticCard(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          borderColor = accents.cardBorder,
          glowColor = MaterialTheme.colorScheme.primary,
          onClick = onOpenSpend,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "MY ${Formatters.formatShortMonth(currentMonth).uppercase()} EXPENDITURE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
              )
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "View monthly expenditure details",
                modifier = Modifier.size(18.dp),
              )
            }

            Spacer(Modifier.height(6.dp))
            Text(
              text = Formatters.formatRupees(monthlySpend.totalSpentByMe),
              style = MaterialTheme.typography.displaySmall,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = "Shared + solo commutes combined",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
            )

            Spacer(Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                color = accents.mintContainer,
                contentColor = accents.onMintContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = "Shared (${monthlySpend.sharedRidesPaidByMeCount}x)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(Modifier.height(2.dp))
                  Text(
                    text = Formatters.formatRupees(monthlySpend.sharedSpentByMe),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }
              }

              Surface(
                color = accents.skyContainer,
                contentColor = accents.onSkyContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = "Solo (${monthlySpend.soloRidesCount}x)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(Modifier.height(2.dp))
                  Text(
                    text = Formatters.formatRupees(monthlySpend.soloSpentByMe),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Bouncy Pill Quick-Log Buttons
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onLogSharedRide,
          shape = RoundedCornerShape(50),
          contentPadding = PaddingValues(vertical = 15.dp, horizontal = 14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text("Shared Ride", fontWeight = FontWeight.ExtraBold)
        }

        FilledTonalButton(
          onClick = onLogSoloRide,
          shape = RoundedCornerShape(50),
          contentPadding = PaddingValues(vertical = 15.dp, horizontal = 14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text("Solo Ride", fontWeight = FontWeight.ExtraBold)
        }
      }
    }

    // Fun Interactive Pay Stacks Arena (Last 30 Shared Rides per Person + Grouped Occasional)
    if (payStacks.isNotEmpty()) {
      item {
        PayStacksCard(columns = payStacks)
      }
    }

    // Shared Ride Turn Tracker Aesthetic Card
    item {
      AestheticCard(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        borderColor = accents.cardBorder,
        glowColor = accents.accentText,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = "TURN TRACKER",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = accents.accentText,
          )
          Spacer(Modifier.height(14.dp))

          if (lastSharedRide != null) {
            val lastPayer = ridersById[lastSharedRide.payerId]
            val lastPayerStyle = accents.personStyleFor(lastSharedRide.payerId)
            val coRiders = lastSharedRide.participantIds
              .filter { it != lastSharedRide.payerId }
              .mapNotNull { ridersById[it]?.name }

            Row(verticalAlignment = Alignment.CenterVertically) {
              RiderAvatar(
                name = lastPayer?.name ?: "?",
                colorHex = lastPayer?.avatarColorHex ?: 0xFF3B6FD8L,
                overrideColor = lastPayerStyle.avatarBg,
                size = 46.dp,
              )
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Last Paid: ${lastPayer?.name ?: "Unknown"}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                )
                Text(
                  text = buildString {
                    append(Formatters.formatRelativeOrShortDate(lastSharedRide.dateIso, today))
                    append(" • ")
                    append(lastSharedRide.presetLabel)
                    append(" (${Formatters.formatRupees(lastSharedRide.amount)})")
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (coRiders.isNotEmpty()) {
                  Text(
                    text = "Rode with ${coRiders.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            Text(
              text = "No shared rides yet",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Add your commute buddies and log your first shared ride to track turns effortlessly.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 4.dp),
            )
          }

          HorizontalDivider(
            color = accents.cardBorder,
            modifier = Modifier.padding(vertical = 14.dp),
          )

          if (snapshot.activeRiders.size < 2) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Add your ride buddies",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Save names once so daily logging is 1 tap",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              FilledTonalButton(
                onClick = onOpenSetup,
                shape = RoundedCornerShape(50),
              ) {
                Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add")
              }
            }
          } else if (upNextSuggestion != null) {
            Surface(
              color = accents.highlightContainer,
              contentColor = accents.onHighlightContainer,
              shape = RoundedCornerShape(20.dp),
              border = BorderStroke(1.dp, accents.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Up next: ${upNextSuggestion.rider.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                  )
                  Text(
                    text = upNextSuggestion.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = accents.onHighlightContainer.copy(alpha = 0.85f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
