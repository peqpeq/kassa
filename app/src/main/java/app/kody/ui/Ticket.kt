package app.kody.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kody.Account

private class Paper(val fill: Color, val ink: Color)

private val Papers = listOf(
    Paper(Color(0xFFFAE6C3), Color(0xFF45290A)),
    Paper(Color(0xFFF8D3DF), Color(0xFF50132C)),
    Paper(Color(0xFFD3E8FA), Color(0xFF08304F)),
    Paper(Color(0xFFD5EFD0), Color(0xFF17401A)),
    Paper(Color(0xFFE5DDFB), Color(0xFF2E1F66)),
    Paper(Color(0xFFFBD8C7), Color(0xFF571E0A)),
)

private val Urgent = Color(0xFFC01F1F)
private val StubWidth = 76.dp

/** A rounded card with a notch above and below the tear line. */
private object TicketShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val card = Path().apply {
                addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(16.dp.toPx())))
            }
            val tear = size.width - StubWidth.toPx()
            val notch = 9.dp.toPx()
            val notches = Path().apply {
                addOval(Rect(Offset(tear, 0f), notch))
                addOval(Rect(Offset(tear, size.height), notch))
            }
            Outline.Generic(Path.combine(PathOperation.Difference, card, notches))
        }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Ticket(account: Account, code: String, left: Long, onClick: () -> Unit, onLongClick: () -> Unit) {
    // The color follows the account, so a ticket keeps it when the list changes.
    val paper = Papers[Math.floorMod((account.issuer + account.name).hashCode(), Papers.size)]
    val ink = if (left <= 5) Urgent else paper.ink
    val title = account.issuer.ifEmpty { account.name }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(TicketShape)
            .background(paper.fill)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .drawBehind {
                val tear = size.width - StubWidth.toPx()
                drawLine(
                    paper.ink.copy(alpha = 0.4f),
                    Offset(tear, 16.dp.toPx()),
                    Offset(tear, size.height - 16.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
                )
                // Time left drains from the bottom of the stub.
                val part = left.toFloat() / account.period
                drawRect(
                    ink.copy(alpha = 0.14f),
                    Offset(tear, size.height * (1 - part)),
                    Size(StubWidth.toPx(), size.height * part),
                )
            },
    ) {
        Column(Modifier.weight(1f).padding(start = 18.dp, end = 8.dp)) {
            Text(
                title.uppercase(),
                color = paper.ink,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (account.issuer.isNotEmpty() && account.name.isNotEmpty()) Text(
                account.name,
                color = paper.ink.copy(alpha = 0.75f),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                code.chunked((code.length + 1) / 2).joinToString(" "),
                color = ink,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                // Eight-digit codes need a smaller face to stay on one line.
                fontSize = if (code.length > 6) 29.sp else 36.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.width(StubWidth),
        ) {
            Text("$left", color = ink, fontWeight = FontWeight.Black, fontSize = 30.sp)
            Text("сек", color = ink, fontSize = 12.sp)
        }
    }
}
