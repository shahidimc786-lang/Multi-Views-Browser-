package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.GrowthMetric
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GrowthTrendChart(
  metrics: List<GrowthMetric>,
  modifier: Modifier = Modifier,
) {
  // Display oldest -> newest left-to-right for chronological progression
  val ordered = metrics.reversed().takeLast(12)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(CarbonCard)
        .border(1.dp, CarbonStroke, RoundedCornerShape(18.dp))
        .padding(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Genuine Growth Trajectory",
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LegendDot(color = CyanGlow, label = "Views")
        LegendDot(color = PurpleSoft, label = "Subscribers")
      }
    }

    Spacer(Modifier.height(14.dp))

    if (ordered.size < 2) {
      Box(
        modifier = Modifier.fillMaxWidth().height(130.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text =
            if (ordered.isEmpty()) "Log your first genuine channel or video snapshot to see the growth curve."
            else "Log one more snapshot to render your views & subscriber trend line.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
        )
      }
    } else {
      Canvas(modifier = Modifier.fillMaxWidth().height(156.dp)) {
        val w = size.width
        val h = size.height
        val padH = 14.dp.toPx()
        val padV = 16.dp.toPx()
        val usableW = (w - padH * 2).coerceAtLeast(1f)
        val usableH = (h - padV * 2).coerceAtLeast(1f)

        // Subtle horizontal grid lines
        for (i in 0..3) {
          val y = padV + usableH * (i / 3f)
          drawLine(
            color = CarbonStroke.copy(alpha = 0.55f),
            start = Offset(padH, y),
            end = Offset(w - padH, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        val maxViews = (ordered.maxOfOrNull { it.genuineViews } ?: 1L).coerceAtLeast(1L).toFloat()
        val maxSubs = (ordered.maxOfOrNull { it.subscribers } ?: 1L).coerceAtLeast(1L).toFloat()
        val stepX = usableW / (ordered.size - 1).coerceAtLeast(1)

        val viewPoints =
          ordered.mapIndexed { idx, m ->
            val x = padH + idx * stepX
            val y = padV + usableH * (1f - (m.genuineViews / maxViews))
            Offset(x, y)
          }

        val subPoints =
          ordered.mapIndexed { idx, m ->
            val x = padH + idx * stepX
            val y = padV + usableH * (1f - (m.subscribers / maxSubs))
            Offset(x, y)
          }

        // Fill gradient under views line
        val viewsArea =
          Path().apply {
            moveTo(viewPoints.first().x, h - padV)
            viewPoints.forEach { lineTo(it.x, it.y) }
            lineTo(viewPoints.last().x, h - padV)
            close()
          }
        drawPath(
          path = viewsArea,
          brush =
            Brush.verticalGradient(
              colors = listOf(ElectricBlue.copy(alpha = 0.30f), Color.Transparent),
              startY = padV,
              endY = h - padV,
            ),
        )

        // Views path
        val viewsPath =
          Path().apply {
            moveTo(viewPoints.first().x, viewPoints.first().y)
            for (i in 1 until viewPoints.size) {
              val prev = viewPoints[i - 1]
              val curr = viewPoints[i]
              val midX = (prev.x + curr.x) / 2f
              cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
          }
        drawPath(
          path = viewsPath,
          brush = Brush.horizontalGradient(listOf(ElectricBlue, CyanGlow)),
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Subscribers path
        val subsPath =
          Path().apply {
            moveTo(subPoints.first().x, subPoints.first().y)
            for (i in 1 until subPoints.size) {
              val prev = subPoints[i - 1]
              val curr = subPoints[i]
              val midX = (prev.x + curr.x) / 2f
              cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
          }
        drawPath(
          path = subsPath,
          brush = Brush.horizontalGradient(listOf(NeonPurple, PurpleSoft)),
          style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        viewPoints.forEach { pt ->
          drawCircle(color = CyanGlow, radius = 4.dp.toPx(), center = pt)
        }
        subPoints.forEach { pt ->
          drawCircle(color = PurpleSoft, radius = 3.5.dp.toPx(), center = pt)
        }
      }

      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = ordered.first().label.take(14),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
        Text(
          text = "${ordered.size} snapshots",
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )
        Text(
          text = ordered.last().label.take(14),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Spacer(Modifier.width(5.dp))
    Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
  }
}
