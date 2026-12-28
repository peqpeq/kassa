package app.kody.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.text.font.FontWeight
import app.kody.Account

private val Newsprint = Color(0xFFEFECE4)
private val Print = Color(0xFF2B2A28)
private val Urgent = Color(0xFFB3201B)

private val Inks = listOf(
    Color(0xFF2E5E0E),
    Color(0xFF0C447C),
    Color(0xFF8A2449),
    Color(0xFF8A3A06),
    Color(0xFF473A9C),
    Color(0xFF07604B),
)

/** Width of the tear-off stub left of the perforation. */
private val StubWidth = 42.dp

/** Paper with punched top and bottom edges and a notch at each end of the tear line. */
private object TicketShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val paper = Path().apply { addRect(Rect(Offset.Zero, size)) }
            val holes = Path()
            val radius = 3.dp.toPx()
            val count = (size.width / (12.dp.toPx())).toInt()
            val step = size.width / count
            for (i in 0 until count) {
                val x = step * i + step / 2
                holes.addOval(Rect(Offset(x, 0f), radius))
                holes.addOval(Rect(Offset(x, size.height), radius))
            }
            val tear = StubWidth.toPx()
            holes.addOval(Rect(Offset(tear, 0f), 8.dp.toPx()))
            holes.addOval(Rect(Offset(tear, size.height), 8.dp.toPx()))
            Outline.Generic(Path.combine(PathOperation.Difference, paper, holes))
        }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Ticket(account: Account, code: String, left: Long, onClick: () -> Unit, onLongClick: () -> Unit) {
    // Color and number follow the account, so a ticket keeps them when the list changes.
    val hash = (account.issuer + account.name).hashCode()
    val ink = Inks[Math.floorMod(hash, Inks.size)]
    val urgent = left <= 5
    val title = account.issuer.ifEmpty { account.name }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(TicketShape)
            .background(Newsprint)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .drawBehind {
                drawRect(ink, size = Size(7.dp.toPx(), size.height))
                val tear = StubWidth.toPx()
                drawLine(
                    Print.copy(alpha = 0.5f),
                    Offset(tear, 14.dp.toPx()),
                    Offset(tear, size.height - 14.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                )
            },
    ) {
        Box(Modifier.matchParentSize()) {
            // The number is wider than the stub until it is turned on its side.
            Text(
                "№ %06d".format(Math.floorMod(hash, 1_000_000)),
                fontFamily = Press,
                fontSize = 13.sp,
                color = Print,
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 7.dp)
                    .width(StubWidth - 7.dp)
                    .wrapContentWidth(unbounded = true)
                    .rotate(-90f),
            )
        }
        Column(Modifier.padding(start = StubWidth + 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp)) {
            DoubleRule()
            Text(
                title.uppercase(),
                fontFamily = Press,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = 4.sp,
                color = Print,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            )
            DoubleRule()
            Text(
                code.chunked((code.length + 1) / 2).joinToString(" "),
                fontFamily = Digits,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                // Eight-digit codes need a smaller face to stay on one line.
                fontSize = if (code.length > 6) 36.sp else 44.sp,
                color = if (urgent) Urgent else Print,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (account.issuer.isEmpty()) "" else account.name,
                    fontFamily = Press,
                    fontSize = 13.sp,
                    color = Print,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val stamp = if (urgent) Urgent else ink
                Box(
                    Modifier
                        .rotate(-7f)
                        .border(2.dp, stamp, RoundedCornerShape(5.dp))
                        .padding(horizontal = 8.dp, vertical = 1.dp),
                ) {
                    Text("$left сек", fontFamily = Press, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = stamp)
                }
            }
        }
    }
}

@Composable
private fun DoubleRule(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().height(4.dp).drawBehind {
            val line = 1.dp.toPx()
            drawRect(Print, size = Size(size.width, line))
            drawRect(Print, topLeft = Offset(0f, size.height - line), size = Size(size.width, line))
        },
    )
}
