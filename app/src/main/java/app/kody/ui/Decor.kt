package app.kody.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

fun press(size: TextUnit, color: Color = Ink, bold: Boolean = false) = TextStyle(
    fontFamily = Press,
    fontSize = size,
    color = color,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
)

/** A vignette: two rules with curls and a diamond in the middle. */
@Composable
fun Ornament(color: Color = Ink, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(12.dp)) {
        val u = 1.dp.toPx()
        val cx = size.width / 2
        val cy = size.height / 2
        val half = minOf(size.width / 2, 90 * u)
        for (side in listOf(-1f, 1f)) {
            val path = Path().apply {
                moveTo(cx + side * half, cy)
                lineTo(cx + side * 18 * u, cy)
                cubicTo(cx + side * 10 * u, cy, cx + side * 10 * u, cy - 5 * u, cx + side * 6 * u, cy - 4 * u)
                cubicTo(cx + side * 3 * u, cy - 2 * u, cx + side * 8 * u, cy + 2 * u, cx + side * 11 * u, cy - u)
            }
            drawPath(path, color, style = Stroke(u))
        }
        val diamond = Path().apply {
            moveTo(cx, cy - 4 * u)
            lineTo(cx + 4 * u, cy)
            lineTo(cx, cy + 4 * u)
            lineTo(cx - 4 * u, cy)
            close()
        }
        drawPath(diamond, color)
    }
}

/** Cream sheet with a thin outer and a thick inner frame. */
@Composable
fun Sheet(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(3.dp))
            .background(Paper)
            .padding(4.dp)
            .border(1.dp, Ink)
            .padding(3.dp)
            .border(2.dp, Ink),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            content = content,
        )
    }
}

/** A dialog on paper with a headline and an ornament. */
@Composable
fun Blank(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Sheet(Modifier.verticalScroll(rememberScrollState())) {
            Text(title, style = press(17.sp, bold = true), letterSpacing = 3.sp, textAlign = TextAlign.Center)
            Ornament(modifier = Modifier.padding(vertical = 4.dp))
            content()
        }
    }
}
