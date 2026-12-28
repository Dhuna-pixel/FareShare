package com.fareshare.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.Formatters
import com.fareshare.app.model.PayStackColumn
import com.fareshare.app.ui.theme.LocalAccentColors
import kotlin.math.max

@Composable
fun PayStacksCard(
  columns: List<PayStackColumn>,
  modifier: Modifier = Modifier,
) {
  if (columns.isEmpty()) return

  val accents = LocalAccentColors.current
  var selectedKey by remember { mutableStateOf<String?>(null) }

  val maxPaid = remember(columns) { columns.maxOfOrNull { it.paidCount } ?: 0 }
  val totalPaidAcrossStacks = remember(columns) { columns.sumOf { it.paidCount } }
  val leaders = remember(columns, maxPaid) {
    if (maxPaid > 0) columns.filter { it.paidCount == maxPaid } else emptyList()
  }
  val scaleMax = remember(maxPaid) {
    max(6, maxPaid).coerceAtMost(FareShareCalculator.STACK_WINDOW_LIMIT)
  }

  val selectedColumn = remember(columns, selectedKey) {
    columns.firstOrNull { it.key == selectedKey }
  }

  val leaderGlowColor = remember(leaders, accents) {
    val leadRider = leaders.firstOrNull()?.primaryRider
    if (leadRider != null) {
      accents.personStyleFor(leadRider.id).avatarBg
    } else {
      accents.cardBorder
    }
  }

  AestheticCard(
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    borderColor = accents.cardBorder,
    glowColor = leaderGlowColor,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      // Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = accents.accentText,
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "FARE STACKS • LAST 30",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = accents.accentText,
          )
        }

        Surface(
          color = accents.mintContainer,
          contentColor = accents.onMintContainer,
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, accents.cardBorder.copy(alpha = 0.45f)),
        ) {
          Text(
            text = "Shared only",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      val headline = when {
        totalPaidAcrossStacks == 0 ->
          "Drop your first shared ride coin onto the stage!"
        leaders.size == 1 -> {
          val top = leaders.first()
          "👑 ${top.title} leads the tower (${top.paidCount}x • ${Formatters.formatRupees(top.totalAmountPaid)})"
        }
        else -> {
          "✦ Neck & neck — ${leaders.joinToString(" & ") { it.title }} tied at ${maxPaid}x"
        }
      }

      Text(
        text = headline,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
      )

      Spacer(Modifier.height(14.dp))

      // Aesthetic Isometric 3D Coin Showcase Stage
      val stageBg = accents.highlightContainer
      val isDarkStage = stageBg.luminance() < 0.15f
      val guideLineColor = accents.cardBorder.copy(alpha = if (isDarkStage) 0.22f else 0.35f)

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(
            Brush.verticalGradient(
              colors = listOf(
                stageBg.copy(alpha = if (isDarkStage) 0.72f else 0.65f),
                stageBg,
              )
            )
          )
          .border(1.dp, accents.cardBorder.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
      ) {
        // Subtle architectural altitude guide lines behind the coin towers
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
        ) {
          val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
          listOf(0.24f, 0.50f, 0.76f).forEach { frac ->
            val y = size.height * frac
            drawLine(
              color = guideLineColor,
              start = Offset(16.dp.toPx(), y),
              end = Offset(size.width - 16.dp.toPx(), y),
              strokeWidth = 1.dp.toPx(),
              pathEffect = dash,
            )
          }
        }

        val useScroll = columns.size > 4
        val rowModifier = if (useScroll) {
          Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 14.dp)
        } else {
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp)
        }

        Row(
          modifier = rowModifier,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Bottom,
        ) {
          columns.forEach { col ->
            val isLeader = maxPaid > 0 && col.paidCount == maxPaid
            val isUniqueLeader = isLeader && leaders.size == 1
            val isSelected = selectedColumn?.key == col.key

            val colModifier = if (useScroll) {
              Modifier.width(88.dp)
            } else {
              Modifier.weight(1f)
            }

            CoinTowerColumn(
              column = col,
              scaleMax = scaleMax,
              isUniqueLeader = isUniqueLeader,
              isTiedLeader = isLeader && leaders.size > 1,
              isSelected = isSelected,
              isDarkStage = isDarkStage,
              onClick = {
                selectedKey = if (selectedKey == col.key) null else col.key
              },
              modifier = colModifier,
            )
          }
        }
      }

      AnimatedVisibility(visible = selectedColumn != null) {
        val col = selectedColumn
        if (col != null) {
          Surface(
            color = accents.skyContainer,
            contentColor = accents.onSkyContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, accents.cardBorder.copy(alpha = 0.6f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 12.dp),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              if (col.isGroupedOccasional) {
                val perGuest = col.bricks
                  .groupBy { it.payerName }
                  .map { (name, list) ->
                    "$name (${list.size}x • ${Formatters.formatRupees(list.sumOf { it.amount })})"
                  }
                Text(
                  text = "Occasional Crew • ${col.paidCount} paid in last ${col.windowEntryCount} shared",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = perGuest.joinToString("  •  "),
                  style = MaterialTheme.typography.bodySmall,
                )
              } else {
                val latest = col.bricks.lastOrNull()
                Text(
                  text = "${col.title}'s Tower • Paid ${col.paidCount} of last ${col.windowEntryCount} shared rides",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = if (latest != null) {
                    "Stacked: ${Formatters.formatRupees(col.totalAmountPaid)} • Latest: ${latest.presetLabel} (${Formatters.formatRelativeOrShortDate(latest.dateIso)})"
                  } else {
                    "No shared rides paid in the last ${col.windowEntryCount} shared rides yet."
                  },
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }
        }
      }

      if (selectedColumn == null && totalPaidAcrossStacks > 0) {
        Text(
          text = "Tap a coin stack to inspect • Rolling window of each person's last 30 shared rides",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        )
      }
    }
  }
}

