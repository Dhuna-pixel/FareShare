package com.fareshare.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fareshare.app.ui.theme.LocalAccentColors
import kotlin.math.ceil

/**
 * Full-screen ride & commute themed aesthetic backdrop:
 * - Soft aurora / sea-glass radial blooms from the active theme palette
 * - Winding dashed highway curve + metro transit line with station stop rings
 * - Staggered minimalist vector doodle wallpaper (auto-rickshaws, cabs, fare tickets,
 *   map location pins, and spoked wheels)
 */
@Composable
fun AestheticBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val bg = MaterialTheme.colorScheme.background
  val isDark = bg.luminance() < 0.1f

  // Strictly derived from the user's Light and Dark palettes
  val topLeftBloom = if (isDark) Color(0xFF123628) else Color(0xFF6BBDC2)
  val topRightBloom = if (isDark) Color(0xFF62762D) else Color(0xFF9CBE9A)
  val bottomLeftBloom = if (isDark) Color(0xFF042E56) else Color(0xFF7E91AF)
  val bottomRightBloom = if (isDark) Color(0xFF206477) else Color(0xFF47838B)

  // Crisp ink tones so patterns are genuinely visible yet soft & harmonious
  val primaryPatternInk = if (isDark) {
    Color(0xFF206477).copy(alpha = 0.34f)
  } else {
    Color(0xFF1F6370).copy(alpha = 0.18f)
  }
  val secondaryPatternInk = if (isDark) {
    Color(0xFF6C8752).copy(alpha = 0.28f)
  } else {
    Color(0xFF18376E).copy(alpha = 0.14f)
  }
  val roadRibbonColor = if (isDark) {
    Color(0xFF123628).copy(alpha = 0.32f)
  } else {
    Color(0xFFE6EFF3).copy(alpha = 0.28f)
  }
  val roadDashColor = if (isDark) {
    Color(0xFFA2B982).copy(alpha = 0.28f)
  } else {
    Color(0xFF1F6370).copy(alpha = 0.22f)
  }
  val stationFillColor = if (isDark) Color(0xFF022135) else Color(0xFFE6EFF3)

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(bg)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // 1. Atmospheric palette radial blooms
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            topLeftBloom.copy(alpha = if (isDark) 0.55f else 0.34f),
            Color.Transparent,
          ),
          center = Offset(w * 0.12f, h * 0.08f),
          radius = w * 0.85f,
        ),
        radius = w * 0.85f,
        center = Offset(w * 0.12f, h * 0.08f),
      )

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            topRightBloom.copy(alpha = if (isDark) 0.42f else 0.32f),
            Color.Transparent,
          ),
          center = Offset(w * 0.92f, h * 0.22f),
          radius = w * 0.78f,
        ),
        radius = w * 0.78f,
        center = Offset(w * 0.92f, h * 0.22f),
      )

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            bottomLeftBloom.copy(alpha = if (isDark) 0.48f else 0.28f),
            Color.Transparent,
          ),
          center = Offset(w * 0.08f, h * 0.68f),
          radius = w * 0.82f,
        ),
        radius = w * 0.82f,
        center = Offset(w * 0.08f, h * 0.68f),
      )

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            bottomRightBloom.copy(alpha = if (isDark) 0.28f else 0.20f),
            Color.Transparent,
          ),
          center = Offset(w * 0.88f, h * 0.86f),
          radius = w * 0.70f,
        ),
        radius = w * 0.70f,
        center = Offset(w * 0.88f, h * 0.86f),
      )

      // 2. Winding Commute Highway Ribbon + Dashed Centerline
      val roadPath = Path().apply {
        moveTo(-w * 0.08f, h * 0.11f)
        cubicTo(
          w * 0.32f, h * 0.02f,
          w * 0.62f, h * 0.26f,
          w * 1.08f, h * 0.17f,
        )
      }
      val lowerRoadPath = Path().apply {
        moveTo(-w * 0.10f, h * 0.78f)
        cubicTo(
          w * 0.28f, h * 0.66f,
          w * 0.68f, h * 0.92f,
          w * 1.10f, h * 0.81f,
        )
      }

      val ribbonStroke = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
      val centerDashStroke = Stroke(
        width = 1.8.dp.toPx(),
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(
          floatArrayOf(9.dp.toPx(), 8.dp.toPx()),
          0f,
        ),
      )
      drawPath(path = roadPath, color = roadRibbonColor, style = ribbonStroke)
      drawPath(path = roadPath, color = roadDashColor, style = centerDashStroke)

      drawPath(path = lowerRoadPath, color = roadRibbonColor, style = ribbonStroke)
      drawPath(path = lowerRoadPath, color = roadDashColor, style = centerDashStroke)

      // 3. Sweeping Metro / Transit Route Curve + Station Nodes
      val metroPath = Path().apply {
        moveTo(w * 0.86f, -h * 0.03f)
        cubicTo(
          w * 0.96f, h * 0.28f,
          w * 0.06f, h * 0.44f,
          w * 0.18f, h * 1.03f,
        )
      }
      drawPath(
        path = metroPath,
        color = primaryPatternInk,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
      )

      val stationStops = listOf(
        Offset(w * 0.88f, h * 0.09f),
        Offset(w * 0.67f, h * 0.28f),
        Offset(w * 0.34f, h * 0.48f),
        Offset(w * 0.16f, h * 0.74f),
        Offset(w * 0.17f, h * 0.91f),
      )
      stationStops.forEach { stop ->
        drawCircle(
          color = stationFillColor,
          radius = 4.5.dp.toPx(),
          center = stop,
        )
        drawCircle(
          color = roadDashColor,
          radius = 4.5.dp.toPx(),
          center = stop,
          style = Stroke(width = 2.dp.toPx()),
        )
      }

      // 4. Staggered Ride & Commute Doodle Wallpaper Pattern
      val cellW = 112.dp.toPx()
      val cellH = 104.dp.toPx()
      val cols = ceil(w / cellW).toInt() + 1
      val rows = ceil(h / cellH).toInt() + 1
      val doodleStroke = Stroke(
        width = 1.55.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
      )
      val iconRadius = 15.dp.toPx()

      for (row in 0 until rows) {
        val xShift = if (row % 2 == 1) cellW * 0.5f else 0f
        for (col in 0 until cols) {
          val cx = (col * cellW) + xShift + (cellW * 0.28f)
          val cy = (row * cellH) + (cellH * 0.34f)
          if (cx < -iconRadius * 2 || cx > w + iconRadius * 2) continue
          if (cy < -iconRadius * 2 || cy > h + iconRadius * 2) continue

          val motifIndex = (row * 3 + col * 2) % 5
          val ink = if ((row + col) % 2 == 0) primaryPatternInk else secondaryPatternInk
          val tilt = when ((row + col) % 4) {
            0 -> -9f
            1 -> 7f
            2 -> -5f
            else -> 10f
          }

          when (motifIndex) {
            0 -> withTransform({ rotate(tilt * 0.5f, Offset(cx, cy)) }) {
              drawAutoRickshawDoodle(Offset(cx, cy), iconRadius, ink, doodleStroke)
            }
            1 -> withTransform({ rotate(tilt, Offset(cx, cy)) }) {
              drawFareTicketDoodle(Offset(cx, cy), iconRadius, ink, doodleStroke)
            }
            2 -> withTransform({ rotate(tilt * 0.4f, Offset(cx, cy)) }) {
              drawCabCarDoodle(Offset(cx, cy), iconRadius, ink, doodleStroke)
            }
            3 -> drawMapPinDoodle(Offset(cx, cy), iconRadius * 0.92f, ink, doodleStroke)
            else -> withTransform({ rotate(tilt, Offset(cx, cy)) }) {
              drawCommuteWheelDoodle(Offset(cx, cy), iconRadius * 0.84f, ink, doodleStroke)
            }
          }
        }
      }
    }

    content()
  }
}

