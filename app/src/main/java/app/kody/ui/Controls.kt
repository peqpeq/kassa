package app.kody.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

/** One choice in a paper menu. */
@Composable
fun MenuLine(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = press(18.sp),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
    )
}

/** The main action at the bottom of the screen. */
@Composable
fun GoldButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .border(1.dp, Gold, shape)
            .padding(3.dp)
            .clip(shape)
            .background(Gold)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = press(18.sp, Ink, bold = true))
    }
}