@Composable
private fun CoinTowerColumn(
  column: PayStackColumn,
  scaleMax: Int,
  isUniqueLeader: Boolean,
  isTiedLeader: Boolean,
  isSelected: Boolean,
  isDarkStage: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalAccentColors.current
  val primaryStyle = if (column.primaryRider != null) {
    accents.personStyleFor(column.primaryRider.id)
  } else {
    val firstPayerId = column.bricks.lastOrNull()?.payerId ?: 6L
    accents.personStyleFor(firstPayerId)
  }

  val targetProgress = if (column.paidCount == 0) {
    0f
  } else {
    (column.paidCount.toFloat() / scaleMax.toFloat()).coerceIn(0.08f, 1f)
  }

  val animatedProgress by animateFloatAsState(
    targetValue = targetProgress,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "coinTower_${column.key}",
  )

  val coinBaseColors = remember(column.bricks, accents) {
    column.bricks.map { brick -> accents.personStyleFor(brick.payerId).avatarBg }
  }

  val highlightBg = when {
    isSelected -> primaryStyle.border.copy(alpha = if (isDarkStage) 0.24f else 0.16f)
    isUniqueLeader -> primaryStyle.border.copy(alpha = if (isDarkStage) 0.12f else 0.08f)
    else -> Color.Transparent
  }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(highlightBg)
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 6.dp),
  ) {
    // Vertical stage track: taller 3D coin stacks lift the floating glass pill badge upward!
    val maxRiseDp = 82.dp
    val canvasHeightDp = if (column.paidCount == 0) {
      26.dp
    } else {
      (28.dp + (maxRiseDp * animatedProgress)).coerceAtMost(112.dp)
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .height(158.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom,
    ) {
      // Floating Glass Stat Pill perched above the top coin
      Surface(
        color = if (isUniqueLeader || isTiedLeader) {
          primaryStyle.container
        } else {
          MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
          width = 1.dp,
          color = if (isUniqueLeader || isTiedLeader) {
            primaryStyle.border
          } else {
            accents.cardBorder.copy(alpha = 0.7f)
          },
        ),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        ) {
          val prefix = when {
            isUniqueLeader -> "👑 "
            isTiedLeader -> "✦ "
            else -> ""
          }
          Text(
            text = "$prefix${column.paidCount}x",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
          )
          Text(
            text = Formatters.formatRupees(column.totalAmountPaid),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      // Sculptural 2.5D Isometric Extruded Coin / Medallion Stack
      Canvas(
        modifier = Modifier
          .width(68.dp)
          .height(canvasHeightDp)
      ) {
        val count = column.paidCount
        val coinW = 56.dp.toPx().coerceAtMost(size.width * 0.88f)
        val ovalH = 15.dp.toPx()
        val leftX = (size.width - coinW) / 2f
        val rightX = leftX + coinW
        val basePlinthY = size.height - ovalH - 3.dp.toPx()

        // 1. Ambient pedestal shadow / glow ellipse on the stage floor
        drawOval(
          brush = Brush.radialGradient(
            colors = listOf(
              primaryStyle.avatarBg.copy(alpha = if (isDarkStage) 0.42f else 0.26f),
              Color.Transparent,
            ),
            center = Offset(size.width / 2f, basePlinthY + ovalH * 0.62f),
            radius = coinW * 0.68f,
          ),
          topLeft = Offset(leftX - 5.dp.toPx(), basePlinthY - 1.dp.toPx()),
          size = Size(coinW + 10.dp.toPx(), ovalH + 5.dp.toPx()),
        )

        if (count == 0) {
          // Empty recessed coin socket waiting for its first token
          drawOval(
            color = primaryStyle.border.copy(alpha = 0.16f),
            topLeft = Offset(leftX, basePlinthY),
            size = Size(coinW, ovalH),
          )
          drawOval(
            color = primaryStyle.border.copy(alpha = 0.45f),
            topLeft = Offset(leftX, basePlinthY),
            size = Size(coinW, ovalH),
            style = Stroke(
              width = 1.4.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), 0f),
            ),
          )
        } else {
          val availableRisePx = (basePlinthY - 2.dp.toPx()).coerceAtLeast(0f)
          val stepPx = if (count == 1) {
            0f
          } else {
            (availableRisePx / (count - 1).toFloat()).coerceIn(2.2.dp.toPx(), 13.dp.toPx())
          }
          val bodyThicknessPx = if (count == 1) {
            11.dp.toPx()
          } else {
            (stepPx * 0.86f).coerceIn(2.2.dp.toPx(), 11.dp.toPx())
          }

          // Re-anchor bottom coin so the stack always rests cleanly on the pedestal floor
          val bottomCoinTopY = basePlinthY - bodyThicknessPx

          for (i in 0 until count) {
            val topFaceY = (bottomCoinTopY - (i * stepPx)).coerceAtLeast(1f)
            val baseTone = coinBaseColors.getOrElse(i) { primaryStyle.avatarBg }
            val darkRim = lerp(baseTone, Color.Black, 0.34f)
            val midShade = lerp(baseTone, Color.Black, 0.14f)
            val brightFace = lerp(baseTone, Color.White, if (isDarkStage) 0.24f else 0.30f)
            val specularEdge = lerp(baseTone, Color.White, 0.55f)

            // A) 3D Extruded Cylinder Side Wall (left vertical + bottom half-ellipse + right vertical)
            val cylinderPath = Path().apply {
              moveTo(leftX, topFaceY + ovalH / 2f)
              lineTo(leftX, topFaceY + bodyThicknessPx + ovalH / 2f)
              arcTo(
                rect = Rect(
                  left = leftX,
                  top = topFaceY + bodyThicknessPx,
                  right = rightX,
                  bottom = topFaceY + bodyThicknessPx + ovalH,
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false,
              )
              lineTo(rightX, topFaceY + ovalH / 2f)
              close()
            }

            drawPath(
              path = cylinderPath,
              brush = Brush.horizontalGradient(
                colors = listOf(darkRim, baseTone, brightFace, midShade, darkRim),
                startX = leftX,
                endX = rightX,
              ),
            )

            // Crisp bottom rim separator so stacked coins stay distinct even at 25-30 tokens
            drawArc(
              color = darkRim.copy(alpha = 0.65f),
              startAngle = 0f,
              sweepAngle = 180f,
              useCenter = false,
              topLeft = Offset(leftX, topFaceY + bodyThicknessPx),
              size = Size(coinW, ovalH),
              style = Stroke(width = 0.9.dp.toPx()),
            )

            // B) Luminous Top Elliptical Coin Face
            drawOval(
              brush = Brush.linearGradient(
                colors = listOf(specularEdge, brightFace, baseTone),
                start = Offset(leftX, topFaceY),
                end = Offset(rightX, topFaceY + ovalH),
              ),
              topLeft = Offset(leftX, topFaceY),
              size = Size(coinW, ovalH),
            )

            // C) Crisp Outer Metallic / Porcelain Rim Catchlight
            drawOval(
              color = Color.White.copy(alpha = if (isDarkStage) 0.34f else 0.48f),
              topLeft = Offset(leftX, topFaceY),
              size = Size(coinW, ovalH),
              style = Stroke(width = 1.dp.toPx()),
            )

            // D) Inner Embossed Medallion Ring on the exposed top coin (and thick coins)
            if (i == count - 1 || stepPx >= 8.dp.toPx()) {
              val insetX = coinW * 0.17f
              val insetY = ovalH * 0.20f
              drawOval(
                color = Color.White.copy(alpha = if (isDarkStage) 0.28f else 0.38f),
                topLeft = Offset(leftX + insetX, topFaceY + insetY),
                size = Size(coinW - insetX * 2f, ovalH - insetY * 2f),
                style = Stroke(width = 0.9.dp.toPx()),
              )
            }
          }
        }
      }
    }

    Spacer(Modifier.height(6.dp))

    // Avatar Pedestal Badge
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(primaryStyle.border.copy(alpha = 0.20f))
        .padding(2.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (column.isGroupedOccasional) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(primaryStyle.avatarBg)
            .border(1.5.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Groups,
            contentDescription = "Occasional commuters",
            tint = Color.White,
            modifier = Modifier.size(17.dp),
          )
        }
      } else {
        val rider = column.primaryRider
        RiderAvatar(
          name = column.title,
          colorHex = rider?.avatarColorHex ?: 0xFF3B6FD8L,
          overrideColor = primaryStyle.avatarBg,
          size = 32.dp,
        )
      }
    }

    Spacer(Modifier.height(4.dp))

    Text(
      text = column.title,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.ExtraBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    Surface(
      color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkStage) 0.55f else 0.75f),
      shape = RoundedCornerShape(50),
      modifier = Modifier.padding(top = 2.dp),
    ) {
      Text(
        text = if (column.isGroupedOccasional) {
          val n = column.contributorNames.size
          "$n ${if (n == 1) "guest" else "guests"}"
        } else {
          "${column.paidCount}/${column.windowEntryCount} paid"
        },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      )
    }
  }
}