/**
 * Minimalist side-profile Auto-Rickshaw (Tuk-Tuk) doodle — FareShare's signature daily ride!
 */
private fun DrawScope.drawAutoRickshawDoodle(
  center: Offset,
  r: Float,
  color: Color,
  stroke: Stroke,
) {
  val body = Path().apply {
    // Rear cabin bottom -> back wall -> curved canopy roof -> angled front windshield -> nose
    moveTo(center.x - r * 0.88f, center.y + r * 0.36f)
    lineTo(center.x - r * 0.88f, center.y - r * 0.20f)
    quadraticBezierTo(
      center.x - r * 0.85f, center.y - r * 0.72f,
      center.x - r * 0.25f, center.y - r * 0.72f,
    )
    lineTo(center.x + r * 0.34f, center.y - r * 0.72f)
    lineTo(center.x + r * 0.70f, center.y - r * 0.06f)
    quadraticBezierTo(
      center.x + r * 0.95f, center.y + r * 0.04f,
      center.x + r * 0.92f, center.y + r * 0.36f,
    )
    lineTo(center.x - r * 0.88f, center.y + r * 0.36f)
  }
  drawPath(path = body, color = color, style = stroke)

  // Center cabin pillar + passenger seat rail
  drawLine(
    color = color,
    start = Offset(center.x - r * 0.12f, center.y - r * 0.70f),
    end = Offset(center.x - r * 0.12f, center.y + r * 0.34f),
    strokeWidth = stroke.width,
  )
  drawLine(
    color = color,
    start = Offset(center.x - r * 0.84f, center.y + r * 0.04f),
    end = Offset(center.x - r * 0.12f, center.y + r * 0.04f),
    strokeWidth = stroke.width,
  )

  // Two cute wheels
  val wheelR = r * 0.24f
  drawCircle(
    color = color,
    radius = wheelR,
    center = Offset(center.x - r * 0.56f, center.y + r * 0.48f),
    style = stroke,
  )
  drawCircle(
    color = color,
    radius = wheelR,
    center = Offset(center.x + r * 0.64f, center.y + r * 0.48f),
    style = stroke,
  )
}

