package app.kody.ui

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.kody.Account
import app.kody.moved
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Long press lifts a ticket, which then follows the finger while the others make room.
 * A long press released in place is reported through [onHold] instead.
 */
class Reorder(private val list: LazyListState, private val scope: CoroutineScope) {
    /** The order shown while a ticket is in the air; null otherwise. */
    var draft by mutableStateOf<List<Account>?>(null)
        private set
    var lifted by mutableStateOf<Account?>(null)
        private set

    /** How far the lifted ticket is drawn from its place in the layout. */
    var shift by mutableFloatStateOf(0f)
        private set

    private var start = 0f
    private var travelled by mutableFloatStateOf(0f)
    private var held = false
    private var settling: Job? = null

    private fun item(account: Account) =
        list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == account.toString() }

    private fun lift(account: Account, accounts: List<Account>) {
        val info = item(account) ?: return
        settling?.cancel()
        start = info.offset.toFloat()
        travelled = 0f
        shift = 0f
        held = true
        lifted = account
        draft = accounts.ifEmpty { null }
    }

    private fun follow() {
        val account = lifted ?: return
        val order = draft ?: return
        val info = item(account) ?: return
        val top = start + travelled
        shift = top - info.offset
        val middle = top + info.size / 2
        val under = list.layoutInfo.visibleItemsInfo.firstOrNull {
            it.key != info.key && middle >= it.offset && middle <= it.offset + it.size
        } ?: return
        val to = order.indexOfFirst { it.toString() == under.key }
        if (to < 0) return
        // Without this the list would scroll along with its first visible item.
        val first = list.firstVisibleItemIndex
        if (info.index == first || under.index == first) {
            list.requestScrollToItem(first, list.firstVisibleItemScrollOffset)
        }
        draft = order.moved(order.indexOf(account), to)
    }

    private fun release(slop: Float, onHold: (Account) -> Unit, onDrop: (List<Account>) -> Unit) {
        val account = lifted ?: return
        held = false
        draft?.let(onDrop)
        draft = null
        if (abs(travelled) < slop) {
            lifted = null
            onHold(account)
            return
        }
        val from = item(account)?.let { start + travelled - it.offset } ?: 0f
        settling = scope.launch {
            animate(from, 0f) { value, _ -> shift = value }
            lifted = null
        }
    }

    /** Scrolls the list while the lifted ticket is held near its top or bottom. */
    suspend fun autoScroll(edge: Float, step: Float) {
        while (held) {
            withFrameNanos { }
            val info = lifted?.let { item(it) } ?: continue
            val top = start + travelled
            val view = list.layoutInfo
            val direction = when {
                top < view.viewportStartOffset + edge && travelled < 0 -> -1f
                top + info.size > view.viewportEndOffset - edge && travelled > 0 -> 1f
                else -> continue
            }
            if (list.scrollBy(direction * step) != 0f) follow()
        }
    }

    fun gesture(
        account: Account,
        accounts: () -> List<Account>,
        slop: Float,
        onLift: () -> Unit,
        onHold: (Account) -> Unit,
        onDrop: (List<Account>) -> Unit,
    ) = Modifier.pointerInput(account) {
        detectDragGesturesAfterLongPress(
            onDragStart = {
                lift(account, accounts())
                onLift()
            },
            onDrag = { change, amount ->
                change.consume()
                travelled += amount.y
                follow()
            },
            onDragEnd = { release(slop, onHold, onDrop) },
            onDragCancel = { release(slop, onHold, onDrop) },
        )
    }
}

@Composable
fun rememberReorder(list: LazyListState): Reorder {
    val scope = rememberCoroutineScope()
    val reorder = remember(list) { Reorder(list, scope) }
    val density = LocalDensity.current
    LaunchedEffect(reorder.lifted) {
        with(density) { reorder.autoScroll(edge = 24.dp.toPx(), step = 6.dp.toPx()) }
    }
    return reorder
}
