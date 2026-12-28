package app.kody.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Seconds left inside a ring that empties, and is drawn anew for every code. */
@Composable
fun Clock(period: Int, now: Long, left: Long) {
    val length = period * 1000L
    val passed = now % length
    // A new ring is swept in during the first moments of a period.
    val drawn = (passed / REDRAW_MS).coerceAtMost(1f)
    val remaining = 1f - passed.toFloat() / length
    val color = if (left <= 5) Seal else Ink
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(42.dp)) {
        Canvas(Modifier.size(42.dp)) {
            val width = 3.dp.toPx()
            drawCircle(color.copy(alpha = 0.18f), radius = (size.minDimension - width) / 2, style = Stroke(width))
            drawArc(
                color,
                startAngle = -90f,
                sweepAngle = 360f * remaining * drawn,
                useCenter = false,
                topLeft = Offset(width / 2, width / 2),
                size = Size(size.width - width, size.height - width),
                style = Stroke(width, cap = StrokeCap.Round),
            )
        }
        Text("$left", style = press(15.sp, color, bold = true))
    }
}


private const val REDRAW_MS = 450f