/**
 * Minimalist side-profile Cab / Commuter Car with taxi roof beacon.
 */
private fun DrawScope.drawCabCarDoodle(
  center: Offset,
  r: Float,
  color: Color,
  stroke: Stroke,
) {
  // Lower car body capsule
  drawRoundRect(
    color = color,
    topLeft = Offset(center.x - r * 0.96f, center.y - r * 0.06f),
    size = Size(r * 1.92f, r * 0.48f),
    cornerRadius = CornerRadius(r * 0.22f, r * 0.22f),
    style = stroke,
  )

  // Upper cabin greenhouse dome
  val roof = Path().apply {
    moveTo(center.x - r * 0.62f, center.y - r * 0.06f)
    lineTo(center.x - r * 0.36f, center.y - r * 0.54f)
    lineTo(center.x + r * 0.32f, center.y - r * 0.54f)
    lineTo(center.x + r * 0.62f, center.y - r * 0.06f)
  }
  drawPath(path = roof, color = color, style = stroke)

  // Small taxi sign on roof
  drawRoundRect(
    color = color,
    topLeft = Offset(center.x - r * 0.16f, center.y - r * 0.72f),
    size = Size(r * 0.32f, r * 0.17f),
    cornerRadius = CornerRadius(r * 0.06f, r * 0.06f),
    style = stroke,
  )

  // Wheels
  val wheelR = r * 0.23f
  drawCircle(
    color = color,
    radius = wheelR,
    center = Offset(center.x - r * 0.54f, center.y + r * 0.48f),
    style = stroke,
  )
  drawCircle(
    color = color,
    radius = wheelR,
    center = Offset(center.x + r * 0.54f, center.y + r * 0.48f),
    style = stroke,
  )
}

/**
 * Vintage notched commute Fare Ticket stub with perforated divider.
 */
private fun DrawScope.drawFareTicketDoodle(
  center: Offset,
  r: Float,
  color: Color,
  stroke: Stroke,
) {
  val hw = r * 0.92f
  val hh = r * 0.54f
  val notch = r * 0.20f

  val ticket = Path().apply {
    moveTo(center.x - hw, center.y - hh)
    lineTo(center.x + hw, center.y - hh)
    lineTo(center.x + hw, center.y - notch)
    arcTo(
      rect = Rect(
        left = center.x + hw - notch,
        top = center.y - notch,
        right = center.x + hw + notch,
        bottom = center.y + notch,
      ),
      startAngleDegrees = 270f,
      sweepAngleDegrees = -180f,
      forceMoveTo = false,
    )
    lineTo(center.x + hw, center.y + hh)
    lineTo(center.x - hw, center.y + hh)
    lineTo(center.x - hw, center.y + notch)
    arcTo(
      rect = Rect(
        left = center.x - hw - notch,
        top = center.y - notch,
        right = center.x - hw + notch,
        bottom = center.y + notch,
      ),
      startAngleDegrees = 90f,
      sweepAngleDegrees = -180f,
      forceMoveTo = false,
    )
    close()
  }
  drawPath(path = ticket, color = color, style = stroke)

  // Perforated stub line
  drawLine(
    color = color,
    start = Offset(center.x + hw * 0.35f, center.y - hh + 3f),
    end = Offset(center.x + hw * 0.35f, center.y + hh - 3f),
    strokeWidth = stroke.width * 0.85f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
  )

  // Two small ticket print lines
  drawLine(
    color = color,
    start = Offset(center.x - hw * 0.58f, center.y - hh * 0.26f),
    end = Offset(center.x + hw * 0.08f, center.y - hh * 0.26f),
    strokeWidth = stroke.width * 0.85f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = color,
    start = Offset(center.x - hw * 0.58f, center.y + hh * 0.24f),
    end = Offset(center.x - hw * 0.10f, center.y + hh * 0.24f),
    strokeWidth = stroke.width * 0.85f,
    cap = StrokeCap.Round,
  )
}

/**
 * Route Map Location Pin with bullseye and destination ripple ellipse.
 */
