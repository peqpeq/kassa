package app.kody.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import app.kody.Account
import app.kody.Totp

private val StubWidth = 40.dp

/** [now] is in milliseconds, so that the ring moves smoothly. */
@Composable
fun Ticket(
    account: Account,
    now: Long,
    punched: Boolean,
    torn: Boolean,
    onTorn: () -> Unit,
    onClick: (String) -> Unit,
    gesture: Modifier,
) {
    val tear = remember { Animatable(0f) }
    LaunchedEffect(torn) {
        if (torn) {
            tear.animateTo(1f, tween(TEAR_MS, easing = FastOutLinearInEasing))
            onTorn()
        } else {
            tear.snapTo(0f)
        }
    }
    val hole by animateFloatAsState(
        if (punched) 1f else 0f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "punch",
    )

    Box {
        if (tear.value == 0f) {
            // The gesture comes last, so that it sees the release first and can swallow it.
            val time by rememberUpdatedState(now)
            Face(account, now, hole, Modifier.clickable { onClick(Totp.code(account, time / 1000)) }.then(gesture))
        } else {
            // The ticket comes apart along the perforation and both pieces fall.
            val t = tear.value
            Face(account, now, hole, Modifier.graphicsLayer {
                translationX = -60.dp.toPx() * t
                translationY = 90.dp.toPx() * t * t
                rotationZ = -14f * t
                alpha = 1f - t
            }.drawWithContent { clipRect(right = StubWidth.toPx()) { this@drawWithContent.drawContent() } })
            Face(account, now, hole, Modifier.graphicsLayer {
                translationX = 40.dp.toPx() * t
                translationY = 140.dp.toPx() * t * t
                rotationZ = 8f * t
                alpha = 1f - t
            }.drawWithContent { clipRect(left = StubWidth.toPx()) { this@drawWithContent.drawContent() } })
        }
    }
}

@Composable
private fun Face(account: Account, now: Long, hole: Float, modifier: Modifier) {
    val seconds = now / 1000
    val code = Totp.code(account, seconds)
    val left = account.period - seconds % account.period
    val urgent = left <= 5
    val title = account.issuer.ifEmpty { account.name }
    val number = "№ %06d".format(Math.floorMod((account.issuer + account.name).hashCode(), 1_000_000))

    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(Paper)
            .drawWithContent {
                drawContent()
                // The conductor's punch marks the ticket whose code is on the clipboard.
                if (hole > 0f) {
                    val center = Offset(size.width - 30.dp.toPx(), 26.dp.toPx())
                    drawCircle(Backdrop, radius = 9.dp.toPx() * hole, center = center)
                }
            }
            .drawBehind {
                drawLine(
                    Ink.copy(alpha = 0.6f),
                    Offset(StubWidth.toPx(), 6.dp.toPx()),
                    Offset(StubWidth.toPx(), size.height - 6.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                )
            },
    ) {
        Box(Modifier.matchParentSize()) {
            // The number is wider than the stub until it is turned on its side.
            Text(
                number,
                style = press(13.sp),
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(StubWidth)
                    .wrapContentWidth(unbounded = true)
                    .rotate(-90f),
            )
        }
        Column(
            Modifier
                .padding(start = StubWidth + 5.dp, top = 5.dp, end = 5.dp, bottom = 5.dp)
                .border(1.dp, Ink)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                title.uppercase(),
                style = press(17.sp, bold = true),
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Ornament()
            Text(
                code.chunked((code.length + 1) / 2).joinToString(" "),
                fontFamily = Digits,
                fontSize = if (code.length > 6) 36.sp else 44.sp,
                letterSpacing = 2.sp,
                color = if (urgent) Seal else Ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (account.issuer.isEmpty()) "" else account.name,
                    style = press(14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Clock(account.period, now, left)
            }
        }
    }
}

/** Seconds left inside a ring that empties, and is drawn anew for every code. */
@Composable
private fun Clock(period: Int, now: Long, left: Long) {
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
                size = androidx.compose.ui.geometry.Size(size.width - width, size.height - width),
                style = Stroke(width, cap = StrokeCap.Round),
            )
        }
        Text("$left", style = press(15.sp, color, bold = true))
    }
}

private const val REDRAW_MS = 450f
private const val TEAR_MS = 700
