package app.kody.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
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

/** A rubber stamp that works as a button. */
@Composable
fun Stamp(text: String, color: Color = Seal, enabled: Boolean = true, onClick: () -> Unit) {
    val ink = if (enabled) color else color.copy(alpha = 0.3f)
    val oval = RoundedCornerShape(50)
    Box(
        Modifier
            .padding(4.dp)
            .rotate(-5f)
            .clip(oval)
            .border(2.dp, ink, oval)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text(text, style = press(16.sp, ink, bold = true))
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

/** A line to write on, as on a printed form. */
@Composable
fun Line(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    color: Color = Ink,
    transformation: VisualTransformation = VisualTransformation.None,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = press(17.sp, color),
        cursorBrush = SolidColor(color),
        visualTransformation = transformation,
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        decorationBox = { field ->
            Box(
                Modifier
                    .drawBehind {
                        drawLine(
                            color.copy(alpha = 0.6f),
                            Offset(0f, size.height),
                            Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
                        )
                    }
                    .padding(vertical = 6.dp),
            ) {
                if (value.isEmpty()) Text(hint, style = press(17.sp, color.copy(alpha = 0.55f)))
                field()
            }
        },
    )
}