private fun DrawScope.drawMapPinDoodle(
  center: Offset,
  r: Float,
  color: Color,
  stroke: Stroke,
) {
  val pinR = r * 0.54f
  val headCenterY = center.y - r * 0.24f
  val tipY = center.y + r * 0.64f

  val pin = Path().apply {
    moveTo(center.x, tipY)
    cubicTo(
      center.x - pinR * 0.95f, headCenterY + pinR * 0.75f,
      center.x - pinR * 1.05f, headCenterY - pinR * 0.95f,
      center.x, headCenterY - pinR,
    )
    cubicTo(
      center.x + pinR * 1.05f, headCenterY - pinR * 0.95f,
      center.x + pinR * 0.95f, headCenterY + pinR * 0.75f,
      center.x, tipY,
    )
    close()
  }
  drawPath(path = pin, color = color, style = stroke)

  drawCircle(
    color = color,
    radius = pinR * 0.36f,
    center = Offset(center.x, headCenterY - pinR * 0.04f),
    style = stroke,
  )

  // Ground waypoint ring
  drawOval(
    color = color,
    topLeft = Offset(center.x - r * 0.48f, tipY - r * 0.08f),
    size = Size(r * 0.96f, r * 0.26f),
    style = Stroke(width = stroke.width * 0.8f),
  )
}

/**
 * Minimalist Spoked Transit / Steering Wheel doodle.
 */
private fun DrawScope.drawCommuteWheelDoodle(
  center: Offset,
  r: Float,
  color: Color,
  stroke: Stroke,
) {
  val outerR = r * 0.76f
  val hubR = r * 0.24f
  drawCircle(color = color, radius = outerR, center = center, style = stroke)
  drawCircle(color = color, radius = hubR, center = center, style = stroke)

  // Three steering / transit wheel spokes
  drawLine(
    color = color,
    start = Offset(center.x - outerR, center.y),
    end = Offset(center.x - hubR, center.y),
    strokeWidth = stroke.width,
  )
  drawLine(
    color = color,
    start = Offset(center.x + hubR, center.y),
    end = Offset(center.x + outerR, center.y),
    strokeWidth = stroke.width,
  )
  drawLine(
    color = color,
    start = Offset(center.x, center.y + hubR),
    end = Offset(center.x, center.y + outerR),
    strokeWidth = stroke.width,
  )
}

/**
 * Elevated aesthetic card with a porcelain / frosted-glass top-left rim catchlight,
 * subtle diagonal surface sheen, and soft ambient corner aura orb.
 */
@Composable
fun AestheticCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  contentColor: Color = MaterialTheme.colorScheme.onSurface,
  borderColor: Color = LocalAccentColors.current.cardBorder,
  glowColor: Color = MaterialTheme.colorScheme.primary,
  cornerRadius: Dp = 24.dp,
  borderWidth: Dp = 1.25.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = containerColor.luminance() < 0.15f
  val shape = RoundedCornerShape(cornerRadius)
  // Slight frosted translucency lets a whisper of the transit routes breathe underneath
  val frostedContainer = containerColor.copy(alpha = if (isDark) 0.93f else 0.94f)

  val topSheen = if (isDark) {
    Color.White.copy(alpha = 0.06f)
  } else {
    Color.White.copy(alpha = 0.42f)
  }

  val rimHighlight = if (isDark) {
    borderColor.copy(alpha = 0.95f)
  } else {
    Color.White.copy(alpha = 0.85f)
  }

  val borderBrush = Brush.linearGradient(
    colors = listOf(
      rimHighlight,
      borderColor,
      borderColor.copy(alpha = if (isDark) 0.65f else 0.85f),
    )
  )

  val clickableMod = if (onClick != null) {
    Modifier.clickable(onClick = onClick)
  } else {
    Modifier
  }

  Box(
    modifier = modifier
      .clip(shape)
      .background(frostedContainer)
      .then(clickableMod)
      .drawBehind {
        // Subtle diagonal frosted sheen across top-left
        drawRect(
          brush = Brush.linearGradient(
            colors = listOf(topSheen, Color.Transparent),
            start = Offset.Zero,
            end = Offset(size.width * 0.75f, size.height * 0.85f),
          )
        )
        // Soft ambient decorative glow orb in top-right corner
        val orbRadius = size.minDimension * 0.72f
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              glowColor.copy(alpha = if (isDark) 0.18f else 0.13f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.92f, size.height * 0.12f),
            radius = orbRadius,
          ),
          radius = orbRadius,
          center = Offset(size.width * 0.92f, size.height * 0.12f),
        )
      }
      .border(width = borderWidth, brush = borderBrush, shape = shape),
  ) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
      content()
    }
  }
}
